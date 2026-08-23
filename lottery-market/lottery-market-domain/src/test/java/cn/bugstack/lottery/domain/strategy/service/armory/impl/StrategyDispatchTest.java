package cn.bugstack.lottery.domain.strategy.service.armory.impl;

import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 抽奖策略调度单元测试
 */
class StrategyDispatchTest {

    private static void inject(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new IllegalStateException("注入 Mock 失败:" + field, e);
        }
    }

    @Test
    void shouldReturnAwardId_whenStrategyHasAssembledAwards() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();

        // 准备数据：3个奖品，每个奖品有概率
        Map<String, Integer> searchRateTable = new HashMap<>();
        searchRateTable.put("0", 101); // 10% 概率 -> awardId=101
        searchRateTable.put("1", 102); // 80% 概率 -> awardId=102
        searchRateTable.put("2", 103); // 10% 概率 -> awardId=103
        repo.storeStrategyAwardSearchRateTable("1001", 3, searchRateTable);

        inject(service, "strategyRepository", repo);

        Integer awardId = service.getRandomAwardId(1001L);

        assertThat(awardId).isNotNull();
        assertThat(awardId).isIn(101, 102, 103);
    }

    @Test
    void shouldReturnNull_whenRateTableIsEmpty() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();
        inject(service, "strategyRepository", repo);

        Integer awardId = service.getRandomAwardId(9999L);

        assertThat(awardId).isNull();
    }

    @Test
    void shouldReturnAwardId_whenCalledWithKey() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();

        Map<String, Integer> searchRateTable = new HashMap<>();
        searchRateTable.put("0", 201);
        searchRateTable.put("1", 202);
        repo.storeStrategyAwardSearchRateTable("1001_white", 2, searchRateTable);

        inject(service, "strategyRepository", repo);

        Integer awardId = service.getRandomAwardId("1001_white");

        assertThat(awardId).isNotNull();
        assertThat(awardId).isIn(201, 202);
    }

    @Test
    void shouldSubtractStock_whenStockAvailable() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();
        repo.setStockAvailable(true);
        inject(service, "strategyRepository", repo);

        Boolean result = service.subtractionAwardStock(1001L, 101);

        assertThat(result).isTrue();
    }

    @Test
    void shouldNotSubtractStock_whenStockNotAvailable() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();
        repo.setStockAvailable(false);
        inject(service, "strategyRepository", repo);

        Boolean result = service.subtractionAwardStock(1001L, 101);

        assertThat(result).isFalse();
    }

    @Test
    void shouldGetRandomAwardWithRuleWeight_whenRuleWeightValueProvided() {
        StrategyDispatch service = new StrategyDispatch();
        MockStrategyRepository repo = new MockStrategyRepository();

        Map<String, Integer> searchRateTable = new HashMap<>();
        searchRateTable.put("0", 301);
        searchRateTable.put("1", 302);
        repo.storeStrategyAwardSearchRateTable("1001_gold", 2, searchRateTable);

        inject(service, "strategyRepository", repo);

        Integer awardId = service.getRandomAwardId(1001L, "gold");

        assertThat(awardId).isNotNull();
        assertThat(awardId).isIn(301, 302);
    }

    static class MockStrategyRepository implements IStrategyRepository {
        private final Map<String, Map<String, Integer>> rateTables = new HashMap<>();
        private final Map<String, Integer> rateRanges = new HashMap<>();
        private boolean stockAvailable = true;

        void setStockAvailable(boolean stockAvailable) {
            this.stockAvailable = stockAvailable;
        }

        @Override
        public void storeStrategyAwardSearchRateTable(String key, Integer rateRange, Map<String, Integer> map) {
            rateTables.put(key, map);
            rateRanges.put(key, rateRange);
        }

        @Override
        public Map<String, Integer> getMap(String key) {
            return rateTables.get(key);
        }

        @Override
        public Integer getStrategyAwardAssemble(String key, Integer rateKey) {
            Map<String, Integer> table = rateTables.get(key);
            if (table == null) return null;
            return table.get(String.valueOf(rateKey));
        }

        @Override
        public int getRateRange(Long strategyId) {
            return rateRanges.getOrDefault(String.valueOf(strategyId), 0);
        }

        @Override
        public java.util.List<cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity> queryStrategyAwardList(Long strategyId) {
            return java.util.Collections.emptyList();
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.entity.StrategyEntity queryStrategyEntityByStrategyId(Long strategyId) {
            return null;
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.entity.StrategyRuleEntity queryStrategyRule(Long strategyId, String ruleModel) {
            return null;
        }

        @Override
        public String queryStrategyRuleValue(Long strategyId, String ruleModel) {
            return null;
        }

        @Override
        public String queryStrategyRuleValue(Long strategyId, Integer awardId, String ruleModel) {
            return null;
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardRuleModelVO queryStrategyAwardRuleModelVO(Long strategyId, Integer awardId) {
            return null;
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO queryRuleTreeVOByTreeId(String treeId) {
            return null;
        }

        @Override
        public void cacheStrategyAwardCount(String cacheKey, Integer awardCount) {
        }

        @Override
        public Boolean subtractionAwardStock(String cacheKey) {
            return stockAvailable;
        }

        @Override
        public Boolean subtractionAwardStock(String cacheKey, java.util.Date endDateTime) {
            return stockAvailable;
        }

        @Override
        public void awardStockConsumeSendQueue(cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO vo) {
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO takeQueueValue() {
            return null;
        }

        @Override
        public void updateStrategyAwardStock(Long strategyId, Integer awardId) {
        }

        @Override
        public cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity queryStrategyAwardEntity(Long strategyId, Integer awardId) {
            return null;
        }

        @Override
        public Long queryStrategyIdByActivityId(Long activityId) {
            return null;
        }

        @Override
        public Integer queryTodayUserRaffleCount(String userId, Long strategyId) {
            return 0;
        }

        @Override
        public java.util.Map<String, Integer> queryAwardRuleLockCount(String[] treeIds) {
            return new HashMap<>();
        }

        @Override
        public java.util.List<cn.bugstack.lottery.domain.strategy.model.valobj.RuleWeightVO> queryAwardRuleWeight(Long strategyId) {
            return java.util.Collections.emptyList();
        }
    }
}
