package cn.bugstack.seckill.domain.seckill.model.aggregate;

import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 秒杀活动聚合根
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillActivity {

    /** 活动ID */
    private Long activityId;
    /** 活动名称 */
    private String activityName;
    /** 商品SKU */
    private Long skuId;
    /** 商品ID */
    private Long productId;
    /** 参与库存 */
    private Integer stock;
    /** 每人限购数量 */
    private Integer buyLimit;
    /** 秒杀活动价（元） */
    private java.math.BigDecimal activityPrice;
    /** 开始时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 活动状态 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;

    public boolean isPublished() {
        return SeckillActivityStatus.PUBLISHED.getCode().equals(this.status);
    }

    public boolean isInProgress(Date now) {
        return now != null
                && this.startTime != null
                && this.endTime != null
                && !now.before(this.startTime)
                && !now.after(this.endTime);
    }

    public boolean isClosed() {
        return SeckillActivityStatus.CLOSED.getCode().equals(this.status);
    }

    public void activate() {
        this.status = SeckillActivityStatus.PUBLISHED.getCode();
    }
}