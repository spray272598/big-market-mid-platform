package cn.bugstack.lottery.domain.strategy.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyEntity {

    private Long strategyId;
    private String strategyName;
    private String strategyDesc;
    private String ruleModels;

    public String[] ruleModels() {
        if (ruleModels == null || ruleModels.trim().isEmpty()) return null;
        return ruleModels.split(",");
    }

}