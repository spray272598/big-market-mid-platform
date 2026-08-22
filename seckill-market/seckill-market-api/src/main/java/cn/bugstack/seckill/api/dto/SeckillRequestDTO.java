package cn.bugstack.seckill.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 抢购请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillRequestDTO {

    private String userId;
    private Long activityId;
    private Integer quantity;
}