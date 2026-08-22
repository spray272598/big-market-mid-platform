package cn.bugstack.seckill.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 秒杀订单持久化对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrderPO {

    private String orderId;
    private Long activityId;
    private Long skuId;
    private Long productId;
    private String userId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private Integer orderStatus;
    private Date createTime;
    private Date expireTime;
    private Date payTime;
}