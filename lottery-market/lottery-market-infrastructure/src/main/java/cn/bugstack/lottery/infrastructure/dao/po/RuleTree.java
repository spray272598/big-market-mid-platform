package cn.bugstack.lottery.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleTree {

    private Long id;
    private String treeId;
    private String treeName;
    private String treeRootNodeId;
    private Integer state;
    private Date createTime;
    private Date updateTime;

}