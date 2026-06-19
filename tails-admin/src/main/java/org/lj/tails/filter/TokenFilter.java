package org.lj.tails.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.lj.tails.service.TokenService;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {
    
    @Autowired
    private TokenService tokenService;
    
    /**
     * 判断请求路径是否需要Token验证
     */
    private boolean isPublicPath(String requestURI) {
        // Swagger/OpenAPI 相关路径直接放行
        if (requestURI.startsWith("/swagger") 
                || requestURI.startsWith("/v3/api-docs")
                || requestURI.startsWith("/webjars")
                || requestURI.startsWith("/doc")
                || requestURI.equals("/favicon.ico")
                || requestURI.contains("/error")) {
            return true;
        }
        // 登录路径放行
        if (requestURI.contains("/login")) {
            return true;
        }
        // WebSocket 路径放行
        if (requestURI.contains("/ws/")) {
            return true;
        }
        return false;
    }
    
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        HttpServletResponse response = (HttpServletResponse)servletResponse;
        String requestURI = request.getRequestURI();

        // 公共路径直接放行（不验证Token）
        if (isPublicPath(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        //获取请求头中token
       String token = request.getHeader("token");
        //判断token是否存在，如果不存在响应401
        if (token==null||token.isEmpty()){
            log.info("请求头中token不存在");
            response.setStatus(401);
            return;
        }

        //token存在就校验令牌
        Integer userId;
        String username;
        String role;
        String roleType;
        Integer clazzId;
        try {
            Claims claims = JwtUtils.parseToken(token);
            userId = Integer.valueOf(claims.get("id").toString());
            username = claims.get("username") != null ? claims.get("username").toString() : null;
            role = claims.get("role") != null ? claims.get("role").toString() : null;
            roleType = claims.get("roleType") != null ? claims.get("roleType").toString() : null;
            clazzId = claims.get("clazzId") != null ? Integer.valueOf(claims.get("clazzId").toString()) : null;
        } catch (Exception e) {
            log.info("令牌非法！");
            response.setStatus(401);
            return;
        }

        // 检查 Redis 中 Token 是否存在，并自动续签
        if (!tokenService.checkAndRenewToken(token)) {
            log.info("Token已过期，请重新登录");
            response.setStatus(401);
            return;
        }

        CurrentHolder.setCurrentId(userId);
        CurrentHolder.setCurrentName(username);
        CurrentHolder.setCurrentRole(role);
        CurrentHolder.setCurrentRoleType(roleType);
        CurrentHolder.setCurrentClazzId(clazzId);
        log.info("当前操作人ID: {}, 用户名：{}, 角色：{}, 角色类型：{}, 班级ID：{}", userId, username, role, roleType, clazzId);

        //放行
        log.info("令牌校验通过，放行");
        try {
            filterChain.doFilter(request,response);
        } finally {
            CurrentHolder.remove();//从ThreadLocal中移除数据
        }
    }
}
