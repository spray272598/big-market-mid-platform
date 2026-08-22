package cn.bugstack.lottery.domain.credit.adapter.repository;

import cn.bugstack.lottery.domain.credit.model.entity.CreditAccountEntity;
import cn.bugstack.lottery.domain.credit.model.entity.CreditOrderEntity;

public interface ICreditRepository {

    CreditAccountEntity queryUserCreditAccount(String userId);

    void saveUserCreditAccount(CreditAccountEntity entity);

    void saveCreditOrder(CreditOrderEntity entity);

}