package cn.bugstack.seckill.infrastructure.adapter.repository;

import cn.bugstack.seckill.domain.seckill.repository.ISeckillStockRepository;
import cn.bugstack.seckill.infrastructure.dao.ISeckillActivityDao;
import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * 秒杀库存仓储适配器。
 * 双层扣减：Redis Lua 原子预扣（抗并发） + MySQL 最终扣减（落账一致性）。
 */
@Repository
public class SeckillStockRepository implements ISeckillStockRepository {

    private static final String STOCK_KEY_PREFIX = "mp:seckill:stock:";

    /** Lua：库存不存在返回-1；充足则扣减返回1；不足返回0 */
    private static final String DEDUCT_STOCK_LUA =
            "local stock = tonumber(redis.call('get', KEYS[1]));" +
            "if stock == nil then return -1 end;" +
            "if stock >= tonumber(ARGV[1]) then " +
            "  redis.call('decrby', KEYS[1], ARGV[1]); return 1; " +
            "end;" +
            "return 0;";

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private ISeckillActivityDao activityDao;

    private String stockKey(Long skuId) {
        return STOCK_KEY_PREFIX + skuId;
    }

    @Override
    public void initStock(Long skuId, int stock) {
        redissonClient.getBucket(stockKey(skuId)).set(stock);
    }

    @Override
    public boolean deductStock(Long skuId, int quantity) {
        Integer result = (Integer) redissonClient.getScript().eval(
                RScript.Mode.READ_WRITE,
                DEDUCT_STOCK_LUA,
                RScript.ReturnType.INTEGER,
                Collections.singletonList(stockKey(skuId)),
                quantity);
        return Integer.valueOf(1).equals(result);
    }

    @Override
    public void releaseStock(Long skuId, int quantity) {
        redissonClient.getAtomicLong(stockKey(skuId)).addAndGet(quantity);
    }

    @Override
    public int finalDeductStock(Long skuId, int quantity) {
        return activityDao.deductStock(skuId, quantity);
    }

    @Override
    public Integer queryStock(Long skuId) {
        Object value = redissonClient.getBucket(stockKey(skuId)).get();
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }
}