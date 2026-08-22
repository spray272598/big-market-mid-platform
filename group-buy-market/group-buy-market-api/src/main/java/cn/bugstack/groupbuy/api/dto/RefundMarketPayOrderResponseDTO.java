package cn.bugstack.groupbuy.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 营销拼团退单响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundMarketPayOrderResponseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private String userId;
    /** 订单ID */
    private String orderId;
    /** 组队ID */
    private String teamId;
    /** 退单行为状态码（success / repeat / fail） */
    private String code;
    /** 退单行为状态信息 */
    private String info;

}
