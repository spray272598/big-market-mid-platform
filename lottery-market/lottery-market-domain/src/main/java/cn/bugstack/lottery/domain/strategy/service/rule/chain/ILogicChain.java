package cn.bugstack.lottery.domain.strategy.service.rule.chain;

import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;

public interface ILogicChain extends ILogicChainArmory, Cloneable {

    DefaultChainFactory.StrategyAwardVO logic(String userId, Long strategyId);

}