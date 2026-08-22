package cn.bugstack.groupbuy.infrastructure.adapter.repository;

import cn.bugstack.groupbuy.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import cn.bugstack.groupbuy.domain.trade.adapter.repository.ITradeRepository;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyOrderAggregate;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyTeamSettlementAggregate;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyActivityEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyTeamEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.MarketPayOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.PayActivityEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.PayDiscountEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradePaySuccessEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.UserEntity;
import cn.bugstack.groupbuy.domain.trade.model.valobj.GroupBuyProgressVO;
import cn.bugstack.groupbuy.domain.trade.model.valobj.NotifyConfigVO;
import cn.bugstack.groupbuy.infrastructure.dao.IGroupBuyActivityDao;
import cn.bugstack.groupbuy.infrastructure.dao.IGroupBuyOrderDao;
import cn.bugstack.groupbuy.infrastructure.dao.IGroupBuyOrderListDao;
import cn.bugstack.groupbuy.infrastructure.dao.INotifyTaskDao;
import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyActivity;
import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyOrder;
import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyOrderList;
import cn.bugstack.groupbuy.infrastructure.dao.po.NotifyTask;
import cn.bugstack.groupbuy.infrastructure.redis.IRedisService;
import cn.bugstack.groupbuy.types.enums.ActivityStatusEnumVO;
import cn.bugstack.groupbuy.types.enums.GroupBuyOrderEnumVO;
import cn.bugstack.groupbuy.types.enums.NotifyTypeEnumVO;
import cn.bugstack.groupbuy.types.enums.RefundTypeEnumVO;
import cn.bugstack.groupbuy.types.enums.TaskNotifyCategoryEnumVO;
import cn.bugstack.groupbuy.types.enums.TradeOrderStatusEnumVO;
import cn.bugstack.types.common.Constants;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 交易仓储实现（阶段②：锁单 + 结算成团闭环；阶段③：退款逆向 + notify_task 回调）
 * <p>
 * 锁单：写入/更新 group_buy_order + 写入 group_buy_order_list（bizId 唯一索引兜底幂等）
 * 结算：更新 group_buy_order_list 状态 + 累加 complete_count + 完成时写 notify_task
 * 退款：明细状态置为退单 + 组队锁单/完成量回滚 + 写入 notify_task（type=MQ，阶段③未接 broker）
 */
@Slf4j
@Repository
public class TradeRepository implements ITradeRepository {

    /** 退单 MQ 回调主题（阶段③未接 broker，notify_task 仍记录此主题便于后续接入） */
    private static final String TOPIC_TEAM_REFUND = "topic_team_refund";

    /** refund2AddRecovery 锁过期时间：约 30 天（与 Java 版一致，单位分钟） */
    private static final long REFUND_LOCK_TIMEOUT_MINUTES = 30 * 24 * 60L;

    @Resource
    private IGroupBuyActivityDao groupBuyActivityDao;
    @Resource
    private IGroupBuyOrderDao groupBuyOrderDao;
    @Resource
    private IGroupBuyOrderListDao groupBuyOrderListDao;
    @Resource
    private INotifyTaskDao notifyTaskDao;
    @Resource
    private IRedisService redisService;

    @Override
    public MarketPayOrderEntity queryMarketPayOrderEntityByOutTradeNo(String userId, String outTradeNo) {
        GroupBuyOrderList req = new GroupBuyOrderList();
        req.setUserId(userId);
        req.setOutTradeNo(outTradeNo);
        GroupBuyOrderList res = groupBuyOrderListDao.queryGroupBuyOrderRecordByOutTradeNo(req);
        if (null == res) {
            return null;
        }
        return MarketPayOrderEntity.builder()
                .teamId(res.getTeamId())
                .orderId(res.getOrderId())
                .originalPrice(res.getOriginalPrice())
                .deductionPrice(res.getDeductionPrice())
                .payPrice(res.getPayPrice())
                .tradeOrderStatusEnumVO(TradeOrderStatusEnumVO.valueOf(res.getStatus()))
                .build();
    }

