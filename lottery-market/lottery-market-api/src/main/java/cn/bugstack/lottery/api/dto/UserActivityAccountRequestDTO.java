package cn.bugstack.lottery.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserActivityAccountRequestDTO implements Serializable {

    private String userId;
    private Long activityId;

}