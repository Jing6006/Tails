package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.SuperAdmin;

import java.util.List;

@Mapper
public interface SuperAdminMapper {
    
    /**
     * 获取所有超级管理员列表
     */
    @Select("SELECT id, username, password, name, phone, image, create_time, update_time FROM super_admin ORDER BY create_time DESC")
    List<SuperAdmin> list();
    
    /**
     * 根据ID查询超级管理员
     */
    @Select("SELECT id, username, password, name, phone, image, create_time, update_time FROM super_admin WHERE id = #{id}")
    SuperAdmin getById(Integer id);
    
    /**
     * 根据用户名查询超级管理员
     */
    @Select("SELECT id, username, password, name, phone, image, create_time, update_time FROM super_admin WHERE username = #{username}")
    SuperAdmin getByUsername(String username);
    
    /**
     * 新增超级管理员
     */
    @Insert("INSERT INTO super_admin (username, password, name, phone, image, create_time, update_time) " +
            "VALUES (#{username}, #{password}, #{name}, #{phone}, #{image}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(SuperAdmin superAdmin);
    
    /**
     * 更新超级管理员
     */
    @Update("UPDATE super_admin SET " +
            "username = #{username}, " +
            "password = #{password}, " +
            "name = #{name}, " +
            "phone = #{phone}, " +
            "image = #{image}, " +
            "update_time = #{updateTime} " +
            "WHERE id = #{id}")
    void update(SuperAdmin superAdmin);
    
    /**
     * 删除超级管理员
     */
    @Delete("DELETE FROM super_admin WHERE id = #{id}")
    void delete(Integer id);
    
    /**
     * 批量删除超级管理员
     */
    @Delete("<script>" +
            "DELETE FROM super_admin WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    void deleteByIds(List<Integer> ids);
    
    /**
     * 统计超级管理员数量
     */
    @Select("SELECT COUNT(*) FROM super_admin")
    long count();
}