    @Transactional(timeout = 500)
    @Override
    public MarketPayOrderEntity lockMarketPayOrder(GroupBuyOrderAggregate groupBuyOrderAggregate) {
        UserEntity userEntity = groupBuyOrderAggregate.getUserEntity();
        PayActivityEntity payActivityEntity = groupBuyOrderAggregate.getPayActivityEntity();
        PayDiscountEntity payDiscountEntity = groupBuyOrderAggregate.getPayDiscountEntity();
        NotifyConfigVO notifyConfigVO = payDiscountEntity.getNotifyConfigVO();
        Integer userTakeOrderCount = groupBuyOrderAggregate.getUserTakeOrderCount();

        // 判断是否有团：teamId 为空 -> 新团；不为空 -> 老团
        String teamId = payActivityEntity.getTeamId();
        if (StringUtils.isBlank(teamId)) {
            // 生成组队ID（生产环境用雪花算法，此处用随机数字替代）
            teamId = RandomStringUtils.randomNumeric(8);

            // 计算拼团有效结束时间
            Date currentDate = new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(currentDate);
            calendar.add(Calendar.MINUTE, payActivityEntity.getValidTime());

            // 构建并写入拼团组队订单（开团，锁单量初始为1）
            GroupBuyOrder groupBuyOrder = GroupBuyOrder.builder()
                    .teamId(teamId)
                    .activityId(payActivityEntity.getActivityId())
                    .source(payDiscountEntity.getSource())
                    .channel(payDiscountEntity.getChannel())
                    .originalPrice(payDiscountEntity.getOriginalPrice())
                    .deductionPrice(payDiscountEntity.getDeductionPrice())
                    .payPrice(payDiscountEntity.getPayPrice())
                    .targetCount(payActivityEntity.getTargetCount())
                    .completeCount(0)
                    .lockCount(1)
                    .validStartTime(currentDate)
                    .validEndTime(calendar.getTime())
                    .notifyType(notifyConfigVO.getNotifyType().getCode())
                    .notifyUrl(notifyConfigVO.getNotifyUrl())
                    .build();
            groupBuyOrderDao.insert(groupBuyOrder);
        } else {
            // 老团：锁单量 +1，若更新为0表示已满
            int updateCount = groupBuyOrderDao.updateAddLockCount(teamId);
            if (1 != updateCount) {
                throw new AppException(ResponseCode.E0005);
            }
        }

        // 生成订单ID并写入拼团明细（bizId 唯一索引兜底用户参与次数幂等）
        String orderId = RandomStringUtils.randomNumeric(12);
        GroupBuyOrderList orderListReq = GroupBuyOrderList.builder()
                .userId(userEntity.getUserId())
                .teamId(teamId)
                .orderId(orderId)
                .activityId(payActivityEntity.getActivityId())
                .startTime(payActivityEntity.getStartTime())
                .endTime(payActivityEntity.getEndTime())
                .goodsId(payDiscountEntity.getGoodsId())
                .source(payDiscountEntity.getSource())
                .channel(payDiscountEntity.getChannel())
                .originalPrice(payDiscountEntity.getOriginalPrice())
                .deductionPrice(payDiscountEntity.getDeductionPrice())
                .payPrice(payDiscountEntity.getPayPrice())
                .status(TradeOrderStatusEnumVO.CREATE.getCode())
                .outTradeNo(payDiscountEntity.getOutTradeNo())
                .bizId(payActivityEntity.getActivityId() + Constants.UNDERLINE
                        + userEntity.getUserId() + Constants.UNDERLINE
                        + (userTakeOrderCount + 1))
                .build();
        try {
            groupBuyOrderListDao.insert(orderListReq);
        } catch (DuplicateKeyException e) {
            throw new AppException(ResponseCode.INDEX_DUP);
        }

        return MarketPayOrderEntity.builder()
                .orderId(orderId)
                .originalPrice(payDiscountEntity.getOriginalPrice())
                .deductionPrice(payDiscountEntity.getDeductionPrice())
                .payPrice(payDiscountEntity.getPayPrice())
                .tradeOrderStatusEnumVO(TradeOrderStatusEnumVO.CREATE)
                .teamId(teamId)
                .build();
    }

