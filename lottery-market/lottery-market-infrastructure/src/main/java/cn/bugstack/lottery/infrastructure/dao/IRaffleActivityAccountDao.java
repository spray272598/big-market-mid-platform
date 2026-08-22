package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivityAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivityAccountDao {

    void insert(RaffleActivityAccount account);

    void update(RaffleActivityAccount account);

    RaffleActivityAccount queryByUserIdAndActivityId(String userId, Long activityId);

}