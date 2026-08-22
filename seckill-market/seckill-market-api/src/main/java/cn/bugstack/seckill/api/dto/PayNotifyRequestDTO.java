package cn.bugstack.seckill.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付回调请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayNotifyRequestDTO {

    private String orderId;
}