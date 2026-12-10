package com.itheima.common.security;

import com.itheima.common.enums.Role;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口权限声明：只有指定角色可以访问。
 *
 * <p>标在方法上优先，标在类上作为该类所有方法的默认值。
 * 未标注的接口只要登录即可访问。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    Role[] value();
}
