package cn.bugstack.types.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class BusinessMetrics {

    private final MeterRegistry registry;

    public BusinessMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordSeckillOrder(String userId, String goodsId, boolean success) {
        Counter.builder("seckill.order")
                .tag("goods", goodsId)
                .tag("status", success ? "success" : "fail")
                .description("秒杀下单次数")
                .register(registry)
                .increment();
    }

    public void recordGroupBuyCreate(String activityId, boolean success) {
        Counter.builder("groupbuy.create")
                .tag("activity", activityId)
                .tag("status", success ? "success" : "fail")
                .description("拼团创建次数")
                .register(registry)
                .increment();
    }

    public void recordLotteryDraw(String activityId, boolean win) {
        Counter.builder("lottery.draw")
                .tag("activity", activityId)
                .tag("result", win ? "win" : "lose")
                .description("抽奖次数")
                .register(registry)
                .increment();
    }

    public void recordBusinessTime(String business, long durationMs) {
        registry.timer("business.duration", "name", business)
                .record(durationMs, TimeUnit.MILLISECONDS);
    }
}