package org.lj.tails.service;

import java.util.List;
import java.util.Map;

public interface PermissionService {

    List<Map<String, Object>> listAllPermissions();

    List<String> getPermissionsByRoleType(String roleType);

    void updateRolePermissions(String roleType, List<String> permissionCodes);
}
