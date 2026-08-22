package cn.bugstack.lottery.infrastructure.redis;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Repository("lotteryRedissonService")
public class RedissonService implements IRedisService {

    @Resource
    private RedissonClient redissonClient;

    @Override
    public Long incr(String key) {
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
    public Boolean setNx(String key, long timeout, TimeUnit unit) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        return bucket.trySet("lock", timeout, unit);
    }

    @Override
    public Boolean setNx(String key, Object val, long timeout, TimeUnit unit) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        return bucket.trySet(val, timeout, unit);
    }

    @Override
    public void remove(String key) {
        redissonClient.getBucket(key).delete();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> popList(String key, long timeout, TimeUnit unit) {
        RQueue<Object> queue = redissonClient.getQueue(key);
        Object val = queue.poll((int) unit.toSeconds(timeout));
        if (val == null) return null;
        return Collections.singletonList((T) val);
    }

    @Override
    public Long pushList(String key, Object val) {
        RQueue<Object> queue = redissonClient.getQueue(key);
        return queue.add(val) ? 1L : 0L;
    }

    @Override
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        return bucket.expire(timeout, unit);
    }

}