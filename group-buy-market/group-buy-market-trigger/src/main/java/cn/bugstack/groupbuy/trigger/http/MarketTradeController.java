package cn.bugstack.groupbuy.trigger.http;

import cn.bugstack.groupbuy.api.dto.LockMarketPayOrderRequestDTO;
import cn.bugstack.groupbuy.api.dto.LockMarketPayOrderResponseDTO;
import cn.bugstack.groupbuy.api.dto.RefundMarketPayOrderRequestDTO;
import cn.bugstack.groupbuy.api.dto.RefundMarketPayOrderResponseDTO;
import cn.bugstack.groupbuy.api.dto.SettlementMarketPayOrderRequestDTO;
import cn.bugstack.groupbuy.api.dto.SettlementMarketPayOrderResponseDTO;
import cn.bugstack.groupbuy.domain.activity.model.entity.MarketProductEntity;
import cn.bugstack.groupbuy.domain.activity.model.entity.TrialBalanceEntity;
import cn.bugstack.groupbuy.domain.activity.service.IIndexGroupBuyMarketService;
import cn.bugstack.groupbuy.domain.trade.model.entity.MarketPayOrderEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.PayActivityEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.PayDiscountEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradePaySettlementEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradePaySuccessEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.bugstack.groupbuy.domain.trade.model.entity.UserEntity;
import cn.bugstack.groupbuy.domain.trade.model.valobj.GroupBuyProgressVO;
import cn.bugstack.groupbuy.domain.trade.model.valobj.NotifyConfigVO;
import cn.bugstack.groupbuy.types.enums.NotifyTypeEnumVO;
import cn.bugstack.groupbuy.types.enums.TradeOrderStatusEnumVO;
import cn.bugstack.groupbuy.domain.trade.service.ITradeLockOrderService;
import cn.bugstack.groupbuy.domain.trade.service.ITradeRefundOrderService;
import cn.bugstack.groupbuy.domain.trade.service.ITradeSettlementOrderService;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import cn.bugstack.types.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 拼团营销交易服务（锁单 + 结算）
 */
@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/gbm/trade/")
public class MarketTradeController {

    @Resource
    private IIndexGroupBuyMarketService indexGroupBuyMarketService;
    @Resource
    private ITradeLockOrderService tradeLockOrderService;
    @Resource
    private ITradeSettlementOrderService tradeSettlementOrderService;
    @Resource
    private ITradeRefundOrderService tradeRefundOrderService;

