package cn.bugstack.lottery.domain.credit.model.aggregate;

import cn.bugstack.lottery.domain.credit.model.entity.CreditAccountEntity;
import cn.bugstack.lottery.domain.credit.model.entity.TradeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeAggregate {

    private CreditAccountEntity creditAccountEntity;
    private TradeEntity tradeEntity;

}