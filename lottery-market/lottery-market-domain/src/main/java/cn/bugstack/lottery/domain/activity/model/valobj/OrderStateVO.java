package cn.bugstack.lottery.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStateVO {

    WAIT_PAY(0, "待支付"),
    COMPLETED(1, "完成"),
    ;

    private final Integer code;
    private final String desc;

}