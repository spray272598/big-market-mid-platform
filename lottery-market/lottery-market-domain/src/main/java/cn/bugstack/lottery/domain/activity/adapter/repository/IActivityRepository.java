package cn.bugstack.lottery.domain.activity.adapter.repository;

import cn.bugstack.lottery.domain.activity.model.aggregate.CreatePartakeOrderAggregate;
import cn.bugstack.lottery.domain.activity.model.entity.*;

public interface IActivityRepository {

    ActivityEntity queryRaffleActivityByActivityId(Long activityId);

    ActivitySkuEntity queryActivitySku(Long sku);

    UserRaffleOrderEntity queryNoUsedRaffleOrder(PartakeRaffleActivityEntity entity);

    ActivityAccountEntity queryActivityAccountByUserId(String userId, Long activityId);

    ActivityAccountMonthEntity queryActivityAccountMonthByUserId(String userId, Long activityId, String month);

    ActivityAccountDayEntity queryActivityAccountDayByUserId(String userId, Long activityId, String day);

    void saveCreatePartakeOrderAggregate(CreatePartakeOrderAggregate aggregate);

    Integer queryRaffleActivityAccountDayPartakeCount(Long activityId, String userId);

    ActivityAccountEntity queryActivityAccountEntity(Long activityId, String userId);

    Integer queryRaffleActivityAccountPartakeCount(Long activityId, String userId);

}