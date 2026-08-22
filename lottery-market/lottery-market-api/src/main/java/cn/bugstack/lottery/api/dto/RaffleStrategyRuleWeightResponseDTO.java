package cn.bugstack.lottery.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RaffleStrategyRuleWeightResponseDTO implements Serializable {

    private List<RuleWeight> ruleWeightList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RuleWeight implements Serializable {
        private Integer weight;
        private List<StrategyAward> strategyAwards;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StrategyAward implements Serializable {
        private Integer awardId;
        private String awardTitle;
    }

}