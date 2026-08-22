package cn.bugstack.groupbuy.domain.trade.model.aggregate;

import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.valobj.GroupBuyProgressVO;
import cn.bugstack.groupbuy.types.enums.GroupBuyOrderEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拼团退单聚合
 * <p>
 * 退单仓储方法接收该聚合，由退单服务按退单类型组装后传入：
 * - tradeRefundOrderEntity: 退单订单实体
 * - groupBuyProgress: 锁单/完成量的变化值（如 -1）
 * - groupBuyOrderEnumVO: 已成团退单时使用，决定组队状态变更为 FAIL 或 COMPLETE_FAIL
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyRefundAggregate {

    /** 交易退单 */
    private TradeRefundOrderEntity tradeRefundOrderEntity;
    /** 退单进度（lockCount/completeCount 增量，如 -1） */
    private GroupBuyProgressVO groupBuyProgress;
    /** 拼团枚举（已成团退单时使用） */
    private GroupBuyOrderEnumVO groupBuyOrderEnumVO;

    public static GroupBuyRefundAggregate buildUnpaid2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity, Integer lockCount) {
        GroupBuyRefundAggregate aggregate = new GroupBuyRefundAggregate();
        aggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        aggregate.setGroupBuyProgress(GroupBuyProgressVO.builder().lockCount(lockCount).build());
        return aggregate;
    }

    public static GroupBuyRefundAggregate buildPaid2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity,
                                                                    Integer lockCount,
                                                                    Integer completeCount) {
        GroupBuyRefundAggregate aggregate = new GroupBuyRefundAggregate();
        aggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        aggregate.setGroupBuyProgress(GroupBuyProgressVO.builder()
                .lockCount(lockCount)
                .completeCount(completeCount)
                .build());
        return aggregate;
    }

    public static GroupBuyRefundAggregate buildPaidTeam2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity,
                                                                        Integer lockCount,
                                                                        Integer completeCount,
                                                                        GroupBuyOrderEnumVO groupBuyOrderEnumVO) {
        GroupBuyRefundAggregate aggregate = new GroupBuyRefundAggregate();
        aggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        aggregate.setGroupBuyProgress(GroupBuyProgressVO.builder()
                .lockCount(lockCount)
                .completeCount(completeCount)
                .build());
        aggregate.setGroupBuyOrderEnumVO(groupBuyOrderEnumVO);
        return aggregate;
    }

}
