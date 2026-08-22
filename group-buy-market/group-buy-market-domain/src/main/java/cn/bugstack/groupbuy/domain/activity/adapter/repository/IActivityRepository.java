package cn.bugstack.groupbuy.domain.activity.adapter.repository;

import cn.bugstack.groupbuy.domain.activity.model.valobj.GroupBuyActivityDiscountVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SCSkuActivityVO;
import cn.bugstack.groupbuy.domain.activity.model.valobj.SkuVO;

/**
 * 活动仓储（domain -> infrastructure 的端口）
 */
public interface IActivityRepository {

    /** 按 activityId 查询活动 + 折扣配置 */
    GroupBuyActivityDiscountVO queryGroupBuyActivityDiscountVO(Long activityId);

    /** 按 goodsId 查询商品 SKU */
    SkuVO querySkuByGoodsId(String goodsId);

    /** 按 source/channel/goodsId 查询渠道-商品-活动映射 */
    SCSkuActivityVO querySCSkuActivityBySCGoodsId(String source, String channel, String goodsId);

    /** 判断用户是否在人群标签范围内（tag 优惠限定） */
    boolean isTagCrowdRange(String tagId, String userId);

}
