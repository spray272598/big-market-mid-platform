package cn.bugstack.lottery.infrastructure.adapter.repository;

import cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyRuleEntity;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleWeightVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardRuleModelVO;
import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO;
import cn.bugstack.lottery.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.lottery.infrastructure.dao.*;
import cn.bugstack.lottery.infrastructure.dao.po.*;
import cn.bugstack.lottery.infrastructure.redis.IRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Repository
public class StrategyRepository implements IStrategyRepository {

    @Resource
    private IStrategyDao strategyDao;
    @Resource
    private IStrategyAwardDao strategyAwardDao;
    @Resource
    private IStrategyRuleDao strategyRuleDao;
    @Resource
    private IRuleTreeDao ruleTreeDao;
    @Resource
    private IRuleTreeNodeDao ruleTreeNodeDao;
    @Resource
    private IRuleTreeNodeLineDao ruleTreeNodeLineDao;
    @Resource
    private IRaffleActivityDao raffleActivityDao;
    @Resource
    private IRedisService redisService;

    private final Map<String, Map<String, Integer>> rateTableCache = new ConcurrentHashMap<>();
    private final Map<String, Integer> rateRangeCache = new ConcurrentHashMap<>();

    @Override
    public List<StrategyAwardEntity> queryStrategyAwardList(Long strategyId) {
        List<StrategyAward> pos = strategyAwardDao.queryStrategyAwardList(strategyId);
        List<StrategyAwardEntity> result = new ArrayList<>();
        for (StrategyAward po : pos) {
            result.add(StrategyAwardEntity.builder()
                    .strategyId(po.getStrategyId())
                    .awardId(po.getAwardId())
                    .awardTitle(po.getAwardTitle())
                    .awardSubtitle(po.getAwardSubtitle())
                    .awardRate(po.getAwardRate())
                    .awardCount(po.getAwardCount())
                    .awardCountSurplus(po.getAwardSurplusCount())
                    .sort(po.getSort())
                    .ruleModels(po.getRuleModels())
                    .build());
        }
        return result;
    }

    @Override
    public StrategyEntity queryStrategyEntityByStrategyId(Long strategyId) {
        Strategy po = strategyDao.queryStrategyEntityByStrategyId(strategyId);
        if (po == null) return null;
        return StrategyEntity.builder()
                .strategyId(po.getStrategyId())
                .strategyName(po.getStrategyName())
                .strategyDesc(po.getStrategyDesc())
                .ruleModels(po.getStrategyName())
                .build();
    }

    @Override
    public StrategyRuleEntity queryStrategyRule(Long strategyId, String ruleModel) {
        StrategyRule po = strategyRuleDao.queryStrategyRule(strategyId, ruleModel);
        if (po == null) return null;
        return StrategyRuleEntity.builder()
                .strategyId(po.getStrategyId())
                .awardId(po.getAwardId())
                .ruleType(po.getRuleType())
                .ruleModel(po.getRuleModel())
                .ruleValue(po.getRuleValue())
                .ruleDesc(po.getRuleDesc())
                .build();
    }

    @Override
    public String queryStrategyRuleValue(Long strategyId, String ruleModel) {
        return strategyRuleDao.queryStrategyRuleValue(strategyId, ruleModel);
    }

    @Override
    public String queryStrategyRuleValue(Long strategyId, Integer awardId, String ruleModel) {
        return strategyRuleDao.queryStrategyRuleValueForAward(strategyId, awardId, ruleModel);
    }

    @Override
    public StrategyAwardRuleModelVO queryStrategyAwardRuleModelVO(Long strategyId, Integer awardId) {
        StrategyAward po = strategyAwardDao.queryStrategyAwardEntity(strategyId, awardId);
        if (po == null || po.getRuleModels() == null) return null;
        return StrategyAwardRuleModelVO.builder().ruleModels(po.getRuleModels()).build();
    }

    @Override
    public RuleTreeVO queryRuleTreeVOByTreeId(String treeId) {
        RuleTree treePo = ruleTreeDao.queryRuleTreeByTreeId(treeId);
        if (treePo == null) return null;
        List<RuleTreeNode> nodePos = ruleTreeNodeDao.queryRuleTreeNodeListByTreeId(treeId);
        List<cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO> nodeList = new ArrayList<>();
        for (RuleTreeNode nodePo : nodePos) {
            nodeList.add(cn.bugstack.lottery.domain.strategy.model.valobj.RuleTreeNodeVO.builder()
                    .treeId(nodePo.getTreeId())
                    .ruleId(nodePo.getRuleId())
                    .ruleType(nodePo.getRuleType())
                    .ruleValue(nodePo.getRuleValue())
                    .nodeType(nodePo.getNodeType())
                    .build());
        }
        return RuleTreeVO.builder()
                .treeId(treePo.getTreeId())
                .treeName(treePo.getTreeName())
                .treeDesc("")
                .treeRootRuleNode(treePo.getTreeRootNodeId())
                .treeNodeList(nodeList)
                .build();
    }

