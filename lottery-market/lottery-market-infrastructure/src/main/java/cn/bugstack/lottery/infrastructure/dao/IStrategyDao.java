package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.Strategy;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IStrategyDao {

    void insert(Strategy strategy);

    Strategy queryStrategyEntityByStrategyId(Long strategyId);

    Long queryStrategyIdByActivityId(Long activityId);

}