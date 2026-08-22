package cn.bugstack.groupbuy.domain.trade.service;

import cn.bugstack.groupbuy.domain.trade.model.entity.TradePaySettlementEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradePaySuccessEntity;

/**
 * 拼团交易结算服务接口
 */
public interface ITradeSettlementOrderService {

    /**
     * 营销结算
     */
    TradePaySettlementEntity settlementMarketPayOrder(TradePaySuccessEntity tradePaySuccessEntity) throws Exception;

}
