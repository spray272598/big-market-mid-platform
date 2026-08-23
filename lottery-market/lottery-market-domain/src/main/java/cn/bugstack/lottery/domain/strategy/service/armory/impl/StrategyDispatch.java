package cn.bugstack.lottery.domain.strategy.service.armory.impl;

import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.lottery.domain.strategy.service.armory.IStrategyDispatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class StrategyDispatch implements IStrategyDispatch {

    @Resource
    private IStrategyRepository strategyRepository;

    @Override
    public Integer getRandomAwardId(Long strategyId) {
        int rateRange = strategyRepository.getRateRange(strategyId);
        if (rateRange <= 0) {
            return null;
        }
        return strategyRepository.getStrategyAwardAssemble(String.valueOf(strategyId), ThreadLocalRandom.current().nextInt(rateRange));
    }

    @Override
    public Integer getRandomAwardId(Long strategyId, String ruleWeightValue) {
        String key = strategyId + "_" + ruleWeightValue;
        return getRandomAwardId(key);
    }

    @Override
    public Integer getRandomAwardId(String key) {
        Map<String, Integer> strategyAwardSearchRateTable = strategyRepository.getMap(key);
        if (strategyAwardSearchRateTable == null || strategyAwardSearchRateTable.isEmpty()) {
            return null;
        }
        Integer rateRange = strategyAwardSearchRateTable.size();
        int randomIndex = ThreadLocalRandom.current().nextInt(rateRange);
        return strategyRepository.getStrategyAwardAssemble(key, randomIndex);
    }

    @Override
    public Boolean subtractionAwardStock(Long strategyId, Integer awardId) {
        String cacheKey = "lottery_strategy_award_count_key_" + strategyId + "_" + awardId;
        return strategyRepository.subtractionAwardStock(cacheKey);
    }

}