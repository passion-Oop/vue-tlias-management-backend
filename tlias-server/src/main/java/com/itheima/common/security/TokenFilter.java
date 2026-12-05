package com.itheima.common.security;

import com.itheima.common.context.BaseContext;
import com.itheima.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;
        String requestURI = httpServletRequest.getRequestURI();

        if (requestURI.contains("/login")){
            chain.doFilter(request, response);
            return;
        }

        String token = httpServletRequest.getHeader("token");
        if (token == null || token.isEmpty()){
            log.info("令牌为空，响应401");
            httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            Claims claims = JwtUtil.parseToken(token);
            Integer id = (Integer) claims.get("id");
            BaseContext.setCurrentId(id);
            log.info("当前登录员工的ID:{}", id);
        } catch (Exception e) {
            log.info("令牌非法,响应401");
            httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        log.info("令牌合法，放行");
        chain.doFilter(request, response);

        BaseContext.remove();


    }
}
