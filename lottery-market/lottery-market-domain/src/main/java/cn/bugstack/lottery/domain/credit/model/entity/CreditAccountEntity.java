package cn.bugstack.lottery.domain.credit.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditAccountEntity {

    private String userId;
    private Integer totalAmount;
    private Integer availableAmount;
    private Integer frozenAmount;

}