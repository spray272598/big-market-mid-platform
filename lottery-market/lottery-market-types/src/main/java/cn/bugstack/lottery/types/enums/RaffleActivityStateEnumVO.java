package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RaffleActivityStateEnumVO {

    CREATE(0, "创建"),
    ACTIVE(1, "激活"),
    CLOSE(2, "关闭"),
    ;

    private final Integer code;
    private final String desc;

    public static RaffleActivityStateEnumVO valueOf(Integer code) {
        for (RaffleActivityStateEnumVO item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }

}