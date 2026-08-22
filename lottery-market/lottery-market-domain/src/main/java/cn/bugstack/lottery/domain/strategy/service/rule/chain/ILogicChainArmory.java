package cn.bugstack.lottery.domain.strategy.service.rule.chain;

import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;

public interface ILogicChainArmory {

    DefaultChainFactory.StrategyAwardVO next(String userId, Long strategyId);

    ILogicChain appendNext(ILogicChain next);

    ILogicChain next();

}