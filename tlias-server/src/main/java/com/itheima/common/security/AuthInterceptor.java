package com.itheima.common.security;

import com.itheima.common.context.BaseContext;
import com.itheima.common.context.LoginUser;
import com.itheima.common.enums.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 接口级授权拦截器。
 *
 * <p>认证已由 TokenFilter 完成（解析 token 并写入 BaseContext），
 * 这里只负责比对 {@link RequireRole} 声明的角色。
 * 未标注注解的接口默认放行（登录即可访问）。
 */
@Slf4j
@Component
public class  AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        LoginUser user = BaseContext.get();
        if (user == null) {
            return write(response, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
        }

        for (Role allowed : requireRole.value()) {
            if (allowed == user.role()) {
                return true;
            }
        }

        log.info("无权限访问: uri={}, role={}", request.getRequestURI(), user.role());
        return write(response, HttpServletResponse.SC_FORBIDDEN, "无权限访问");
    }

    private boolean write(HttpServletResponse response, int status, String msg) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
        return false;
    }
}
