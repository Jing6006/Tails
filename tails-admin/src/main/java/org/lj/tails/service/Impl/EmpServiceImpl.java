package org.lj.tails.service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.lj.tails.mapper.EmpMapper;
import org.lj.tails.mapper.PermissionMapper;
import org.lj.tails.mapper.StudentMapper;
import org.lj.tails.mapper.SuperAdminMapper;
import org.lj.tails.pojo.Emp;
import org.lj.tails.pojo.EmpQueryParam;
import org.lj.tails.pojo.LogInfo;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Student;
import org.lj.tails.pojo.SuperAdmin;
import org.lj.tails.service.EmpService;
import org.lj.tails.service.TokenService;
import org.lj.tails.utils.JwtUtils;
import org.lj.tails.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private SuperAdminMapper superAdminMapper;

    @Autowired
    private RedisUtil ridesUtil;

    @Autowired
    private TokenService tokenService;

    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        com.github.pagehelper.PageHelper.startPage(empQueryParam.getPage(), empQueryParam.getPageSize());
        com.github.pagehelper.Page<Emp> p = (com.github.pagehelper.Page<Emp>) empMapper.list(empQueryParam);
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public List<Emp> getMasters() {
        return empMapper.getMasters();
    }

    @Override
    public void save(Emp emp) {
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.insert(emp);
    }

    @Override
    public void delete(List<Integer> ids) {
        empMapper.deleteByIds(ids);
    }

    @Override
    public Emp getInfo(Integer id) {
        return empMapper.getById(id);
    }

    @Override
    public void update(Emp emp) {
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.update(emp);
    }

    @Override
    public long count() {
        return empMapper.count();
    }

    @Override
    public List<Emp> getSuperAdminList() {
        return empMapper.getSuperAdminList();
    }

    @Override
    public Emp getByUsername(String username) {
        return empMapper.getByUsername(username);
    }

    @Override
    public LogInfo login(Emp emp) {
        // 先检查超级管理员表
        SuperAdmin superAdmin = superAdminMapper.getByUsername(emp.getUsername());
        if (superAdmin != null && superAdmin.getPassword().equals(emp.getPassword())) {
            // 超级管理员登录
            List<String> permissions = permissionMapper.getPermissionsByRoleType("超级管理员");
            if (permissions == null) {
                permissions = new ArrayList<>();
            }

            HashMap<String, Object> claims = new HashMap<>();
            claims.put("id", superAdmin.getId());
            claims.put("username", superAdmin.getUsername());
            claims.put("role", "员工");
            claims.put("roleType", "超级管理员");
            String jwt = JwtUtils.generateToken(claims);
            tokenService.saveToken(jwt, superAdmin.getId(), superAdmin.getUsername(), "员工", "超级管理员", null);

            return new LogInfo(superAdmin.getId(), superAdmin.getUsername(), superAdmin.getName(), "员工", "超级管理员", null, permissions, jwt);
        }

        // 再检查普通员工表
        Emp e = empMapper.slectByNameAndPassword(emp);
        if (e != null) {
            // 获取员工的角色类型（默认为普通员工）
            String roleType = e.getRoleType() != null ? e.getRoleType() : "普通员工";

            // 获取该角色的权限列表
            List<String> permissions = permissionMapper.getPermissionsByRoleType(roleType);
            if (permissions == null) {
                permissions = new ArrayList<>();
            }

            HashMap<String, Object> claims = new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            claims.put("role", "员工");
            claims.put("roleType", roleType);
            claims.put("clazzId", e.getClazzId());
            String jwt = JwtUtils.generateToken(claims);
            tokenService.saveToken(jwt, e.getId(), e.getUsername(), "员工", roleType, e.getClazzId());

            return new LogInfo(e.getId(), e.getUsername(), e.getName(), "员工", roleType, e.getClazzId(), permissions, jwt);
        }

        // 最后检查学员表
        Student s = studentMapper.selectByUsernameAndPassword(emp.getUsername(), emp.getPassword());
        if (s != null) {
            HashMap<String, Object> claims = new HashMap<>();
            claims.put("id", s.getId());
            claims.put("username", s.getUsername());
            claims.put("role", "学员");
            String jwt = JwtUtils.generateToken(claims);
            tokenService.saveToken(jwt, s.getId(), s.getUsername(), "学员", null, null);

            // 学员没有权限列表
            return new LogInfo(s.getId(), s.getUsername(), s.getName(), "学员", null, null, new ArrayList<>(), jwt);
        }
        return null;
    }
}
