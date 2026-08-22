package cn.bugstack.seckill.types.enums;

import cn.bugstack.types.enums.IExceptionCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 秒杀限界上下文响应码
 */
@Getter
@AllArgsConstructor
public enum SeckillResponseCode implements IExceptionCode {

    ACTIVITY_NOT_EXIST("2001", "秒杀活动不存在"),
    ACTIVITY_NOT_PUBLISHED("2002", "秒杀活动未开启"),
    ACTIVITY_NOT_IN_TIME("2003", "不在抢购时间范围内"),
    EXCEED_BUY_LIMIT("2004", "超出每人限购数量"),
    STOCK_NOT_ENOUGH("2005", "该商品已抢光"),
    ORDER_CREATE_FAIL("2006", "下单失败"),
    ORDER_NOT_EXIST("2007", "秒杀订单不存在"),
    ORDER_STATUS_INVALID("2008", "订单状态不允许该操作"),
    ;

    private final String code;
    private final String info;
}