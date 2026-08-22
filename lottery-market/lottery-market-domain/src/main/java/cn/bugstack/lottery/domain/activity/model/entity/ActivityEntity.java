package cn.bugstack.lottery.domain.activity.model.entity;

import cn.bugstack.lottery.types.enums.RaffleActivityStateEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityEntity {

    private Long activityId;
    private String activityName;
    private String activityDesc;
    private Date beginDateTime;
    private Date endDateTime;
    private Long strategyId;
    private RaffleActivityStateEnumVO state;

}