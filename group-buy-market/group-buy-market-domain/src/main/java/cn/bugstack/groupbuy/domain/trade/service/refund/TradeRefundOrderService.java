package cn.bugstack.groupbuy.domain.trade.service.refund;

import cn.bugstack.groupbuy.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import cn.bugstack.groupbuy.domain.trade.adapter.repository.ITradeRepository;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyTeamEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.MarketPayOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.bugstack.groupbuy.domain.trade.service.ITradeRefundOrderService;
import cn.bugstack.groupbuy.domain.trade.service.ITradeTaskService;
import cn.bugstack.groupbuy.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.bugstack.groupbuy.types.enums.GroupBuyOrderEnumVO;
import cn.bugstack.groupbuy.types.enums.RefundTypeEnumVO;
import cn.bugstack.groupbuy.types.enums.TradeOrderStatusEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 退单（逆向流程）服务实现
 * <p>
 * 简化版策略选择：跳过 Java 版的责任链装配，直接由 trade order status + team status
 * 推导出 RefundTypeEnumVO，再选择 unpaid2Refund / paid2Refund / paidTeam2Refund 仓储方法。
 * <p>
 * 退款写入 notify_task 后，若返回 NotifyTaskEntity 非空则异步触发 execNotifyJob 回调。
 */
@Slf4j
@Service
public class TradeRefundOrderService implements ITradeRefundOrderService {

    @Resource
    private ITradeRepository repository;

