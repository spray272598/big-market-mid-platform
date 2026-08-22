package cn.bugstack.lottery.domain.credit.service;

import cn.bugstack.lottery.domain.credit.model.entity.CreditAccountEntity;
import cn.bugstack.lottery.domain.credit.model.entity.TradeEntity;

public interface ICreditAdjustService {

    void createUserCreditAccount(String userId);

    void adjustUserCreditAmount(TradeEntity tradeEntity);

    CreditAccountEntity queryUserCreditAccount(String userId);

}