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
public class RaffleActivityCount {

    private Long id;
    private Long activityId;
    private Integer totalCount;
    private Integer totalSurplusCount;
    private Integer dayCount;
    private Integer daySurplusCount;
    private Integer monthCount;
    private Integer monthSurplusCount;
    private Date createTime;
    private Date updateTime;

}