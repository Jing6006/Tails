package org.lj.tails.service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.lj.tails.mapper.SuperAdminMapper;
import org.lj.tails.pojo.SuperAdmin;
import org.lj.tails.service.SuperAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class SuperAdminServiceImpl implements SuperAdminService {
    
    @Autowired
    private SuperAdminMapper superAdminMapper;
    
    @Override
    public List<SuperAdmin> list() {
        return superAdminMapper.list();
    }
    
    @Override
    public SuperAdmin getById(Integer id) {
        return superAdminMapper.getById(id);
    }
    
    @Override
    public SuperAdmin getByUsername(String username) {
        return superAdminMapper.getByUsername(username);
    }
    
    @Override
    public void save(SuperAdmin superAdmin) {
        superAdmin.setCreateTime(LocalDateTime.now());
        superAdmin.setUpdateTime(LocalDateTime.now());
        superAdminMapper.insert(superAdmin);
    }
    
    @Override
    public void update(SuperAdmin superAdmin) {
        superAdmin.setUpdateTime(LocalDateTime.now());
        superAdminMapper.update(superAdmin);
    }
    
    @Override
    public void delete(Integer id) {
        superAdminMapper.delete(id);
    }
    
    @Override
    public void deleteByIds(List<Integer> ids) {
        superAdminMapper.deleteByIds(ids);
    }
    
    @Override
    public long count() {
        return superAdminMapper.count();
    }
}
