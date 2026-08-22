package cn.bugstack.groupbuy.domain.activity.service;

import cn.bugstack.groupbuy.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.groupbuy.domain.activity.model.entity.MarketProductEntity;
import cn.bugstack.groupbuy.domain.activity.model.entity.TrialBalanceEntity;
import cn.bugstack.groupbuy.domain.activity.model.valobj.GroupBuyActivityDiscountVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SCSkuActivityVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SkuVO;
import cn.bugstack.groupbuy.domain.activity.service.discount.IDiscountCalculateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 营销首页试算服务实现
 * <p>
 * 流程：查渠道-商品-活动映射 → 查商品原价 → 查活动折扣配置 → 校验活动生效 → 按 marketPlan 选折扣策略计算应付价
 */
@Slf4j
@Service
public class IndexGroupBuyMarketServiceImpl implements IIndexGroupBuyMarketService {

    @Autowired
    private IActivityRepository repository;

    /** key = bean 名 = marketPlan（ZJ/MJ/N/ZK） */
    @Autowired
    private Map<String, IDiscountCalculateService> discountCalculateServiceMap;

    @Override
    public TrialBalanceEntity queryGroupBuyMarketConfig(MarketProductEntity marketProductEntity) {
        String userId = marketProductEntity.getUserId();
        String source = marketProductEntity.getSource();
        String channel = marketProductEntity.getChannel();
        String goodsId = marketProductEntity.getGoodsId();

        // 1. 查商品 SKU（原价 + 名称）
        SkuVO skuVO = repository.querySkuByGoodsId(goodsId);
        if (skuVO == null) {
            log.warn("试算失败，商品不存在 goodsId:{}", goodsId);
            return null;
        }
        BigDecimal originalPrice = skuVO.getOriginalPrice();

        // 2. 查渠道-商品-活动映射
        SCSkuActivityVO scSkuActivityVO = repository.querySCSkuActivityBySCGoodsId(source, channel, goodsId);
        if (scSkuActivityVO == null) {
            log.info("商品无拼团活动配置，按原价返回 goodsId:{}", goodsId);
            return TrialBalanceEntity.builder()
                    .goodsId(goodsId)
                    .goodsName(skuVO.getGoodsName())
                    .originalPrice(originalPrice)
                    .deductionPrice(BigDecimal.ZERO)
                    .payPrice(originalPrice)
                    .build();
        }

        // 3. 查活动 + 折扣配置
        GroupBuyActivityDiscountVO activityDiscountVO = repository.queryGroupBuyActivityDiscountVO(scSkuActivityVO.getActivityId());
        if (activityDiscountVO == null || activityDiscountVO.getGroupBuyDiscount() == null) {
            log.info("活动或折扣配置缺失 activityId:{}", scSkuActivityVO.getActivityId());
            return TrialBalanceEntity.builder()
                    .goodsId(goodsId)
                    .goodsName(skuVO.getGoodsName())
                    .originalPrice(originalPrice)
                    .deductionPrice(BigDecimal.ZERO)
                    .payPrice(originalPrice)
                    .build();
        }

        // 4. 校验活动生效与时间范围
        if (activityDiscountVO.getStatus() == null || activityDiscountVO.getStatus() != 1) {
            log.info("活动未生效 activityId:{} status:{}", scSkuActivityVO.getActivityId(), activityDiscountVO.getStatus());
            return TrialBalanceEntity.builder()
                    .goodsId(goodsId)
                    .goodsName(skuVO.getGoodsName())
                    .originalPrice(originalPrice)
                    .deductionPrice(BigDecimal.ZERO)
                    .payPrice(originalPrice)
                    .build();
        }
        Date now = new Date();
        if (activityDiscountVO.getStartTime() != null && now.before(activityDiscountVO.getStartTime())) {
            log.info("活动未开始 activityId:{}", scSkuActivityVO.getActivityId());
        }
        if (activityDiscountVO.getEndTime() != null && now.after(activityDiscountVO.getEndTime())) {
            log.info("活动已结束 activityId:{}", scSkuActivityVO.getActivityId());
        }

        // 5. 按 marketPlan 选折扣策略计算
        GroupBuyActivityDiscountVO.GroupBuyDiscount groupBuyDiscount = activityDiscountVO.getGroupBuyDiscount();
        String marketPlan = groupBuyDiscount.getMarketPlan();
        IDiscountCalculateService discountService = discountCalculateServiceMap.get(marketPlan);
        if (discountService == null) {
            log.warn("未知折扣计划 marketPlan:{}，按原价返回", marketPlan);
            return TrialBalanceEntity.builder()
                    .goodsId(goodsId)
                    .goodsName(skuVO.getGoodsName())
                    .originalPrice(originalPrice)
                    .activityId(activityDiscountVO.getActivityId())
                    .activityName(activityDiscountVO.getActivityName())
                    .target(activityDiscountVO.getTarget())
                    .validTime(activityDiscountVO.getValidTime())
                    .deductionPrice(BigDecimal.ZERO)
                    .payPrice(originalPrice)
                    .build();
        }
        BigDecimal payPrice = discountService.calculate(userId, originalPrice, groupBuyDiscount);
        BigDecimal deductionPrice = originalPrice.subtract(payPrice);

        return TrialBalanceEntity.builder()
                .goodsId(goodsId)
                .goodsName(skuVO.getGoodsName())
                .originalPrice(originalPrice)
                .activityId(activityDiscountVO.getActivityId())
                .activityName(activityDiscountVO.getActivityName())
                .target(activityDiscountVO.getTarget())
                .validTime(activityDiscountVO.getValidTime())
                .deductionPrice(deductionPrice)
                .payPrice(payPrice)
                .build();
    }

}
