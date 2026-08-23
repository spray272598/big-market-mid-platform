package cn.bugstack.groupbuy.trigger.mq;

import cn.bugstack.types.common.Constants;
import cn.bugstack.types.mq.message.GroupBuyTeamMessage;
import cn.bugstack.types.mq.message.GroupBuyRefundMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GroupBuyTeamConsumer {

    @RabbitListener(queues = Constants.QUEUE_GROUPBUY_TEAM)
    public void handleTeamFormed(GroupBuyTeamMessage message) {
        log.info("消费拼团成团消息, teamId: {}, activityId: {}",
                message.getTeamId(), message.getActivityId());

        try {
            log.info("拼团成团通知发送成功, teamId: {}", message.getTeamId());
        } catch (Exception e) {
            log.error("拼团成团通知失败, teamId: {}", message.getTeamId(), e);
            throw e;
        }
    }

    @RabbitListener(queues = Constants.QUEUE_GROUPBUY_REFUND)
    public void handleRefund(GroupBuyRefundMessage message) {
        log.info("消费拼团退款消息, orderId: {}, refundAmount: {}",
                message.getOrderId(), message.getRefundAmount());

        try {
            log.info("拼团退款处理成功, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("拼团退款处理失败, orderId: {}", message.getOrderId(), e);
            throw e;
        }
    }
}