    @Resource
    private ITradeTaskService tradeTaskService;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    @Override
    public TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity tradeRefundCommandEntity) throws Exception {
        log.info("逆向流程-退单操作（命令入口） userId:{} outTradeNo:{}",
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());

        // 由 userId + outTradeNo 派生 TradeRefundOrderEntity，其余字段由仓储内部补齐
        TradeRefundOrderEntity tradeRefundOrderEntity = TradeRefundOrderEntity.builder()
                .userId(tradeRefundCommandEntity.getUserId())
                .outTradeNo(tradeRefundCommandEntity.getOutTradeNo())
                .build();

        return doRefund(tradeRefundOrderEntity);
    }

    @Override
    public TradeRefundBehaviorEntity refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) throws Exception {
        log.info("逆向流程-退单操作（实体入口） userId:{} outTradeNo:{} teamId:{} activityId:{}",
                tradeRefundOrderEntity.getUserId(), tradeRefundOrderEntity.getOutTradeNo(),
                tradeRefundOrderEntity.getTeamId(), tradeRefundOrderEntity.getActivityId());
        return doRefund(tradeRefundOrderEntity);
    }

    @Override
    public List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList() {
        log.info("逆向流程-扫描超时未支付订单");
        return repository.queryTimeoutUnpaidOrderList();
    }

    /**
     * 退款主流程：补齐订单/组队信息 -> 重复退单幂等校验 -> 选择退款策略 -> 写库 + 异步回调
     */
    private TradeRefundBehaviorEntity doRefund(TradeRefundOrderEntity tradeRefundOrderEntity) throws Exception {
        String userId = tradeRefundOrderEntity.getUserId();
        String outTradeNo = tradeRefundOrderEntity.getOutTradeNo();

        // 1. 查询营销订单（拿 orderId/teamId/tradeOrderStatus）
        MarketPayOrderEntity marketPayOrderEntity = repository.queryMarketPayOrderEntityByOutTradeNo(userId, outTradeNo);
        if (null == marketPayOrderEntity) {
            log.warn("逆向流程-退单失败，未找到营销订单 userId:{} outTradeNo:{}", userId, outTradeNo);
            throw new RuntimeException("未找到营销订单: userId=" + userId + ", outTradeNo=" + outTradeNo);
        }

        // 2. 重复退单幂等校验：交易订单已 CLOSE 视为重复退单，直接返回 REPEAT
        TradeOrderStatusEnumVO tradeOrderStatusEnumVO = marketPayOrderEntity.getTradeOrderStatusEnumVO();
        if (TradeOrderStatusEnumVO.CLOSE.equals(tradeOrderStatusEnumVO)) {
            log.info("逆向流程-退单幂等(重复退单) userId:{} outTradeNo:{}", userId, outTradeNo);
            return TradeRefundBehaviorEntity.builder()
                    .userId(userId)
                    .orderId(marketPayOrderEntity.getOrderId())
                    .teamId(marketPayOrderEntity.getTeamId())
                    .tradeRefundBehaviorEnum(TradeRefundBehaviorEntity.TradeRefundBehaviorEnum.REPEAT)
                    .build();
        }

        // 3. 补齐退款实体字段
        String teamId = marketPayOrderEntity.getTeamId();
        String orderId = marketPayOrderEntity.getOrderId();
        TradeRefundOrderEntity refundOrderEntity = TradeRefundOrderEntity.builder()
                .userId(userId)
                .orderId(orderId)
                .teamId(teamId)
                .outTradeNo(outTradeNo)
                // activityId 由组队信息补齐
                .activityId(tradeRefundOrderEntity.getActivityId())
                .build();

        // 4. 查询拼团组队信息（拿 activityId / team status / completeCount）
        GroupBuyTeamEntity groupBuyTeamEntity = repository.queryGroupBuyTeamByTeamId(teamId);
        if (null == groupBuyTeamEntity) {
            log.warn("逆向流程-退单失败，未找到拼团组队 userId:{} teamId:{}", userId, teamId);
            throw new RuntimeException("未找到拼团组队: teamId=" + teamId);
        }
        refundOrderEntity.setActivityId(groupBuyTeamEntity.getActivityId());

        // 5. 推导退单策略
        GroupBuyOrderEnumVO groupBuyOrderEnumVO = groupBuyTeamEntity.getStatus();
        RefundTypeEnumVO refundType = RefundTypeEnumVO.getRefundStrategy(groupBuyOrderEnumVO, tradeOrderStatusEnumVO);
        log.info("逆向流程-退单策略 userId:{} teamId:{} orderId:{} refundType:{}",
                userId, teamId, orderId, refundType.getCode());

        // 6. 执行退款仓储方法
        NotifyTaskEntity notifyTaskEntity;
        switch (refundType) {
            case UNPAID_UNLOCK:
                notifyTaskEntity = repository.unpaid2Refund(
                        GroupBuyRefundAggregate.buildUnpaid2RefundAggregate(refundOrderEntity, -1));
                break;
            case PAID_UNFORMED:
                notifyTaskEntity = repository.paid2Refund(
                        GroupBuyRefundAggregate.buildPaid2RefundAggregate(refundOrderEntity, -1, -1));
                break;
            case PAID_FORMED:
                // 已成团退单：最后一笔退单将组队置为 FAIL；否则置为 COMPLETE_FAIL
                GroupBuyOrderEnumVO teamStatusAfterRefund = (Objects.equals(groupBuyTeamEntity.getCompleteCount(), 1))
                        ? GroupBuyOrderEnumVO.FAIL
                        : GroupBuyOrderEnumVO.COMPLETE_FAIL;
                notifyTaskEntity = repository.paidTeam2Refund(
                        GroupBuyRefundAggregate.buildPaidTeam2RefundAggregate(refundOrderEntity, -1, -1, teamStatusAfterRefund));
                break;
            default:
                throw new RuntimeException("不支持的退单策略: " + refundType);
        }

        // 7. 异步触发回调通知（notify_task 由仓储写入，notifyTaskEntity 非空时才回调）
        asyncExecNotify(notifyTaskEntity, refundType.getInfo());

        return TradeRefundBehaviorEntity.builder()
                .userId(userId)
                .orderId(orderId)
                .teamId(teamId)
                .tradeRefundBehaviorEnum(TradeRefundBehaviorEntity.TradeRefundBehaviorEnum.SUCCESS)
                .build();
    }

    /**
     * 异步执行回调通知，失败时仅记录日志（后续由 GroupBuyNotifyJob 兜底重试）
     */
    private void asyncExecNotify(NotifyTaskEntity notifyTaskEntity, String refundTypeDesc) {
        if (null == notifyTaskEntity) {
            return;
        }
        threadPoolExecutor.execute(() -> {
            try {
                Map<String, Integer> result = tradeTaskService.execNotifyJob(notifyTaskEntity);
                log.info("逆向流程-回调通知交易退单({}) result:{}", refundTypeDesc, result);
            } catch (Exception e) {
                log.error("逆向流程-回调通知交易退单失败({}) teamId:{} uuid:{}",
                        refundTypeDesc, notifyTaskEntity.getTeamId(), notifyTaskEntity.getUuid(), e);
            }
        });
    }

}
