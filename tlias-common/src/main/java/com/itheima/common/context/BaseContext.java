package com.itheima.common.context;

import com.itheima.common.enums.Role;

/**
 * 当前请求的登录用户上下文（ThreadLocal）。
 *
 * <p>TokenFilter 在请求进入时写入、请求结束时必须清除，避免线程复用导致身份串号。
 */
public class BaseContext {

    private static final ThreadLocal<LoginUser> CURRENT = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void set(LoginUser user) {
        CURRENT.set(user);
    }

    public static LoginUser get() {
        return CURRENT.get();
    }

    /**
     * 当前登录员工 id。未登录时返回 null。
     */
    public static Integer getCurrentId() {
        LoginUser user = CURRENT.get();
        return user == null ? null : user.id();
    }

    /**
     * 当前登录角色。未登录时返回 null。
     */
    public static Role getCurrentRole() {
        LoginUser user = CURRENT.get();
        return user == null ? null : user.role();
    }

    public static void remove() {
        CURRENT.remove();
    }
}
