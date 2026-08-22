package cn.bugstack.lottery.domain.strategy.service.rule.chain.impl;

import cn.bugstack.lottery.domain.strategy.service.rule.chain.ILogicChain;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractLogicChain implements ILogicChain {

    private ILogicChain next;

    @Override
    public DefaultChainFactory.StrategyAwardVO next(String userId, Long strategyId) {
        if (next == null) {
            return null;
        }
        return next.logic(userId, strategyId);
    }

    @Override
    public ILogicChain appendNext(ILogicChain next) {
        this.next = next;
        return this;
    }

    @Override
    public ILogicChain next() {
        return next;
    }

    protected abstract String ruleModel();

}