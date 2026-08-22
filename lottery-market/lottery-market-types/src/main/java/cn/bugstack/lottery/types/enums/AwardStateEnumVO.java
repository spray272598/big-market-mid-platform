package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AwardStateEnumVO {

    CREATE(0, "创建"),
    COMPLETE(1, "完成"),
    ;

    private final Integer code;
    private final String desc;

}