package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.UserCreditOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IUserCreditOrderDao {

    void insert(UserCreditOrder order);

}