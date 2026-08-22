package cn.bugstack.lottery.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCreditOrder {

    private Long id;
    private String userId;
    private String orderId;
    private String tradeType;
    private String tradeName;
    private Integer amount;
    private Integer state;
    private Date createTime;
    private Date updateTime;

}