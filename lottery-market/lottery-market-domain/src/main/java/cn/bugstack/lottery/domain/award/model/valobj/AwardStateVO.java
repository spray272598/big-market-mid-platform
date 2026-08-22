package cn.bugstack.lottery.domain.award.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AwardStateVO {

    CREATE(0, "创建"),
    COMPLETE(1, "完成"),
    FAIL(2, "失败"),
    ;

    private final Integer code;
    private final String desc;

}