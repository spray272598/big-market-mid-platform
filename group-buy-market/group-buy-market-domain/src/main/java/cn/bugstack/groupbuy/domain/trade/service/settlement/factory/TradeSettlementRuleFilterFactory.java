package cn.bugstack.groupbuy.domain.trade.service.settlement.factory;

import cn.bugstack.groupbuy.domain.design.chain.BusinessLinkedList;
import cn.bugstack.groupbuy.domain.trade.model.entity.GroupBuyTeamEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.MarketPayOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.bugstack.groupbuy.domain.trade.service.settlement.filter.EndRuleFilter;
import cn.bugstack.groupbuy.domain.trade.service.settlement.filter.OutTradeNoRuleFilter;
import cn.bugstack.groupbuy.domain.trade.service.settlement.filter.SCRuleFilter;
import cn.bugstack.groupbuy.domain.trade.service.settlement.filter.SettableRuleFilter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * 交易结算规则过滤工厂（结算责任链装配）
 */
@Slf4j
@Service
public class TradeSettlementRuleFilterFactory {

    @Bean("tradeSettlementRuleFilter")
    public BusinessLinkedList<TradeSettlementRuleCommandEntity, DynamicContext, TradeSettlementRuleFilterBackEntity> tradeSettlementRuleFilter(
            SCRuleFilter scRuleFilter,
            OutTradeNoRuleFilter outTradeNoRuleFilter,
            SettableRuleFilter settableRuleFilter,
            EndRuleFilter endRuleFilter) {

        // 组装责任链：渠道黑名单 -> 外部单号 -> 可结算时间 -> 结束组装
        return new BusinessLinkedList<>("交易结算规则过滤链",
                scRuleFilter,
                outTradeNoRuleFilter,
                settableRuleFilter,
                endRuleFilter);
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DynamicContext {
        /** 订单营销实体对象 */
        private MarketPayOrderEntity marketPayOrderEntity;
        /** 拼团组队实体对象 */
        private GroupBuyTeamEntity groupBuyTeamEntity;
    }

}
