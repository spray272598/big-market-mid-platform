package cn.bugstack.lottery.domain.strategy.service;

import cn.bugstack.lottery.domain.strategy.model.entity.RaffleAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.RaffleFactorEntity;

public interface IRaffleStrategy {

    RaffleAwardEntity performRaffle(RaffleFactorEntity raffleFactorEntity);

}