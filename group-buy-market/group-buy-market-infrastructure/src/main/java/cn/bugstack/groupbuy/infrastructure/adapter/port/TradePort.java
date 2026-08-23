package cn.bugstack.groupbuy.infrastructure.adapter.port;

import cn.bugstack.groupbuy.domain.trade.adapter.port.ITradePort;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.infrastructure.gateway.GroupBuyNotifyService;
import cn.bugstack.groupbuy.types.enums.NotifyTaskHTTPEnumVO;
import cn.bugstack.groupbuy.types.enums.NotifyTypeEnumVO;
import cn.bugstack.types.mq.message.GroupBuyRefundMessage;
import cn.bugstack.types.mq.producer.MQProducer;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TradePort implements ITradePort {

    @Resource
    private GroupBuyNotifyService groupBuyNotifyService;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private MQProducer mqProducer;

    @Override
    public String groupBuyNotify(NotifyTaskEntity notifyTask) throws Exception {
        RLock lock = redissonClient.getLock(notifyTask.lockKey());
        try {
            if (lock.tryLock(3, 0, TimeUnit.SECONDS)) {
                try {
                    Integer notifyType = notifyTask.getNotifyType();
                    if (NotifyTypeEnumVO.HTTP.getCode().equals(notifyType)) {
                        String notifyUrl = notifyTask.getNotifyUrl();
                        if (StringUtils.isBlank(notifyUrl) || "暂无".equals(notifyUrl)) {
                            return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
                        }
                        return groupBuyNotifyService.groupBuyNotify(notifyUrl, notifyTask.getParameterJson());
                    }
                    if (NotifyTypeEnumVO.MQ.getCode().equals(notifyType)) {
                        String parameterJson = notifyTask.getParameterJson();
                        String orderId = notifyTask.getUuid();
                        String userId = null;
                        String refundAmount = parameterJson;

                        if (StringUtils.isNotBlank(parameterJson)) {
                            try {
                                JSONObject jsonObj = JSON.parseObject(parameterJson);
                                if (jsonObj != null) {
                                    orderId = jsonObj.getString("orderId");
                                    userId = jsonObj.getString("userId");
                                    refundAmount = jsonObj.getString("refundAmount");
                                    if (StringUtils.isBlank(refundAmount)) {
                                        refundAmount = parameterJson;
                                    }
                                }
                            } catch (Exception ignored) {
                            }
                        }

                        mqProducer.sendGroupBuyRefundMessage(
                                GroupBuyRefundMessage.builder()
                                        .orderId(orderId)
                                        .teamId(notifyTask.getTeamId())
                                        .userId(userId)
                                        .refundAmount(refundAmount)
                                        .reason("拼团退款")
                                        .build()
                        );
                        log.info("拼团退款 MQ 消息已发送, teamId:{} uuid:{}", notifyTask.getTeamId(), notifyTask.getUuid());
                        return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
                    }
                    return NotifyTaskHTTPEnumVO.NULL.getCode();
                } finally {
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
            return NotifyTaskHTTPEnumVO.NULL.getCode();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return NotifyTaskHTTPEnumVO.NULL.getCode();
        }
    }

}