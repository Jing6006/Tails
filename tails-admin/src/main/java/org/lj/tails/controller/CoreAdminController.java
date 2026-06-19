package org.lj.tails.controller;

import lombok.extern.slf4j.Slf4j;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.SuperAdmin;
import org.lj.tails.service.PermissionService;
import org.lj.tails.service.SuperAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 超级管理员控制器，负责超级管理员账号管理、密码修改和角色权限配置。
 */
@Slf4j
@RestController
@RequestMapping("/admin/core")
public class CoreAdminController {

    @Autowired
    private SuperAdminService superAdminService;

    @Autowired
    private PermissionService permissionService;

    /**
     * 获取所有超级管理员列表
     */
    @GetMapping("/super-admins")
    public Result getSuperAdmins() {
        log.info("获取超级管理员列表");
        List<SuperAdmin> superAdmins = superAdminService.list();
        return Result.success(superAdmins);
    }

    /**
     * 获取超级管理员详情
     */
    @GetMapping("/super-admin/{id}")
    public Result getSuperAdminDetail(@PathVariable Integer id) {
        log.info("获取超级管理员详情: {}", id);
        SuperAdmin superAdmin = superAdminService.getById(id);
        if (superAdmin == null) {
            return Result.error("超级管理员不存在");
        }
        return Result.success(superAdmin);
    }

