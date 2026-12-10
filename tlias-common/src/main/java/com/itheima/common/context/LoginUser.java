package com.itheima.common.context;

import com.itheima.common.enums.Role;

/**
 * 当前请求的登录用户。
 *
 * <p>由 TokenFilter 在请求进入时放进 {@link BaseContext}，请求结束时清除。
 */
public record LoginUser(Integer id, Role role) {
}
