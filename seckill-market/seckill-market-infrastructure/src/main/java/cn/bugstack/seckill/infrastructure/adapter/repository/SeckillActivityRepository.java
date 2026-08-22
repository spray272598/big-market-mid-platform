package cn.bugstack.seckill.infrastructure.adapter.repository;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillActivityRepository;
import cn.bugstack.seckill.infrastructure.dao.ISeckillActivityDao;
import cn.bugstack.seckill.infrastructure.dao.po.SeckillActivityPO;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 秒杀活动仓储适配器（infrastructure 对 port 的实现）
 */
@Repository
public class SeckillActivityRepository implements ISeckillActivityRepository {

    @Resource
    private ISeckillActivityDao activityDao;

    @Override
    public void saveActivity(SeckillActivity activity) {
        activityDao.insert(toPO(activity));
    }

    @Override
    public SeckillActivity queryActivity(Long activityId) {
        return toAggregate(activityDao.queryActivityByActivityId(activityId));
    }

    @Override
    public int updateStatus(Long activityId, SeckillActivityStatus status) {
        return activityDao.updateActivityStatus(activityId, status.getCode());
    }

    @Override
    public List<SeckillActivity> queryActivitiesByStatus(SeckillActivityStatus status) {
        return activityDao.queryActivitiesByStatus(status.getCode())
                .stream().map(this::toAggregate).collect(Collectors.toList());
    }

    @Override
    public List<SeckillActivity> queryInProgressActivities() {
        return activityDao.queryInProgressActivities(new Date())
                .stream().map(this::toAggregate).collect(Collectors.toList());
    }

    private SeckillActivityPO toPO(SeckillActivity activity) {
        return SeckillActivityPO.builder()
                .activityId(activity.getActivityId())
                .activityName(activity.getActivityName())
                .skuId(activity.getSkuId())
                .productId(activity.getProductId())
                .stock(activity.getStock())
                .buyLimit(activity.getBuyLimit())
                .activityPrice(activity.getActivityPrice())
                .status(activity.getStatus())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .createTime(activity.getCreateTime())
                .build();
    }

    private SeckillActivity toAggregate(SeckillActivityPO po) {
        if (po == null) {
            return null;
        }
        return SeckillActivity.builder()
                .activityId(po.getActivityId())
                .activityName(po.getActivityName())
                .skuId(po.getSkuId())
                .productId(po.getProductId())
                .stock(po.getStock())
                .buyLimit(po.getBuyLimit())
                .activityPrice(po.getActivityPrice())
                .status(po.getStatus())
                .startTime(po.getStartTime())
                .endTime(po.getEndTime())
                .createTime(po.getCreateTime())
                .build();
    }
}