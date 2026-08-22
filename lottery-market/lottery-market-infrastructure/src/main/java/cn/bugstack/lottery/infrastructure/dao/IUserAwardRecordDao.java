package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.UserAwardRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IUserAwardRecordDao {

    void insert(UserAwardRecord record);

    UserAwardRecord queryUserAwardRecord(String userId, String orderId);

}