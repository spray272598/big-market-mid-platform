package cn.bugstack.seckill.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 秒杀活动持久化对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillActivityPO {

    private Long activityId;
    private String activityName;
    private Long skuId;
    private Long productId;
    private Integer stock;
    private Integer buyLimit;
    private BigDecimal activityPrice;
    private Integer status;
    private Date startTime;
    private Date endTime;
    private Date createTime;
}