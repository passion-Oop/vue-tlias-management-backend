package com.itheima.common.result;

import lombok.Getter;

/**
 * 错误码。1000 段留给"解析/规则"这类业务错误。
 */
@Getter
public enum ResultCode {

    /** 教学模块沿用旧约定：code=1 成功 */
    LEGACY_SUCCESS(1, "success"),
    /** 失败统一 code=0 */
    ERROR(0, "错误"),

    /** 批改模块约定：code=200 成功 */
    SUCCESS(200, "操作成功"),

    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),

    SERVER_ERROR(500, "服务器内部错误"),

    // ---- 1000 段：业务错误 ----
    FILE_EMPTY(1001, "上传文件为空"),
    FILE_TYPE_ERROR(1002, "只支持 .docx 文件"),
    PARSE_FAILED(1003, "文档解析失败"),
    RULE_NOT_FOUND(1004, "规则不存在"),
    SCORING_FAILED(1005, "评分失败"),
    AI_UNAVAILABLE(1006, "AI 评分暂不可用，已按硬规则给出分数");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
