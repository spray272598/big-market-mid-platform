package cn.bugstack.types.response;

import cn.bugstack.types.enums.ResponseCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response<T> {

    private String code;
    private String info;
    private T data;

    public static <T> Response<T> success() {
        return new Response<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getInfo(), null);
    }

    public static <T> Response<T> success(T data) {
        return new Response<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getInfo(), data);
    }

    public static <T> Response<T> error(String code, String info) {
        return new Response<>(code, info, null);
    }

    public static <T> Response<T> error(ResponseCode responseCode) {
        return new Response<>(responseCode.getCode(), responseCode.getInfo(), null);
    }

    public static <T> Response<T> error(ResponseCode responseCode, String info) {
        return new Response<>(responseCode.getCode(), info, null);
    }

}