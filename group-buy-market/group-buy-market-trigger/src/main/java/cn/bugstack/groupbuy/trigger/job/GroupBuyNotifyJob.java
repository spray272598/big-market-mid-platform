package cn.bugstack.groupbuy.trigger.job;

import cn.bugstack.groupbuy.domain.trade.service.ITradeTaskService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 拼团回调通知兜底定时任务
 * <p>
 * 每天凌晨执行一次，扫描未完成（status=0 初始 或 2 重试）的 notify_task，
 * 由 TradeTaskService.execNotifyJob 发起回调并更新状态。
 * <p>
 * 设计目的：异步触发回调失败时由该任务兜底重试，避免任务永久滞留。
 */
@Slf4j
@Service
public class GroupBuyNotifyJob {

    @Resource
    private ITradeTaskService tradeTaskService;

    @Resource
    private RedissonClient redissonClient;

    @Scheduled(cron = "0 0 0 * * ?")
    public void exec() {
        RLock lock = redissonClient.getLock("group_buy_market_notify_job_exec");
        try {
            // waitTime=3s, leaseTime=0 启用看门狗自动续期
            boolean isLocked = lock.tryLock(3, 0, TimeUnit.SECONDS);
            if (!isLocked) {
                log.info("回调通知定时任务，获取锁失败，跳过本次执行");
                return;
            }

            Map<String, Integer> result = tradeTaskService.execNotifyJob();
            log.info("回调通知定时任务执行完成 result:{}", result);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("回调通知定时任务执行异常(线程中断)", e);
        } catch (Exception e) {
            log.error("回调通知定时任务执行异常", e);
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

}
