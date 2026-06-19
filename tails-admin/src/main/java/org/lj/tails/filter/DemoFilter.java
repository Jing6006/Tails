package org.lj.tails.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
//@WebFilter(urlPatterns = "/*")//拦截所有请求
@Slf4j
public class DemoFilter implements Filter {
    //初始化的方法，在服务器启动的时候，执行一次
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("初始化过滤器");
    }
    //拦截到请求后执行，执行多次
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        log.info("拦截到了请求");
        // 放行
        filterChain.doFilter(servletRequest,servletResponse);
    }

    //销毁方法，在服务器关闭时，执行一次
    @Override
    public void destroy() {
        log.info("过滤器销毁");
    }
}
