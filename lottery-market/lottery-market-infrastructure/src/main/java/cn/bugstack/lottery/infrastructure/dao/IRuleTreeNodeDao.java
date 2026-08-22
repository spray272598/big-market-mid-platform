package cn.bugstack.lottery.infrastructure.dao;

import cn.bugstack.lottery.infrastructure.dao.po.RuleTreeNode;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IRuleTreeNodeDao {

    void insert(RuleTreeNode node);

    List<RuleTreeNode> queryRuleTreeNodeListByTreeId(String treeId);

}