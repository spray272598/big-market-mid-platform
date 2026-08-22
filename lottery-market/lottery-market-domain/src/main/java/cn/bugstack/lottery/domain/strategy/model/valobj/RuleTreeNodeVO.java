package cn.bugstack.lottery.domain.strategy.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleTreeNodeVO {

    private String treeId;
    private String ruleId;
    private String ruleType;
    private String ruleValue;
    private String nodeType;

}