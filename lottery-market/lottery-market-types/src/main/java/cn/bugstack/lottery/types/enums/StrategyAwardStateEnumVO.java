package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StrategyAwardStateEnumVO {

    CREATE(0, "创建"),
    ACTIVE(1, "生效"),
    CLOSE(2, "关闭"),
    ;

    private final Integer code;
    private final String desc;

}