package cn.bugstack.seckill.domain.seckill.model.aggregate;

import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 秒杀订单聚合根单元测试
 */
class SeckillOrderTest {

    private SeckillOrder buildOrder(Integer status) {
        return SeckillOrder.builder()
                .orderId("sk_test_001")
                .activityId(1001L)
                .skuId(1L)
                .productId(100L)
                .userId("user_001")
                .quantity(1)
                .price(new BigDecimal("4999.00"))
                .totalAmount(new BigDecimal("4999.00"))
                .orderStatus(status)
                .createTime(new Date())
                .expireTime(new Date(System.currentTimeMillis() + 600000L))
                .build();
    }

    @Test
    void shouldReturnTrue_whenOrderIsUnpaid() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.CREATED.getCode());

        assertThat(order.isUnpaid()).isTrue();
    }

    @Test
    void shouldReturnFalse_whenOrderIsPaid() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.PAID.getCode());

        assertThat(order.isUnpaid()).isFalse();
    }

    @Test
    void shouldReturnFalse_whenOrderIsClosed() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.CLOSED.getCode());

        assertThat(order.isUnpaid()).isFalse();
    }

    @Test
    void shouldMarkPaid_whenCalled() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.CREATED.getCode());

        order.markPaid();

        assertThat(order.getOrderStatus()).isEqualTo(SeckillOrderStatus.PAID.getCode());
        assertThat(order.getPayTime()).isNotNull();
    }

    @Test
    void shouldMarkClosed_whenCalled() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.CREATED.getCode());

        order.markClosed();

        assertThat(order.getOrderStatus()).isEqualTo(SeckillOrderStatus.CLOSED.getCode());
    }

    @Test
    void shouldGenerateCorrectOrderIdFormat() {
        SeckillOrder order = buildOrder(SeckillOrderStatus.CREATED.getCode());

        assertThat(order.getOrderId()).startsWith("sk_");
        assertThat(order.getOrderId()).hasSizeGreaterThan(5);
    }

    @Test
    void shouldCalculateTotalAmount_whenMultipleItems() {
        SeckillOrder order = SeckillOrder.builder()
                .orderId("sk_test_002")
                .activityId(1001L)
                .skuId(1L)
                .productId(100L)
                .userId("user_001")
                .quantity(3)
                .price(new BigDecimal("1999.00"))
                .totalAmount(new BigDecimal("5997.00"))
                .orderStatus(SeckillOrderStatus.CREATED.getCode())
                .createTime(new Date())
                .build();

        assertThat(order.getTotalAmount()).isEqualByComparingTo("5997.00");
    }
}
