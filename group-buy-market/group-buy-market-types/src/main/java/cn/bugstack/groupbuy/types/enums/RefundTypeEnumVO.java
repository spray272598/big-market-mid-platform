package cn.bugstack.groupbuy.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 退单类型枚举
 * <p>
 * 根据拼团组队状态 + 交易订单状态组合判定退单策略：
 * - 未支付 + 拼单中 -> UNPAID_UNLOCK
 * - 已支付 + 拼单中 -> PAID_UNFORMED
 * - 已支付 + 已成团（含完成含退单）-> PAID_FORMED
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RefundTypeEnumVO {

    UNPAID_UNLOCK("UNPAID_UNLOCK", "未支付，未成团"),
    PAID_UNFORMED("PAID_UNFORMED", "已支付，未成团"),
    PAID_FORMED("PAID_FORMED", "已支付，已成团"),
    ;

    private String code;
    private String info;

    /**
     * 根据拼团状态 + 交易订单状态选择退单策略
     */
    public static RefundTypeEnumVO getRefundStrategy(GroupBuyOrderEnumVO groupBuyOrderEnumVO,
                                                     TradeOrderStatusEnumVO tradeOrderStatusEnumVO) {
        // 未支付，未成团
        if (GroupBuyOrderEnumVO.PROGRESS.equals(groupBuyOrderEnumVO)
                && TradeOrderStatusEnumVO.CREATE.equals(tradeOrderStatusEnumVO)) {
            return UNPAID_UNLOCK;
        }
        // 已支付，未成团
        if (GroupBuyOrderEnumVO.PROGRESS.equals(groupBuyOrderEnumVO)
                && TradeOrderStatusEnumVO.COMPLETE.equals(tradeOrderStatusEnumVO)) {
            return PAID_UNFORMED;
        }
        // 已支付，已成团（完成或完成含退单，均按已成团处理）
        if ((GroupBuyOrderEnumVO.COMPLETE.equals(groupBuyOrderEnumVO)
                || GroupBuyOrderEnumVO.COMPLETE_FAIL.equals(groupBuyOrderEnumVO))
                && TradeOrderStatusEnumVO.COMPLETE.equals(tradeOrderStatusEnumVO)) {
            return PAID_FORMED;
        }
        throw new RuntimeException("不支持的退款状态组合: groupBuyOrderStatus="
                + groupBuyOrderEnumVO + ", tradeOrderStatus=" + tradeOrderStatusEnumVO);
    }

}
