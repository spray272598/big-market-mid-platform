package cn.bugstack.groupbuy.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 回调方式枚举（0 HTTP、1 MQ）
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum NotifyTypeEnumVO {

    HTTP(0, "HTTP 回调"),
    MQ(1, "MQ 消息通知"),
    ;

    private Integer code;
    private String info;

    public static NotifyTypeEnumVO valueOf(Integer code) {
        if (code == null) {
            return HTTP;
        }
        switch (code) {
            case 0:
                return HTTP;
            case 1:
                return MQ;
            default:
                return HTTP;
        }
    }

}
