package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TradeNameEnumVO {

    CREDIT_ADJUST("credit_adjust", "积分调整"),
    AWARD_ISSUE("award_issue", "奖品发放"),
    ;

    private final String code;
    private final String desc;

}