package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.StrategyRule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IStrategyRuleDao {

    void insert(StrategyRule rule);

    StrategyRule queryStrategyRule(Long strategyId, String ruleModel);

    String queryStrategyRuleValue(Long strategyId, String ruleModel);

    String queryStrategyRuleValueForAward(Long strategyId, Integer awardId, String ruleModel);

    List<StrategyRule> queryStrategyRuleList(Long strategyId);

}