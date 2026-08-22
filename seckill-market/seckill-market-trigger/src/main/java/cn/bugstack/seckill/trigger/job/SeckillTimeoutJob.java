package cn.bugstack.seckill.trigger.job;

import cn.bugstack.seckill.domain.seckill.service.ISeckillOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 秒杀超时未支付订单定时回收：关闭订单并回滚 Redis 预扣库存
 */
@Slf4j
@Component
public class SeckillTimeoutJob {

    @Resource
    private ISeckillOrderService orderService;

    @Scheduled(fixedDelay = 60_000L)
    public void expireUnpaidOrders() {
        try {
            int handled = orderService.expireUnpaidOrders();
            if (handled > 0) {
                log.info("秒杀超时订单回收完成，处理数量：{}", handled);
            }
        } catch (Exception e) {
            log.error("秒杀超时订单回收异常", e);
        }
    }
}