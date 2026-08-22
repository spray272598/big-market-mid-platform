package cn.bugstack.groupbuy.trigger.http;

import cn.bugstack.groupbuy.api.dto.GroupBuyMarketConfigResponseDTO;
import cn.bugstack.groupbuy.api.dto.MarketProductRequestDTO;
import cn.bugstack.groupbuy.domain.activity.model.entity.MarketProductEntity;
import cn.bugstack.groupbuy.domain.activity.model.entity.TrialBalanceEntity;
import cn.bugstack.groupbuy.domain.activity.service.IIndexGroupBuyMarketService;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 营销首页服务（拼团试算）
 */
@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/gbm/index/")
public class MarketIndexController {

    @Resource
    private IIndexGroupBuyMarketService indexGroupBuyMarketService;

    @PostMapping(value = "query_group_buy_market_config")
    public Response<GroupBuyMarketConfigResponseDTO> queryGroupBuyMarketConfig(@RequestBody MarketProductRequestDTO requestDTO) {
        try {
            log.info("查询拼团营销配置开始 userId:{} goodsId:{}", requestDTO.getUserId(), requestDTO.getGoodsId());

            if (StringUtils.isBlank(requestDTO.getUserId())
                    || StringUtils.isBlank(requestDTO.getSource())
                    || StringUtils.isBlank(requestDTO.getChannel())
                    || StringUtils.isBlank(requestDTO.getGoodsId())) {
                return Response.<GroupBuyMarketConfigResponseDTO>error(ResponseCode.ILLEGAL_PARAMETER);
            }

            // 1. 营销优惠试算
            TrialBalanceEntity trialBalanceEntity = indexGroupBuyMarketService.queryGroupBuyMarketConfig(MarketProductEntity.builder()
                    .userId(requestDTO.getUserId())
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .goodsId(requestDTO.getGoodsId())
                    .build());

            if (trialBalanceEntity == null) {
                return Response.<GroupBuyMarketConfigResponseDTO>error(ResponseCode.UN_ERROR, "商品不存在或活动配置缺失");
            }

            GroupBuyMarketConfigResponseDTO responseDTO = GroupBuyMarketConfigResponseDTO.builder()
                    .goodsId(trialBalanceEntity.getGoodsId())
                    .goodsName(trialBalanceEntity.getGoodsName())
                    .originalPrice(trialBalanceEntity.getOriginalPrice())
                    .activityId(trialBalanceEntity.getActivityId())
                    .activityName(trialBalanceEntity.getActivityName())
                    .target(trialBalanceEntity.getTarget())
                    .validTime(trialBalanceEntity.getValidTime())
                    .deductionPrice(trialBalanceEntity.getDeductionPrice() == null ? BigDecimal.ZERO : trialBalanceEntity.getDeductionPrice())
                    .payPrice(trialBalanceEntity.getPayPrice())
                    .build();

            log.info("查询拼团营销配置完成 userId:{} goodsId:{}", requestDTO.getUserId(), requestDTO.getGoodsId());

            return Response.success(responseDTO);
        } catch (Exception e) {
            log.error("查询拼团营销配置失败 userId:{} goodsId:{}", requestDTO.getUserId(), requestDTO.getGoodsId(), e);
            return Response.<GroupBuyMarketConfigResponseDTO>error(ResponseCode.UN_ERROR);
        }
    }

}
