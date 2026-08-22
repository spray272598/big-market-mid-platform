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
public class RaffleActivityOrder {

    private Long id;
    private String userId;
    private Long activityId;
    private Long strategyId;
    private String orderId;
    private Date orderTime;
    private Integer state;
    private Date endDateTime;
    private Date createTime;
    private Date updateTime;

}