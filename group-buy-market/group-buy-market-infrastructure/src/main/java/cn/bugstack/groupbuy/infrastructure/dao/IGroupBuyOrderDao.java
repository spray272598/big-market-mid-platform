package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.GroupBuyOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 拼团组队订单 DAO
 */
@Mapper
public interface IGroupBuyOrderDao {

    /** 新建拼团组队订单（开团） */
    void insert(GroupBuyOrder groupBuyOrder);

    /** 锁单量 +1（仅当锁单量未达目标） */
    int updateAddLockCount(String teamId);

    /** 查询拼团进度 */
    GroupBuyOrder queryGroupBuyProgress(String teamId);

    /** 根据组队ID查询拼团组队信息 */
    GroupBuyOrder queryGroupBuyTeamByTeamId(String teamId);

    /** 根据 teamIds 批量查询拼团组队信息（超时未支付扫描使用） */
    List<GroupBuyOrder> queryGroupBuyTeamByTeamIds(@Param("teamIds") Set<String> teamIds);

    /** 完成量 +1（仅当完成量未达目标） */
    int updateAddCompleteCount(String teamId);

    /** 拼团组队状态置为完成 */
    int updateOrderStatus2COMPLETE(String teamId);

    // ===== 阶段③：退款逆向 =====

    /** 未支付未成团退单：组队锁单量回滚（+lockCount，lockCount 为负数） */
    int unpaid2Refund(GroupBuyOrder groupBuyOrderReq);

    /** 已支付未成团退单：组队锁单量 + 完成量回滚 */
    int paid2Refund(GroupBuyOrder groupBuyOrderReq);

    /** 已支付已成团退单（组队置为 COMPLETE_FAIL） */
    int paidTeam2Refund(GroupBuyOrder groupBuyOrderReq);

    /** 已支付已成团退单-最后一笔（组队置为 FAIL） */
    int paidTeam2RefundFail(GroupBuyOrder groupBuyOrderReq);

}
