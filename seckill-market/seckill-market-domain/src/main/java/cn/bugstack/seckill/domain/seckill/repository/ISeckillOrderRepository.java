package cn.bugstack.seckill.domain.seckill.repository;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;

import java.util.Date;
import java.util.List;

/**
 * 秒杀订单仓储端口
 */
public interface ISeckillOrderRepository {

    /** 保存订单 */
    int saveOrder(SeckillOrder order);

    /** 按秒杀单号查询 */
    SeckillOrder queryOrder(String orderId);

    /** 更新订单状态 */
    int updateOrderStatus(String orderId, SeckillOrderStatus status);

    /** 幂等校验：同一用户同一活动已下单数量（用于限购校验） */
    int countUserActivityOrders(String userId, Long activityId);

    /** 查询超时未支付订单（仍为待支付状态且已过期） */
    List<SeckillOrder> queryTimeoutUnpaidOrders(Date now);
}