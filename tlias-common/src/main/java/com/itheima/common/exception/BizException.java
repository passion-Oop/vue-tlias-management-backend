package com.itheima.common.exception;

import com.itheima.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常。Service 层抛它，GlobalExceptionHandler 统一转成 Result。
 */
@Getter
public class BizException extends RuntimeException {

    private final ResultCode resultCode;

    public BizException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    public BizException(ResultCode resultCode, String detail) {
        super(detail);
        this.resultCode = resultCode;
    }
}
