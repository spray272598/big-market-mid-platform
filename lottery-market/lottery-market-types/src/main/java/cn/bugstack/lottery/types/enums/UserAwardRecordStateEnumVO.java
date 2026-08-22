package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserAwardRecordStateEnumVO {

    COMPLETE(0, " complete"),
    FAIL(1, "失败"),
    ;

    private final Integer code;
    private final String desc;

}