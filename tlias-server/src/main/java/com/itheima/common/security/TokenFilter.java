package com.itheima.common.security;

import com.itheima.common.context.BaseContext;
import com.itheima.common.context.LoginUser;
import com.itheima.common.enums.Role;
import com.itheima.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 认证过滤器：解析 token，把登录用户写入 {@link BaseContext}。
 *
 * <p>只负责"你是谁"；"你能做什么"由 {@link AuthInterceptor} 根据 @RequireRole 判断。
 */
@Slf4j
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 跨域预检不带 token，必须放行，否则浏览器会拿到 401
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String uri = req.getRequestURI();
        // 只有登录接口和容器错误页是公开的
        if ("/login".equals(uri) || "/error".equals(uri)) {
            chain.doFilter(request, response);
            return;
        }

        String token = req.getHeader("token");
        if (token == null || token.isBlank()) {
            log.info("令牌为空，响应401: {}", uri);
            unauthorized(resp);
            return;
        }

        LoginUser loginUser;
        try {
            Claims claims = JwtUtil.parseToken(token);
            Integer id = claims.get("id", Integer.class);
            String role = claims.get("role", String.class);
            if (id == null || role == null) {
                // 角色上线前签发的旧 token 没有 role，要求重新登录
                log.info("令牌缺少身份信息，响应401: {}", uri);
                unauthorized(resp);
                return;
            }
            loginUser = new LoginUser(id, Role.parse(role));
        } catch (Exception e) {
            log.info("令牌非法，响应401: {}", uri);
            unauthorized(resp);
            return;
        }

        BaseContext.set(loginUser);
        try {
            chain.doFilter(request, response);
        } finally {
            BaseContext.remove();
        }
    }

    private void unauthorized(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":401,\"msg\":\"未登录或登录已失效\"}");
    }
}
