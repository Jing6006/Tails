package org.lj.tails.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.lj.tails.pojo.Emp;
import org.lj.tails.pojo.LogInfo;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.EmpService;
import org.lj.tails.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 登录控制器
 * 提供用户登录、登出功能
 */
@Tag(name = "01-登录认证", description = "用户登录、登出、Token刷新")
@Slf4j
@RestController
@RequestMapping("/login")
public class LoginController {
    
    @Autowired
    private EmpService empService;
    
    @Autowired
    private TokenService tokenService;

    /**
     * 用户登录
     * 支持超级管理员和普通员工两种登录方式
     */
    @Operation(summary = "用户登录", description = "支持超级管理员和普通员工登录，成功返回 Token 和权限信息")
    @PostMapping
    public Result login(
            @Parameter(description = "登录信息（username、password）") 
            @RequestBody Emp emp) {
        log.info("登录请求: {}", emp.getUsername());
        LogInfo logInfo = empService.login(emp);
        if (logInfo != null) {
            log.info("登录成功: {}", emp.getUsername());
            return Result.success(logInfo);
        }
        log.warn("登录失败: {}", emp.getUsername());
        return Result.error("用户名或密码错误！");
    }

    /**
     * 用户登出
     * 删除 Redis 中的 Token，实现一键登出
     */
    @Operation(summary = "用户登出", description = "删除 Redis 中的 Token，实现一键登出")
    @PostMapping("/logout")
    public Result logout(
            @Parameter(description = "请求头中的 Token") 
            HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token != null && !token.isEmpty()) {
            tokenService.removeToken(token);
            log.info("用户登出，Token 已删除");
        }
        return Result.success();
    }
}
