package cn.bugstack.groupbuy.domain.activity.service.discount.impl;

import cn.bugstack.groupbuy.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.groupbuy.domain.activity.model.valobj.DiscountTypeEnum;
import cn.bugstack.groupbuy.domain.activity.model.valobj.GroupBuyActivityDiscountVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SCSkuActivityVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SkuVO;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 折扣计算服务单元测试
 */
class DiscountCalculateTest {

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

    @Test
    void shouldCalculateZJCorrectly_whenDeductionLessThanPrice() {
        ZJCalculateService service = new ZJCalculateService();
        inject(service, "repository", new MockActivityRepository());

        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.BASE)
                .marketExpr("20")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("100"), discount);

        assertThat(result).isEqualByComparingTo("80");
    }

    @Test
    void shouldReturnOneCent_whenDeductionExceedsPrice() {
        ZJCalculateService service = new ZJCalculateService();
        inject(service, "repository", new MockActivityRepository());

        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.BASE)
                .marketExpr("200")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("100"), discount);

        assertThat(result).isEqualByComparingTo("0.01");
    }

    @Test
    void shouldCalculateZKCorrectly_whenDiscountRateIs80Percent() {
        ZKCalculateService service = new ZKCalculateService();
        inject(service, "repository", new MockActivityRepository());

        // 8折 = 0.8，originalPrice * 0.8 = 80
        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.BASE)
                .marketExpr("0.8")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("100"), discount);

        assertThat(result).isEqualByComparingTo("80");
    }

    @Test
    void shouldCalculateNKCorrectly_whenMarketExprIs99() {
        NCalculateService service = new NCalculateService();
        inject(service, "repository", new MockActivityRepository());

        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.BASE)
                .marketExpr("99")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("500"), discount);

        assertThat(result).isEqualByComparingTo("99");
    }

    @Test
    void shouldReturnOriginalPrice_whenUserNotInTagRange() {
        ZJCalculateService service = new ZJCalculateService();
        MockActivityRepository repo = new MockActivityRepository();
        repo.setInTagRange(false);
        inject(service, "repository", repo);

        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.TAG)
                .marketExpr("20")
                .tagId("tag_001")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("100"), discount);

        assertThat(result).isEqualByComparingTo("100");
    }

    @Test
    void shouldCalculateDiscount_whenUserInTagRange() {
        ZJCalculateService service = new ZJCalculateService();
        MockActivityRepository repo = new MockActivityRepository();
        repo.setInTagRange(true);
        inject(service, "repository", repo);

        GroupBuyActivityDiscountVO.GroupBuyDiscount discount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountType(DiscountTypeEnum.TAG)
                .marketExpr("20")
                .tagId("tag_001")
                .build();

        BigDecimal result = service.calculate("user_001", new BigDecimal("100"), discount);

        assertThat(result).isEqualByComparingTo("80");
    }

    static class MockActivityRepository implements IActivityRepository {
        private boolean inTagRange = true;

        void setInTagRange(boolean inTagRange) {
            this.inTagRange = inTagRange;
        }

        @Override
        public GroupBuyActivityDiscountVO queryGroupBuyActivityDiscountVO(Long activityId) {
            return null;
        }

        @Override
        public SkuVO querySkuByGoodsId(String goodsId) {
            return null;
        }

        @Override
        public SCSkuActivityVO querySCSkuActivityBySCGoodsId(String source, String channel, String goodsId) {
            return null;
        }

        @Override
        public boolean isTagCrowdRange(String tagId, String userId) {
            return inTagRange;
        }
    }
}