    /**
     * 拼团营销锁单
     */
    @PostMapping(value = "lock_market_pay_order")
    public Response<LockMarketPayOrderResponseDTO> lockMarketPayOrder(@RequestBody LockMarketPayOrderRequestDTO requestDTO) {
        try {
            String userId = requestDTO.getUserId();
            String source = requestDTO.getSource();
            String channel = requestDTO.getChannel();
            String goodsId = requestDTO.getGoodsId();
            Long activityId = requestDTO.getActivityId();
            String outTradeNo = requestDTO.getOutTradeNo();
            String teamId = requestDTO.getTeamId();
            LockMarketPayOrderRequestDTO.NotifyConfigVO notifyConfigVO = requestDTO.getNotifyConfigVO();

            log.info("拼团交易锁单开始 userId:{} activityId:{} outTradeNo:{}", userId, activityId, outTradeNo);

            // 参数校验
            if (StringUtils.isBlank(userId) || StringUtils.isBlank(source)
                    || StringUtils.isBlank(channel) || StringUtils.isBlank(goodsId)
                    || null == activityId || null == notifyConfigVO) {
                return Response.<LockMarketPayOrderResponseDTO>error(ResponseCode.ILLEGAL_PARAMETER);
            }
            // HTTP 回调必须有 notifyUrl
            if ("HTTP".equals(notifyConfigVO.getNotifyType()) && StringUtils.isBlank(notifyConfigVO.getNotifyUrl())) {
                return Response.<LockMarketPayOrderResponseDTO>error(ResponseCode.ILLEGAL_PARAMETER);
            }

            // 1. 查询 outTradeNo 是否已有锁单记录（幂等）
            MarketPayOrderEntity existOrder = tradeLockOrderService.queryNoPayMarketPayOrderByOutTradeNo(userId, outTradeNo);
            if (null != existOrder && TradeOrderStatusEnumVO.CREATE.equals(existOrder.getTradeOrderStatusEnumVO())) {
                log.info("拼团交易锁单命中已有记录 userId:{} outTradeNo:{}", userId, outTradeNo);
                return Response.success(LockMarketPayOrderResponseDTO.builder()
                        .orderId(existOrder.getOrderId())
                        .originalPrice(existOrder.getOriginalPrice())
                        .deductionPrice(existOrder.getDeductionPrice())
                        .payPrice(existOrder.getPayPrice())
                        .tradeOrderStatus(existOrder.getTradeOrderStatusEnumVO().getCode())
                        .teamId(existOrder.getTeamId())
                        .build());
            }

            // 2. 老团校验：拼团目标是否已达成
            if (StringUtils.isNotBlank(teamId)) {
                GroupBuyProgressVO progress = tradeLockOrderService.queryGroupBuyProgress(teamId);
                if (null != progress && Objects.equals(progress.getTargetCount(), progress.getLockCount())) {
                    log.info("拼团交易锁单拦截-目标已达成 userId:{} teamId:{}", userId, teamId);
                    return Response.<LockMarketPayOrderResponseDTO>error(ResponseCode.E0006);
                }
            }

            // 3. 营销优惠试算
            TrialBalanceEntity trialBalanceEntity = indexGroupBuyMarketService.queryGroupBuyMarketConfig(MarketProductEntity.builder()
                    .userId(userId)
                    .source(source)
                    .channel(channel)
                    .goodsId(goodsId)
                    .activityId(activityId)
                    .build());
            if (null == trialBalanceEntity || null == trialBalanceEntity.getActivityId()) {
                return Response.<LockMarketPayOrderResponseDTO>error(ResponseCode.E0002);
            }

            // 4. 锁单
            MarketPayOrderEntity marketPayOrderEntity = tradeLockOrderService.lockMarketPayOrder(
                    UserEntity.builder().userId(userId).build(),
                    PayActivityEntity.builder()
                            .teamId(teamId)
                            .activityId(activityId)
                            .activityName(trialBalanceEntity.getActivityName())
                            .validTime(trialBalanceEntity.getValidTime())
                            .targetCount(trialBalanceEntity.getTarget())
                            .build(),
                    PayDiscountEntity.builder()
                            .source(source)
                            .channel(channel)
                            .goodsId(goodsId)
                            .goodsName(trialBalanceEntity.getGoodsName())
                            .originalPrice(trialBalanceEntity.getOriginalPrice())
                            .deductionPrice(trialBalanceEntity.getDeductionPrice())
                            .payPrice(trialBalanceEntity.getPayPrice())
                            .outTradeNo(outTradeNo)
                            .notifyConfigVO(NotifyConfigVO.builder()
                                    .notifyType(NotifyTypeEnumVO.valueOf(notifyConfigVO.getNotifyType()))
                                    .notifyMQ(notifyConfigVO.getNotifyMQ())
                                    .notifyUrl(notifyConfigVO.getNotifyUrl())
                                    .build())
                            .build());

            log.info("拼团交易锁单完成 userId:{} teamId:{} orderId:{}", userId, marketPayOrderEntity.getTeamId(), marketPayOrderEntity.getOrderId());

            return Response.success(LockMarketPayOrderResponseDTO.builder()
                    .orderId(marketPayOrderEntity.getOrderId())
                    .originalPrice(marketPayOrderEntity.getOriginalPrice())
                    .deductionPrice(marketPayOrderEntity.getDeductionPrice())
                    .payPrice(marketPayOrderEntity.getPayPrice())
                    .tradeOrderStatus(marketPayOrderEntity.getTradeOrderStatusEnumVO().getCode())
                    .teamId(marketPayOrderEntity.getTeamId())
                    .build());
        } catch (AppException e) {
            log.error("拼团交易锁单业务异常 userId:{}", requestDTO.getUserId(), e);
            return Response.<LockMarketPayOrderResponseDTO>error(e.getCode(), e.getInfo());
        } catch (Exception e) {
            log.error("拼团交易锁单失败 userId:{}", requestDTO.getUserId(), e);
            return Response.<LockMarketPayOrderResponseDTO>error(ResponseCode.UN_ERROR);
        }
    }

