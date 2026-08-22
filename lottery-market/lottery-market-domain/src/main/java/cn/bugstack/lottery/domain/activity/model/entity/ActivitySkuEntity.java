package cn.bugstack.lottery.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivitySkuEntity {

    private Long sku;
    private Long activityId;
    private Integer stockCount;
    private Integer stockCountSurplus;

}