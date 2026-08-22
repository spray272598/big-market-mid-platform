package cn.bugstack.lottery.domain.strategy.model.valobj;

import cn.bugstack.lottery.types.enums.RuleLimitTypeEnumVO;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RuleLimitTypeVO {

    private final String code;
    private final String info;

}