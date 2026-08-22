package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyDiscount;
import org.apache.ibatis.annotations.Mapper;

/**
 * 拼团折扣 DAO
 */
@Mapper
public interface IGroupBuyDiscountDao {

    /** 按折扣ID查询折扣配置 */
    GroupBuyDiscount queryGroupBuyDiscountByDiscountId(String discountId);

}
