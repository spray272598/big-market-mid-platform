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
public class RaffleActivityStage {

    private Long id;
    private String channel;
    private String source;
    private Long activityId;
    private Integer state;
    private Date createTime;
    private Date updateTime;

}