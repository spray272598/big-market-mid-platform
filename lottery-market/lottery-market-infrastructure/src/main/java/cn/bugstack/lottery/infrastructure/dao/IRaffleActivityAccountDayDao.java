package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivityAccountDay;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivityAccountDayDao {

    void insert(RaffleActivityAccountDay day);

    void update(RaffleActivityAccountDay day);

    RaffleActivityAccountDay queryByUserIdAndActivityIdAndDay(String userId, Long activityId, String day);

}