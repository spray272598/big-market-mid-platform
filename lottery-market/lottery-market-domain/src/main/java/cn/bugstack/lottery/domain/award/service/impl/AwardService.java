package cn.bugstack.lottery.domain.award.service.impl;

import cn.bugstack.lottery.domain.award.adapter.repository.IAwardRepository;
import cn.bugstack.lottery.domain.award.model.entity.UserAwardRecordEntity;
import cn.bugstack.lottery.domain.award.service.IAwardService;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity;
import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

@Slf4j
@Service
public class AwardService implements IAwardService {

    @Resource
    private IAwardRepository awardRepository;

    @Resource
    private IStrategyRepository strategyRepository;

    @Override
    public UserAwardRecordEntity grantAward(String userId, Long strategyId, Integer awardId, String orderId) {
        StrategyAwardEntity awardEntity = strategyRepository.queryStrategyAwardEntity(strategyId, awardId);

        UserAwardRecordEntity record = UserAwardRecordEntity.builder()
                .userId(userId)
                .strategyId(strategyId)
                .awardId(awardId)
                .awardTitle(awardEntity != null ? awardEntity.getAwardTitle() : "未知奖品")
                .orderId(orderId)
                .awardTime(new Date())
                .state(0)
                .build();

        awardRepository.saveUserAwardRecord(record);
        log.info("奖品发放完成 userId:{} strategyId:{} awardId:{} orderId:{}",
                userId, strategyId, awardId, orderId);

        return record;
    }

}