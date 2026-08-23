package cn.bugstack.seckill.trigger.mq;

import cn.bugstack.types.common.Constants;
import cn.bugstack.types.mq.message.SeckillOrderMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillOrderConsumer {

    @RabbitListener(queues = Constants.QUEUE_SECKILL_CREATE_ORDER)
    public void handleCreateOrder(SeckillOrderMessage message, Message rawMessage) {
        log.info("消费秒杀下单消息, orderId: {}, userId: {}",
                message.getOrderId(), message.getUserId());

        try {
            Thread.sleep(100);
            log.info("秒杀订单创建成功, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("秒杀订单创建失败, orderId: {}", message.getOrderId(), e);
            throw e;
        }
    }

    @RabbitListener(queues = Constants.QUEUE_SECKILL_CLOSE_ORDER)
    public void handleCloseOrder(SeckillOrderMessage message) {
        log.info("消费秒杀关单消息, orderId: {}", message.getOrderId());

        try {
            log.info("秒杀订单已关闭, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("秒杀订单关闭失败, orderId: {}", message.getOrderId(), e);
        }
    }
}