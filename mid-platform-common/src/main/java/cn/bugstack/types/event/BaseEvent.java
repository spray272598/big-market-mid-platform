package cn.bugstack.types.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 中台事件基类，所有跨服务异步消息（MQ）统一继承
 */
public abstract class BaseEvent<T> {

    /** 构建一条可投递的消息体 */
    public abstract EventMessage<T> buildEventMessage(T data);

    /** 消息归属 topic / 路由键 */
    public abstract String topic();

    /**
     * 事件消息体
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventMessage<T> {
        /** 消息唯一 ID，用于幂等 */
        private String id;
        /** 业务载荷 */
        private T data;
        /** 时间戳 */
        private String timestamp;

        public static <T> EventMessage<T> of(String id, T data) {
            return EventMessage.<T>builder()
                    .id(id)
                    .data(data)
                    .timestamp(String.valueOf(new Date().getTime()))
                    .build();
        }
    }

}