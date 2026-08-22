package cn.bugstack.lottery.domain.strategy.service.rule.chain.factory;

import cn.bugstack.lottery.domain.strategy.model.entity.StrategyEntity;
import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.lottery.domain.strategy.service.rule.chain.ILogicChain;
import lombok.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DefaultChainFactory {

    @Resource
    private IStrategyRepository repository;

    @Resource
    private Map<String, ILogicChain> logicChainGroup;

    private final Map<Long, ILogicChain> strategyChainCache = new ConcurrentHashMap<>();

    public ILogicChain openLogicChain(Long strategyId) {
        ILogicChain cachedChain = strategyChainCache.get(strategyId);
        if (cachedChain != null) return cachedChain;

        StrategyEntity strategy = repository.queryStrategyEntityByStrategyId(strategyId);
        String[] ruleModels = strategy.ruleModels();

        if (ruleModels == null || ruleModels.length == 0) {
            ILogicChain defaultChain = logicChainGroup.get(LogicModel.RULE_DEFAULT.getCode());
            strategyChainCache.put(strategyId, defaultChain);
            return defaultChain;
        }

        ILogicChain logicChain = logicChainGroup.get(ruleModels[0]);
        ILogicChain current = logicChain;
        for (int i = 1; i < ruleModels.length; i++) {
            ILogicChain nextChain = logicChainGroup.get(ruleModels[i]);
            current = current.appendNext(nextChain);
        }
        current.appendNext(logicChainGroup.get(LogicModel.RULE_DEFAULT.getCode()));

        strategyChainCache.put(strategyId, logicChain);
        return logicChain;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StrategyAwardVO {

        private Integer awardId;
        private String logicModel;
        private String awardRuleValue;

    }

    @Getter
    @AllArgsConstructor
    public enum LogicModel {

        RULE_DEFAULT("rule_default", "默认抽奖"),
        RULE_BLACKLIST("rule_blacklist", "黑名单抽奖"),
        RULE_WEIGHT("rule_weight", "权重规则"),
        ;

        private final String code;
        private final String info;

    }

}