    /**
     * 添加超级管理员账号
     */
    @PostMapping("/super-admin/add")
    public Result addSuperAdmin(@RequestBody SuperAdmin superAdmin) {
        log.info("添加超级管理员: {}", superAdmin.getUsername());
        
        // 验证必填字段
        if (superAdmin.getUsername() == null || superAdmin.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (superAdmin.getPassword() == null || superAdmin.getPassword().isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (superAdmin.getName() == null || superAdmin.getName().isEmpty()) {
            return Result.error("姓名不能为空");
        }

        // 检查用户名是否已存在
        SuperAdmin existingSuperAdmin = superAdminService.getByUsername(superAdmin.getUsername());
        if (existingSuperAdmin != null) {
            return Result.error("用户名已存在");
        }

        try {
            superAdminService.save(superAdmin);
            return Result.success("超级管理员添加成功");
        } catch (Exception e) {
            log.error("添加超级管理员失败", e);
            return Result.error("添加超级管理员失败: " + e.getMessage());
        }
    }

    /**
     * 修改超级管理员信息
     */
    @PostMapping("/super-admin/update")
    public Result updateSuperAdmin(@RequestBody SuperAdmin superAdmin) {
        log.info("修改超级管理员信息: {}", superAdmin.getId());
        
        if (superAdmin.getId() == null) {
            return Result.error("管理员ID不能为空");
        }

        SuperAdmin existingSuperAdmin = superAdminService.getById(superAdmin.getId());
        if (existingSuperAdmin == null) {
            return Result.error("超级管理员不存在");
        }

        // 修改用户名时需要检查新用户名是否已存在
        if (superAdmin.getUsername() != null && !superAdmin.getUsername().isEmpty()) {
            if (!superAdmin.getUsername().equals(existingSuperAdmin.getUsername())) {
                // 用户名有变化，检查新用户名是否已存在
                SuperAdmin checkSuperAdmin = superAdminService.getByUsername(superAdmin.getUsername());
                if (checkSuperAdmin != null) {
                    return Result.error("新用户名已存在，请使用其他用户名");
                }
            }
            existingSuperAdmin.setUsername(superAdmin.getUsername());
        }

        // 只允许修改特定字段
        if (superAdmin.getName() != null && !superAdmin.getName().isEmpty()) {
            existingSuperAdmin.setName(superAdmin.getName());
        }
        if (superAdmin.getPhone() != null && !superAdmin.getPhone().isEmpty()) {
            existingSuperAdmin.setPhone(superAdmin.getPhone());
        }
        if (superAdmin.getImage() != null && !superAdmin.getImage().isEmpty()) {
            existingSuperAdmin.setImage(superAdmin.getImage());
        }

        try {
            superAdminService.update(existingSuperAdmin);
            return Result.success("管理员信息修改成功");
        } catch (Exception e) {
            log.error("修改管理员信息失败", e);
            return Result.error("修改管理员信息失败: " + e.getMessage());
        }
    }

    /**
     * 修改超级管理员密码
     */
    @PostMapping("/super-admin/change-password")
    public Result changeSuperAdminPassword(@RequestBody PasswordChangeRequest request) {
        log.info("修改超级管理员密码: {}", request.getId());
        
        if (request.getId() == null) {
            return Result.error("管理员ID不能为空");
        }
        if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            return Result.error("新密码不能为空");
        }

        SuperAdmin superAdmin = superAdminService.getById(request.getId());
        if (superAdmin == null) {
            return Result.error("超级管理员不存在");
        }

        // 验证旧密码（可选）
        if (request.getOldPassword() != null && !request.getOldPassword().isEmpty()) {
            if (!superAdmin.getPassword().equals(request.getOldPassword())) {
                return Result.error("旧密码错误");
            }
        }

        superAdmin.setPassword(request.getNewPassword());
        try {
            superAdminService.update(superAdmin);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return Result.error("修改密码失败: " + e.getMessage());
        }
    }

    /**
     * 删除超级管理员账号
     */
    @PostMapping("/super-admin/delete/{id}")
    public Result deleteSuperAdmin(@PathVariable Integer id) {
        log.info("删除超级管理员: {}", id);
        
        if (id == null) {
            return Result.error("管理员ID不能为空");
        }

        SuperAdmin superAdmin = superAdminService.getById(id);
        if (superAdmin == null) {
            return Result.error("超级管理员不存在");
        }

        try {
            superAdminService.delete(id);
            return Result.success("超级管理员删除成功");
        } catch (Exception e) {
            log.error("删除超级管理员失败", e);
            return Result.error("删除超级管理员失败: " + e.getMessage());
        }
    }

    /**
     * 密码修改请求类
     */
    public static class PasswordChangeRequest {
        private Integer id;
        private String oldPassword;
        private String newPassword;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    // ==================== 教师端布局/功能权限配置 ====================

    /**
     * 列出所有可分配的权限项
     */
    @GetMapping("/permissions")
    public Result listAllPermissions() {
        List<Map<String, Object>> all = permissionService.listAllPermissions();
        return Result.success(all);
    }

    /**
     * 查询指定角色当前已开启的权限
     */
    @GetMapping("/role-permissions")
    public Result getRolePermissions(@RequestParam String roleType) {
        if (roleType == null || roleType.isEmpty()) {
            return Result.error("角色类型不能为空");
        }
        List<String> codes = permissionService.getPermissionsByRoleType(roleType);
        Map<String, Object> data = new HashMap<>();
        data.put("roleType", roleType);
        data.put("permissions", codes);
        return Result.success(data);
    }

    /**
     * 批量更新指定角色的权限（用于配置教师端可见功能）
     */
    @PostMapping("/role-permissions")
    public Result updateRolePermissions(@RequestBody RolePermissionUpdateRequest request) {
        if (request == null || request.getRoleType() == null || request.getRoleType().isEmpty()) {
            return Result.error("角色类型不能为空");
        }
        // 不允许通过该接口修改超级管理员，避免误把自己锁出
        if ("超级管理员".equals(request.getRoleType())) {
            return Result.error("超级管理员权限不可修改");
        }
        try {
            permissionService.updateRolePermissions(
                    request.getRoleType(),
                    request.getPermissions());
            return Result.success("角色权限已更新");
        } catch (Exception e) {
            log.error("更新角色权限失败", e);
            return Result.error("更新角色权限失败: " + e.getMessage());
        }
    }

    public static class RolePermissionUpdateRequest {
        private String roleType;
        private List<String> permissions;

        public String getRoleType() {
            return roleType;
        }

        public void setRoleType(String roleType) {
            this.roleType = roleType;
        }

        public List<String> getPermissions() {
            return permissions;
        }

        public void setPermissions(List<String> permissions) {
            this.permissions = permissions;
        }
    }
}
