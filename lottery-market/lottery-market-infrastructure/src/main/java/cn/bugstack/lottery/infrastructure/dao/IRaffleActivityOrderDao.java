package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivityOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivityOrderDao {

    void insert(RaffleActivityOrder order);

    void update(RaffleActivityOrder order);

    RaffleActivityOrder queryByUserIdAndOrderId(String userId, String orderId);

    RaffleActivityOrder queryNoUsedRaffleOrder(String userId, Long activityId);

    Integer queryCountByUserIdAndActivityId(String userId, Long activityId);

}