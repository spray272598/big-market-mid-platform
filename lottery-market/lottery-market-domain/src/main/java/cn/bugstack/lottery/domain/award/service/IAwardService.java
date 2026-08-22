package cn.bugstack.lottery.domain.award.service;

import cn.bugstack.lottery.domain.award.model.entity.UserAwardRecordEntity;

public interface IAwardService {

    UserAwardRecordEntity grantAward(String userId, Long strategyId, Integer awardId, String orderId);

}