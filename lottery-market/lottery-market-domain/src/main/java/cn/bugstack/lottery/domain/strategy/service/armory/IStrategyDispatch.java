package cn.bugstack.lottery.domain.strategy.service.armory;

public interface IStrategyDispatch {

    Integer getRandomAwardId(Long strategyId);

    Integer getRandomAwardId(Long strategyId, String ruleWeightValue);

    Integer getRandomAwardId(String key);

    Boolean subtractionAwardStock(Long strategyId, Integer awardId);

}