package cn.bugstack.types.enums;

/**
 * 错误码抽象，统一各限界上下文的业务异常枚举
 */
public interface IExceptionCode {

    String getCode();

    String getInfo();
}