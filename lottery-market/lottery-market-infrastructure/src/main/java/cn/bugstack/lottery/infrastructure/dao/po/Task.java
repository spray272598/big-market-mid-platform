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
public class Task {

    private Long id;
    private String userId;
    private String topicId;
    private String messageId;
    private Integer state;
    private Date createTime;
    private Date updateTime;

}