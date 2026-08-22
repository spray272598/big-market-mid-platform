package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivityAccountMonth;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivityAccountMonthDao {

    void insert(RaffleActivityAccountMonth month);

    void update(RaffleActivityAccountMonth month);

    RaffleActivityAccountMonth queryByUserIdAndActivityIdAndMonth(String userId, Long activityId, String month);

}