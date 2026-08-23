package cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.engine.impl;

import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO;
import cn.bugstack.lottery.domain.strategy.service.rule.tree.factory.DefaultTreeFactory;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 规则树引擎单元测试
 */
class DecisionTreeEngineTest {

    @Test
    void shouldReturnDefaultAward_whenNodeListIsEmpty() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_001")
                .treeName("测试规则树")
                .treeDesc("测试描述")
                .treeRootRuleNode("root")
                .treeNodeList(Collections.emptyList())
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_001", 1001L, 101, new Date());

        assertThat(result.getAwardId()).isEqualTo(101);
    }

    @Test
    void shouldReturnDefaultAward_whenRootNodeNotFound() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_001")
                .treeName("测试规则树")
                .treeDesc("测试描述")
                .treeRootRuleNode("non_existent")
                .treeNodeList(Arrays.asList(
                        RuleTreeNodeVO.builder()
                                .treeId("tree_001")
                                .ruleId("node_1")
                                .ruleType("cycle")
                                .ruleValue("3")
                                .nodeType("next_node")
                                .build()
                ))
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_001", 1001L, 101, new Date());

        assertThat(result.getAwardId()).isEqualTo(101);
    }

    @Test
    void shouldReturnAward_whenNodeTypeIsCycle() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_001")
                .treeName("测试规则树")
                .treeDesc("测试描述")
                .treeRootRuleNode("node_1")
                .treeNodeList(Arrays.asList(
                        RuleTreeNodeVO.builder()
                                .treeId("tree_001")
                                .ruleId("node_1")
                                .ruleType("cycle")
                                .ruleValue("3")
                                .nodeType("node_2")
                                .build(),
                        RuleTreeNodeVO.builder()
                                .treeId("tree_001")
                                .ruleId("node_2")
                                .ruleType("stock")
                                .ruleValue("100")
                                .nodeType(null)
                                .build()
                ))
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_001", 1001L, 101, new Date());

        assertThat(result.getAwardId()).isEqualTo(101);
    }

    @Test
    void shouldReturnAward_whenNodeTypeIsStock() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_002")
                .treeName("库存兜底规则树")
                .treeDesc("库存不足时返回默认奖品")
                .treeRootRuleNode("node_1")
                .treeNodeList(Arrays.asList(
                        RuleTreeNodeVO.builder()
                                .treeId("tree_002")
                                .ruleId("node_1")
                                .ruleType("stock")
                                .ruleValue("50")
                                .nodeType(null)
                                .build()
                ))
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_001", 1002L, 201, new Date());

        assertThat(result.getAwardId()).isEqualTo(201);
    }

    @Test
    void shouldNavigateToNextNode_whenNodeTypePointsToAnotherNode() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_003")
                .treeName("多节点规则树")
                .treeDesc("多个节点串联")
                .treeRootRuleNode("node_1")
                .treeNodeList(Arrays.asList(
                        RuleTreeNodeVO.builder()
                                .treeId("tree_003")
                                .ruleId("node_1")
                                .ruleType("other")
                                .ruleValue("val1")
                                .nodeType("node_2")
                                .build(),
                        RuleTreeNodeVO.builder()
                                .treeId("tree_003")
                                .ruleId("node_2")
                                .ruleType("cycle")
                                .ruleValue("5")
                                .nodeType(null)
                                .build()
                ))
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_001", 1003L, 301, new Date());

        assertThat(result.getAwardId()).isEqualTo(301);
    }

    @Test
    void shouldReturnSameAwardId_passedAsParameter() {
        RuleTreeVO tree = RuleTreeVO.builder()
                .treeId("tree_004")
                .treeName("测试规则树")
                .treeRootRuleNode("node_1")
                .treeNodeList(Arrays.asList(
                        RuleTreeNodeVO.builder()
                                .treeId("tree_004")
                                .ruleId("node_1")
                                .ruleType("cycle")
                                .ruleValue("10")
                                .nodeType(null)
                                .build()
                ))
                .build();

        DecisionTreeEngine engine = new DecisionTreeEngine(tree);

        DefaultTreeFactory.StrategyAwardVO result = engine.process("user_002", 1004L, 999, new Date());

        assertThat(result.getAwardId()).isEqualTo(999);
    }
}
