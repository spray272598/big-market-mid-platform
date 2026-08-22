package cn.bugstack.seckill.domain.seckill.repository;

/**
 * 秒杀库存仓储端口。
 * 采用「Redis 预扣（抗并发） + MySQL 最终扣减（落账）」双层模型：
 * - 抢购入口走 Redis 原子预扣，扛住高并发；
 * - 支付成功 / 超时关闭时做 MySQL 最终扣减 / 回滚，保证最终一致。
 */
public interface ISeckillStockRepository {

    /** 活动发布时初始化 Redis 库存 */
    void initStock(Long skuId, int stock);

    /** Redis 原子预扣库存；不足返回 false */
    boolean deductStock(Long skuId, int quantity);

    /** Redis 回滚库存（超时/退款释放） */
    void releaseStock(Long skuId, int quantity);

    /** MySQL 最终扣减库存（受事务保护）；成功返回受影响行数 */
    int finalDeductStock(Long skuId, int quantity);

    /** 查询当前余量 */
    Integer queryStock(Long skuId);
}