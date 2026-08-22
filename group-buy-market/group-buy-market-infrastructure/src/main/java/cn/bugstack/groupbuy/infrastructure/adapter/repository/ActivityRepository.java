package cn.bugstack.groupbuy.infrastructure.adapter.repository;

import cn.bugstack.groupbuy.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.groupbuy.domain.activity.model.valobj.DiscountTypeEnum;
import cn.bugstack.groupbuy.domain.activity.model.valobj.GroupBuyActivityDiscountVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SCSkuActivityVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SkuVO;
import cn.bugstack.groupbuy.infrastructure.dao.ICrowdTagsDetailDao;
import cn.bugstack.groupbuy.infrastructure.dao.IGroupBuyActivityDao;
import cn.bugstack.groupbuy.infrastructure.dao.IGroupBuyDiscountDao;
import cn.bugstack.groupbuy.infrastructure.dao.ISCSkuActivityDao;
import cn.bugstack.groupbuy.infrastructure.dao.ISkuDao;
import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyActivity;
import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyDiscount;
import cn.bugstack.groupbuy.infrastructure.dao.po.SCSkuActivity;
import cn.bugstack.groupbuy.infrastructure.dao.po.Sku;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * 活动仓储适配器（infrastructure 对 domain port 的实现）
 * <p>
 * 阶段①试算闭环：直连 MySQL 查询，不引入缓存（后续阶段可叠加 Redisson 缓存）。
 */
@Repository
public class ActivityRepository implements IActivityRepository {

    @Resource
    private IGroupBuyActivityDao groupBuyActivityDao;
    @Resource
    private IGroupBuyDiscountDao groupBuyDiscountDao;
    @Resource
    private ISkuDao skuDao;
    @Resource
    private ISCSkuActivityDao skuActivityDao;
    @Resource
    private ICrowdTagsDetailDao crowdTagsDetailDao;

    @Override
    public GroupBuyActivityDiscountVO queryGroupBuyActivityDiscountVO(Long activityId) {
        // 1. 查活动
        GroupBuyActivity activity = groupBuyActivityDao.queryValidGroupBuyActivityByActivityId(activityId);
        if (activity == null) {
            return null;
        }

        // 2. 查折扣
        GroupBuyDiscount discount = groupBuyDiscountDao.queryGroupBuyDiscountByDiscountId(activity.getDiscountId());
        if (discount == null) {
            return null;
        }

        // 3. 组装折扣子对象
        GroupBuyActivityDiscountVO.GroupBuyDiscount groupBuyDiscount = GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountName(discount.getDiscountName())
                .discountDesc(discount.getDiscountDesc())
                .discountType(DiscountTypeEnum.get(discount.getDiscountType()))
                .marketPlan(discount.getMarketPlan())
                .marketExpr(discount.getMarketExpr())
                .tagId(discount.getTagId())
                .build();

        // 4. 组装活动+折扣值对象
        return GroupBuyActivityDiscountVO.builder()
                .activityId(activity.getActivityId())
                .activityName(activity.getActivityName())
                .source(null)
                .channel(null)
                .goodsId(null)
                .groupBuyDiscount(groupBuyDiscount)
                .groupType(activity.getGroupType())
                .takeLimitCount(activity.getTakeLimitCount())
                .target(activity.getTarget())
                .validTime(activity.getValidTime())
                .status(activity.getStatus())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .tagId(activity.getTagId())
                .tagScope(activity.getTagScope())
                .build();
    }

    @Override
    public SkuVO querySkuByGoodsId(String goodsId) {
        Sku sku = skuDao.querySkuByGoodsId(goodsId);
        if (sku == null) {
            return null;
        }
        return SkuVO.builder()
                .goodsId(sku.getGoodsId())
                .goodsName(sku.getGoodsName())
                .originalPrice(sku.getOriginalPrice())
                .build();
    }

    @Override
    public SCSkuActivityVO querySCSkuActivityBySCGoodsId(String source, String channel, String goodsId) {
        SCSkuActivity scSkuActivity = skuActivityDao.querySCSkuActivityBySCGoodsId(source, channel, goodsId);
        if (scSkuActivity == null) {
            return null;
        }
        return SCSkuActivityVO.builder()
                .source(scSkuActivity.getSource())
                .channel(scSkuActivity.getChannel())
                .activityId(scSkuActivity.getActivityId())
                .goodsId(scSkuActivity.getGoodsId())
                .build();
    }

    @Override
    public boolean isTagCrowdRange(String tagId, String userId) {
        if (tagId == null || tagId.isEmpty() || userId == null || userId.isEmpty()) {
            return true;
        }
        // 命中明细表即认为在标签范围内
        return crowdTagsDetailDao.countByTagIdAndUserId(tagId, userId) > 0;
    }

}
