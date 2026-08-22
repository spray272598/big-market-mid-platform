package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.Sku;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 SKU DAO
 */
@Mapper
public interface ISkuDao {

    /** 按商品ID查询 SKU */
    Sku querySkuByGoodsId(String goodsId);

}
