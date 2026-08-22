package cn.bugstack.seckill.domain.seckill.repository;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;

import java.util.List;

/**
 * 秒杀活动仓储端口
 */
public interface ISeckillActivityRepository {

    /** 创建活动 */
    void saveActivity(SeckillActivity activity);

    /** 按活动ID查询 */
    SeckillActivity queryActivity(Long activityId);

    /** 更新活动状态 */
    int updateStatus(Long activityId, SeckillActivityStatus status);

    /** 按状态查询活动列表 */
    List<SeckillActivity> queryActivitiesByStatus(SeckillActivityStatus status);

    /** 查询处于进行中的活动（用于恢复库存预热等） */
    List<SeckillActivity> queryInProgressActivities();
}