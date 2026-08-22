package cn.bugstack.lottery.domain.strategy.service.rule.chain.impl;

import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.lottery.domain.strategy.service.armory.IStrategyDispatch;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory.StrategyAwardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component("rule_weight")
public class WeightLogicChain extends AbstractLogicChain {

    @Resource
    private IStrategyRepository repository;

    @Resource
    private IStrategyDispatch strategyDispatch;

    @Override
    protected String ruleModel() {
        return DefaultChainFactory.LogicModel.RULE_WEIGHT.getCode();
    }

    @Override
    public StrategyAwardVO logic(String userId, Long strategyId) {
        log.info("责任链-权重过滤 userId:{} strategyId:{}", userId, strategyId);

        String ruleValue = repository.queryStrategyRuleValue(strategyId, "rule_weight");
        if (ruleValue != null && !ruleValue.isEmpty()) {
            Integer awardId = strategyDispatch.getRandomAwardId(strategyId, ruleValue);
            log.info("责任链-权重命中 userId:{} awardId:{}", userId, awardId);
            return StrategyAwardVO.builder()
                    .awardId(awardId)
                    .logicModel(DefaultChainFactory.LogicModel.RULE_WEIGHT.getCode())
                    .build();
        }

        return next(userId, strategyId);
    }

}