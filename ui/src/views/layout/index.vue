<script setup>
import { ref, onMounted, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter, useRoute } from "vue-router";
import { usePermissionStore } from "@/stores/permission";
import {
  HomeFilled,
  Monitor,
  Menu,
  User,
  Calendar,
  SwitchButton,
  Fold,
  Expand,
  Bell,
  Reading,
  DataAnalysis,
  ChatLineRound,
  Setting,
  ChatDotRound,
  MagicStick,
} from "@element-plus/icons-vue";
import { logoutApi } from "@/api/login";
import NotificationBell from "@/components/NotificationBell.vue";
import AIChatDialog from "@/components/AIChatDialog.vue";

const router = useRouter();
const route = useRoute();
const permissionStore = usePermissionStore();

const loginName = ref("");
const loginRole = ref("");
const isNavCollapsed = ref(false);
const aiDialogVisible = ref(false);
const noticeDetailVisible = ref(false);
const selectedNotice = ref({});

// 菜单项：AI 智能问答位于 monitor 与 coreAdmin 之间
const allNavigationItems = [
  {
    path: "/index",
    label: "首页",
    icon: Monitor,
    exact: true,
    permission: null,
  },
  { path: "/dept", label: "部门管理", icon: Menu, permission: "dept_manage" },
  {
    path: "/clazz",
    label: "班级管理",
    icon: HomeFilled,
    permission: "clazz_manage",
  },
  { path: "/emp", label: "员工管理", icon: User, permission: "emp_manage" },
  {
    path: "/attendance",
    label: "考勤管理",
    icon: Calendar,
    prefix: true,
    permission: "attendance_manage",
  },
  { path: "/stu", label: "学员管理", icon: User, permission: "stu_manage" },
  {
    path: "/forum",
    label: "论坛管理",
    icon: ChatLineRound,
    permission: "forum_manage",
  },
  {
    path: "/notice",
    label: "公告管理",
    icon: Bell,
    permission: "forum_manage",
  },
  {
    path: "/admin/study",
    label: "学习站",
    icon: Reading,
    permission: "study_manage",
  },
  {
    path: "/portrait",
    label: "成长画像",
    icon: Bell,
    permission: "report_view",
  },
  {
    path: "/log",
    label: "日志统计",
    icon: DataAnalysis,
    permission: "log_view",
  },
  {
    path: "/monitor",
    label: "系统监控",
    icon: Monitor,
    permission: "core_admin",
    superAdminOnly: true,
  },
  {
    action: "ai",
    label: "AI 智能问答",
    icon: MagicStick,
    permission: null,
    alwaysVisible: true,
  },
  {
    path: "/core-admin",
    label: "核心管理",
    icon: Setting,
    permission: "core_admin",
    superAdminOnly: true,
  },
];

const navigationItems = computed(() => {
  return allNavigationItems.filter((item) => {
    if (item.alwaysVisible) return true;
    if (item.exact && item.path === "/index") return true;
    if (item.superAdminOnly) {
      return permissionStore.isSuperAdmin;
    }
    return permissionStore.hasPermission(item.permission);
  });
});

const isActiveRoute = (item) => {
  if (!item.path) return false;
  if (item.prefix) return route.path.startsWith(item.path);
  if (item.exact) return route.path === item.path;
  return route.path === item.path;
};

const handleNavClick = (item) => {
  if (item.action === "ai") {
    aiDialogVisible.value = true;
    return;
  }
  if (item.path) router.push(item.path);
};

const toggleNav = () => {
  isNavCollapsed.value = !isNavCollapsed.value;
};

const showNoticeDetail = (notice) => {
  selectedNotice.value = notice;
  noticeDetailVisible.value = true;
};

onMounted(() => {
  permissionStore.initPermissions();

  const loginUser = JSON.parse(localStorage.getItem("loginUser") || "{}");
  if (loginUser) {
    loginName.value = loginUser.name;
    loginRole.value = loginUser.roleType || loginUser.role || "用户";
  }
});

