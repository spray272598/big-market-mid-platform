package cn.bugstack.groupbuy.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 营销拼团退单请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundMarketPayOrderRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private String userId;
    /** 外部交易单号 */
    private String outTradeNo;
    /** 渠道 */
    private String source;
    /** 来源 */
    private String channel;

}
