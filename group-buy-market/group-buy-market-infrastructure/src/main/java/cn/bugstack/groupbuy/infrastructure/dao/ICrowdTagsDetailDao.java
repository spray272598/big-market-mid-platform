package cn.bugstack.groupbuy.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 人群标签明细 DAO（用于人群范围校验）
 */
@Mapper
public interface ICrowdTagsDetailDao {

    /** 判断用户是否在标签范围内 */
    int countByTagIdAndUserId(@Param("tagId") String tagId, @Param("userId") String userId);

}
