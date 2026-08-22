package cn.bugstack.lottery.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyAwardDTO implements Serializable {

    private Integer awardId;
    private String awardTitle;
    private Integer awardCount;
    private BigDecimal awardRate;
    private Integer sort;

}