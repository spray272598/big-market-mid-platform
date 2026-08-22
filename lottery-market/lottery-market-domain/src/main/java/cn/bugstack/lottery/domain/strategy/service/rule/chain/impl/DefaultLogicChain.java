package cn.bugstack.lottery.domain.strategy.service.rule.chain.impl;

import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory.StrategyAwardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("rule_default")
public class DefaultLogicChain extends AbstractLogicChain {

    @Override
    protected String ruleModel() {
        return DefaultChainFactory.LogicModel.RULE_DEFAULT.getCode();
    }

    @Override
    public StrategyAwardVO logic(String userId, Long strategyId) {
        log.info("责任链-默认抽奖 userId:{} strategyId:{}", userId, strategyId);
        return next(userId, strategyId);
    }

}