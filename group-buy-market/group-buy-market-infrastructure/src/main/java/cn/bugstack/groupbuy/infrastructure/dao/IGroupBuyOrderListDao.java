package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyOrderList;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 拼团组队订单明细 DAO
 */
@Mapper
public interface IGroupBuyOrderListDao {

    /** 锁单写入拼团明细 */
    void insert(GroupBuyOrderList groupBuyOrderListReq);

    /** 根据外部交易单号查询拼团明细记录 */
    GroupBuyOrderList queryGroupBuyOrderRecordByOutTradeNo(GroupBuyOrderList groupBuyOrderListReq);

    /** 查询用户在指定活动上的参与次数 */
    Integer queryOrderCountByActivityId(GroupBuyOrderList groupBuyOrderListReq);

    /** 结算：将明细状态更新为完成 */
    int updateOrderStatus2COMPLETE(GroupBuyOrderList groupBuyOrderListReq);

    /** 查询拼团完成后的外部单号列表 */
    List<String> queryGroupBuyCompleteOrderOutTradeNoListByTeamId(String teamId);

    // ===== 阶段③：退款逆向 =====

    /** 未支付未成团退单：明细状态 0 -> 2 */
    int unpaid2Refund(GroupBuyOrderList groupBuyOrderListReq);

    /** 已支付未成团退单：明细状态 1 -> 2 */
    int paid2Refund(GroupBuyOrderList groupBuyOrderListReq);

    /** 已支付已成团退单：明细状态 1 -> 2 */
    int paidTeam2Refund(GroupBuyOrderList groupBuyOrderListReq);

    /**
     * 查询超时未支付订单列表
     * <p>
     * 条件：状态为0（初始锁定）、out_trade_time 为空、当前时间已超过活动结束时间
     *
     * @return 超时未支付订单列表，限制10条
     */
    List<GroupBuyOrderList> queryTimeoutUnpaidOrderList();

}
