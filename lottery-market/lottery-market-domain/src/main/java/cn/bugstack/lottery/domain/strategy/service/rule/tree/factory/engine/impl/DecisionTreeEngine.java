package cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.engine.impl;

import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO;
import cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.DefaultTreeFactory;
import cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.engine.IDecisionTreeEngine;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;

@Slf4j
public class DecisionTreeEngine implements IDecisionTreeEngine {

    private final RuleTreeVO ruleTreeVO;

    public DecisionTreeEngine(RuleTreeVO ruleTreeVO) {
        this.ruleTreeVO = ruleTreeVO;
    }

    @Override
    public DefaultTreeFactory.StrategyAwardVO process(String userId, Long strategyId, Integer awardId, Date endDateTime) {
        log.info("规则树处理 userId:{} strategyId:{} awardId:{} treeId:{}",
                userId, strategyId, awardId, ruleTreeVO.getTreeId());

        List<cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO> nodeList = ruleTreeVO.getTreeNodeList();
        if (nodeList == null || nodeList.isEmpty()) {
            return DefaultTreeFactory.StrategyAwardVO.builder()
                    .awardId(awardId)
                    .build();
        }

        String rootNodeId = ruleTreeVO.getTreeRootRuleNode();
        cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO currentNode = findNode(nodeList, rootNodeId);
        if (currentNode == null) {
            return DefaultTreeFactory.StrategyAwardVO.builder()
                    .awardId(awardId)
                    .build();
        }

        while (currentNode != null) {
            String ruleType = currentNode.getRuleType();
            String ruleValue = currentNode.getRuleValue();

            if ("cycle".equals(ruleType)) {
                log.info("规则树-次数限制节点 userId:{} ruleValue:{}", userId, ruleValue);
                break;
            } else if ("stock".equals(ruleType)) {
                log.info("规则树-库存兜底节点 userId:{} ruleValue:{}", userId, ruleValue);
                break;
            }

            currentNode = findNode(nodeList, currentNode.getNodeType());
        }

        return DefaultTreeFactory.StrategyAwardVO.builder()
                .awardId(awardId)
                .build();
    }

    private cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO findNode(
            List<cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO> nodeList, String ruleId) {
        if (ruleId == null) return null;
        for (cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO node : nodeList) {
            if (ruleId.equals(node.getRuleId())) {
                return node;
            }
        }
        return null;
    }

}