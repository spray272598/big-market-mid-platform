package cn.bugstack.lottery.domain.activity.model.aggregate;

import cn.bugstack.lottery.domain.activity.model.entity.ActivityAccountDayEntity;
import cn.bugstack.lottery.domain.activity.model.entity.ActivityAccountEntity;
import cn.bugstack.lottery.domain.activity.model.entity.ActivityAccountMonthEntity;
import cn.bugstack.lottery.domain.activity.model.entity.UserRaffleOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreatePartakeOrderAggregate {

    private String userId;
    private Long activityId;
    private ActivityAccountEntity activityAccountEntity;
    private ActivityAccountMonthEntity activityAccountMonthEntity;
    private ActivityAccountDayEntity activityAccountDayEntity;
    private UserRaffleOrderEntity userRaffleOrderEntity;

}