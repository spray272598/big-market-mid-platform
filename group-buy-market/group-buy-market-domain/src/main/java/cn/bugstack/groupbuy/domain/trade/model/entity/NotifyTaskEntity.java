package cn.bugstack.groupbuy.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回调任务实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyTaskEntity {

    /** 拼单组队ID */
    private String teamId;
    /** 回调类型（0 HTTP、1 MQ） */
    private Integer notifyType;
    /** 回调消息 */
    private String notifyMQ;
    /** 回调接口 */
    private String notifyUrl;
    /** 回调次数 */
    private Integer notifyCount;
    /** 参数对象 */
    private String parameterJson;
    /** 唯一标识 */
    private String uuid;

    /**
     * 回调任务分布式锁 key（按 uuid 维度加锁，避免多实例重复回调同一任务）
     */
    public String lockKey() {
        return "notify_job_lock_key_" + this.uuid;
    }

}
