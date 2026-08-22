package cn.bugstack.groupbuy.trigger.job;

import cn.bugstack.groupbuy.domain.activity.model.entity.UserGroupBuyOrderDetailEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.bugstack.groupbuy.domain.trade.service.ITradeRefundOrderService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 超时未支付订单退单定时任务
 * <p>
 * 每分钟扫描一次：查询状态为0（初始锁定）且当前时间已超过活动结束时间的订单，
 * 通过 Redisson 分布式锁防止多实例重复执行，逐条发起退单（unpaid2Refund）。
 */
@Slf4j
@Service
public class TimeoutRefundJob {

    @Resource
    private ITradeRefundOrderService tradeRefundOrderService;

    @Resource
    private RedissonClient redissonClient;

    @Scheduled(cron = "0 */1 * * * ?")
    public void exec() {
        RLock lock = redissonClient.getLock("group_buy_market_timeout_refund_job_exec");
        try {
            // waitTime=3s, leaseTime=60s（一次扫描退单上限10条，60秒足够）
            boolean isLocked = lock.tryLock(3, 60, TimeUnit.SECONDS);
            if (!isLocked) {
                log.info("超时退单定时任务，获取锁失败，跳过本次执行");
                return;
            }

            log.info("超时退单定时任务开始执行");

            // 1. 查询超时未支付订单
            List<UserGroupBuyOrderDetailEntity> timeoutOrderList = tradeRefundOrderService.queryTimeoutUnpaidOrderList();
            if (null == timeoutOrderList || timeoutOrderList.isEmpty()) {
                log.info("超时退单定时任务，未发现超时未支付订单");
                return;
            }

            log.info("超时退单定时任务，发现超时未支付订单数量：{}", timeoutOrderList.size());

            int successCount = 0;
            int failCount = 0;

            // 2. 逐条发起退单
            for (UserGroupBuyOrderDetailEntity orderDetail : timeoutOrderList) {
                try {
                    TradeRefundOrderEntity refundOrderEntity = TradeRefundOrderEntity.builder()
                            .userId(orderDetail.getUserId())
                            .teamId(orderDetail.getTeamId())
                            .activityId(orderDetail.getActivityId())
                            .outTradeNo(orderDetail.getOutTradeNo())
                            .build();
                    tradeRefundOrderService.refundOrder(refundOrderEntity);
                    successCount++;
                    log.info("超时订单退单成功 userId:{} outTradeNo:{}",
                            orderDetail.getUserId(), orderDetail.getOutTradeNo());
                } catch (Exception e) {
                    failCount++;
                    log.error("超时订单退单失败 userId:{} outTradeNo:{}",
                            orderDetail.getUserId(), orderDetail.getOutTradeNo(), e);
                }
            }

            log.info("超时退单定时任务执行完成，成功：{}，失败：{}", successCount, failCount);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("超时退单定时任务执行异常(线程中断)", e);
        } catch (Exception e) {
            log.error("超时退单定时任务执行异常", e);
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

}
