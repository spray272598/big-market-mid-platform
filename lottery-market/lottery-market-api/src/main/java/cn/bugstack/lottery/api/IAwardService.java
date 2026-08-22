package cn.bugstack.lottery.api;

import cn.bugstack.types.response.Response;

public interface IAwardService {

    Response<String> grantAward(String userId, Long strategyId, Integer awardId, String orderId);

}