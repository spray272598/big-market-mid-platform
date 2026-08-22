package cn.bugstack.groupbuy.infrastructure.redis;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Redis 服务 - Redisson 实现
 */
@Repository("redissonService")
public class RedissonService implements IRedisService {

    @Resource
    private RedissonClient redissonClient;

    @Override
    public long incr(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        return atomicLong.incrementAndGet();
    }

    @Override
    public Long getAtomicLong(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        if (!atomicLong.isExists()) {
            return null;
        }
        return atomicLong.get();
    }

    @Override
    public Boolean setNx(String key, long timeout, TimeUnit timeUnit) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        return bucket.trySet("lock", timeout, timeUnit);
    }

    @Override
    public void remove(String key) {
        redissonClient.getBucket(key).delete();
    }

}
