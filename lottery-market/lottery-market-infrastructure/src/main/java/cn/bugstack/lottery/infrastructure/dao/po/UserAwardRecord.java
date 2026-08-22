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
public class UserAwardRecord {

    private Long id;
    private String userId;
    private Long strategyId;
    private Integer awardId;
    private String awardTitle;
    private String orderId;
    private Date awardTime;
    private Integer state;
    private Date createTime;
    private Date updateTime;

}