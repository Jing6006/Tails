package org.lj.tails.service;

import org.lj.tails.pojo.Emp;
import org.lj.tails.pojo.EmpQueryParam;
import org.lj.tails.pojo.LogInfo;
import org.lj.tails.pojo.PageResult;

import java.util.List;

public interface EmpService {
    //分页查询
    PageResult<Emp> page(EmpQueryParam empQueryParam);

    //获取班主任列表
    List<Emp> getMasters();

    //新增员工
    void save(Emp emp);

    //批量删除
    void delete(List<Integer> ids);

    //根据ID查询员工信息
    Emp getInfo(Integer id);

    //更新员工信息
    void update(Emp emp);
    
    //登录验证
    LogInfo login(Emp emp);

    long count();
    
    //获取所有超级管理员列表
    List<Emp> getSuperAdminList();
    
    //根据用户名查询员工
    Emp getByUsername(String username);
}