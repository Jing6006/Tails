package org.lj.tails.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.lj.tails.service.TokenService;
import org.lj.tails.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class TokenInterceptor implements HandlerInterceptor {
    @Autowired
    private TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // 直接排除 Swagger/OpenAPI 相关路径
        if (requestURI.startsWith("/swagger")
                || requestURI.startsWith("/v3/api-docs")
                || requestURI.startsWith("/webjars")
                || requestURI.startsWith("/doc")
                || requestURI.contains("/error")
                || requestURI.equals("/favicon.ico")) {
            return true;  // 直接放行，不验证Token
        }

        if (requestURI.contains("/login")) {
            log.info("登录请求：{}", requestURI);
            return true;
        }
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            log.info("请求头中token不存在");
            response.setStatus(401);
            return false;
        }
        try {
            if (!tokenService.validateToken(token)) {
                log.info("令牌非法或已过期！");
                response.setStatus(401);
                return false;
            }
            Integer userId = tokenService.getUserIdFromToken(token);
            String username = tokenService.getUsernameFromToken(token);
            String role = tokenService.getRoleFromToken(token);
            String roleType = tokenService.getRoleTypeFromToken(token);
            Integer clazzId = tokenService.getClazzIdFromToken(token);
            if (username != null) {
                CurrentHolder.setCurrentId(userId);
                CurrentHolder.setCurrentName(username);
                CurrentHolder.setCurrentRole(role);
                CurrentHolder.setCurrentRoleType(roleType);
                CurrentHolder.setCurrentClazzId(clazzId);
                log.info("当前操作人ID: {}, 用户名：{}, 角色：{}, 角色类型：{}, 班级ID：{}", userId, username, role, roleType, clazzId);
                tokenService.refreshToken(token);
            }
        } catch (Exception e) {
            log.info("令牌非法或已过期！", e.getMessage());
            response.setStatus(401);
            return false;
        }
        log.info("令牌校验通过，放行");
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        CurrentHolder.remove();
    }
}
