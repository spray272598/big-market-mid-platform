package cn.bugstack.groupbuy.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退单命令实体对象
 * <p>
 * 由 HTTP 入口（手动退单接口）构造，仅携带外部信息，具体订单/组队信息由退单服务内部补齐。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundCommandEntity {

    /** 用户ID */
    private String userId;
    /** 外部交易单号 */
    private String outTradeNo;
    /** 渠道 */
    private String source;
    /** 来源 */
    private String channel;

}
