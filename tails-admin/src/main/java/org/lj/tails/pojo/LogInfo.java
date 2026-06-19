package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
//封装登录结果类
public class LogInfo {
    private Integer id;
    private String username;
    private String name;
    private String role; // 用户类型：员工、学员
    private String roleType; // 角色类型：超级管理员、普通员工（仅员工有）
    private Integer clazzId; // 负责班级ID（仅普通员工有）
    private List<String> permissions; // 权限列表
    private String token;
}