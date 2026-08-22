package cn.bugstack.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 中台统一响应码
 */
@Getter
@AllArgsConstructor
public enum ResponseCode implements IExceptionCode {

    SUCCESS("0000", "成功"),
    UN_ERROR("0001", "未知失败"),
    ILLEGAL_PARAMETER("0002", "非法参数"),
    ILLEGAL_REQUEST("0003", "非法请求"),
    INDEX_DUP("0004", "主键冲突"),
    NO_UPDATE("0005", "SQL操作无更新"),
    IDEMPOTENT("0006", "重复请求（幂等）"),
    NOT_LOGIN("0007", "未登录"),
    ;

    private final String code;
    private final String info;

}