    /**
     * 拼团营销结算
     */
    @PostMapping(value = "settlement_market_pay_order")
    public Response<SettlementMarketPayOrderResponseDTO> settlementMarketPayOrder(@RequestBody SettlementMarketPayOrderRequestDTO requestDTO) {
        try {
            log.info("拼团交易结算开始 userId:{} outTradeNo:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo());

            // 参数校验
            if (StringUtils.isBlank(requestDTO.getUserId()) || StringUtils.isBlank(requestDTO.getSource())
                    || StringUtils.isBlank(requestDTO.getChannel()) || StringUtils.isBlank(requestDTO.getOutTradeNo())
                    || null == requestDTO.getOutTradeTime()) {
                return Response.<SettlementMarketPayOrderResponseDTO>error(ResponseCode.ILLEGAL_PARAMETER);
            }

            // 1. 结算
            TradePaySettlementEntity settlementEntity = tradeSettlementOrderService.settlementMarketPayOrder(TradePaySuccessEntity.builder()
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .userId(requestDTO.getUserId())
                    .outTradeNo(requestDTO.getOutTradeNo())
                    .outTradeTime(requestDTO.getOutTradeTime())
                    .build());

            log.info("拼团交易结算完成 userId:{} teamId:{} outTradeNo:{}", requestDTO.getUserId(), settlementEntity.getTeamId(), requestDTO.getOutTradeNo());

            return Response.success(SettlementMarketPayOrderResponseDTO.builder()
                    .userId(settlementEntity.getUserId())
                    .teamId(settlementEntity.getTeamId())
                    .activityId(settlementEntity.getActivityId())
                    .outTradeNo(settlementEntity.getOutTradeNo())
                    .build());
        } catch (AppException e) {
            log.error("拼团交易结算业务异常 userId:{}", requestDTO.getUserId(), e);
            return Response.<SettlementMarketPayOrderResponseDTO>error(e.getCode(), e.getInfo());
        } catch (Exception e) {
            log.error("拼团交易结算失败 userId:{}", requestDTO.getUserId(), e);
            return Response.<SettlementMarketPayOrderResponseDTO>error(ResponseCode.UN_ERROR);
        }
    }

    /**
     * 拼团营销退单（手动退单入口）
     */
    @PostMapping(value = "refund_market_pay_order")
    public Response<RefundMarketPayOrderResponseDTO> refundMarketPayOrder(@RequestBody RefundMarketPayOrderRequestDTO requestDTO) {
        try {
            log.info("拼团交易退单开始 userId:{} outTradeNo:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo());

            // 参数校验
            if (StringUtils.isBlank(requestDTO.getUserId()) || StringUtils.isBlank(requestDTO.getOutTradeNo())
                    || StringUtils.isBlank(requestDTO.getSource()) || StringUtils.isBlank(requestDTO.getChannel())) {
                return Response.<RefundMarketPayOrderResponseDTO>error(ResponseCode.ILLEGAL_PARAMETER);
            }

            // 1. 退单服务（内部根据订单/组队状态选择 unpaid2/paid2/paidTeam2 退款策略）
            TradeRefundBehaviorEntity refundBehaviorEntity = tradeRefundOrderService.refundOrder(TradeRefundCommandEntity.builder()
                    .userId(requestDTO.getUserId())
                    .outTradeNo(requestDTO.getOutTradeNo())
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .build());

            log.info("拼团交易退单完成 userId:{} outTradeNo:{} code:{}",
                    requestDTO.getUserId(), requestDTO.getOutTradeNo(),
                    refundBehaviorEntity.getTradeRefundBehaviorEnum().getCode());

            return Response.success(RefundMarketPayOrderResponseDTO.builder()
                    .userId(refundBehaviorEntity.getUserId())
                    .orderId(refundBehaviorEntity.getOrderId())
                    .teamId(refundBehaviorEntity.getTeamId())
                    .code(refundBehaviorEntity.getTradeRefundBehaviorEnum().getCode())
                    .info(refundBehaviorEntity.getTradeRefundBehaviorEnum().getInfo())
                    .build());
        } catch (AppException e) {
            log.error("拼团交易退单业务异常 userId:{}", requestDTO.getUserId(), e);
            return Response.<RefundMarketPayOrderResponseDTO>error(e.getCode(), e.getInfo());
        } catch (Exception e) {
            log.error("拼团交易退单失败 userId:{}", requestDTO.getUserId(), e);
            return Response.<RefundMarketPayOrderResponseDTO>error(ResponseCode.UN_ERROR);
        }
    }

}