const logout = async () => {
  try {
    await ElMessageBox.confirm("确认退出登录吗?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });

    await logoutApi();
    localStorage.removeItem("loginUser");
    permissionStore.clearPermissions();
    ElMessage.success("退出登录成功");
    router.push("/login");
  } catch (error) {
    if (error !== "cancel") {
      localStorage.removeItem("loginUser");
      permissionStore.clearPermissions();
      ElMessage.success("退出登录成功");
      router.push("/login");
    }
  }
};
</script>

<template>
  <div class="layout-shell">
    <div class="paper-texture" aria-hidden="true"></div>

    <el-container class="app-shell">
      <el-header class="topbar">
        <div class="brand-section" @click="router.push('/index')">
          <div class="brand-mark">
            <span class="brand-mark-glyph">T</span>
          </div>
          <div class="brand-copy">
            <span class="brand-eyebrow small-caps">Tails Management Suite</span>
            <span class="brand-title">培训机构学员管理系统</span>
          </div>
        </div>

        <div class="topbar-actions">
          <button
            class="nav-toggle"
            @click="toggleNav"
            :aria-label="isNavCollapsed ? '展开导航' : '收起导航'"
          >
            <el-icon
              ><component :is="isNavCollapsed ? Expand : Fold"
            /></el-icon>
          </button>

          <NotificationBell @show-notice="showNoticeDetail" />

          <div class="user-summary">
            <div class="user-avatar" aria-hidden="true">
              <span>{{ (loginName || "用户").charAt(0) }}</span>
            </div>
            <div class="user-copy">
              <span class="user-greeting">{{ loginName || "用户" }}</span>
              <span class="user-role small-caps">{{ loginRole }}</span>
            </div>
          </div>

          <button class="logout-btn" @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出</span>
          </button>
        </div>
      </el-header>

      <el-container class="body-shell">
        <aside :class="['sidebar', { collapsed: isNavCollapsed }]">
          <div class="sidebar-panel">
            <div class="sidebar-header">
              <div class="section-label section-label--left">
                <span>Navigation</span>
              </div>
              <p class="sidebar-desc">功能模块</p>
            </div>

            <nav class="nav-list">
              <button
                v-for="item in navigationItems"
                :key="item.path || item.action"
                :class="['nav-card', { active: isActiveRoute(item) }]"
                @click="handleNavClick(item)"
              >
                <span class="nav-indicator" aria-hidden="true"></span>
                <span class="nav-icon">
                  <el-icon><component :is="item.icon" /></el-icon>
                </span>
                <span class="nav-label">{{ item.label }}</span>
              </button>
            </nav>

            <div class="sidebar-footer">
              <span class="small-caps">Est. 2025</span>
            </div>
          </div>
        </aside>

        <el-main class="main-shell">
          <div class="content-panel">
            <router-view />
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- AI 智能问答弹窗 -->
    <AIChatDialog v-model="aiDialogVisible" />

    <!-- 公告详情弹窗（由 NotificationBell 触发） -->
    <el-dialog
      v-model="noticeDetailVisible"
      :title="selectedNotice.title"
      width="600px"
      append-to-body
      destroy-on-close
      class="notice-detail-dialog"
    >
      <div class="notice-detail-content">
        <div class="detail-meta">
          <span class="detail-time">
            <el-icon><Calendar /></el-icon>
            发布时间：{{
              selectedNotice.createTime
                ? new Date(selectedNotice.createTime).toLocaleString()
                : "-"
            }}
          </span>
          <span class="detail-author" v-if="selectedNotice.createUserName">
            <el-icon><User /></el-icon>
            发布人：{{ selectedNotice.createUserName }}
          </span>
        </div>
        <el-divider />
        <div
          class="detail-text"
          v-html="(selectedNotice.content || '').replace(/\n/g, '<br>')"
        ></div>
      </div>
      <template #footer>
        <el-button @click="noticeDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.layout-shell {
  position: relative;
  min-height: 100vh;
  background: var(--color-background);
  overflow-x: hidden;
}

