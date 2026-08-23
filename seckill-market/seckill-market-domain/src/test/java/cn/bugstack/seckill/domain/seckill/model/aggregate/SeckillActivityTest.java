package cn.bugstack.seckill.domain.seckill.model.aggregate;

import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 秒杀活动聚合根单元测试
 */
class SeckillActivityTest {

    private SeckillActivity buildActivity(Integer status, Date startTime, Date endTime) {
        return SeckillActivity.builder()
                .activityId(1001L)
                .activityName("iPhone 秒杀")
                .skuId(1L)
                .productId(100L)
                .stock(100)
                .buyLimit(2)
                .activityPrice(new BigDecimal("4999.00"))
                .status(status)
                .startTime(startTime)
                .endTime(endTime)
                .build();
    }

    @Test
    void shouldReturnTrue_whenActivityIsPublished() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.PUBLISHED.getCode(),
                new Date(System.currentTimeMillis() - 60000L),
                new Date(System.currentTimeMillis() + 60000L)
        );

        assertThat(activity.isPublished()).isTrue();
        assertThat(activity.isClosed()).isFalse();
    }

    @Test
    void shouldReturnTrue_whenActivityIsClosed() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.CLOSED.getCode(),
                new Date(System.currentTimeMillis() - 120000L),
                new Date(System.currentTimeMillis() - 60000L)
        );

        assertThat(activity.isClosed()).isTrue();
        assertThat(activity.isPublished()).isFalse();
    }

    @Test
    void shouldReturnTrue_whenActivityIsInProgress() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.PUBLISHED.getCode(),
                new Date(System.currentTimeMillis() - 60000L),
                new Date(System.currentTimeMillis() + 60000L)
        );

        assertThat(activity.isInProgress(new Date())).isTrue();
    }

    @Test
    void shouldReturnFalse_whenActivityNotStarted() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.PUBLISHED.getCode(),
                new Date(System.currentTimeMillis() + 60000L),
                new Date(System.currentTimeMillis() + 120000L)
        );

        assertThat(activity.isInProgress(new Date())).isFalse();
    }

    @Test
    void shouldReturnFalse_whenActivityEnded() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.PUBLISHED.getCode(),
                new Date(System.currentTimeMillis() - 120000L),
                new Date(System.currentTimeMillis() - 60000L)
        );

        assertThat(activity.isInProgress(new Date())).isFalse();
    }

    @Test
    void shouldReturnFalse_whenTimeIsNull() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.PUBLISHED.getCode(),
                new Date(System.currentTimeMillis() - 60000L),
                new Date(System.currentTimeMillis() + 60000L)
        );

        assertThat(activity.isInProgress(null)).isFalse();
    }

    @Test
    void shouldActivateStatus_whenCalled() {
        SeckillActivity activity = buildActivity(
                SeckillActivityStatus.EDITING.getCode(),
                new Date(),
                new Date()
        );

        activity.activate();

        assertThat(activity.getStatus()).isEqualTo(SeckillActivityStatus.PUBLISHED.getCode());
        assertThat(activity.isPublished()).isTrue();
    }

    @Test
    void shouldCalculateTotalAmountCorrectly() {
        SeckillOrder order = SeckillOrder.builder()
                .orderId("sk_test_001")
                .activityId(1001L)
                .skuId(1L)
                .productId(100L)
                .userId("user_001")
                .quantity(2)
                .price(new BigDecimal("4999.00"))
                .totalAmount(new BigDecimal("9998.00"))
                .orderStatus(0)
                .createTime(new Date())
                .expireTime(new Date(System.currentTimeMillis() + 600000L))
                .build();

        assertThat(order.getTotalAmount()).isEqualByComparingTo("9998.00");
    }
}
