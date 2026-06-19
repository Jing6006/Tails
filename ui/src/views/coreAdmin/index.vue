<template>
  <div class="page-shell">
    <!-- 标题栏 -->
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Core Admin · 核心管理</div>
        <h1 class="page-header__title">核心管理</h1>
        <p class="page-header__desc">超级管理员账号与教师端功能配置中心。</p>
      </div>
    </header>

    <el-tabs v-model="activeTab" class="core-tabs">
      <!-- ========== 超级管理员账号 ========== -->
      <el-tab-pane label="超级管理员账号" name="admins">
        <div class="action-bar">
          <el-button type="primary" @click="openAddDialog">
            <el-icon><Plus /></el-icon>
            添加超级管理员
          </el-button>
          <el-button @click="loadSuperAdmins">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>

        <el-card class="admin-list-card">
          <template #header>
            <div class="card-header">
              <span>超级管理员列表</span>
              <span class="count">共 {{ superAdmins.length }} 个</span>
            </div>
          </template>

          <el-table :data="superAdmins" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="150" />
            <el-table-column prop="name" label="姓名" width="150" />
            <el-table-column prop="phone" label="手机号" width="150" />
            <el-table-column prop="roleType" label="角色" width="120">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.roleType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEditDialog(row)">
                  编辑信息
                </el-button>
                <el-button link type="warning" @click="openPasswordDialog(row)">
                  修改密码
                </el-button>
                <el-popconfirm
                  title="确定删除该超级管理员吗？"
                  confirm-button-text="确定"
                  cancel-button-text="取消"
                  @confirm="handleDeleteSuperAdmin(row.id)"
                >
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- ========== 教师端功能配置 ========== -->
      <el-tab-pane label="教师端功能配置" name="permissions">
        <el-alert
          class="perm-alert"
          type="info"
          :closable="false"
          show-icon
          title="说明：勾选下列功能，普通员工（教师）登录后将看到对应的菜单与首页卡片；取消勾选则隐藏。配置保存后，教师下次登录时生效。"
        />

        <div class="action-bar">
          <el-button @click="loadRolePermissions">
            <el-icon><Refresh /></el-icon>
            重新加载
          </el-button>
          <el-button
            type="primary"
            :loading="permSaving"
            @click="saveRolePermissions"
          >
            <el-icon><Check /></el-icon>
            保存配置
          </el-button>
          <el-button @click="selectAllPermissions">全选</el-button>
          <el-button @click="clearAllPermissions">全不选</el-button>
        </div>

        <el-card class="perm-card" v-loading="permLoading">
          <template #header>
            <div class="card-header">
              <span>普通员工（教师）可见功能</span>
              <span class="count"
                >已勾选 {{ selectedPermissions.length }} /
                {{ allPermissions.length }} 项</span
              >
            </div>
          </template>

          <el-checkbox-group v-model="selectedPermissions" class="perm-grid">
            <el-checkbox
              v-for="p in allPermissions"
              :key="p.permissionCode"
              :value="p.permissionCode"
              :label="p.permissionCode"
              class="perm-item"
            >
              <div class="perm-item-inner">
                <span class="perm-name">{{ p.permissionName }}</span>
                <span class="perm-code">{{ p.permissionCode }}</span>
              </div>
            </el-checkbox>
          </el-checkbox-group>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加超级管理员对话框 -->
    <el-dialog
      v-model="isAddDialogVisible"
      title="添加超级管理员"
      width="500px"
    >
      <el-form
        :model="addForm"
        :rules="addRules"
        ref="addFormRef"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="addForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="isAddDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑信息对话框 -->
    <el-dialog
      v-model="isEditDialogVisible"
      title="编辑管理员信息"
      width="500px"
    >
      <el-form
        :model="editForm"
        :rules="editRules"
        ref="editFormRef"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" placeholder="请输入新用户名" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="isEditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="isPasswordDialogVisible" title="修改密码" width="500px">
      <el-form
        :model="passwordForm"
        :rules="passwordRules"
        ref="passwordFormRef"
        label-width="100px"
      >
        <el-form-item label="用户名">
          <el-input v-model="passwordForm.username" disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="isPasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPasswordForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Refresh, Check } from "@element-plus/icons-vue";
