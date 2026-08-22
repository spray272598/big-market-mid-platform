package cn.bugstack.lottery.domain.activity.service.impl;

import cn.bugstack.lottery.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.lottery.domain.activity.model.aggregate.CreatePartakeOrderAggregate;
import cn.bugstack.lottery.domain.activity.model.entity.*;
import cn.bugstack.lottery.domain.activity.service.IRaffleActivityPartakeService;
import cn.bugstack.lottery.types.enums.RaffleActivityStateEnumVO;
import cn.bugstack.lottery.types.enums.UserRaffleOrderStateEnumVO;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
public class RaffleActivityPartakeService implements IRaffleActivityPartakeService {

    @Resource
    private IActivityRepository activityRepository;

    @Override
    public UserRaffleOrderEntity createOrder(String userId, Long activityId) {
        ActivityEntity activityEntity = activityRepository.queryRaffleActivityByActivityId(activityId);
        if (activityEntity == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "活动不存在");
        }
        if (!RaffleActivityStateEnumVO.ACTIVE.equals(activityEntity.getState())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "活动未激活");
        }

        UserRaffleOrderEntity userRaffleOrder = activityRepository.queryNoUsedRaffleOrder(
                PartakeRaffleActivityEntity.builder()
                        .userId(userId)
                        .activityId(activityId)
                        .build());
        if (userRaffleOrder != null) {
            return userRaffleOrder;
        }

        String orderId = UUID.randomUUID().toString().replace("-", "");
        UserRaffleOrderEntity orderEntity = UserRaffleOrderEntity.builder()
                .userId(userId)
                .activityId(activityId)
                .activityName(activityEntity.getActivityName())
                .strategyId(activityEntity.getStrategyId())
                .orderId(orderId)
                .orderTime(new Date())
                .orderState(UserRaffleOrderStateEnumVO.CREATE)
                .endDateTime(activityEntity.getEndDateTime())
                .build();

        ActivityAccountEntity accountEntity = activityRepository.queryActivityAccountByUserId(userId, activityId);

        CreatePartakeOrderAggregate aggregate = CreatePartakeOrderAggregate.builder()
                .userId(userId)
                .activityId(activityId)
                .userRaffleOrderEntity(orderEntity)
                .activityAccountEntity(accountEntity)
                .build();

        activityRepository.saveCreatePartakeOrderAggregate(aggregate);

        log.info("创建参与订单 userId:{} activityId:{} orderId:{}", userId, activityId, orderId);
        return orderEntity;
    }

}