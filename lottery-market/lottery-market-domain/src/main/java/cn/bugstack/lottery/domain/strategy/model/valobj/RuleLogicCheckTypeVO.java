package cn.bugstack.lottery.domain.strategy.model.valobj;

import cn.bugstack.lottery.types.enums.RuleLogicCheckTypeEnumVO;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RuleLogicCheckTypeVO {

    private final Integer code;
    private final String info;

    public static RuleLogicCheckTypeEnumVO ALLOW = RuleLogicCheckTypeEnumVO.ALLOW;
    public static RuleLogicCheckTypeEnumVO TAKE_OVER = RuleLogicCheckTypeEnumVO.TAKE_OVER;

}