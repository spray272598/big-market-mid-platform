package cn.bugstack.seckill.domain.seckill.service;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;

/**
 * 秒杀交易领域服务 —— 主链路入口（抢购）
 */
public interface ISeckillTradeService {

    /**
     * 抢购锁单主链路：
     * 1. 校验活动开启且在抢购时间内
     * 2. 校验每人限购
     * 3. Redis 原子预扣库存
     * 4. 创建并落库「待支付」秒杀订单
     */
    SeckillOrder seckill(String userId, Long activityId, int quantity);
}