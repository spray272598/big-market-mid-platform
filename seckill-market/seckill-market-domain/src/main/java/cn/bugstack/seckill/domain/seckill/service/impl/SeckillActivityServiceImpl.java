package cn.bugstack.seckill.domain.seckill.service.impl;

import cn.bugstack.seckill.domain.seckill.model.aggregate.SeckillActivity;
import cn.bugstack.seckill.domain.seckill.model.valobj.SeckillActivityStatus;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillActivityRepository;
import cn.bugstack.seckill.domain.seckill.repository.ISeckillStockRepository;
import cn.bugstack.seckill.domain.seckill.service.ISeckillActivityService;
import cn.bugstack.seckill.types.enums.SeckillResponseCode;
import cn.bugstack.types.exception.AppException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 秒杀活动领域服务实现
 */
@Service
public class SeckillActivityServiceImpl implements ISeckillActivityService {

    @Resource
    private ISeckillActivityRepository activityRepository;
    @Resource
    private ISeckillStockRepository stockRepository;

    @Override
    public Long createActivity(SeckillActivity activity) {
        if (activity.getActivityId() == null) {
            activity.setActivityId(UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE);
        }
        activity.setStatus(SeckillActivityStatus.EDITING.getCode());
        activity.setCreateTime(new Date());
        activityRepository.saveActivity(activity);
        return activity.getActivityId();
    }

    @Override
    public void publishActivity(Long activityId) {
        SeckillActivity activity = activityRepository.queryActivity(activityId);
        if (activity == null) {
            throw new AppException(SeckillResponseCode.ACTIVITY_NOT_EXIST);
        }
        activity.activate();
        // 预热 Redis 预扣库存
        stockRepository.initStock(activity.getSkuId(), activity.getStock());
        activityRepository.updateStatus(activityId, SeckillActivityStatus.PUBLISHED);
    }

    @Override
    public SeckillActivity queryActivity(Long activityId) {
        return activityRepository.queryActivity(activityId);
    }

    @Override
    public List<SeckillActivity> queryActivitiesByStatus(SeckillActivityStatus status) {
        return activityRepository.queryActivitiesByStatus(status);
    }
}