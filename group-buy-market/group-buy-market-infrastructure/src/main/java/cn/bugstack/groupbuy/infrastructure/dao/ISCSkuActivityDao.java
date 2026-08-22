package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.SCSkuActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 渠道-商品-活动 映射 DAO
 */
@Mapper
public interface ISCSkuActivityDao {

    /** 按来源/渠道/商品查询映射（定位活动） */
    SCSkuActivity querySCSkuActivityBySCGoodsId(@Param("source") String source,
                                                @Param("channel") String channel,
                                                @Param("goodsId") String goodsId);

}
