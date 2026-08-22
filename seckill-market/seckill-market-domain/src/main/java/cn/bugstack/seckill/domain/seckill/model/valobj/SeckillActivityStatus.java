package cn.bugstack.seckill.domain.seckill.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 秒杀活动状态
 */
@Getter
@AllArgsConstructor
public enum SeckillActivityStatus {

    EDITING(0, "编辑中"),
    PUBLISHED(1, "已发布（可抢购）"),
    CLOSED(2, "已关闭"),
    ;

    private final Integer code;
    private final String info;

    public static SeckillActivityStatus of(Integer code) {
        for (SeckillActivityStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}