import {
  getSuperAdminList,
  addSuperAdmin,
  updateSuperAdmin,
  changeSuperAdminPassword,
  deleteSuperAdmin,
  getAllPermissions,
  getRolePermissions,
  updateRolePermissions,
} from "@/api/coreAdmin";

const activeTab = ref("admins");
const superAdmins = ref([]);
const isAddDialogVisible = ref(false);
const isEditDialogVisible = ref(false);
const isPasswordDialogVisible = ref(false);

const addFormRef = ref(null);
const editFormRef = ref(null);
const passwordFormRef = ref(null);

const addForm = ref({
  username: "",
  password: "",
  name: "",
  phone: "",
});

const editForm = ref({
  id: null,
  username: "",
  name: "",
  phone: "",
});

const passwordForm = ref({
  id: null,
  username: "",
  newPassword: "",
  confirmPassword: "",
});

// ========== 教师端权限配置 ==========
const TARGET_ROLE = "普通员工";
const allPermissions = ref([]);
const selectedPermissions = ref([]);
const permLoading = ref(false);
const permSaving = ref(false);

// 表单验证规则
const addRules = {
  username: [
    { required: true, message: "用户名不能为空", trigger: "blur" },
    {
      min: 3,
      max: 20,
      message: "用户名长度在 3 到 20 个字符",
      trigger: "blur",
    },
  ],
  password: [
    { required: true, message: "密码不能为空", trigger: "blur" },
    { min: 6, message: "密码长度至少 6 个字符", trigger: "blur" },
  ],
  name: [{ required: true, message: "姓名不能为空", trigger: "blur" }],
};

const editRules = {
  username: [
    { required: true, message: "用户名不能为空", trigger: "blur" },
    {
      min: 3,
      max: 20,
      message: "用户名长度在 3 到 20 个字符",
      trigger: "blur",
    },
  ],
  name: [{ required: true, message: "姓名不能为空", trigger: "blur" }],
};

const passwordRules = {
  newPassword: [
    { required: true, message: "新密码不能为空", trigger: "blur" },
    { min: 6, message: "密码长度至少 6 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "确认密码不能为空", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error("两次输入密码不一致"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
};

// 加载超级管理员列表
const loadSuperAdmins = async () => {
  try {
    const result = await getSuperAdminList();
    if (result.code === 1) {
      superAdmins.value = result.data || [];
    } else {
      ElMessage.error(result.msg || "加载失败");
    }
  } catch (error) {
    ElMessage.error("加载超级管理员列表失败");
  }
};

// 打开添加对话框
const openAddDialog = () => {
  addForm.value = { username: "", password: "", name: "", phone: "" };
  isAddDialogVisible.value = true;
};

// 提交添加表单
const submitAddForm = async () => {
  if (!addFormRef.value) return;

  await addFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const result = await addSuperAdmin(addForm.value);
        if (result.code === 1) {
          ElMessage.success("超级管理员添加成功");
          isAddDialogVisible.value = false;
          loadSuperAdmins();
        } else {
          ElMessage.error(result.msg || "添加失败");
        }
      } catch (error) {
        ElMessage.error("添加超级管理员失败");
      }
    }
  });
};

// 打开编辑对话框
const openEditDialog = (row) => {
  editForm.value = {
    id: row.id,
    username: row.username,
    name: row.name,
    phone: row.phone,
  };
  isEditDialogVisible.value = true;
};

// 提交编辑表单
const submitEditForm = async () => {
  if (!editFormRef.value) return;

  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const result = await updateSuperAdmin(editForm.value);
        if (result.code === 1) {
          ElMessage.success("管理员信息修改成功");
          isEditDialogVisible.value = false;
          loadSuperAdmins();
        } else {
          ElMessage.error(result.msg || "修改失败");
        }
      } catch (error) {
        ElMessage.error("修改管理员信息失败");
      }
    }
  });
};

// 打开密码修改对话框
const openPasswordDialog = (row) => {
  passwordForm.value = {
    id: row.id,
    username: row.username,
    newPassword: "",
    confirmPassword: "",
  };
  isPasswordDialogVisible.value = true;
};

