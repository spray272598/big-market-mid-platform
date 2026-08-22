package cn.bugstack.lottery.domain.strategy.service.rule.chain.impl;

import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.lottery.domain.strategy.service.armory.IStrategyDispatch;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.factory.DefaultChainFactory.StrategyAwardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;

@Slf4j
@Component("rule_blacklist")
public class BlacklistLogicChain extends AbstractLogicChain {

    @Resource
    private IStrategyRepository repository;

    @Resource
    private IStrategyDispatch strategyDispatch;

    @Override
    protected String ruleModel() {
        return DefaultChainFactory.LogicModel.RULE_BLACKLIST.getCode();
    }

    @Override
    public StrategyAwardVO logic(String userId, Long strategyId) {
        log.info("责任链-黑名单过滤 userId:{} strategyId:{}", userId, strategyId);

        String ruleValue = repository.queryStrategyRuleValue(strategyId, "rule_blacklist");
        if (ruleValue != null && !ruleValue.isEmpty()) {
            String[] userIds = ruleValue.split(",");
            for (String blackUserId : userIds) {
                if (blackUserId.trim().equals(userId)) {
                    Integer awardId = strategyDispatch.getRandomAwardId(strategyId);
                    log.info("责任链-黑名单命中 userId:{} awardId:{}", userId, awardId);
                    return StrategyAwardVO.builder()
                            .awardId(awardId)
                            .logicModel(DefaultChainFactory.LogicModel.RULE_BLACKLIST.getCode())
                            .build();
                }
            }
        }

        return next(userId, strategyId);
    }

}