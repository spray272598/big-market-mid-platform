package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyActivity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 拼团活动 DAO
 */
@Mapper
public interface IGroupBuyActivityDao {

    /** 按活动ID查询有效（生效中）活动 */
    GroupBuyActivity queryValidGroupBuyActivityByActivityId(Long activityId);

    /** 按活动ID查询拼团活动（不限状态，用于锁单时校验活动可用性） */
    GroupBuyActivity queryGroupBuyActivityByActivityId(Long activityId);

}
