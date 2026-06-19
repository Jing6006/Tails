package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PermissionMapper {

    /**
     * 根据角色类型获取权限列表
     */
    @Select("SELECT p.permission_code FROM role_permission rp " +
            "JOIN permission p ON rp.permission_code = p.permission_code " +
            "WHERE rp.role_type = #{roleType}")
    List<String> getPermissionsByRoleType(String roleType);

    /**
     * 获取所有可分配权限（供超级管理员配置教师端可见功能）
     */
    @Select("SELECT id, permission_code AS permissionCode, permission_name AS permissionName " +
            "FROM permission ORDER BY id")
    List<Map<String, Object>> listAllPermissions();

    /**
     * 删除指定角色的所有权限（更新前先清空）
     */
    @Delete("DELETE FROM role_permission WHERE role_type = #{roleType}")
    int deleteByRoleType(@Param("roleType") String roleType);

    /**
     * 给指定角色批量插入权限
     */
    @Insert({
            "<script>",
            "INSERT INTO role_permission(role_type, permission_code) VALUES ",
            "<foreach collection='codes' item='c' separator=','>",
            "(#{roleType}, #{c})",
            "</foreach>",
            "</script>"
    })
    int batchInsertRolePermissions(@Param("roleType") String roleType,
                                   @Param("codes") List<String> codes);
}
