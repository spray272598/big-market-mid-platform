package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivityCount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivityCountDao {

    void insert(RaffleActivityCount count);

    RaffleActivityCount queryByActivityId(Long activityId);

}