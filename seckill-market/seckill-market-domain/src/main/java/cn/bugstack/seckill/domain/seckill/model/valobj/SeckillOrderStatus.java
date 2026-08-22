package cn.bugstack.seckill.domain.seckill.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 秒杀订单状态
 */
@Getter
@AllArgsConstructor
public enum SeckillOrderStatus {

    CREATED(0, "已锁定（待支付）"),
    PAID(1, "已支付"),
    CLOSED(2, "已关闭（超时回滚）"),
    ;

    private final Integer code;
    private final String info;

    public static SeckillOrderStatus of(Integer code) {
        for (SeckillOrderStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}