<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  HomeFilled,
  Reading,
  ChatLineRound,
  Calendar,
  User,
  MagicStick,
  SwitchButton,
  Fold,
  Expand,
} from "@element-plus/icons-vue";
import { logoutApi } from "@/api/login";
import {
  closeLeaveWebSocket,
  initLeaveWebSocket,
} from "@/utils/leaveWebSocket";
import { parseLoginUser } from "@/utils/studentHelpers";
import AIChatDialog from "@/components/AIChatDialog.vue";

const router = useRouter();
const route = useRoute();

const loginUser = ref(parseLoginUser());
const isNavCollapsed = ref(false);
const aiDialogVisible = ref(false);

const loginName = computed(() => loginUser.value?.name || "同学");
const loginRoleText = computed(() => loginUser.value?.role || "学员");
const avatarText = computed(
  () => `${loginName.value}`.trim().slice(0, 1) || "同"
);

const navigationItems = [
  { path: "/student/home", label: "首页", icon: HomeFilled },
  { path: "/student/study", label: "学习站", icon: Reading },
  { path: "/student/forum", label: "论坛", icon: ChatLineRound },
  { path: "/student/leave", label: "请假申请", icon: Calendar },
  { path: "/student/profile", label: "个人信息", icon: User },
  { action: "ai", label: "AI 智能助手", icon: MagicStick },
];

const isActiveRoute = (item) => {
  if (!item.path) return false;
  return route.path === item.path || route.path.startsWith(`${item.path}/`);
};

const handleNavClick = (item) => {
  if (item.action === "ai") {
    aiDialogVisible.value = true;
    return;
  }
  if (item.path && route.path !== item.path) router.push(item.path);
};

const toggleNav = () => {
  isNavCollapsed.value = !isNavCollapsed.value;
};

const handleLeaveResult = (payload) => {
  if (!payload) return;
  const reason = payload.reason || "";
  if (payload.status === "approved" || payload.status === 1) {
    ElMessage.success(`请假申请已批准${reason ? `（${reason}）` : ""}`);
  } else if (payload.status === "rejected" || payload.status === 2) {
    ElMessage.warning(`请假申请被驳回${reason ? `（${reason}）` : ""}`);
  }
};

const logout = async () => {
  try {
    await ElMessageBox.confirm("确认退出登录吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    try {
      await logoutApi();
    } catch (e) {}
    localStorage.removeItem("loginUser");
    closeLeaveWebSocket();
    ElMessage.success("退出登录成功");
    router.push("/login");
  } catch (e) {
    if (e !== "cancel") {
      localStorage.removeItem("loginUser");
      closeLeaveWebSocket();
      router.push("/login");
    }
  }
};

onMounted(() => {
  if (!loginUser.value?.id) return;
  initLeaveWebSocket("student", loginUser.value.id, null, handleLeaveResult);
});

onUnmounted(() => {
  closeLeaveWebSocket();
});
</script>

<template>
  <div class="layout-shell">
    <div class="paper-texture" aria-hidden="true"></div>

    <el-container class="app-shell">
      <el-header class="topbar">
        <div class="brand-section" @click="router.push('/student/home')">
          <div class="brand-mark">
            <span class="brand-mark-glyph">T</span>
          </div>
          <div class="brand-copy">
            <span class="brand-eyebrow small-caps">Tails Student Portal</span>
            <span class="brand-title">学员成长中心</span>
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

          <div class="user-summary">
            <div class="user-avatar" aria-hidden="true">
              <span>{{ avatarText }}</span>
            </div>
            <div class="user-copy">
              <span class="user-greeting">{{ loginName }}</span>
              <span class="user-role small-caps">{{ loginRoleText }}</span>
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
              <p class="sidebar-desc">学员功能</p>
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

    <AIChatDialog v-model="aiDialogVisible" />
  </div>
</template>

<style scoped>
.layout-shell {
  position: relative;
  min-height: 100vh;
  background: var(--color-background);
  overflow-x: hidden;
  /* 学生端字色加深 / 字号上调，提升阅读舒适度 */
  --color-muted-foreground: #4d4d4d;
  --color-foreground: #111111;
  font-size: 15px;
}

.layout-shell :deep(.small-caps) {
  font-size: 11px;
}

.layout-shell :deep(.page-header__desc) {
  color: #3d3d3d;
  font-size: 15px;
}

.layout-shell :deep(.content-panel) {
  font-size: 15px;
}

.layout-shell :deep(h1),
.layout-shell :deep(h2),
.layout-shell :deep(h3) {
  color: #111111;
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

.body-shell {
  flex: 1;
  padding: var(--space-8) var(--space-10);
  gap: var(--space-8);
}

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
}

.nav-card:hover .nav-indicator {
  height: 14px;
}

.nav-card.active {
  background: var(--color-accent-soft);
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
}

.sidebar-footer {
  margin-top: auto;
  padding: var(--space-3);
  border-top: 1px solid var(--color-border);
  text-align: center;
  color: var(--color-muted-foreground);
  font-size: 10px;
}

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

.main-shell {
  padding: 0;
  min-width: 0;
}

.content-panel {
  min-height: calc(100vh - 72px - var(--space-8) * 2);
}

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
  .sidebar.collapsed .nav-label {
    display: initial;
  }
  .sidebar.collapsed .nav-card {
    justify-content: flex-start;
    padding: 10px var(--space-3) 10px 18px;
  }
}
</style>
