package com.itheima.grader.common;

import lombok.Data;

/**
 * 统一响应体。前端只认 {code, msg, data} 三个字段。
 */
@Data
public class Result<T> {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMsg(ResultCode.SUCCESS.getMsg());
        r.setData(data);
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(ResultCode rc) {
        Result<T> r = new Result<>();
        r.setCode(rc.getCode());
        r.setMsg(rc.getMsg());
        return r;
    }

    public static <T> Result<T> error(ResultCode rc, String msg) {
        Result<T> r = error(rc);
        r.setMsg(msg);
        return r;
    }
}
