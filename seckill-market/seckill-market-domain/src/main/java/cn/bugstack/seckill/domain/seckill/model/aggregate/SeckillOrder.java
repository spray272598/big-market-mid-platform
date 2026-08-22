package cn.bugstack.seckill.domain.seckill.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 秒杀订单聚合根
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrder {

    /** 秒杀单号（业务唯一） */
    private String orderId;
    /** 活动ID */
    private Long activityId;
    /** 商品SKU */
    private Long skuId;
    /** 商品ID */
    private Long productId;
    /** 用户ID */
    private String userId;
    /** 秒杀数量 */
    private Integer quantity;
    /** 秒杀单价（活动价） */
    private BigDecimal price;
    /** 订单总金额 */
    private BigDecimal totalAmount;
    /** 订单状态 */
    private Integer orderStatus;
    /** 创建时间 */
    private java.util.Date createTime;
    /** 过期时间（超时未支付关闭） */
    private java.util.Date expireTime;
    /** 支付时间 */
    private java.util.Date payTime;

    public void markPaid() {
        this.orderStatus = cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus.PAID.getCode();
        this.payTime = new java.util.Date();
    }

    public void markClosed() {
        this.orderStatus = cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus.CLOSED.getCode();
    }

    public boolean isUnpaid() {
        return cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus.CREATED.getCode().equals(this.orderStatus);
    }
}