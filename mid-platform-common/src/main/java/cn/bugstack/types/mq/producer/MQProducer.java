package cn.bugstack.types.mq.producer;

import cn.bugstack.types.common.Constants;
import cn.bugstack.types.mq.message.SeckillOrderMessage;
import cn.bugstack.types.mq.message.GroupBuyTeamMessage;
import cn.bugstack.types.mq.message.GroupBuyRefundMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MQProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendSeckillCreateOrderMessage(SeckillOrderMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    Constants.MID_PLATFORM_EXCHANGE,
                    Constants.ROUTING_KEY_SECKILL_CREATE_ORDER,
                    message
            );
            log.info("发送秒杀下单消息成功, orderId: {}, userId: {}",
                    message.getOrderId(), message.getUserId());
        } catch (Exception e) {
            log.error("发送秒杀下单消息失败", e);
        }
    }

    public void sendSeckillCloseOrderMessage(SeckillOrderMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    Constants.MID_PLATFORM_EXCHANGE,
                    Constants.ROUTING_KEY_SECKILL_CLOSE_ORDER,
                    message
            );
            log.info("发送秒杀关单消息成功, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("发送秒杀关单消息失败", e);
        }
    }

    public void sendGroupBuyTeamMessage(GroupBuyTeamMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    Constants.MID_PLATFORM_EXCHANGE,
                    Constants.ROUTING_KEY_GROUPBUY_TEAM,
                    message
            );
            log.info("发送拼团成团消息成功, teamId: {}", message.getTeamId());
        } catch (Exception e) {
            log.error("发送拼团成团消息失败", e);
        }
    }

    public void sendGroupBuyRefundMessage(GroupBuyRefundMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    Constants.MID_PLATFORM_EXCHANGE,
                    Constants.ROUTING_KEY_GROUPBUY_REFUND,
                    message
            );
            log.info("发送拼团退款消息成功, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("发送拼团退款消息失败", e);
        }
    }
}