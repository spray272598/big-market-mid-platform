package cn.bugstack.seckill.domain.seckill.service;

/**
 * 秒杀订单领域服务 —— 支付与超时回收
 */
public interface ISeckillOrderService {

    /** 支付成功回调：标记已支付并做 MySQL 最终扣减库存 */
    void payNotify(String orderId);

    /** 处理超时未支付订单：关闭订单并回滚 Redis 预扣库存；返回处理数量 */
    int expireUnpaidOrders();
}