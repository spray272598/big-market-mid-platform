package cn.bugstack.lottery.infrastructure.redis;

import java.util.List;
import java.util.concurrent.TimeUnit;

public interface IRedisService {

    Long incr(String key);

    Long getAtomicLong(String key);

    Boolean setNx(String key, long timeout, TimeUnit unit);

    Boolean setNx(String key, Object val, long timeout, TimeUnit unit);

    void remove(String key);

    <T> List<T> popList(String key, long timeout, TimeUnit unit);

    Long pushList(String key, Object val);

    Boolean expire(String key, long timeout, TimeUnit unit);

}