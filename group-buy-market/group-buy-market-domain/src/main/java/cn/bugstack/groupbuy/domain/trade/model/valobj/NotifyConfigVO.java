package cn.bugstack.groupbuy.domain.trade.model.valobj;

import cn.bugstack.groupbuy.types.enums.NotifyTypeEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 回调配置值对象
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyConfigVO {

    /** 回调方式；HTTP、MQ */
    private NotifyTypeEnumVO notifyType;
    /** 回调消息 */
    private String notifyMQ;
    /** 回调地址 */
    private String notifyUrl;

}
