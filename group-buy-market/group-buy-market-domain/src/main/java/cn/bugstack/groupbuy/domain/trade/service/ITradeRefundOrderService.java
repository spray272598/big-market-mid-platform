package cn.bugstack.groupbuy.domain.trade.service;

import cn.bugstack.groupbuy.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundOrderEntity;

import java.util.List;

/**
 * 退单（逆向流程）服务接口
 */
public interface ITradeRefundOrderService {

    /**
     * 退单（手动入口，由 HTTP 控制器调用）
     */
    TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity tradeRefundCommandEntity) throws Exception;

    /**
     * 退单（超时未支付扫描入口，由定时任务调用）
     * <p>
     * 调用方可仅填充 userId + outTradeNo + teamId + activityId，订单ID与状态由服务内部补齐。
     */
    TradeRefundBehaviorEntity refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) throws Exception;

    /**
     * 查询超时未支付订单列表
     * <p>
     * 条件：状态为0（初始锁定）、out_trade_time 为空、当前时间已超过活动结束时间
     *
     * @return 超时未支付订单列表，限制10条
     */
    List<UserGroupBuyOrderDetailEntity> queryTimeoutUnpaidOrderList();

}
