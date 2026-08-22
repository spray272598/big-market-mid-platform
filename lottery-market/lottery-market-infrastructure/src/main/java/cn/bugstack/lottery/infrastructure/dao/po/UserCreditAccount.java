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
public class UserCreditAccount {

    private Long id;
    private String userId;
    private Integer totalAmount;
    private Integer availableAmount;
    private Integer frozenAmount;
    private Date createTime;
    private Date updateTime;

}