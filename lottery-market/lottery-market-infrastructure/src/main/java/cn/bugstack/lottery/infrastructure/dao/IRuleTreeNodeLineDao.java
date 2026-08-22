package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RuleTreeNodeLine;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IRuleTreeNodeLineDao {

    void insert(RuleTreeNodeLine line);

    List<RuleTreeNodeLine> queryRuleTreeNodeLineListByTreeId(String treeId);

}