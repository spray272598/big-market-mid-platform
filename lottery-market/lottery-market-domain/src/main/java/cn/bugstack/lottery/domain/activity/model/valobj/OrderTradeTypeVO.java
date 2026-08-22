package cn.bugstack.lottery.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderTradeTypeVO {

    CREDIT_PAY_TRADE("credit_pay_trade", "积分兑换"),
    REBATE_NO_PAY_TRADE("rebate_no_pay_trade", "返利奖品"),
    ;

    private final String code;
    private final String desc;

}