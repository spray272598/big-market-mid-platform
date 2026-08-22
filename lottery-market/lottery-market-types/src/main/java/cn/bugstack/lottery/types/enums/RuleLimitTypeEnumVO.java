package cn.bugstack.lottery.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleLimitTypeEnumVO {

    CYCLE("cycle", "次数限制"),
    TOTAL("total", "库存兜底"),
    ;

    private final String code;
    private final String desc;

}