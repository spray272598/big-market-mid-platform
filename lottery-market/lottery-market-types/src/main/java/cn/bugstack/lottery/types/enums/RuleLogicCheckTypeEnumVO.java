package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleLogicCheckTypeEnumVO {

    ALLOW(1, "允许放行"),
    TAKE_OVER(2, "结束责任链流程，当前节点已完成处理"),
    ;

    private final Integer code;
    private final String desc;

}