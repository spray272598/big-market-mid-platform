package cn.bugstack.groupbuy.infrastructure.redis;

import java.util.concurrent.TimeUnit;

/**
 * Redis 服务（阶段②仅保留锁单/结算所需的原子计数与占位锁能力）
 */
public interface IRedisService {

    /**
     * 自增 Key 的值
     *
     * @param key 键
     * @return 自增后的值
     */
    long incr(String key);

    /**
     * 获取原子长整型值
     *
     * @param key 键
     * @return 当前值，不存在返回 null
     */
    Long getAtomicLong(String key);

    /**
     * 设置占位锁（不存在才写入），带过期时间
     *
     * @param key      键
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @return 是否设置成功
     */
    Boolean setNx(String key, long timeout, TimeUnit timeUnit);

    /**
     * 移除指定 key
     *
     * @param key 键
     */
    void remove(String key);

}