    @Override
    public GroupBuyProgressVO queryGroupBuyProgress(String teamId) {
        GroupBuyOrder groupBuyOrder = groupBuyOrderDao.queryGroupBuyProgress(teamId);
        if (null == groupBuyOrder) {
            return null;
        }
        return GroupBuyProgressVO.builder()
                .targetCount(groupBuyOrder.getTargetCount())
                .completeCount(groupBuyOrder.getCompleteCount())
                .lockCount(groupBuyOrder.getLockCount())
                .build();
    }

    @Override
    public GroupBuyActivityEntity queryGroupBuyActivityEntityByActivityId(Long activityId) {
        GroupBuyActivity groupBuyActivity = groupBuyActivityDao.queryGroupBuyActivityByActivityId(activityId);
        if (null == groupBuyActivity) {
            throw new AppException(ResponseCode.E0002);
        }
        return GroupBuyActivityEntity.builder()
                .activityId(groupBuyActivity.getActivityId())
                .activityName(groupBuyActivity.getActivityName())
                .discountId(groupBuyActivity.getDiscountId())
                .groupType(groupBuyActivity.getGroupType())
                .takeLimitCount(groupBuyActivity.getTakeLimitCount())
                .target(groupBuyActivity.getTarget())
                .validTime(groupBuyActivity.getValidTime())
                .status(ActivityStatusEnumVO.get(groupBuyActivity.getStatus()))
                .startTime(groupBuyActivity.getStartTime())
                .endTime(groupBuyActivity.getEndTime())
                .tagId(groupBuyActivity.getTagId())
                .tagScope(groupBuyActivity.getTagScope())
                .build();
    }

    @Override
    public Integer queryOrderCountByActivityId(Long activityId, String userId) {
        GroupBuyOrderList req = new GroupBuyOrderList();
        req.setActivityId(activityId);
        req.setUserId(userId);
        return groupBuyOrderListDao.queryOrderCountByActivityId(req);
    }

    @Override
    public GroupBuyTeamEntity queryGroupBuyTeamByTeamId(String teamId) {
        GroupBuyOrder groupBuyOrder = groupBuyOrderDao.queryGroupBuyTeamByTeamId(teamId);
        if (null == groupBuyOrder) {
            return null;
        }
        return GroupBuyTeamEntity.builder()
                .teamId(groupBuyOrder.getTeamId())
                .activityId(groupBuyOrder.getActivityId())
                .targetCount(groupBuyOrder.getTargetCount())
                .completeCount(groupBuyOrder.getCompleteCount())
                .lockCount(groupBuyOrder.getLockCount())
                .status(GroupBuyOrderEnumVO.valueOf(groupBuyOrder.getStatus()))
                .validStartTime(groupBuyOrder.getValidStartTime())
                .validEndTime(groupBuyOrder.getValidEndTime())
                .notifyConfigVO(NotifyConfigVO.builder()
                        .notifyType(NotifyTypeEnumVO.valueOf(groupBuyOrder.getNotifyType()))
                        .notifyUrl(groupBuyOrder.getNotifyUrl())
                        // 阶段②未接入 MQ，notifyMQ 留空
                        .notifyMQ(null)
                        .build())
                .build();
    }

