package cn.bugstack.seckill.infrastructure.dao;

import cn.bugstack.seckill.infrastructure.dao.po.SeckillActivityPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 秒杀活动 DAO
 */
@Mapper
public interface ISeckillActivityDao {

    void insert(SeckillActivityPO activityPO);

    SeckillActivityPO queryActivityByActivityId(Long activityId);

    int updateActivityStatus(@Param("activityId") Long activityId, @Param("status") Integer status);

    /** MySQL 最终扣减库存（须满足剩余库存 >= quantity） */
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    List<SeckillActivityPO> queryActivitiesByStatus(Integer status);

    List<SeckillActivityPO> queryInProgressActivities(@Param("now") Date now);
}