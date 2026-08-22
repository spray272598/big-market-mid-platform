package cn.bugstack.groupbuy.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 拼团营销锁单请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LockMarketPayOrderRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private String userId;
    /** 拼单组队ID（可为空，为空则开新团） */
    private String teamId;
    /** 活动ID */
    private Long activityId;
    /** 商品ID */
    private String goodsId;
    /** 渠道 */
    private String source;
    /** 来源 */
    private String channel;
    /** 外部交易单号 */
    private String outTradeNo;
    /** 回调配置 */
    private NotifyConfigVO notifyConfigVO;

    /** 回调配置 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotifyConfigVO implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 回调方式：HTTP、MQ */
        private String notifyType;
        /** 回调消息（MQ 方式） */
        private String notifyMQ;
        /** 回调地址（HTTP 方式） */
        private String notifyUrl;
    }

}
