package cn.bugstack.lottery.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RaffleActivitySku {

    private Long id;
    private Long activityId;
    private Long sku;
    private Integer skuCount;
    private String productId;
    private String productName;
    private Date createTime;
    private Date updateTime;

}