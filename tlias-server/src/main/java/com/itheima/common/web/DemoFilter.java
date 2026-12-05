package com.itheima.common.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

//@WebFilter(urlPatterns = "/*")
@Slf4j
public class DemoFilter implements Filter {
    // 初始化方法, 只会执行一次, 在过滤器创建时执行
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("初始化方法{}", filterConfig);
        Filter.super.init(filterConfig);
    }

    // 过滤方法, 每次请求都会执行, 在请求处理之前执行
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        log.info("拦截请求...");
        chain.doFilter(request, response);
    }
    // 销毁方法, 只会执行一次, 在过滤器销毁时执行

    @Override
    public void destroy() {
        log.info("销毁方法");
        Filter.super.destroy();
    }
}
