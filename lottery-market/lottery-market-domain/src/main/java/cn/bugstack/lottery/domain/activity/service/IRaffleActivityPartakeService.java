package cn.bugstack.lottery.domain.activity.service;

import cn.bugstack.lottery.domain.activity.model.entity.UserRaffleOrderEntity;

public interface IRaffleActivityPartakeService {

    UserRaffleOrderEntity createOrder(String userId, Long activityId);

}