package cn.bugstack.groupbuy.domain.activity.service;

import cn.bugstack.groupbuy.domain.activity.model.entity.MarketProductEntity;
import cn.bugstack.groupbuy.domain.activity.model.entity.TrialBalanceEntity;

/**
 * 营销首页试算服务（拼团）
 */
public interface IIndexGroupBuyMarketService {

    /**
     * 试算：根据来源/渠道/商品，查询拼团活动并计算折扣后应付价
     */
    TrialBalanceEntity queryGroupBuyMarketConfig(MarketProductEntity marketProductEntity);

}