.paper-texture {
  position: fixed;
  inset: 0;
  pointer-events: none;
  opacity: 0.3;
  z-index: 0;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='160' height='160'><filter id='n'><feTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='2' stitchTiles='stitch'/><feColorMatrix values='0 0 0 0 0.65 0 0 0 0 0.55 0 0 0 0 0.35 0 0 0 0.05 0'/></filter><rect width='100%25' height='100%25' filter='url(%23n)'/></svg>");
  background-size: 160px 160px;
}

.app-shell {
  position: relative;
  z-index: 1;
  min-height: 100vh;
}

/* ============ 顶栏 ============ */
.topbar {
  height: 72px;
  padding: 0 var(--space-10);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-6);
  background: var(--color-background);
  border-bottom: 1px solid var(--color-border);
  position: relative;
}

.topbar::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 1px;
  background: linear-gradient(
    to right,
    transparent 0%,
    var(--color-accent) 50%,
    transparent 100%
  );
  opacity: 0.4;
}

.brand-section {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  cursor: pointer;
  min-width: 0;
}

.brand-mark {
  width: 40px;
  height: 40px;
  border: 1px solid var(--color-foreground);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  flex-shrink: 0;
  transition: border-color var(--duration-base) var(--ease-out);
}

.brand-mark::after {
  content: "";
  position: absolute;
  inset: 3px;
  border: 1px solid var(--color-accent);
  transition: inset var(--duration-base) var(--ease-out);
}

.brand-section:hover .brand-mark::after {
  inset: 2px;
}

