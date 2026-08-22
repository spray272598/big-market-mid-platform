package cn.bugstack.lottery.api;

import cn.bugstack.lottery.api.dto.*;
import cn.bugstack.types.response.Response;

public interface IRaffleStrategyService {

    Response<RaffleStrategyResponseDTO> raffle(RaffleStrategyRequestDTO request);

    Response<RaffleAwardListResponseDTO> queryRaffleAwardList(RaffleAwardListRequestDTO request);

    Response<RaffleStrategyRuleWeightResponseDTO> queryRaffleStrategyRuleWeight(RaffleStrategyRuleWeightRequestDTO request);

}