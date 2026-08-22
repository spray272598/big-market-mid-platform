package cn.bugstack.seckill.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 抢购结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillResponseDTO {

    private String orderId;
    private Long activityId;
    private Long skuId;
    private BigDecimal totalAmount;
    private Integer orderStatus;
}