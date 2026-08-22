package cn.bugstack.groupbuy.domain.trade.adapter.repository;

import cn.bugstack.groupbuy.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyOrderAggregate;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyRefundAggregate;
import cn.bugstack.groupbuy.domain.trade.model.aggregate.GroupBuyTeamSettlementAggregate;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyActivityEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyTeamEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.MarketPayOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.domain.trade.model.valobj.GroupBuyProgressVO;

import java.util.List;

/**
 * 交易仓储服务接口（阶段②：锁单 + 结算成团闭环；阶段③：退款逆向 + notify_task 回调）
 */
public interface ITradeRepository {

    /**
     * 根据外部交易单号查询营销支付订单
     */
    MarketPayOrderEntity queryMarketPayOrderEntityByOutTradeNo(String userId, String outTradeNo);

    /**
     * 锁定营销预支付订单
     */
    MarketPayOrderEntity lockMarketPayOrder(GroupBuyOrderAggregate groupBuyOrderAggregate);

    /**
     * 查询拼团进度
     */
    GroupBuyProgressVO queryGroupBuyProgress(String teamId);

    /**
     * 根据活动ID查询拼团活动
     */
    GroupBuyActivityEntity queryGroupBuyActivityEntityByActivityId(Long activityId);

    /**
     * 查询用户在指定活动上的参与次数
     */
    Integer queryOrderCountByActivityId(Long activityId, String userId);

    /**
     * 根据组队ID查询拼团组队信息
     */
    GroupBuyTeamEntity queryGroupBuyTeamByTeamId(String teamId);

    /**
     * 拼团交易结算
     */
    NotifyTaskEntity settlementMarketPayOrder(GroupBuyTeamSettlementAggregate groupBuyTeamSettlementAggregate);

    /**
     * SC 渠道黑名单拦截（阶段② stub，默认不拦截）
     */
    boolean isSCBlackIntercept(String source, String channel);

    /**
     * 占用组队库存
     */
    boolean occupyTeamStock(String teamStockKey, String recoveryTeamStockKey, Integer target, Integer validTime);

    /**
     * 恢复组队库存
     */
    void recoveryTeamStock(String recoveryTeamStockKey, Integer validTime);

    // ===== 阶段③：退款逆向 + notify_task 回调 =====

    /**
     * 退单-未支付未成团：明细状态置为退单 + 组队锁单量回滚 + 写入 notify_task
     */
    NotifyTaskEntity unpaid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate);

    /**
     * 退单-已支付未成团：明细状态置为退单 + 组队锁单/完成量回滚 + 写入 notify_task
     */
    NotifyTaskEntity paid2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate);

    /**
     * 退单-已支付已成团：明细状态置为退单 + 组队锁单/完成量回滚 + 组队状态变更 + 写入 notify_task
     */
    NotifyTaskEntity paidTeam2Refund(GroupBuyRefundAggregate groupBuyRefundAggregate);

    /**
     * 退单库存恢复：以 orderId 为锁防止重复恢复，向 recoveryTeamStockKey 自增
     */
    void refund2AddRecovery(String recoveryTeamStockKey, String orderId);

    /**
     * 查询超时未支付订单列表（用于定时任务扫描退单）
     */
    List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList();

    /**
     * 查询未执行的回调任务列表
     */
    List<NotifyTaskEntity> queryUnExecutedNotifyTaskList();

    /**
     * 根据组队ID查询未执行的回调任务列表
     */
    List<NotifyTaskEntity> queryUnExecutedNotifyTaskList(String teamId);

    /**
     * 更新回调任务状态为成功
     */
    int updateNotifyTaskStatusSuccess(NotifyTaskEntity notifyTaskEntity);

    /**
     * 更新回调任务状态为失败
     */
    int updateNotifyTaskStatusError(NotifyTaskEntity notifyTaskEntity);

    /**
     * 更新回调任务状态为重试
     */
    int updateNotifyTaskStatusRetry(NotifyTaskEntity notifyTaskEntity);

}
