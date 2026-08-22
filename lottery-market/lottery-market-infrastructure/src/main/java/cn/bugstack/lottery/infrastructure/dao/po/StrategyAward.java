package cn.bugstack.lottery.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyAward {

    private Long id;
    private Long strategyId;
    private Integer awardId;
    private String awardTitle;
    private String awardSubtitle;
    private BigDecimal awardRate;
    private Integer awardCount;
    private Integer awardSurplusCount;
    private Integer sort;
    private Integer state;
    private String ruleModels;
    private Date createTime;
    private Date updateTime;

}