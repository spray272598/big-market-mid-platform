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
public class RaffleActivity {

    private Long id;
    private Long activityId;
    private String activityName;
    private String activityDesc;
    private Long strategyId;
    private Integer takeLimitCount;
    private Integer state;
    private Date startTime;
    private Date endTime;
    private Date createTime;
    private Date updateTime;

}