import request from "@/utils/request";

// 获取所有超级管理员列表
export const getSuperAdminList = () => request.get("/admin/core/super-admins");

// 获取超级管理员详情
export const getSuperAdminDetail = (id) =>
  request.get(`/admin/core/super-admin/${id}`);

// 添加超级管理员
export const addSuperAdmin = (data) =>
  request.post("/admin/core/super-admin/add", data);

// 修改超级管理员信息
export const updateSuperAdmin = (data) =>
  request.post("/admin/core/super-admin/update", data);

// 修改超级管理员密码
export const changeSuperAdminPassword = (data) =>
  request.post("/admin/core/super-admin/change-password", data);

// 删除超级管理员
export const deleteSuperAdmin = (id) =>
  request.post(`/admin/core/super-admin/delete/${id}`);

// 获取所有可分配权限
export const getAllPermissions = () => request.get("/admin/core/permissions");

// 获取指定角色当前已开启的权限
export const getRolePermissions = (roleType) =>
  request.get("/admin/core/role-permissions", { params: { roleType } });

// 批量更新指定角色的权限
export const updateRolePermissions = (data) =>
  request.post("/admin/core/role-permissions", data);
