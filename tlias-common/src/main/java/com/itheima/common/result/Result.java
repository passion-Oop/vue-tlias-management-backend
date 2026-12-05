package com.itheima.common.result;

import lombok.Data;

/**
 * 统一响应体。全项目只有这一个 Result 类。
 *
 * <p>历史原因，两套成功码并存：教学模块沿用 code=1，批改模块沿用 code=200；
 * 失败统一 code=0。前端判断成功用 {@code code === 200 || code === 1}。
 *
 * <p>批改模块取成功码时显式写 {@code Result.success(ResultCode.SUCCESS, data)}，
 * 教学模块继续用 {@code Result.success(data)}，避免两套约定再次混在一起。
 */
@Data
public class Result<T> {

    private Integer code;
    private String msg;
    private T data;

    /** 教学模块：历史约定 code=1 */
    public static <T> Result<T> success(T data) {
        return of(ResultCode.LEGACY_SUCCESS, data);
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    /** 批改模块：显式指定成功码（code=200），避免和教学模块混淆 */
    public static <T> Result<T> success(ResultCode code, T data) {
        return of(code, data);
    }

    /** 失败统一 code=0，与 GlobalExceptionHandler 保持一致 */
    public static <T> Result<T> error(String msg) {
        Result<T> r = of(ResultCode.ERROR, null);
        r.setMsg(msg);
        return r;
    }

    private static <T> Result<T> of(ResultCode rc, T data) {
        Result<T> r = new Result<>();
        r.setCode(rc.getCode());
        r.setMsg(rc.getMsg());
        r.setData(data);
        return r;
    }
}
