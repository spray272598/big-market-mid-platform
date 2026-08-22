package cn.bugstack.lottery.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RaffleStrategyRequestDTO implements Serializable {

    private String userId;
    private Long strategyId;
    private String orderId;

}