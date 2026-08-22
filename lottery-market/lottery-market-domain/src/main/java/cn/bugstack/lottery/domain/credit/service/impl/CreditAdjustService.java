package cn.bugstack.lottery.domain.credit.service.impl;

import cn.bugstack.lottery.domain.credit.adapter.repository.ICreditRepository;
import cn.bugstack.lottery.domain.credit.model.entity.CreditAccountEntity;
import cn.bugstack.lottery.domain.credit.model.entity.CreditOrderEntity;
import cn.bugstack.lottery.domain.credit.model.entity.TradeEntity;
import cn.bugstack.lottery.domain.credit.service.ICreditAdjustService;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;

@Slf4j
@Service
public class CreditAdjustService implements ICreditAdjustService {

    @Resource
    private ICreditRepository creditRepository;

    @Override
    public void createUserCreditAccount(String userId) {
        CreditAccountEntity account = creditRepository.queryUserCreditAccount(userId);
        if (account != null) {
            return;
        }
        creditRepository.saveUserCreditAccount(CreditAccountEntity.builder()
                .userId(userId)
                .totalAmount(0)
                .availableAmount(0)
                .frozenAmount(0)
                .build());
    }

    @Override
    public void adjustUserCreditAmount(TradeEntity tradeEntity) {
        CreditAccountEntity account = creditRepository.queryUserCreditAccount(tradeEntity.getUserId());
        if (account == null) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "用户积分账户不存在");
        }

        int newAvailable = account.getAvailableAmount() + tradeEntity.getAmount();
        account.setAvailableAmount(newAvailable);
        account.setTotalAmount(account.getTotalAmount() + tradeEntity.getAmount());
        creditRepository.saveUserCreditAccount(account);

        creditRepository.saveCreditOrder(CreditOrderEntity.builder()
                .userId(tradeEntity.getUserId())
                .orderId(UUID.randomUUID().toString())
                .tradeType(tradeEntity.getTradeType())
                .tradeName(tradeEntity.getTradeName())
                .amount(tradeEntity.getAmount())
                .state(1)
                .build());
    }

    @Override
    public CreditAccountEntity queryUserCreditAccount(String userId) {
        return creditRepository.queryUserCreditAccount(userId);
    }

}