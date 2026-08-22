package cn.bugstack.seckill.domain.seckill.service.impl;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillOrderRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillStockRepository;
import cn.bugstack.seckill.domain.seckill.service.ISeckillOrderService;
import cn.bugstack.seckill.types.enums.SeckillResponseCode;
import cn.bugstack.types.exception.AppException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 秒杀订单领域服务实现 —— 支付成功 / 超时回收
 */
@Service
public class SeckillOrderServiceImpl implements ISeckillOrderService {

    @Resource
    private ISeckillOrderRepository orderRepository;
    @Resource
    private ISeckillStockRepository stockRepository;

    @Override
    public void payNotify(String orderId) {
        SeckillOrder order = orderRepository.queryOrder(orderId);
        if (order == null) {
            throw new AppException(SeckillResponseCode.ORDER_NOT_EXIST);
        }
        // 幂等：已是支付态直接返回
        if (SeckillOrderStatus.PAID.getCode().equals(order.getOrderStatus())) {
            return;
        }
        if (!order.isUnpaid()) {
            throw new AppException(SeckillResponseCode.ORDER_STATUS_INVALID);
        }
        // 支付成功：MySQL 最终扣减库存（预扣已被抢占，此处保证落账）
        int rows = stockRepository.finalDeductStock(order.getSkuId(), order.getQuantity());
        if (rows != 1) {
            throw new AppException(SeckillResponseCode.STOCK_NOT_ENOUGH);
        }
        order.markPaid();
        orderRepository.updateOrderStatus(orderId, SeckillOrderStatus.PAID);
    }

    @Override
    public int expireUnpaidOrders() {
        Date now = new Date();
        List<SeckillOrder> timeoutOrders = orderRepository.queryTimeoutUnpaidOrders(now);
        int handled = 0;
        for (SeckillOrder order : timeoutOrders) {
            // 二次确认仍是待支付才关闭并回滚预扣库存
            if (!order.isUnpaid()) {
                continue;
            }
            order.markClosed();
            int rows = orderRepository.updateOrderStatus(order.getOrderId(), SeckillOrderStatus.CLOSED);
            if (rows == 1) {
                stockRepository.releaseStock(order.getSkuId(), order.getQuantity());
                handled++;
            }
        }
        return handled;
    }

}