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
public class RaffleActivityAccount {

    private Long id;
    private Long activityId;
    private String userId;
    private Integer totalCount;
    private Integer totalQuota;
    private Integer monthCount;
    private Integer monthQuota;
    private Integer dayCount;
    private Integer dayQuota;
    private Date createTime;
    private Date updateTime;

}