.brand-mark-glyph {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1;
  z-index: 1;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.brand-eyebrow {
  color: var(--color-muted-foreground);
  font-size: 10px;
  letter-spacing: 0.18em;
}

.brand-title {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1.2;
  letter-spacing: -0.01em;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.nav-toggle {
  width: 36px;
  height: 36px;
  border: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-foreground);
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.nav-toggle:hover {
  color: var(--color-accent);
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.user-summary {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: 6px var(--space-3) 6px 6px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-card);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  background: var(--color-foreground);
  color: var(--color-card);
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 500;
  flex-shrink: 0;
}

.user-copy {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.user-greeting {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1.2;
}

.user-role {
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-accent);
}

.logout-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 36px;
  padding: 0 14px;
  background: transparent;
  color: var(--color-foreground);
  border: 1px solid var(--color-foreground);
  border-radius: var(--radius-sm);
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.03em;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.logout-btn:hover {
  color: var(--color-accent);
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.logout-btn .el-icon {
  font-size: 14px;
}

/* ============ Body ============ */
.body-shell {
  flex: 1;
  padding: var(--space-8) var(--space-10);
  gap: var(--space-8);
}

/* ============ 侧栏 ============ */
.sidebar {
  width: 240px;
  flex: 0 0 240px;
  transition: width var(--duration-slow) var(--ease-out),
    flex-basis var(--duration-slow) var(--ease-out);
}

.sidebar.collapsed {
  width: 80px;
  flex-basis: 80px;
}

.sidebar-panel {
  height: 100%;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6) var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.sidebar-header {
  padding: 0 var(--space-3) var(--space-4);
  border-bottom: 1px solid var(--color-border);
}

.sidebar-header .section-label {
  margin: 0 0 var(--space-2);
}

.sidebar-header .section-label > span {
  font-size: 10px;
  letter-spacing: 0.2em;
}

.sidebar-desc {
  font-family: var(--font-serif);
  font-size: 15px;
  color: var(--color-foreground);
  letter-spacing: -0.01em;
}

.nav-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-card {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: 10px var(--space-3) 10px 18px;
  background: transparent;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  text-align: left;
  transition: background var(--duration-base) var(--ease-out),
    color var(--duration-base) var(--ease-out);
  color: var(--color-foreground);
  font-family: var(--font-sans);
}

.nav-indicator {
  position: absolute;
  left: 6px;
  top: 50%;
  transform: translateY(-50%);
  width: 2px;
  height: 0;
  background: var(--color-accent);
  transition: height var(--duration-base) var(--ease-out);
}

.nav-card:hover {
  background: var(--color-muted);
  color: var(--color-foreground);
}

.nav-card:hover .nav-indicator {
  height: 14px;
}

.nav-card.active {
  background: var(--color-accent-soft);
  color: var(--color-foreground);
}

.nav-card.active .nav-indicator {
  height: 60%;
}

.nav-icon {
  width: 22px;
  height: 22px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: var(--color-muted-foreground);
  flex-shrink: 0;
  transition: color var(--duration-base) var(--ease-out);
}

.nav-card:hover .nav-icon {
  color: var(--color-foreground);
}

.nav-card.active .nav-icon {
  color: var(--color-accent);
}

.nav-label {
  font-size: 14px;
  font-weight: 400;
  letter-spacing: 0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.nav-card.active .nav-label {
  font-weight: 500;
  color: var(--color-foreground);
}

.sidebar-footer {
  margin-top: auto;
  padding: var(--space-3);
  border-top: 1px solid var(--color-border);
  text-align: center;
  color: var(--color-muted-foreground);
  font-size: 10px;
}

/* 收起状态 */
.sidebar.collapsed .sidebar-header,
.sidebar.collapsed .nav-label,
.sidebar.collapsed .sidebar-footer {
  display: none;
}

.sidebar.collapsed .nav-card {
  justify-content: center;
  padding: 10px;
}

.sidebar.collapsed .nav-indicator {
  left: 2px;
}

.sidebar.collapsed .sidebar-panel {
  padding: var(--space-4) var(--space-2);
}

/* ============ 主内容 ============ */
.main-shell {
  padding: 0;
  min-width: 0;
}

.content-panel {
  min-height: calc(100vh - 72px - var(--space-8) * 2);
}

/* ============ 响应式 ============ */
@media (max-width: 1200px) {
  .topbar {
    padding: 0 var(--space-6);
  }

  .body-shell {
    padding: var(--space-6);
    gap: var(--space-5);
  }

  .sidebar {
    width: 220px;
    flex-basis: 220px;
  }
}

@media (max-width: 992px) {
  .topbar {
    height: auto;
    flex-direction: column;
    align-items: stretch;
    padding: var(--space-4) var(--space-5);
    gap: var(--space-3);
  }

  .topbar-actions {
    justify-content: space-between;
    flex-wrap: wrap;
  }

  .body-shell {
    flex-direction: column;
  }

  .sidebar,
  .sidebar.collapsed {
    width: 100%;
    flex-basis: auto;
  }

  .sidebar-panel {
    padding: var(--space-4);
  }

  .nav-list {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--space-2);
  }

  .sidebar.collapsed .sidebar-header,
  .sidebar.collapsed .nav-label,
  .sidebar.collapsed .sidebar-footer {
    display: initial;
  }

  .sidebar.collapsed .nav-card {
    justify-content: flex-start;
    padding: 10px var(--space-3) 10px 18px;
  }
}

@media (max-width: 720px) {
  .brand-eyebrow {
    display: none;
  }

  .brand-title {
    font-size: 15px;
  }

  .user-copy {
    display: none;
  }

  .nav-list {
    grid-template-columns: 1fr;
  }

  .logout-btn span {
    display: none;
  }

  .logout-btn {
    width: 36px;
    padding: 0;
  }
}

/* ============ 公告详情弹窗 ============ */
.notice-detail-content {
  padding: 0 var(--space-2);
}

.detail-meta {
  display: flex;
  gap: var(--space-5);
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
  font-size: 12px;
  letter-spacing: 0.05em;
}

.detail-meta .el-icon {
  vertical-align: middle;
  margin-right: 4px;
  color: var(--color-accent);
}

.detail-text {
  font-size: 15px;
  line-height: var(--leading-relaxed);
  color: var(--color-foreground);
  white-space: pre-line;
  word-break: break-all;
  margin-top: var(--space-4);
}
</style>
