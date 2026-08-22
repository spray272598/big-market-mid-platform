package cn.bugstack.lottery.trigger.job;

import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO;
import cn.bugstack.lottery.domain.strategy.service.IRaffleStock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class UpdateAwardStockJob {

    @Resource
    private IRaffleStock raffleStock;

    @Scheduled(fixedDelay = 3000)
    public void updateAwardStock() {
        try {
            StrategyAwardStockKeyVO takeQueueValue = raffleStock.takeQueueValue();
            if (takeQueueValue == null) {
                return;
            }
            log.info("定时任务，更新奖品消耗库存 strategyId:{} awardId:{}",
                    takeQueueValue.getStrategyId(), takeQueueValue.getAwardId());
            raffleStock.updateStrategyAwardStock(takeQueueValue.getStrategyId(), takeQueueValue.getAwardId());
        } catch (Exception e) {
            log.error("定时任务，更新奖品消耗库存失败", e);
        }
    }

}