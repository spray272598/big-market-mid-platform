package cn.bugstack.lottery.domain.strategy.service.rule.tree.factory;

import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO;
import cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.engine.IDecisionTreeEngine;
import lombok.*;
import org.springframework.stereotype.Service;

@Service
public class DefaultTreeFactory {

    public IDecisionTreeEngine openLogicTree(RuleTreeVO ruleTreeVO) {
        return new cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.engine.impl.DecisionTreeEngine(ruleTreeVO);
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StrategyAwardVO {

        private Integer awardId;
        private String awardRuleValue;

    }

}