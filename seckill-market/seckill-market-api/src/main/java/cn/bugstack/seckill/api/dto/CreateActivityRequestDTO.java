package cn.bugstack.seckill.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 创建秒杀活动请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateActivityRequestDTO {

    private String activityName;
    private Long skuId;
    private Long productId;
    private Integer stock;
    private Integer buyLimit;
    private java.math.BigDecimal activityPrice;
    private Date startTime;
    private Date endTime;
}