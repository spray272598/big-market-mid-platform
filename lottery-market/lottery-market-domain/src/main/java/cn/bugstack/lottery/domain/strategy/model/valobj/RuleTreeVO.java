package cn.bugstack.lottery.domain.strategy.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleTreeVO {

    private String treeId;
    private String treeName;
    private String treeDesc;
    private String treeRootRuleNode;
    private List<RuleTreeNodeVO> treeNodeList;

}