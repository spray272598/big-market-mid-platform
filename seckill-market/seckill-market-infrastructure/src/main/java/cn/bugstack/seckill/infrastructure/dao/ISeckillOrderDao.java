package cn.bugstack.seckill.infrastructure.dao;

import cn.bugstack.seckill.infrastructure.dao.po.SeckillOrderPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 秒杀订单 DAO
 */
@Mapper
public interface ISeckillOrderDao {

    int insert(SeckillOrderPO orderPO);

    SeckillOrderPO queryOrderByOrderId(String orderId);

    int updateOrderStatus(@Param("orderId") String orderId, @Param("orderStatus") Integer orderStatus);

    /** 统计同一用户同一活动累计下单数 */
    int countUserActivityOrders(@Param("userId") String userId, @Param("activityId") Long activityId);

    /** 查询已过期但仍在「待支付」状态的订单 */
    List<SeckillOrderPO> queryTimeoutUnpaidOrders(@Param("now") Date now);
}