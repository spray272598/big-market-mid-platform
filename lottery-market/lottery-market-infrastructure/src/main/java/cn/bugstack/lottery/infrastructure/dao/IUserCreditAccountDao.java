package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.UserCreditAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IUserCreditAccountDao {

    void insert(UserCreditAccount account);

    void update(UserCreditAccount account);

    UserCreditAccount queryUserCreditAccount(String userId);

}