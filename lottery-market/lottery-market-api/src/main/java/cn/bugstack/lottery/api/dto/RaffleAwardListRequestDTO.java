package cn.bugstack.lottery.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RaffleAwardListRequestDTO implements Serializable {

    private Long strategyId;

}