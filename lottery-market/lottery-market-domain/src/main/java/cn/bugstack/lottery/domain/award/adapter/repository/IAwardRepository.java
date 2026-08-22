package cn.bugstack.lottery.domain.award.adapter.repository;

import cn.bugstack.lottery.domain.award.model.entity.UserAwardRecordEntity;

public interface IAwardRepository {

    void saveUserAwardRecord(UserAwardRecordEntity entity);

    UserAwardRecordEntity queryUserAwardRecord(String userId, String orderId);

}