package cn.bugstack.lottery.domain.activity.model.entity;

import cn.bugstack.lottery.types.enums.UserRaffleOrderStateEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRaffleOrderEntity {

    private String userId;
    private Long activityId;
    private String activityName;
    private Long strategyId;
    private String orderId;
    private Date orderTime;
    private UserRaffleOrderStateEnumVO orderState;
    private Date endDateTime;

}