package cn.bugstack.lottery.domain.credit.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditOrderEntity {

    private String userId;
    private String orderId;
    private String tradeType;
    private String tradeName;
    private Integer amount;
    private Integer state;

}