package cn.bugstack.lottery.infrastructure.adapter.repository;

import cn.bugstack.lottery.domain.credit.adapter.repository.ICreditRepository;
import cn.bugstack.lottery.domain.credit.model.entity.CreditAccountEntity;
import cn.bugstack.lottery.domain.credit.model.entity.CreditOrderEntity;
import cn.bugstack.lottery.infrastructure.dao.IUserCreditAccountDao;
import cn.bugstack.lottery.infrastructure.dao.IUserCreditOrderDao;
import cn.bugstack.lottery.infrastructure.dao.po.UserCreditAccount;
import cn.bugstack.lottery.infrastructure.dao.po.UserCreditOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Slf4j
@Repository
public class CreditRepository implements ICreditRepository {

    @Resource
    private IUserCreditAccountDao userCreditAccountDao;
    @Resource
    private IUserCreditOrderDao userCreditOrderDao;

    @Override
    public CreditAccountEntity queryUserCreditAccount(String userId) {
        UserCreditAccount po = userCreditAccountDao.queryUserCreditAccount(userId);
        if (po == null) return null;
        return CreditAccountEntity.builder()
                .userId(po.getUserId())
                .totalAmount(po.getTotalAmount())
                .availableAmount(po.getAvailableAmount())
                .frozenAmount(po.getFrozenAmount())
                .build();
    }

    @Override
    public void saveUserCreditAccount(CreditAccountEntity entity) {
        UserCreditAccount po = UserCreditAccount.builder()
                .userId(entity.getUserId())
                .totalAmount(entity.getTotalAmount())
                .availableAmount(entity.getAvailableAmount())
                .frozenAmount(entity.getFrozenAmount())
                .build();
        UserCreditAccount existing = userCreditAccountDao.queryUserCreditAccount(entity.getUserId());
        if (existing == null) {
            userCreditAccountDao.insert(po);
        } else {
            po.setId(existing.getId());
            userCreditAccountDao.update(po);
        }
    }

    @Override
    public void saveCreditOrder(CreditOrderEntity entity) {
        UserCreditOrder po = UserCreditOrder.builder()
                .userId(entity.getUserId())
                .orderId(entity.getOrderId())
                .tradeType(entity.getTradeType())
                .tradeName(entity.getTradeName())
                .amount(entity.getAmount())
                .state(entity.getState())
                .build();
        userCreditOrderDao.insert(po);
    }

}