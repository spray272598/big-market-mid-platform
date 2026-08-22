package cn.bugstack.lottery.infrastructure.adapter.repository;

import cn.bugstack.lottery.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.lottery.domain.activity.model.aggregate.CreatePartakeOrderAggregate;
import cn.bugstack.lottery.domain.activity.model.entity.*;
import cn.bugstack.lottery.infrastructure.dao.*;
import cn.bugstack.lottery.infrastructure.dao.po.*;
import cn.bugstack.lottery.types.enums.RaffleActivityStateEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;

@Slf4j
@Repository
public class ActivityRepository implements IActivityRepository {

    @Resource
    private IRaffleActivityDao raffleActivityDao;
    @Resource
    private IRaffleActivityAccountDao raffleActivityAccountDao;
    @Resource
    private IRaffleActivityAccountDayDao raffleActivityAccountDayDao;
    @Resource
    private IRaffleActivityAccountMonthDao raffleActivityAccountMonthDao;
    @Resource
    private IRaffleActivityOrderDao raffleActivityOrderDao;
    @Resource
    private IRaffleActivitySkuDao raffleActivitySkuDao;

    @Override
    public ActivityEntity queryRaffleActivityByActivityId(Long activityId) {
        RaffleActivity po = raffleActivityDao.queryActivityByActivityId(activityId);
        if (po == null) return null;
        return ActivityEntity.builder()
                .activityId(po.getActivityId())
                .activityName(po.getActivityName())
                .activityDesc(po.getActivityDesc())
                .beginDateTime(po.getStartTime())
                .endDateTime(po.getEndTime())
                .strategyId(po.getStrategyId())
                .state(RaffleActivityStateEnumVO.valueOf(po.getState()))
                .build();
    }

    @Override
    public ActivitySkuEntity queryActivitySku(Long sku) {
        RaffleActivitySku po = raffleActivitySkuDao.queryBySku(sku);
        if (po == null) return null;
        return ActivitySkuEntity.builder()
                .sku(po.getSku())
                .activityId(po.getActivityId())
                .stockCount(po.getSkuCount())
                .stockCountSurplus(po.getSkuCount())
                .build();
    }

    @Override
    public UserRaffleOrderEntity queryNoUsedRaffleOrder(PartakeRaffleActivityEntity entity) {
        RaffleActivityOrder po = raffleActivityOrderDao.queryNoUsedRaffleOrder(entity.getUserId(), entity.getActivityId());
        if (po == null) return null;
        return UserRaffleOrderEntity.builder()
                .userId(po.getUserId())
                .activityId(po.getActivityId())
                .strategyId(po.getStrategyId())
                .orderId(po.getOrderId())
                .orderTime(po.getOrderTime())
                .orderState(cn.bugstack.lottery.types.enums.UserRaffleOrderStateEnumVO.valueOf(po.getState()))
                .endDateTime(po.getEndDateTime())
                .build();
    }

    @Override
    public ActivityAccountEntity queryActivityAccountByUserId(String userId, Long activityId) {
        RaffleActivityAccount po = raffleActivityAccountDao.queryByUserIdAndActivityId(userId, activityId);
        if (po == null) return null;
        return ActivityAccountEntity.builder()
                .userId(po.getUserId())
                .activityId(po.getActivityId())
                .totalCount(po.getTotalCount())
                .totalCountSurplus(po.getTotalQuota())
                .dayCount(po.getDayCount())
                .dayCountSurplus(po.getDayQuota())
                .monthCount(po.getMonthCount())
                .monthCountSurplus(po.getMonthQuota())
                .build();
    }

    @Override
    public ActivityAccountMonthEntity queryActivityAccountMonthByUserId(String userId, Long activityId, String month) {
        RaffleActivityAccountMonth po = raffleActivityAccountMonthDao.queryByUserIdAndActivityIdAndMonth(userId, activityId, month);
        if (po == null) return null;
        return ActivityAccountMonthEntity.builder()
                .userId(po.getUserId())
                .activityId(po.getActivityId())
                .month(po.getMonth())
                .monthCount(po.getMonthCount())
                .monthCountSurplus(po.getMonthQuota())
                .build();
    }

    @Override
    public ActivityAccountDayEntity queryActivityAccountDayByUserId(String userId, Long activityId, String day) {
        RaffleActivityAccountDay po = raffleActivityAccountDayDao.queryByUserIdAndActivityIdAndDay(userId, activityId, day);
        if (po == null) return null;
        return ActivityAccountDayEntity.builder()
                .userId(po.getUserId())
                .activityId(po.getActivityId())
                .day(po.getDay())
                .dayCount(po.getDayCount())
                .dayCountSurplus(po.getDayQuota())
                .build();
    }

    @Override
    public void saveCreatePartakeOrderAggregate(CreatePartakeOrderAggregate aggregate) {
        UserRaffleOrderEntity orderEntity = aggregate.getUserRaffleOrderEntity();
        RaffleActivityOrder orderPo = RaffleActivityOrder.builder()
                .userId(orderEntity.getUserId())
                .activityId(orderEntity.getActivityId())
                .strategyId(orderEntity.getStrategyId())
                .orderId(orderEntity.getOrderId())
                .orderTime(new Date())
                .state(0)
                .endDateTime(orderEntity.getEndDateTime())
                .build();
        raffleActivityOrderDao.insert(orderPo);

        ActivityAccountEntity accountEntity = aggregate.getActivityAccountEntity();
        if (accountEntity != null) {
            RaffleActivityAccount accountPo = RaffleActivityAccount.builder()
                    .activityId(accountEntity.getActivityId())
                    .userId(accountEntity.getUserId())
                    .totalCount(accountEntity.getTotalCount())
                    .totalQuota(accountEntity.getTotalCountSurplus())
                    .monthCount(accountEntity.getMonthCount())
                    .monthQuota(accountEntity.getMonthCountSurplus())
                    .dayCount(accountEntity.getDayCount())
                    .dayQuota(accountEntity.getDayCountSurplus())
                    .build();
            RaffleActivityAccount existing = raffleActivityAccountDao.queryByUserIdAndActivityId(
                    accountEntity.getUserId(), accountEntity.getActivityId());
            if (existing == null) {
                raffleActivityAccountDao.insert(accountPo);
            } else {
                accountPo.setId(existing.getId());
                raffleActivityAccountDao.update(accountPo);
            }
        }
    }

    @Override
    public Integer queryRaffleActivityAccountDayPartakeCount(Long activityId, String userId) {
        return raffleActivityOrderDao.queryCountByUserIdAndActivityId(userId, activityId);
    }

    @Override
    public ActivityAccountEntity queryActivityAccountEntity(Long activityId, String userId) {
        return queryActivityAccountByUserId(userId, activityId);
    }

    @Override
    public Integer queryRaffleActivityAccountPartakeCount(Long activityId, String userId) {
        return raffleActivityOrderDao.queryCountByUserIdAndActivityId(userId, activityId);
    }

}