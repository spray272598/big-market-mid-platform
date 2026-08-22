package cn.bugstack.lottery.api;

import cn.bugstack.lottery.api.dto.*;
import cn.bugstack.types.response.Response;

public interface IRaffleActivityService {

    Response<ActivityDrawResponseDTO> draw(ActivityDrawRequestDTO request);

    Response<UserActivityAccountResponseDTO> queryUserActivityAccount(UserActivityAccountRequestDTO request);

}