// 提交密码修改表单
const submitPasswordForm = async () => {
  if (!passwordFormRef.value) return;

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const result = await changeSuperAdminPassword({
          id: passwordForm.value.id,
          newPassword: passwordForm.value.newPassword,
        });
        if (result.code === 1) {
          ElMessage.success("密码修改成功");
          isPasswordDialogVisible.value = false;
          passwordForm.value = {
            id: null,
            username: "",
            newPassword: "",
            confirmPassword: "",
          };
        } else {
          ElMessage.error(result.msg || "修改失败");
        }
      } catch (error) {
        ElMessage.error("修改密码失败");
      }
    }
  });
};

// 删除超级管理员
const handleDeleteSuperAdmin = async (id) => {
  try {
    const result = await deleteSuperAdmin(id);
    if (result.code === 1) {
      ElMessage.success("超级管理员删除成功");
      loadSuperAdmins();
    } else {
      ElMessage.error(result.msg || "删除失败");
    }
  } catch (error) {
    ElMessage.error("删除超级管理员失败");
  }
};

// 加载教师端权限配置
const loadRolePermissions = async () => {
  permLoading.value = true;
  try {
    const [allRes, roleRes] = await Promise.all([
      getAllPermissions(),
      getRolePermissions(TARGET_ROLE),
    ]);
    if (allRes.code === 1) {
      allPermissions.value = allRes.data || [];
    } else {
      ElMessage.error(allRes.msg || "加载权限项失败");
    }
    if (roleRes.code === 1) {
      selectedPermissions.value = roleRes.data?.permissions || [];
    } else {
      ElMessage.error(roleRes.msg || "加载角色权限失败");
    }
  } catch (error) {
    ElMessage.error("加载权限配置失败");
  } finally {
    permLoading.value = false;
  }
};

const selectAllPermissions = () => {
  selectedPermissions.value = allPermissions.value.map((p) => p.permissionCode);
};

const clearAllPermissions = () => {
  selectedPermissions.value = [];
};

const saveRolePermissions = async () => {
  try {
    await ElMessageBox.confirm(
      `将更新「${TARGET_ROLE}」的可见功能为 ${selectedPermissions.value.length} 项。教师下次登录时生效，确定保存吗？`,
      "确认保存",
      { type: "warning" }
    );
  } catch {
    return;
  }
  permSaving.value = true;
  try {
    const result = await updateRolePermissions({
      roleType: TARGET_ROLE,
      permissions: selectedPermissions.value,
    });
    if (result.code === 1) {
      ElMessage.success("配置已保存，教师下次登录后生效");
    } else {
      ElMessage.error(result.msg || "保存失败");
    }
  } catch (error) {
    ElMessage.error("保存失败");
  } finally {
    permSaving.value = false;
  }
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return "";
  return new Date(time).toLocaleString("zh-CN");
};

onMounted(() => {
  loadSuperAdmins();
  loadRolePermissions();
});
</script>

<style scoped>
.core-tabs {
  margin-top: var(--space-3);
}

.action-bar {
  margin-bottom: var(--space-5);
  display: flex;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.admin-list-card,
.perm-card {
  border-radius: var(--radius-lg);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 500;
  letter-spacing: -0.01em;
  color: var(--color-foreground);
}

.count {
  font-family: var(--font-mono);
  color: var(--color-muted-foreground);
  font-size: 11px;
  letter-spacing: 0.1em;
  font-weight: 400;
}

.perm-alert {
  margin-bottom: var(--space-4);
  border-radius: var(--radius-md);
}

.perm-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: var(--space-3);
  width: 100%;
}

.perm-grid :deep(.el-checkbox) {
  height: auto;
  margin-right: 0;
}

.perm-item {
  margin: 0 !important;
  padding: var(--space-3) var(--space-4);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-card);
  transition: all var(--duration-base) var(--ease-out);
  display: flex;
  align-items: flex-start;
}

.perm-item:hover {
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.perm-item :deep(.el-checkbox__label) {
  width: 100%;
  padding-left: 8px;
}

.perm-item-inner {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.4;
}

.perm-name {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 500;
  color: var(--color-foreground);
  letter-spacing: -0.01em;
}

.perm-code {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-muted-foreground);
  letter-spacing: 0.05em;
}
</style>