    @Override
    public void cacheStrategyAwardCount(String cacheKey, Integer awardCount) {
        redisService.setNx(cacheKey, awardCount, 365, TimeUnit.DAYS);
    }

    @Override
    public Boolean subtractionAwardStock(String cacheKey) {
        return redisService.incr(cacheKey) != null;
    }

    @Override
    public Boolean subtractionAwardStock(String cacheKey, Date endDateTime) {
        return redisService.incr(cacheKey) != null;
    }

    @Override
    public void awardStockConsumeSendQueue(StrategyAwardStockKeyVO vo) {
        String key = "lottery_strategy_award_stock_queue_key";
        redisService.pushList(key, vo);
    }

    @Override
    public StrategyAwardStockKeyVO takeQueueValue() {
        String key = "lottery_strategy_award_stock_queue_key";
        return null;
    }

    @Override
    public void updateStrategyAwardStock(Long strategyId, Integer awardId) {
        StrategyAward po = strategyAwardDao.queryStrategyAwardEntity(strategyId, awardId);
        if (po != null) {
            po.setAwardSurplusCount(po.getAwardSurplusCount() - 1);
            strategyAwardDao.updateStrategyAwardStock(po);
        }
    }

    @Override
    public StrategyAwardEntity queryStrategyAwardEntity(Long strategyId, Integer awardId) {
        StrategyAward po = strategyAwardDao.queryStrategyAwardEntity(strategyId, awardId);
        if (po == null) return null;
        return StrategyAwardEntity.builder()
                .strategyId(po.getStrategyId())
                .awardId(po.getAwardId())
                .awardTitle(po.getAwardTitle())
                .awardSubtitle(po.getAwardSubtitle())
                .awardRate(po.getAwardRate())
                .awardCount(po.getAwardCount())
                .awardCountSurplus(po.getAwardSurplusCount())
                .sort(po.getSort())
                .ruleModels(po.getRuleModels())
                .build();
    }

    @Override
    public Long queryStrategyIdByActivityId(Long activityId) {
        return strategyDao.queryStrategyIdByActivityId(activityId);
    }

    @Override
    public Integer queryTodayUserRaffleCount(String userId, Long strategyId) {
        return 0;
    }

    @Override
    public Map<String, Integer> queryAwardRuleLockCount(String[] treeIds) {
        Map<String, Integer> result = new HashMap<>();
        if (treeIds == null) return result;
        for (String treeId : treeIds) {
            RuleTree treePo = ruleTreeDao.queryRuleTreeByTreeId(treeId);
            if (treePo != null) {
                result.put(treeId, 0);
            }
        }
        return result;
    }

    @Override
    public List<RuleWeightVO> queryAwardRuleWeight(Long strategyId) {
        List<StrategyRule> ruleList = strategyRuleDao.queryStrategyRuleList(strategyId);
        List<RuleWeightVO> result = new ArrayList<>();
        if (ruleList == null || ruleList.isEmpty()) return result;

        List<StrategyAward> awardList = strategyAwardDao.queryStrategyAwardList(strategyId);
        Map<Integer, String> awardTitleMap = new HashMap<>();
        for (StrategyAward award : awardList) {
            awardTitleMap.put(award.getAwardId(), award.getAwardTitle());
        }

        for (StrategyRule rule : ruleList) {
            if (!"rule_weight".equals(rule.getRuleModel())) continue;
            String ruleValue = rule.getRuleValue();
            if (ruleValue == null || ruleValue.isEmpty()) continue;

            String[] parts = ruleValue.split(",");
            List<Integer> awardIds = new ArrayList<>();
            List<RuleWeightVO.Award> awards = new ArrayList<>();
            for (String part : parts) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) continue;
                String[] kv = trimmed.split(":");
                if (kv.length >= 1) {
                    Integer awardId = Integer.parseInt(kv[0].trim());
                    awardIds.add(awardId);
                    awards.add(RuleWeightVO.Award.builder()
                            .awardId(awardId)
                            .awardTitle(awardTitleMap.getOrDefault(awardId, ""))
                            .build());
                }
            }

            result.add(RuleWeightVO.builder()
                    .ruleValue(ruleValue)
                    .weight(rule.getAwardId() != null ? rule.getAwardId() : 0)
                    .awardIds(awardIds)
                    .awardList(awards)
                    .build());
        }
        return result;
    }

    @Override
    public void storeStrategyAwardSearchRateTable(String key, Integer rateRange, Map<String, Integer> map) {
        rateTableCache.put(key, map);
        rateRangeCache.put(key, rateRange);
    }

    @Override
    public Map<String, Integer> getMap(String key) {
        return rateTableCache.get(key);
    }

    @Override
    public Integer getStrategyAwardAssemble(String key, Integer rateKey) {
        Map<String, Integer> map = rateTableCache.get(key);
        if (map == null) return null;
        return map.get(String.valueOf(rateKey));
    }

    @Override
    public int getRateRange(Long strategyId) {
        return getRateRange(String.valueOf(strategyId));
    }

    public int getRateRange(String key) {
        Integer range = rateRangeCache.get(key);
        return range != null ? range : 0;
    }

}