package cn.bugstack.groupbuy.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 拼团营销试算结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyMarketConfigResponseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private String goodsId;
    /** 商品名称 */
    private String goodsName;
    /** 商品原价 */
    private BigDecimal originalPrice;
    /** 活动ID */
    private Long activityId;
    /** 活动名称 */
    private String activityName;
    /** 拼团目标人数 */
    private Integer target;
    /** 拼团有效时长（分钟） */
    private Integer validTime;
    /** 折扣金额 */
    private BigDecimal deductionPrice;
    /** 应付价 */
    private BigDecimal payPrice;

}
