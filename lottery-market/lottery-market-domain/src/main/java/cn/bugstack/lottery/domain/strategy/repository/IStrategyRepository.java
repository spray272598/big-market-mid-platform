package cn.bugstack.lottery.domain.strategy.repository;

import cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyRuleEntity;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleWeightVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardRuleModelVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IStrategyRepository {

    List<StrategyAwardEntity> queryStrategyAwardList(Long strategyId);

    StrategyEntity queryStrategyEntityByStrategyId(Long strategyId);

    StrategyRuleEntity queryStrategyRule(Long strategyId, String ruleModel);

    String queryStrategyRuleValue(Long strategyId, String ruleModel);

    String queryStrategyRuleValue(Long strategyId, Integer awardId, String ruleModel);

    StrategyAwardRuleModelVO queryStrategyAwardRuleModelVO(Long strategyId, Integer awardId);

    RuleTreeVO queryRuleTreeVOByTreeId(String treeId);

    void cacheStrategyAwardCount(String cacheKey, Integer awardCount);

    Boolean subtractionAwardStock(String cacheKey);

    Boolean subtractionAwardStock(String cacheKey, Date endDateTime);

    void awardStockConsumeSendQueue(StrategyAwardStockKeyVO vo);

    StrategyAwardStockKeyVO takeQueueValue();

    void updateStrategyAwardStock(Long strategyId, Integer awardId);

    StrategyAwardEntity queryStrategyAwardEntity(Long strategyId, Integer awardId);

    Long queryStrategyIdByActivityId(Long activityId);

    Integer queryTodayUserRaffleCount(String userId, Long strategyId);

    Map<String, Integer> queryAwardRuleLockCount(String[] treeIds);

    List<RuleWeightVO> queryAwardRuleWeight(Long strategyId);

    void storeStrategyAwardSearchRateTable(String key, Integer rateRange, Map<String, Integer> map);

    Map<String, Integer> getMap(String key);

    Integer getStrategyAwardAssemble(String key, Integer rateKey);

    int getRateRange(Long strategyId);

}