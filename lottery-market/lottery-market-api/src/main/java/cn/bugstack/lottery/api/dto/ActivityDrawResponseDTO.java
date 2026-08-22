package cn.bugstack.lottery.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityDrawResponseDTO implements Serializable {

    private String userId;
    private Long activityId;
    private String orderId;
    private Long strategyId;
    private Integer awardId;
    private String awardTitle;
    private String awardConfig;
    private Integer sort;

}