package cn.bugstack.types.common;

/**
 * 中台通用常量
 */
public class Constants {

    /** 成功标识 code */
    public static final String SUCCESS = "0000";

    // ===== 通用分隔符 =====
    public static final String SPLIT = ",";
    public static final String UNDERLINE = "_";

    // ===== RabbitMQ 交换机 =====
    public static final String MID_PLATFORM_EXCHANGE = "mid_platform_exchange";

    // ===== RabbitMQ 路由键 =====
    public static final String ROUTING_KEY_SECKILL_CREATE_ORDER = "seckill.create.order";
    public static final String ROUTING_KEY_SECKILL_CLOSE_ORDER = "seckill.close.order";
    public static final String ROUTING_KEY_GROUPBUY_TEAM = "groupbuy.team";
    public static final String ROUTING_KEY_GROUPBUY_REFUND = "groupbuy.refund";

    // ===== RabbitMQ 队列 =====
    public static final String QUEUE_SECKILL_CREATE_ORDER = "seckill.create.order.queue";
    public static final String QUEUE_SECKILL_CLOSE_ORDER = "seckill.close.order.queue";
    public static final String QUEUE_GROUPBUY_TEAM = "groupbuy.team.queue";
    public static final String QUEUE_GROUPBUY_REFUND = "groupbuy.refund.queue";

    // ===== Redis Key 前缀 =====
    public static final String REDIS_KEY_PREFIX = "mp:";
}