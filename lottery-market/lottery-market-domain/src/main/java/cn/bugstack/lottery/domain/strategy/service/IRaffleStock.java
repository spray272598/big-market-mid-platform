package cn.bugstack.lottery.domain.strategy.service;

import cn.bugstack.lottery.domain.strategy.model.valobj.StrategyAwardStockKeyVO;

public interface IRaffleStock {

    StrategyAwardStockKeyVO takeQueueValue();

    void updateStrategyAwardStock(Long strategyId, Integer awardId);

}