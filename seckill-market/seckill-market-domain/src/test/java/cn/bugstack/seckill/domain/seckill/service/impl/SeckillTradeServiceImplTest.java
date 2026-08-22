package cn.bugstack.seckill.domain.seckill.service.impl;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillOrderStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillActivityRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillOrderRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillStockRepository;
import cn.bugstack.seckill.types.enums.SeckillResponseCode;
import cn.bugstack.types.exception.AppException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 秒杀抢购主链路领域单元测试（仓储使用 Mock 桩，无真实 DB/Redis 依赖）
 */
class SeckillTradeServiceImplTest {

    private SeckillActivity publishedActivity() {
        return SeckillActivity.builder()
                .activityId(1001L)
                .activityName("iPhone 秒杀")
                .skuId(1L)
                .productId(100L)
                .stock(100)
                .buyLimit(2)
                .activityPrice(new BigDecimal("4999.00"))
                .status(SeckillActivityStatus.PUBLISHED.getCode())
                .startTime(new java.util.Date(System.currentTimeMillis() - 60_000L))
                .endTime(new java.util.Date(System.currentTimeMillis() + 60_000L))
                .build();
    }

    private SeckillActivityRepositoryStub activityStub = new SeckillActivityRepositoryStub(publishedActivity());
    private SeckillOrderRepositoryStub orderStub = new SeckillOrderRepositoryStub();
    private SeckillStockRepositoryStub stockStub = new SeckillStockRepositoryStub();

    private SeckillTradeServiceImpl buildService() {
        SeckillTradeServiceImpl service = new SeckillTradeServiceImpl();
        inject(service, "activityRepository", activityStub);
        inject(service, "orderRepository", orderStub);
        inject(service, "stockRepository", stockStub);
        return service;
    }

    @Test
    void shouldLockOrder_whenStockEnough() {
        SeckillTradeServiceImpl service = buildService();

        SeckillOrder order = service.seckill("u_1", 1001L, 1);

        assertThat(order).isNotNull();
        assertThat(order.getOrderId()).startsWith("sk");
        assertThat(order.getOrderStatus()).isEqualTo(SeckillOrderStatus.CREATED.getCode());
        assertThat(order.getSkuId()).isEqualTo(1L);
        // 落单后库存被预扣
        assertThat(stockStub.deductedQuantity).isEqualTo(1);
        assertThat(orderStub.saved).isEqualTo(1);
    }

    @Test
    void shouldThrowStockNotEnough_whenDeductFail() {
        stockStub.deductResult = false;
        SeckillTradeServiceImpl service = buildService();

        assertThatThrownBy(() -> service.seckill("u_1", 1001L, 1))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getCode())
                .isEqualTo(SeckillResponseCode.STOCK_NOT_ENOUGH.getCode());
    }

    @Test
    void shouldThrowExceedLimit_whenOverBuyLimit() {
        SeckillTradeServiceImpl service = buildService();

        assertThatThrownBy(() -> service.seckill("u_1", 1001L, 3))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getCode())
                .isEqualTo(SeckillResponseCode.EXCEED_BUY_LIMIT.getCode());
    }

    @Test
    void shouldThrowActivityNotInTime_whenOutOfActivityWindow() {
        activityStub.activity.setStartTime(new java.util.Date(System.currentTimeMillis() - 120_000L));
        activityStub.activity.setEndTime(new java.util.Date(System.currentTimeMillis() - 60_000L));
        SeckillTradeServiceImpl service = buildService();

        assertThatThrownBy(() -> service.seckill("u_1", 1001L, 1))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getCode())
                .isEqualTo(SeckillResponseCode.ACTIVITY_NOT_IN_TIME.getCode());
    }

    // ===== 仓储 Mock 桩 =====

    static class SeckillActivityRepositoryStub implements ISeckillActivityRepository {
        SeckillActivity activity;
        SeckillActivityRepositoryStub(SeckillActivity activity) { this.activity = activity; }
        @Override public void saveActivity(SeckillActivity a) { this.activity = a; }
        @Override public SeckillActivity queryActivity(Long id) { return activity; }
        @Override public int updateStatus(Long id, SeckillActivityStatus s) { activity.setStatus(s.getCode()); return 1; }
        @Override public List<SeckillActivity> queryActivitiesByStatus(SeckillActivityStatus s) { return Collections.emptyList(); }
        @Override public List<SeckillActivity> queryInProgressActivities() { return Collections.emptyList(); }
    }

    static class SeckillStockRepositoryStub implements ISeckillStockRepository {
        boolean deductResult = true;
        int deductedQuantity = 0;
        @Override public void initStock(Long skuId, int stock) { }
        @Override public boolean deductStock(Long skuId, int quantity) { deductedQuantity += deductResult ? quantity : 0; return deductResult; }
        @Override public void releaseStock(Long skuId, int quantity) { }
        @Override public int finalDeductStock(Long skuId, int quantity) { return 1; }
        @Override public Integer queryStock(Long skuId) { return null; }
    }

    static class SeckillOrderRepositoryStub implements ISeckillOrderRepository {
        int saved = 0;
        @Override public int saveOrder(SeckillOrder order) { saved++; return 1; }
        @Override public SeckillOrder queryOrder(String orderId) { return null; }
        @Override public int updateOrderStatus(String orderId, SeckillOrderStatus status) { return 1; }
        @Override public int countUserActivityOrders(String userId, Long activityId) { return 0; }
        @Override public List<SeckillOrder> queryTimeoutUnpaidOrders(java.util.Date now) { return Collections.emptyList(); }
    }

    private static void inject(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getSuperclass() != null
                    ? findField(target.getClass(), field)
                    : target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new IllegalStateException("注入 Mock 失败:" + field, e);
        }
    }

    private static Field findField(Class<?> clazz, String name) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}