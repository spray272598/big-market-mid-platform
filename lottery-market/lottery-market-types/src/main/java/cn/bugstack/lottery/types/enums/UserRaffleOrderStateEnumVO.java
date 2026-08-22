package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRaffleOrderStateEnumVO {

    CREATE(0, "创建"),
    USED(1, "已使用"),
    CANCEL(2, "已作废"),
    ;

    private final Integer code;
    private final String desc;

    public static UserRaffleOrderStateEnumVO valueOf(Integer code) {
        for (UserRaffleOrderStateEnumVO item : values()) {
            if (item.getCode().equals(code)) return item;
        }
        return null;
    }

}