package cn.bugstack.types.mq;

import cn.bugstack.types.common.Constants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange midPlatformExchange() {
        return new DirectExchange(Constants.MID_PLATFORM_EXCHANGE, true, false);
    }

    @Bean
    public Queue seckillCreateOrderQueue() {
        return QueueBuilder.durable(Constants.QUEUE_SECKILL_CREATE_ORDER)
                .withArgument("x-message-ttl", 300000)
                .withArgument("x-dead-letter-exchange", Constants.MID_PLATFORM_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", Constants.ROUTING_KEY_SECKILL_CLOSE_ORDER)
                .build();
    }

    @Bean
    public Queue seckillCloseOrderQueue() {
        return QueueBuilder.durable(Constants.QUEUE_SECKILL_CLOSE_ORDER).build();
    }

    @Bean
    public Queue groupbuyTeamQueue() {
        return QueueBuilder.durable(Constants.QUEUE_GROUPBUY_TEAM).build();
    }

    @Bean
    public Queue groupbuyRefundQueue() {
        return QueueBuilder.durable(Constants.QUEUE_GROUPBUY_REFUND).build();
    }

    @Bean
    public Binding seckillCreateOrderBinding() {
        return BindingBuilder.bind(seckillCreateOrderQueue())
                .to(midPlatformExchange())
                .with(Constants.ROUTING_KEY_SECKILL_CREATE_ORDER);
    }

    @Bean
    public Binding seckillCloseOrderBinding() {
        return BindingBuilder.bind(seckillCloseOrderQueue())
                .to(midPlatformExchange())
                .with(Constants.ROUTING_KEY_SECKILL_CLOSE_ORDER);
    }

    @Bean
    public Binding groupbuyTeamBinding() {
        return BindingBuilder.bind(groupbuyTeamQueue())
                .to(midPlatformExchange())
                .with(Constants.ROUTING_KEY_GROUPBUY_TEAM);
    }

    @Bean
    public Binding groupbuyRefundBinding() {
        return BindingBuilder.bind(groupbuyRefundQueue())
                .to(midPlatformExchange())
                .with(Constants.ROUTING_KEY_GROUPBUY_REFUND);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}