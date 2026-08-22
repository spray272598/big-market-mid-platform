package cn.bugstack.lottery.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRaffleOrderStateVO {

    CREATE(0, "创建"),
    USED(1, "已使用"),
    CANCEL(2, "已作废"),
    ;

    private final Integer code;
    private final String desc;

}