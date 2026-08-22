package cn.bugstack.seckill.trigger.http;

import cn.bugstack.seckill.api.ISeckillTradeRpcService;
import cn.bugstack.seckill.api.dto.CreateActivityRequestDTO;
import cn.bugstack.seckill.api.dto.PayNotifyRequestDTO;
import cn.bugstack.seckill.api.dto.SeckillRequestDTO;
import cn.bugstack.seckill.api.dto.SeckillResponseDTO;
import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillOrder;
import cn.bugstack.seckill.domain.seckill.service.ISeckillActivityService;
import cn.bugstack.seckill.domain.seckill.service.ISeckillOrderService;
import cn.bugstack.seckill.domain.seckill.service.ISeckillTradeService;
import cn.bugstack.types.exception.AppException;
import cn.bugstack.types.response.Response;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 秒杀对外入口：同时暴露 HTTP 与 Dubbo RPC
 */
@RestController
@RequestMapping("/api/seckill")
@DubboService(interfaceClass = ISeckillTradeRpcService.class, version = "1.0.0")
public class SeckillRpcController implements ISeckillTradeRpcService {

    @Resource
    private ISeckillActivityService activityService;
    @Resource
    private ISeckillTradeService tradeService;
    @Resource
    private ISeckillOrderService orderService;

    @Override
    @RequestMapping("/create_activity")
    public Response<String> createActivity(@RequestBody CreateActivityRequestDTO request) {
        SeckillActivity activity = SeckillActivity.builder()
                .activityName(request.getActivityName())
                .skuId(request.getSkuId())
                .productId(request.getProductId())
                .stock(request.getStock())
                .buyLimit(request.getBuyLimit())
                .activityPrice(request.getActivityPrice())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();
        Long activityId = activityService.createActivity(activity);
        return Response.success(String.valueOf(activityId));
    }

    @Override
    @RequestMapping("/publish_activity")
    public Response<Boolean> publishActivity(Long activityId) {
        try {
            activityService.publishActivity(activityId);
            return Response.success(true);
        } catch (AppException e) {
            return Response.error(e.getCode(), e.getInfo());
        }
    }

    @Override
    @RequestMapping("/seckill")
    public Response<SeckillResponseDTO> seckill(@RequestBody SeckillRequestDTO request) {
        try {
            SeckillOrder order = tradeService.seckill(request.getUserId(), request.getActivityId(), request.getQuantity());
            SeckillResponseDTO dto = SeckillResponseDTO.builder()
                    .orderId(order.getOrderId())
                    .activityId(order.getActivityId())
                    .skuId(order.getSkuId())
                    .totalAmount(order.getTotalAmount())
                    .orderStatus(order.getOrderStatus())
                    .build();
            return Response.success(dto);
        } catch (AppException e) {
            return Response.error(e.getCode(), e.getInfo());
        }
    }

    @Override
    @RequestMapping("/pay_notify")
    public Response<Boolean> payNotify(@RequestBody PayNotifyRequestDTO request) {
        try {
            orderService.payNotify(request.getOrderId());
            return Response.success(true);
        } catch (AppException e) {
            return Response.error(e.getCode(), e.getInfo());
        }
    }

    @GetMapping("/health")
    public Response<String> health() {
        return Response.success("ok");
    }
}