package cn.bugstack.lottery.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
public enum ActivityStateVO {

    CREATE(0, "创建"),
    ACTIVE(1, "激活"),
    CLOSE(2, "关闭"),
    ;

    private final Integer code;
    private final String desc;

}