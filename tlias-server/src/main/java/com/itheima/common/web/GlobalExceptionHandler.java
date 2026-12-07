package com.itheima.common.web;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.itheima.common.result.Result;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice 
@Slf4j 
public class GlobalExceptionHandler {
    @ExceptionHandler 
    public Result<String> handleException(Exception exception){
        log.error("服务端错误", exception);
        return Result.error("服务端错误");   
    }

    /**
     * 报告批改模块（grader）的业务异常：文件为空、只支持 .docx、作业批次不存在等。
     * 这类消息是写给用户看的，原样返回，不要包装成"服务端错误"。
     */
    @ExceptionHandler
    public Result<String> handleBizException(com.itheima.common.exception.BizException e){
        log.warn("业务异常:{}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler 
    public Result<String> handleDuplicateKeyException(DuplicateKeyException duplicateKeyException){
        log.error("程序发生错误:{}", String.valueOf(duplicateKeyException));
        String message = duplicateKeyException.getMessage();
        int index = message.indexOf("Duplicate entry");
        String errSubstring = message.substring(index);
        String[] s = errSubstring.split(" ");
        return Result.error(s[2] + "已存在");

    }
}