    @Transactional(timeout = 5000)
    @Override
    public NotifyTaskEntity settlementMarketPayOrder(GroupBuyTeamSettlementAggregate aggregate) {
        UserEntity userEntity = aggregate.getUserEntity();
        GroupBuyTeamEntity groupBuyTeamEntity = aggregate.getGroupBuyTeamEntity();
        NotifyConfigVO notifyConfigVO = groupBuyTeamEntity.getNotifyConfigVO();
        TradePaySuccessEntity tradePaySuccessEntity = aggregate.getTradePaySuccessEntity();

        // 1. 更新拼团明细状态为完成（status: 0 -> 1）
        GroupBuyOrderList orderListReq = new GroupBuyOrderList();
        orderListReq.setUserId(userEntity.getUserId());
        orderListReq.setOutTradeNo(tradePaySuccessEntity.getOutTradeNo());
        orderListReq.setOutTradeTime(tradePaySuccessEntity.getOutTradeTime());
        int updateListCount = groupBuyOrderListDao.updateOrderStatus2COMPLETE(orderListReq);
        if (1 != updateListCount) {
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 2. 累加完成量
        int updateAddCount = groupBuyOrderDao.updateAddCompleteCount(groupBuyTeamEntity.getTeamId());
        if (1 != updateAddCount) {
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 3. 判断是否达成目标（completeCount 为更新前的值，差1表示本次结算后成团）
        if (groupBuyTeamEntity.getTargetCount() - groupBuyTeamEntity.getCompleteCount() == 1) {
            // 3.1 组队状态置为完成
            int updateStatusCount = groupBuyOrderDao.updateOrderStatus2COMPLETE(groupBuyTeamEntity.getTeamId());
            if (1 != updateStatusCount) {
                throw new AppException(ResponseCode.NO_UPDATE);
            }

            // 3.2 查询拼团已完成的外部单号列表（用于回调通知）
            List<String> outTradeNoList = groupBuyOrderListDao.queryGroupBuyCompleteOrderOutTradeNoListByTeamId(groupBuyTeamEntity.getTeamId());

            // 3.3 写入回调任务记录
            NotifyTask notifyTask = new NotifyTask();
            notifyTask.setActivityId(groupBuyTeamEntity.getActivityId());
            notifyTask.setTeamId(groupBuyTeamEntity.getTeamId());
            notifyTask.setNotifyCategory(TaskNotifyCategoryEnumVO.TRADE_SETTLEMENT.getCode());
            notifyTask.setNotifyType(notifyConfigVO.getNotifyType().getCode());
            notifyTask.setNotifyMQ(NotifyTypeEnumVO.MQ.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyMQ() : null);
            notifyTask.setNotifyUrl(NotifyTypeEnumVO.HTTP.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyUrl() : null);
            notifyTask.setNotifyCount(0);
            notifyTask.setNotifyStatus(0);
            notifyTask.setUuid(groupBuyTeamEntity.getTeamId() + Constants.UNDERLINE
                    + TaskNotifyCategoryEnumVO.TRADE_SETTLEMENT.getCode() + Constants.UNDERLINE
                    + tradePaySuccessEntity.getOutTradeNo());
            notifyTask.setParameterJson(buildSettlementParameterJson(groupBuyTeamEntity.getTeamId(), outTradeNoList));
            notifyTaskDao.insert(notifyTask);

            return NotifyTaskEntity.builder()
                    .teamId(notifyTask.getTeamId())
                    .notifyType(notifyTask.getNotifyType())
                    .notifyMQ(notifyTask.getNotifyMQ())
                    .notifyUrl(notifyTask.getNotifyUrl())
                    .notifyCount(notifyTask.getNotifyCount())
                    .parameterJson(notifyTask.getParameterJson())
                    .uuid(notifyTask.getUuid())
                    .build();
        }

        // 未成团，返回 null（不触发回调）
        return null;
    }

    @Override
    public boolean isSCBlackIntercept(String source, String channel) {
        // 阶段② stub：不做 SC 渠道黑名单拦截
        return false;
    }

    @Override
    public boolean occupyTeamStock(String teamStockKey, String recoveryTeamStockKey, Integer target, Integer validTime) {
        // 失败恢复量
        Long recoveryCount = redisService.getAtomicLong(recoveryTeamStockKey);
        recoveryCount = null == recoveryCount ? 0 : recoveryCount;

        // incr 得到占用量，从有组队量开始相当于已有1个占用量，所以 +1
        long occupy = redisService.incr(teamStockKey) + 1;
        if (occupy > target + recoveryCount) {
            return false;
        }

        // 给每个产生的值加占位锁作为兜底，validTime + 60 分钟延后过期便于排查问题
        String lockKey = teamStockKey + Constants.UNDERLINE + occupy;
        Boolean lock = redisService.setNx(lockKey, validTime + 60, TimeUnit.MINUTES);
        if (!lock) {
            log.info("组队库存加锁失败 {}", lockKey);
        }
        return lock;
    }

    @Override
    public void recoveryTeamStock(String recoveryTeamStockKey, Integer validTime) {
        // 首次开团没有 teamId，recoveryTeamStockKey 为空时不需要恢复
        if (StringUtils.isBlank(recoveryTeamStockKey)) {
            return;
        }
        redisService.incr(recoveryTeamStockKey);
    }

    /**
     * 构建结算回调参数 JSON（避免引入额外 JSON 序列化依赖）
     */
    private String buildSettlementParameterJson(String teamId, List<String> outTradeNoList) {
        StringBuilder sb = new StringBuilder("{\"teamId\":\"");
        sb.append(teamId).append("\",\"outTradeNoList\":[");
        if (outTradeNoList != null) {
            for (int i = 0; i < outTradeNoList.size(); i++) {
                if (i > 0) {
                    sb.append(",");
                }
                sb.append("\"").append(outTradeNoList.get(i)).append("\"");
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    // ===== 阶段③：退款逆向 + notify_task 回调 =====

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity unpaid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity refundEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO progress = groupBuyRefundAggregate.getGroupBuyProgress();

        // 1. 明细状态置为退单（status: 0 -> 2）
        GroupBuyOrderList orderListReq = new GroupBuyOrderList();
        orderListReq.setUserId(refundEntity.getUserId());
        orderListReq.setOrderId(refundEntity.getOrderId());
        int updateListCount = groupBuyOrderListDao.unpaid2Refund(orderListReq);
        if (1 != updateListCount) {
            log.error("逆向流程-unpaid2Refund 更新明细状态失败 userId:{} orderId:{}",
                    refundEntity.getUserId(), refundEntity.getOrderId());
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 2. 组队锁单量回滚（lockCount 增量，传入 -1）
        GroupBuyOrder orderReq = new GroupBuyOrder();
        orderReq.setTeamId(refundEntity.getTeamId());
        orderReq.setLockCount(progress.getLockCount());
        int updateTeamCount = groupBuyOrderDao.unpaid2Refund(orderReq);
        if (1 != updateTeamCount) {
            log.error("逆向流程-unpaid2Refund 更新组队锁单量失败 userId:{} teamId:{}",
                    refundEntity.getUserId(), refundEntity.getTeamId());
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 3. 写入 notify_task（type=MQ，阶段③未接 broker，TradePort 直接标记成功）
        NotifyTask notifyTask = buildRefundNotifyTask(refundEntity,
                TaskNotifyCategoryEnumVO.TRADE_UNPAID2REFUND, RefundTypeEnumVO.UNPAID_UNLOCK);
        notifyTaskDao.insert(notifyTask);

        return toNotifyTaskEntity(notifyTask);
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity paid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity refundEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO progress = groupBuyRefundAggregate.getGroupBuyProgress();

        // 1. 明细状态置为退单（status: 1 -> 2）
        GroupBuyOrderList orderListReq = new GroupBuyOrderList();
        orderListReq.setUserId(refundEntity.getUserId());
        orderListReq.setOrderId(refundEntity.getOrderId());
        int updateListCount = groupBuyOrderListDao.paid2Refund(orderListReq);
        if (1 != updateListCount) {
            log.error("逆向流程-paid2Refund 更新明细状态失败 userId:{} orderId:{}",
                    refundEntity.getUserId(), refundEntity.getOrderId());
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 2. 组队锁单量 + 完成量回滚
        GroupBuyOrder orderReq = new GroupBuyOrder();
        orderReq.setTeamId(refundEntity.getTeamId());
        orderReq.setLockCount(progress.getLockCount());
        orderReq.setCompleteCount(progress.getCompleteCount());
        int updateTeamCount = groupBuyOrderDao.paid2Refund(orderReq);
        if (1 != updateTeamCount) {
            log.error("逆向流程-paid2Refund 更新组队锁单/完成量失败 userId:{} teamId:{}",
                    refundEntity.getUserId(), refundEntity.getTeamId());
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 3. 写入 notify_task
        NotifyTask notifyTask = buildRefundNotifyTask(refundEntity,
                TaskNotifyCategoryEnumVO.TRADE_PAID2REFUND, RefundTypeEnumVO.PAID_UNFORMED);
        notifyTaskDao.insert(notifyTask);

        return toNotifyTaskEntity(notifyTask);
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity paidTeam2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate) {
        TradeRefundOrderEntity refundEntity = groupBuyRefundAggregate.getTradeRefundOrderEntity();
        GroupBuyProgressVO progress = groupBuyRefundAggregate.getGroupBuyProgress();
        GroupBuyOrderEnumVO groupBuyOrderEnumVO = groupBuyRefundAggregate.getGroupBuyOrderEnumVO();

        // 1. 明细状态置为退单（status: 1 -> 2）
        GroupBuyOrderList orderListReq = new GroupBuyOrderList();
        orderListReq.setUserId(refundEntity.getUserId());
        orderListReq.setOrderId(refundEntity.getOrderId());
        int updateListCount = groupBuyOrderListDao.paidTeam2Refund(orderListReq);
        if (1 != updateListCount) {
            log.error("逆向流程-paidTeam2Refund 更新明细状态失败 userId:{} orderId:{}",
                    refundEntity.getUserId(), refundEntity.getOrderId());
            throw new AppException(ResponseCode.NO_UPDATE);
        }

        // 2. 根据组队当前完成量决定组队状态变更：
        //    - COMPLETE_FAIL：组队还有其他成员，置为完成含退单
        //    - FAIL：最后一笔退单，置为失败
        GroupBuyOrder orderReq = new GroupBuyOrder();
        orderReq.setTeamId(refundEntity.getTeamId());
        orderReq.setLockCount(progress.getLockCount());
        orderReq.setCompleteCount(progress.getCompleteCount());

        if (GroupBuyOrderEnumVO.COMPLETE_FAIL.equals(groupBuyOrderEnumVO)) {
            int updateTeamCount = groupBuyOrderDao.paidTeam2Refund(orderReq);
            if (1 != updateTeamCount) {
                log.error("逆向流程-paidTeam2Refund 更新组队(COMPLETE_FAIL)失败 userId:{} teamId:{}",
                        refundEntity.getUserId(), refundEntity.getTeamId());
                throw new AppException(ResponseCode.NO_UPDATE);
            }
        } else if (GroupBuyOrderEnumVO.FAIL.equals(groupBuyOrderEnumVO)) {
            int updateTeamCount = groupBuyOrderDao.paidTeam2RefundFail(orderReq);
            if (1 != updateTeamCount) {
                log.error("逆向流程-paidTeam2RefundFail 更新组队(FAIL)失败 userId:{} teamId:{}",
                        refundEntity.getUserId(), refundEntity.getTeamId());
                throw new AppException(ResponseCode.NO_UPDATE);
            }
        }

        // 3. 写入 notify_task
        NotifyTask notifyTask = buildRefundNotifyTask(refundEntity,
                TaskNotifyCategoryEnumVO.TRADE_PAID_TEAM2REFUND, RefundTypeEnumVO.PAID_FORMED);
        notifyTaskDao.insert(notifyTask);

        return toNotifyTaskEntity(notifyTask);
    }

    @Override
    public void refund2AddRecovery(String recoveryTeamStockKey, String orderId) {
        if (StringUtils.isBlank(recoveryTeamStockKey) || StringUtils.isBlank(orderId)) {
            return;
        }

        // 以 orderId 为锁防止同一订单重复恢复库存（锁过期约 30 天）
        String lockKey = "refund_lock_" + orderId;
        Boolean lockAcquired = redisService.setNx(lockKey, REFUND_LOCK_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        if (!lockAcquired) {
            log.warn("逆向流程-refund2AddRecovery 订单 {} 恢复库存操作已在进行中，跳过重复操作", orderId);
            return;
        }

        try {
            redisService.incr(recoveryTeamStockKey);
            log.info("逆向流程-refund2AddRecovery 订单 {} 恢复库存成功 key:{}",
                    orderId, recoveryTeamStockKey);
        } catch (Exception e) {
            log.error("逆向流程-refund2AddRecovery 订单 {} 恢复库存失败 key:{}",
                    orderId, recoveryTeamStockKey, e);
            // 异常时释放锁，允许下一轮重试
            redisService.remove(lockKey);
            throw e;
        }
    }

    @Override
    public List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList() {
        List<GroupBuyOrderList> orderLists = groupBuyOrderListDao.queryTimeoutUnpaidOrderList();
        if (null == orderLists || orderLists.isEmpty()) {
            return new ArrayList<>();
        }

        // 收集 teamIds 批量查询组队信息
        Set<String> teamIds = orderLists.stream()
                .map(GroupBuyOrderList::getTeamId)
                .collect(Collectors.toSet());
        List<GroupBuyOrder> teamOrders = groupBuyOrderDao.queryGroupBuyTeamByTeamIds(teamIds);
        if (null == teamOrders || teamOrders.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, GroupBuyOrder> teamOrderMap = teamOrders.stream()
                .collect(Collectors.toMap(GroupBuyOrder::getTeamId, order -> order));

        // 组装明细实体（订单字段来自明细表，组队字段来自组队表）
        List<UserGroupBuyOrderDetailEntity> result = new ArrayList<>();
        for (GroupBuyOrderList orderList : orderLists) {
            GroupBuyOrder teamOrder = teamOrderMap.get(orderList.getTeamId());
            if (null == teamOrder) {
                continue;
            }
            result.add(UserGroupBuyOrderDetailEntity.builder()
                    .userId(orderList.getUserId())
                    .teamId(teamOrder.getTeamId())
                    .activityId(teamOrder.getActivityId())
                    .targetCount(teamOrder.getTargetCount())
                    .completeCount(teamOrder.getCompleteCount())
                    .lockCount(teamOrder.getLockCount())
                    .validStartTime(teamOrder.getValidStartTime())
                    .validEndTime(teamOrder.getValidEndTime())
                    .outTradeNo(orderList.getOutTradeNo())
                    .source(orderList.getSource())
                    .channel(orderList.getChannel())
                    .build());
        }
        return result;
    }

    @Override
    public List<NotifyTaskEntity> queryUnExecutedNotifyTaskList() {
        List<NotifyTask> notifyTaskList = notifyTaskDao.queryUnExecutedNotifyTaskList();
        if (null == notifyTaskList || notifyTaskList.isEmpty()) {
            return new ArrayList<>();
        }
        return notifyTaskList.stream().map(this::toNotifyTaskEntity).collect(Collectors.toList());
    }

    @Override
    public List<NotifyTaskEntity> queryUnExecutedNotifyTaskList(String teamId) {
        NotifyTask notifyTask = notifyTaskDao.queryUnExecutedNotifyTaskByTeamId(teamId);
        if (null == notifyTask) {
            return new ArrayList<>();
        }
        return Collections.singletonList(toNotifyTaskEntity(notifyTask));
    }

    @Override
    public int updateNotifyTaskStatusSuccess(NotifyTaskEntity notifyTaskEntity) {
        return notifyTaskDao.updateNotifyTaskStatusSuccess(buildNotifyTaskByUuid(notifyTaskEntity));
    }

    @Override
    public int updateNotifyTaskStatusError(NotifyTaskEntity notifyTaskEntity) {
        return notifyTaskDao.updateNotifyTaskStatusError(buildNotifyTaskByUuid(notifyTaskEntity));
    }

    @Override
    public int updateNotifyTaskStatusRetry(NotifyTaskEntity notifyTaskEntity) {
        return notifyTaskDao.updateNotifyTaskStatusRetry(buildNotifyTaskByUuid(notifyTaskEntity));
    }

    /**
     * 构建退款 notify_task PO（category/type/MQ/uuid/parameterJson 由退款类型决定）
     */
    private NotifyTask buildRefundNotifyTask(TradeRefundOrderEntity refundEntity,
                                             TaskNotifyCategoryEnumVO category,
                                             RefundTypeEnumVO refundType) {
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(refundEntity.getActivityId());
        notifyTask.setTeamId(refundEntity.getTeamId());
        notifyTask.setNotifyCategory(category.getCode());
        // 退款回调统一记录为 MQ 类型（与 Java 版一致；阶段③未接 broker，TradePort 会直接标记成功）
        notifyTask.setNotifyType(NotifyTypeEnumVO.MQ.getCode());
        notifyTask.setNotifyMQ(TOPIC_TEAM_REFUND);
        notifyTask.setNotifyUrl(null);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(refundEntity.getTeamId() + Constants.UNDERLINE
                + category.getCode() + Constants.UNDERLINE + refundEntity.getOrderId());
        notifyTask.setParameterJson(buildRefundParameterJson(refundType.getCode(), refundEntity));
        return notifyTask;
    }

    /**
     * 构建退款回调参数 JSON（手动拼接避免引入 fastjson 依赖）
     */
    private String buildRefundParameterJson(String refundTypeCode, TradeRefundOrderEntity refundEntity) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"type\":\"").append(refundTypeCode).append("\"");
        sb.append(",\"userId\":\"").append(null == refundEntity.getUserId() ? "" : refundEntity.getUserId()).append("\"");
        sb.append(",\"teamId\":\"").append(null == refundEntity.getTeamId() ? "" : refundEntity.getTeamId()).append("\"");
        sb.append(",\"orderId\":\"").append(null == refundEntity.getOrderId() ? "" : refundEntity.getOrderId()).append("\"");
        sb.append(",\"outTradeNo\":\"").append(null == refundEntity.getOutTradeNo() ? "" : refundEntity.getOutTradeNo()).append("\"");
        sb.append(",\"activityId\":").append(null == refundEntity.getActivityId() ? "null" : refundEntity.getActivityId());
        sb.append("}");
        return sb.toString();
    }

    /**
     * NotifyTask PO -> NotifyTaskEntity
     */
    private NotifyTaskEntity toNotifyTaskEntity(NotifyTask notifyTask) {
        return NotifyTaskEntity.builder()
                .teamId(notifyTask.getTeamId())
                .notifyType(notifyTask.getNotifyType())
                .notifyMQ(notifyTask.getNotifyMQ())
                .notifyUrl(notifyTask.getNotifyUrl())
                .notifyCount(notifyTask.getNotifyCount())
                .parameterJson(notifyTask.getParameterJson())
                .uuid(notifyTask.getUuid())
                .build();
    }

    /**
     * 按 teamId + uuid 构建 NotifyTask PO（用于状态更新）
     */
    private NotifyTask buildNotifyTaskByUuid(NotifyTaskEntity notifyTaskEntity) {
        return NotifyTask.builder()
                .teamId(notifyTaskEntity.getTeamId())
                .uuid(notifyTaskEntity.getUuid())
                .build();
    }

}
