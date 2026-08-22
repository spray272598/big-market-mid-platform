package cn.bugstack.groupbuy.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易退单实体对象
 * <p>
 * 由退单服务接收，作为退款聚合的组成部分。可由调用方仅填充 userId + outTradeNo，
 * 退单服务会通过仓储补齐 orderId、teamId、activityId 后再调起退款流程。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundOrderEntity {

    /** 用户ID */
    private String userId;
    /** 拼单组队ID */
    private String teamId;
    /** 活动ID */
    private Long activityId;
    /** 预购订单ID */
    private String orderId;
    /** 外部交易单号 */
    private String outTradeNo;

}
