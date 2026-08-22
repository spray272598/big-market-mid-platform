package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RaffleActivitySku;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IRaffleActivitySkuDao {

    void insert(RaffleActivitySku sku);

    RaffleActivitySku queryBySku(Long sku);

}