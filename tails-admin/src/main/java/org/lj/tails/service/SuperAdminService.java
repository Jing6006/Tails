package org.lj.tails.service;

import org.lj.tails.pojo.SuperAdmin;

import java.util.List;

public interface SuperAdminService {
    
    /**
     * 获取所有超级管理员列表
     */
    List<SuperAdmin> list();
    
    /**
     * 根据ID查询超级管理员
     */
    SuperAdmin getById(Integer id);
    
    /**
     * 根据用户名查询超级管理员
     */
    SuperAdmin getByUsername(String username);
    
    /**
     * 新增超级管理员
     */
    void save(SuperAdmin superAdmin);
    
    /**
     * 更新超级管理员
     */
    void update(SuperAdmin superAdmin);
    
    /**
     * 删除超级管理员
     */
    void delete(Integer id);
    
    /**
     * 批量删除超级管理员
     */
    void deleteByIds(List<Integer> ids);
    
    /**
     * 统计超级管理员数量
     */
    long count();
}
