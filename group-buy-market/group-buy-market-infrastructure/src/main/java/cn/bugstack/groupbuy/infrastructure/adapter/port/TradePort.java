package cn.bugstack.groupbuy.infrastructure.adapter.port;

import cn.bugstack.groupbuy.domain.trade.adapter.port.ITradePort;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.infrastructure.gateway.GroupBuyNotifyService;
import cn.bugstack.groupbuy.types.enums.NotifyTaskHTTPEnumVO;
import cn.bugstack.groupbuy.types.enums.NotifyTypeEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 交易对外回调端口实现
 * <p>
 * 通过 Redisson 分布式锁对单个 notifyTask.uuid 抢占执行，避免多实例重复回调。
 * - HTTP 类型：notifyUrl 为空或“暂无”时直接返回 SUCCESS；否则调 GroupBuyNotifyService 发起 POST 回调
 * - MQ 类型：阶段③未接入 RabbitMQ 生产者，直接返回 SUCCESS 标记完成（避免任务无限重试）
 */
@Slf4j
@Service
public class TradePort implements ITradePort {

    @Resource
    private GroupBuyNotifyService groupBuyNotifyService;

    @Resource
    private RedissonClient redissonClient;

    @Override
    public String groupBuyNotify(NotifyTaskEntity notifyTask) throws Exception {
        RLock lock = redissonClient.getLock(notifyTask.lockKey());
        try {
            // waitTime=3s, leaseTime=0 表示启用 Redisson 看门狗自动续期
            if (lock.tryLock(3, 0, TimeUnit.SECONDS)) {
                try {
                    Integer notifyType = notifyTask.getNotifyType();
                    // HTTP 回调
                    if (NotifyTypeEnumVO.HTTP.getCode().equals(notifyType)) {
                        String notifyUrl = notifyTask.getNotifyUrl();
                        if (StringUtils.isBlank(notifyUrl) || "暂无".equals(notifyUrl)) {
                            return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
                        }
                        return groupBuyNotifyService.groupBuyNotify(notifyUrl, notifyTask.getParameterJson());
                    }
                    // MQ 回调：阶段③未接 MQ broker，直接返回成功（标记任务完成）
                    if (NotifyTypeEnumVO.MQ.getCode().equals(notifyType)) {
                        log.info("拼团回调 MQ 类型未接入 broker，标记为成功 teamId:{} uuid:{}",
                                notifyTask.getTeamId(), notifyTask.getUuid());
                        return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
                    }
                    // 未知类型，跳过
                    return NotifyTaskHTTPEnumVO.NULL.getCode();
                } finally {
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
            // 未抢到锁，返回 NULL 跳过本次（不更新数据库，等其他实例或下一轮处理）
            return NotifyTaskHTTPEnumVO.NULL.getCode();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return NotifyTaskHTTPEnumVO.NULL.getCode();
        }
    }

}
