package cn.bugstack.seckill.domain.seckill.service.impl;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillActivityRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillOrderRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillStockRepository;
import cn.bugstack.seckill.domain.seckill.service.ISeckillTradeService;
import cn.bugstack.seckill.types.enums.SeckillResponseCode;
import cn.bugstack.types.exception.AppException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 秒杀交易领域服务实现 —— 抢购主链路
 */
@Service
public class SeckillTradeServiceImpl implements ISeckillTradeService {

    /** 秒杀订单超时未支付关闭时长 */
    private static final long EXPIRE_MINUTES = 10;

    @Resource
    private ISeckillActivityRepository activityRepository;
    @Resource
    private ISeckillOrderRepository orderRepository;
    @Resource
    private ISeckillStockRepository stockRepository;

    @Override
    public SeckillOrder seckill(String userId, Long activityId, int quantity) {
        Date now = new Date();

        // 1. 校验活动时刻状态
        SeckillActivity activity = activityRepository.queryActivity(activityId);
        if (activity == null) {
            throw new AppException(SeckillResponseCode.ACTIVITY_NOT_EXIST);
        }
        if (!activity.isPublished()) {
            throw new AppException(SeckillResponseCode.ACTIVITY_NOT_PUBLISHED);
        }
        if (!activity.isInProgress(now)) {
            throw new AppException(SeckillResponseCode.ACTIVITY_NOT_IN_TIME);
        }

        // 2. 校验数量与每人限购（幂等口径：同一用户同一活动累计下单数）
        if (quantity <= 0 || quantity > activity.getBuyLimit()) {
            throw new AppException(SeckillResponseCode.EXCEED_BUY_LIMIT);
        }
        int bought = orderRepository.countUserActivityOrders(userId, activityId);
        if (bought + quantity > activity.getBuyLimit()) {
            throw new AppException(SeckillResponseCode.EXCEED_BUY_LIMIT);
        }

        // 3. Redis 原子预扣库存（高并发拦截点）
        boolean deducted = stockRepository.deductStock(activity.getSkuId(), quantity);
        if (!deducted) {
            throw new AppException(SeckillResponseCode.STOCK_NOT_ENOUGH);
        }

        // 4. 创建并落库「待支付」秒杀订单
        SeckillOrder order = SeckillOrder.builder()
                .orderId("sk" + UUID.randomUUID().toString().replace("-", ""))
                .activityId(activityId)
                .skuId(activity.getSkuId())
                .productId(activity.getProductId())
                .userId(userId)
                .quantity(quantity)
                .price(activity.getActivityPrice())
                .totalAmount(activity.getActivityPrice().multiply(BigDecimal.valueOf(quantity)))
                .orderStatus(SeckillOrderStatus.CREATED.getCode())
                .createTime(now)
                .expireTime(new Date(now.getTime() + TimeUnit.MINUTES.toMillis(EXPIRE_MINUTES)))
                .build();

        int insert = orderRepository.saveOrder(order);
        if (insert != 1) {
            // 落库失败，回滚 Redis 预扣库存，保证一致
            stockRepository.releaseStock(activity.getSkuId(), quantity);
            throw new AppException(SeckillResponseCode.ORDER_CREATE_FAIL);
        }
        return order;
    }

}