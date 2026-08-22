package cn.bugstack.seckill.domain.seckill.service;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;

import java.util.List;

/**
 * 秒杀活动领域服务
 */
public interface ISeckillActivityService {

    /** 创建秒杀活动（返回活动ID） */
    Long createActivity(SeckillActivity activity);

    /** 发布活动：置为已发布并预热 Redis 库存 */
    void publishActivity(Long activityId);

    /** 查询活动 */
    SeckillActivity queryActivity(Long activityId);

    /** 按状态查询 */
    List<SeckillActivity> queryActivitiesByStatus(SeckillActivityStatus status);
}