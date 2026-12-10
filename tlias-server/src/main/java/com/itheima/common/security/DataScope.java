package com.itheima.common.security;

import com.itheima.common.context.BaseContext;
import com.itheima.common.enums.Role;

/**
 * 数据范围：老师只能访问自己带的班（clazz.master_id = 当前员工 id），
 * 管理员和咨询师不限制。
 *
 * <p>返回 null 表示不限制；Mapper 只在非 null 时拼归属条件。
 * 注意：范围值必须从登录态推导，不能信任前端传参。
 */
public final class DataScope {

    private DataScope() {
    }

    public static Integer teacherId() {
        return BaseContext.getCurrentRole() == Role.TEACHER ? BaseContext.getCurrentId() : null;
    }
}
