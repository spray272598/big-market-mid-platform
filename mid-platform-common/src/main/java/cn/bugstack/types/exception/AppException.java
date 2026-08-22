package cn.bugstack.types.exception;

import cn.bugstack.types.enums.IExceptionCode;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class AppException extends RuntimeException {

    private final String code;
    private final String info;

    public AppException(IExceptionCode exceptionCode) {
        super(exceptionCode.getInfo());
        this.code = exceptionCode.getCode();
        this.info = exceptionCode.getInfo();
    }

    public AppException(String code, String info) {
        super(info);
        this.code = code;
        this.info = info;
    }

    public AppException(String code, String info, Throwable cause) {
        super(info, cause);
        this.code = code;
        this.info = info;
    }

}