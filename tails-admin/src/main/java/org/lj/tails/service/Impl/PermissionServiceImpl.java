package org.lj.tails.service.Impl;

import org.lj.tails.mapper.PermissionMapper;
import org.lj.tails.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public List<Map<String, Object>> listAllPermissions() {
        List<Map<String, Object>> all = permissionMapper.listAllPermissions();
        return all == null ? Collections.emptyList() : all;
    }

    @Override
    public List<String> getPermissionsByRoleType(String roleType) {
        List<String> codes = permissionMapper.getPermissionsByRoleType(roleType);
        return codes == null ? Collections.emptyList() : codes;
    }

    @Override
    @Transactional
    public void updateRolePermissions(String roleType, List<String> permissionCodes) {
        permissionMapper.deleteByRoleType(roleType);
        if (permissionCodes != null && !permissionCodes.isEmpty()) {
            permissionMapper.batchInsertRolePermissions(roleType, permissionCodes);
        }
    }
}
