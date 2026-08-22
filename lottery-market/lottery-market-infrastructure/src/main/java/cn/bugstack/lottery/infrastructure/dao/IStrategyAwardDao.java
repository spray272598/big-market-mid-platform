package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.StrategyAward;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IStrategyAwardDao {

    void insert(StrategyAward award);

    List<StrategyAward> queryStrategyAwardList(Long strategyId);

    StrategyAward queryStrategyAwardEntity(Long strategyId, Integer awardId);

    void updateStrategyAwardStock(StrategyAward award);

    StrategyAward queryStrategyAwardRuleModelVO(Long strategyId, Integer awardId);

}