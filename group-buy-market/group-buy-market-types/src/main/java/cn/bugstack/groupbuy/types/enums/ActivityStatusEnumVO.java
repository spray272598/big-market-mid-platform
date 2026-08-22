package cn.bugstack.groupbuy.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 拼团活动状态
 */
@Getter
@AllArgsConstructor
public enum ActivityStatusEnumVO {

    CREATE(0, "创建"),
    EFFECTIVE(1, "生效"),
    EXPIRE(2, "过期"),
    DISCARD(3, "废弃");

    private final Integer code;
    private final String desc;

    public static ActivityStatusEnumVO get(Integer code) {
        if (code == null) return null;
        for (ActivityStatusEnumVO v : values()) {
            if (v.code.equals(code)) return v;
        }
        return null;
    }

    public boolean isEffective() {
        return this == EFFECTIVE;
    }

}
