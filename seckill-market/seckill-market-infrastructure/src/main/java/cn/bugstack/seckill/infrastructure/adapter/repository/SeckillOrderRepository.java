package cn.bugstack.seckill.infrastructure.adapter.repository;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillOrderRepository;
import cn.bugstack.seckill.infrastructure.dao.ISeckillOrderDao;
import cn.bugstack.seckill.infrastructure.dao.po.SeckillOrderPO;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 秒杀订单仓储适配器（infrastructure 对 port 的实现）
 */
@Repository
public class SeckillOrderRepository implements ISeckillOrderRepository {

    @Resource
    private ISeckillOrderDao orderDao;

    @Override
    public int saveOrder(SeckillOrder order) {
        return orderDao.insert(toPO(order));
    }

    @Override
    public SeckillOrder queryOrder(String orderId) {
        return toAggregate(orderDao.queryOrderByOrderId(orderId));
    }

    @Override
    public int updateOrderStatus(String orderId, SeckillOrderStatus status) {
        return orderDao.updateOrderStatus(orderId, status.getCode());
    }

    @Override
    public int countUserActivityOrders(String userId, Long activityId) {
        return orderDao.countUserActivityOrders(userId, activityId);
    }

    @Override
    public List<SeckillOrder> queryTimeoutUnpaidOrders(Date now) {
        return orderDao.queryTimeoutUnpaidOrders(now).stream()
                .map(this::toAggregate).collect(Collectors.toList());
    }

    private SeckillOrderPO toPO(SeckillOrder order) {
        return SeckillOrderPO.builder()
                .orderId(order.getOrderId())
                .activityId(order.getActivityId())
                .skuId(order.getSkuId())
                .productId(order.getProductId())
                .userId(order.getUserId())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus())
                .createTime(order.getCreateTime())
                .expireTime(order.getExpireTime())
                .payTime(order.getPayTime())
                .build();
    }

    private SeckillOrder toAggregate(SeckillOrderPO po) {
        if (po == null) {
            return null;
        }
        return SeckillOrder.builder()
                .orderId(po.getOrderId())
                .activityId(po.getActivityId())
                .skuId(po.getSkuId())
                .productId(po.getProductId())
                .userId(po.getUserId())
                .quantity(po.getQuantity())
                .price(po.getPrice())
                .totalAmount(po.getTotalAmount())
                .orderStatus(po.getOrderStatus())
                .createTime(po.getCreateTime())
                .expireTime(po.getExpireTime())
                .payTime(po.getPayTime())
                .build();
    }
}