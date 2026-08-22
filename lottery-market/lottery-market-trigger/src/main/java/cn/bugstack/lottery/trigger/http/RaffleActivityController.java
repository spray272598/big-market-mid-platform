package cn.bugstack.lottery.trigger.http;

import cn.bugstack.lottery.api.IRaffleActivityService;
import cn.bugstack.lottery.api.dto.ActivityDrawRequestDTO;
import cn.bugstack.lottery.api.dto.ActivityDrawResponseDTO;
import cn.bugstack.lottery.api.dto.UserActivityAccountRequestDTO;
import cn.bugstack.lottery.api.dto.UserActivityAccountResponseDTO;
import cn.bugstack.lottery.domain.activity.model.entity.UserRaffleOrderEntity;
import cn.bugstack.lottery.domain.activity.service.IRaffleActivityPartakeService;
import cn.bugstack.lottery.domain.award.service.IAwardService;
import cn.bugstack.lottery.domain.strategy.model.entity.RaffleAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.RaffleFactorEntity;
import cn.bugstack.lottery.domain.strategy.service.IRaffleStrategy;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import cn.bugstack.types.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/activity/")
public class RaffleActivityController implements IRaffleActivityService {

    @Resource
    private IRaffleActivityPartakeService raffleActivityPartakeService;
    @Resource
    private IRaffleStrategy raffleStrategy;
    @Resource
    private IAwardService awardService;

    @PostMapping("draw")
    @Override
    public Response<ActivityDrawResponseDTO> draw(@RequestBody ActivityDrawRequestDTO request) {
        try {
            log.info("活动抽奖开始 userId:{} activityId:{}", request.getUserId(), request.getActivityId());
            if (StringUtils.isBlank(request.getUserId()) || null == request.getActivityId()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), ResponseCode.ILLEGAL_PARAMETER.getInfo());
            }

            UserRaffleOrderEntity orderEntity = raffleActivityPartakeService.createOrder(request.getUserId(), request.getActivityId());
            log.info("活动抽奖，创建订单 userId:{} activityId:{} orderId:{}",
                    request.getUserId(), request.getActivityId(), orderEntity.getOrderId());

            RaffleAwardEntity raffleAwardEntity = raffleStrategy.performRaffle(RaffleFactorEntity.builder()
                    .userId(orderEntity.getUserId())
                    .strategyId(orderEntity.getStrategyId())
                    .endDateTime(orderEntity.getEndDateTime())
                    .build());

            awardService.grantAward(orderEntity.getUserId(), orderEntity.getStrategyId(),
                    raffleAwardEntity.getAwardId(), orderEntity.getOrderId());

            ActivityDrawResponseDTO responseDTO = ActivityDrawResponseDTO.builder()
                    .userId(orderEntity.getUserId())
                    .activityId(orderEntity.getActivityId())
                    .orderId(orderEntity.getOrderId())
                    .strategyId(orderEntity.getStrategyId())
                    .awardId(raffleAwardEntity.getAwardId())
                    .awardTitle(raffleAwardEntity.getAwardTitle())
                    .awardConfig(raffleAwardEntity.getAwardConfig())
                    .sort(raffleAwardEntity.getSort())
                    .build();

            return Response.success(responseDTO);
        } catch (AppException e) {
            log.error("活动抽奖失败 userId:{} activityId:{}", request.getUserId(), request.getActivityId(), e);
            return Response.error(e.getCode(), e.getInfo());
        } catch (Exception e) {
            log.error("活动抽奖失败 userId:{} activityId:{}", request.getUserId(), request.getActivityId(), e);
            return Response.error(ResponseCode.UN_ERROR);
        }
    }

    @GetMapping("account")
    @Override
    public Response<UserActivityAccountResponseDTO> queryUserActivityAccount(
            @RequestBody UserActivityAccountRequestDTO request) {
        try {
            if (StringUtils.isBlank(request.getUserId()) || null == request.getActivityId()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), ResponseCode.ILLEGAL_PARAMETER.getInfo());
            }
            UserActivityAccountResponseDTO responseDTO = UserActivityAccountResponseDTO.builder()
                    .totalCount(0)
                    .monthCount(0)
                    .dayCount(0)
                    .totalQuota(0)
                    .monthQuota(0)
                    .dayQuota(0)
                    .build();
            return Response.success(responseDTO);
        } catch (Exception e) {
            return Response.error(ResponseCode.UN_ERROR);
        }
    }

}