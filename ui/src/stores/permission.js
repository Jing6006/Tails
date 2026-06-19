import { defineStore } from "pinia";
import { ref, computed } from "vue";

export const usePermissionStore = defineStore("permission", () => {
  // 权限列表
  const permissions = ref([]);

  // 用户信息
  const userInfo = ref(null);

  // 初始化权限
  const initPermissions = () => {
    try {
      const loginUser = JSON.parse(localStorage.getItem("loginUser") || "{}");
      // 确保 id 是整数
      if (loginUser.id && typeof loginUser.id === "number") {
        loginUser.id = Math.floor(loginUser.id);
      }
      userInfo.value = loginUser;
      permissions.value = loginUser.permissions || [];
    } catch (error) {
      console.error("解析用户信息失败:", error);
      userInfo.value = null;
      permissions.value = [];
    }
  };

  // 检查是否有某个权限
  const hasPermission = (permissionCode) => {
    if (!permissionCode) return true;
    return permissions.value.includes(permissionCode);
  };

  // 检查是否是超级管理员
  const isSuperAdmin = computed(() => {
    return userInfo.value?.roleType === "超级管理员";
  });

  // 检查是否是普通员工
  const isNormalEmployee = computed(() => {
    return userInfo.value?.roleType === "普通员工";
  });

  // 检查是否是学员
  const isStudent = computed(() => {
    return userInfo.value?.role === "学员";
  });

  // 清空权限
  const clearPermissions = () => {
    permissions.value = [];
    userInfo.value = null;
  };

  return {
    permissions,
    userInfo,
    initPermissions,
    hasPermission,
    isSuperAdmin,
    isNormalEmployee,
    isStudent,
    clearPermissions,
  };
});
