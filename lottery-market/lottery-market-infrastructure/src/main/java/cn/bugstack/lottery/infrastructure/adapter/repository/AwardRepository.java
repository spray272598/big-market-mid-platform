package cn.bugstack.lottery.infrastructure.adapter.repository;

import cn.bugstack.lottery.domain.award.adapter.repository.IAwardRepository;
import cn.bugstack.lottery.domain.award.model.entity.UserAwardRecordEntity;
import cn.bugstack.lottery.infrastructure.dao.IUserAwardRecordDao;
import cn.bugstack.lottery.infrastructure.dao.po.UserAwardRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Slf4j
@Repository
public class AwardRepository implements IAwardRepository {

    @Resource
    private IUserAwardRecordDao userAwardRecordDao;

    @Override
    public void saveUserAwardRecord(UserAwardRecordEntity entity) {
        UserAwardRecord po = UserAwardRecord.builder()
                .userId(entity.getUserId())
                .strategyId(entity.getStrategyId())
                .awardId(entity.getAwardId())
                .awardTitle(entity.getAwardTitle())
                .orderId(entity.getOrderId())
                .awardTime(entity.getAwardTime())
                .state(entity.getState())
                .build();
        userAwardRecordDao.insert(po);
    }

    @Override
    public UserAwardRecordEntity queryUserAwardRecord(String userId, String orderId) {
        UserAwardRecord po = userAwardRecordDao.queryUserAwardRecord(userId, orderId);
        if (po == null) return null;
        return UserAwardRecordEntity.builder()
                .userId(po.getUserId())
                .strategyId(po.getStrategyId())
                .awardId(po.getAwardId())
                .awardTitle(po.getAwardTitle())
                .orderId(po.getOrderId())
                .awardTime(po.getAwardTime())
                .state(po.getState())
                .build();
    }

}