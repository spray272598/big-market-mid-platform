package cn.bugstack.seckill.api;

import cn.bugstack.seckill.api.dto.CreateActivityRequestDTO;
import cn.bugstack.seckill.api.dto.PayNotifyRequestDTO;
import cn.bugstack.seckill.api.dto.SeckillRequestDTO;
import cn.bugstack.seckill.api.dto.SeckillResponseDTO;
import cn.bugstack.types.response.Response;

/**
 * 秒杀对外 RPC 接口（Dubbo）—— 主链路
 */
public interface ISeckillTradeRpcService {

    /** 创建秒杀活动，返回活动ID */
    Response<String> createActivity(CreateActivityRequestDTO request);

    /** 发布活动并预热库存 */
    Response<Boolean> publishActivity(Long activityId);

    /** 抢购锁单（主链路） */
    Response<SeckillResponseDTO> seckill(SeckillRequestDTO request);

    /** 支付成功回调 */
    Response<Boolean> payNotify(PayNotifyRequestDTO request);
}