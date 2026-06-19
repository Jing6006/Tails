<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import { ElNotification } from "element-plus";
import { Bell, Document, ChatDotRound } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { getLatestNoticesApi } from "@/api/notice";
import {
  initLeaveWebSocket,
  closeLeaveWebSocket,
} from "@/utils/leaveWebSocket";

const router = useRouter();

const visible = ref(false);
const activeTab = ref("leave");

const latestNotices = ref([]);
const pendingLeaves = ref([]);

const loginUser = JSON.parse(localStorage.getItem("loginUser") || "{}");
const isStaff = computed(
  () => loginUser.username !== "admin" && loginUser.role !== "学员"
);
const isAdmin = computed(() => loginUser.username === "admin");
const canSeeBell = computed(() => isStaff.value || isAdmin.value);

// 已读标记：localStorage 记录最后查看的公告 id 与请假 id
const lastSeenNoticeId = ref(
  Number(localStorage.getItem("lastSeenNoticeId") || 0)
);
const lastSeenLeaveCount = ref(
  Number(localStorage.getItem("lastSeenLeaveCount") || 0)
);

const hasUnreadNotices = computed(() => {
  if (latestNotices.value.length === 0) return false;
  return latestNotices.value.some((n) => n.id > lastSeenNoticeId.value);
});

const hasUnreadLeaves = computed(() => {
  return pendingLeaves.value.length > lastSeenLeaveCount.value;
});

const hasAnyUnread = computed(
  () => hasUnreadNotices.value || hasUnreadLeaves.value
);

const totalUnread = computed(() => {
  let count = 0;
  if (hasUnreadNotices.value) {
    count += latestNotices.value.filter(
      (n) => n.id > lastSeenNoticeId.value
    ).length;
  }
  if (hasUnreadLeaves.value) {
    count += pendingLeaves.value.length - lastSeenLeaveCount.value;
  }
  return count;
});

const fetchNotices = async () => {
  try {
    const res = await getLatestNoticesApi();
    if (res && (res.code === 1 || res.code === true)) {
      latestNotices.value = res.data || [];
    }
  } catch (e) {
    console.error("加载公告失败:", e);
  }
};

const fetchPendingLeaves = async () => {
  try {
    const res = await request.get("/mobile/leave/list", {
      params: { page: 1, pageSize: 1000 },
    });
    if (res && res.code === 1 && res.data && res.data.rows) {
      pendingLeaves.value = res.data.rows.filter((it) => it.status === 0);
    }
  } catch (e) {
    console.error("加载请假待办失败:", e);
  }
};

const handleNewLeaveNotification = (data) => {
  fetchPendingLeaves();
  ElNotification({
    title: "新的请假申请",
    message: `${data.studentName} 提交了请假申请，请及时处理`,
    type: "warning",
    duration: 5000,
    position: "top-right",
    onClick: () => {
      visible.value = true;
      activeTab.value = "leave";
    },
  });
};

const togglePopover = () => {
  visible.value = !visible.value;
  if (visible.value) {
    markAsSeen();
  }
};

const markAsSeen = () => {
  if (latestNotices.value.length > 0) {
    const maxId = Math.max(...latestNotices.value.map((n) => n.id));
    lastSeenNoticeId.value = maxId;
    localStorage.setItem("lastSeenNoticeId", String(maxId));
  }
  lastSeenLeaveCount.value = pendingLeaves.value.length;
  localStorage.setItem(
    "lastSeenLeaveCount",
    String(pendingLeaves.value.length)
  );
};

const goLeaveApproval = () => {
  visible.value = false;
  router.push({ path: "/attendance", query: { tab: "leave" } });
};

const goNoticeDetail = (notice) => {
  // 派发事件让父级展示详情（简化处理：直接复制内容到剪贴板或跳转）
  // 这里采用最简单方案：直接关闭并触发自定义事件
  visible.value = false;
  emit("show-notice", notice);
};

const emit = defineEmits(["show-notice"]);

const formatDateTime = (str) => {
  if (!str) return "—";
  const d = new Date(str);
  const now = new Date();
  const diff = (now - d) / 1000;
  if (diff < 60) return "刚刚";
  if (diff < 3600) return `${Math.floor(diff / 60)} 分钟前`;
  if (diff < 86400) return `${Math.floor(diff / 3600)} 小时前`;
  if (diff < 86400 * 7) return `${Math.floor(diff / 86400)} 天前`;
  return d.toLocaleDateString();
};

const handleOutsideClick = (e) => {
  const popover = document.querySelector(".notification-popover");
  const trigger = document.querySelector(".notification-bell");
  if (
    popover &&
    !popover.contains(e.target) &&
    trigger &&
    !trigger.contains(e.target)
  ) {
    visible.value = false;
  }
};

onMounted(() => {
  if (!canSeeBell.value) return;
  fetchNotices();
  fetchPendingLeaves();
  initLeaveWebSocket("teacher", null, handleNewLeaveNotification, null);
  // 每 60 秒刷新
  refreshTimer = setInterval(() => {
    fetchNotices();
    fetchPendingLeaves();
  }, 60000);
  document.addEventListener("click", handleOutsideClick);
});

let refreshTimer = null;

onBeforeUnmount(() => {
  closeLeaveWebSocket();
  if (refreshTimer) clearInterval(refreshTimer);
  document.removeEventListener("click", handleOutsideClick);
});

defineExpose({
  refresh: () => {
    fetchNotices();
    fetchPendingLeaves();
  },
});
</script>

<template>
  <div v-if="canSeeBell" class="notification-bell-wrapper">
    <button
      class="notification-bell"
      :class="{ 'has-unread': hasAnyUnread, active: visible }"
      :aria-label="hasAnyUnread ? `${totalUnread} 条未读` : '通知中心'"
      @click.stop="togglePopover"
    >
      <el-icon><Bell /></el-icon>
      <span v-if="hasAnyUnread" class="unread-dot" aria-hidden="true"></span>
    </button>

    <transition name="popover">
      <div v-if="visible" class="notification-popover" @click.stop>
        <header class="popover-header">
          <div class="popover-eyebrow small-caps">Notifications</div>
          <h3 class="popover-title">消息中心</h3>
        </header>

        <div class="tab-strip">
          <button
            :class="['tab-btn', { active: activeTab === 'leave' }]"
            @click="activeTab = 'leave'"
          >
            <el-icon><Document /></el-icon>
            <span>待审批请假</span>
            <span
              v-if="pendingLeaves.length > 0"
              class="tab-count"
              :class="{ 'tab-count--unread': hasUnreadLeaves }"
              >{{ pendingLeaves.length }}</span
            >
          </button>
          <button
            :class="['tab-btn', { active: activeTab === 'notice' }]"
            @click="activeTab = 'notice'"
          >
            <el-icon><ChatDotRound /></el-icon>
            <span>系统公告</span>
            <span
              v-if="latestNotices.length > 0"
              class="tab-count"
              :class="{ 'tab-count--unread': hasUnreadNotices }"
              >{{ latestNotices.length }}</span
            >
          </button>
        </div>

        <div class="popover-body">
          <!-- 请假 -->
          <div v-show="activeTab === 'leave'" class="list-section">
            <div v-if="pendingLeaves.length === 0" class="empty-state">
              <span class="empty-mark">—</span>
              <p>暂无待审批请假</p>
            </div>
            <div v-else class="leave-list">
              <div
                v-for="leave in pendingLeaves.slice(0, 10)"
                :key="leave.id"
                class="list-item clickable"
                @click="goLeaveApproval"
              >
                <div class="list-item-head">
                  <span class="list-item-tag warning small-caps">待处理</span>
                  <span class="list-item-time">
                    {{ formatDateTime(leave.createTime || leave.startDate) }}
                  </span>
                </div>
                <div class="list-item-title">
                  {{ leave.studentName || "学员" }}
                  <span class="text-muted"> · 请假申请</span>
                </div>
                <div class="list-item-meta" v-if="leave.reason">
                  {{ leave.reason }}
                </div>
              </div>

              <div
                v-if="pendingLeaves.length > 10"
                class="list-more"
                @click="goLeaveApproval"
              >
                查看全部 {{ pendingLeaves.length }} 条 →
              </div>
            </div>
          </div>

          <!-- 公告 -->
          <div v-show="activeTab === 'notice'" class="list-section">
            <div v-if="latestNotices.length === 0" class="empty-state">
              <span class="empty-mark">—</span>
              <p>暂无公告</p>
            </div>
            <div v-else class="notice-list">
              <div
                v-for="(item, idx) in latestNotices"
                :key="item.id"
                class="list-item clickable"
                @click="goNoticeDetail(item)"
              >
                <div class="list-item-head">
                  <span
                    v-if="idx === 0"
                    class="list-item-tag accent small-caps"
                  >
                    最新
                  </span>
                  <span class="list-item-time">
                    {{ formatDateTime(item.createTime) }}
                  </span>
                </div>
                <div class="list-item-title">{{ item.title }}</div>
                <div class="list-item-meta">
                  {{ (item.content || "").substring(0, 60)
                  }}{{ (item.content || "").length > 60 ? "…" : "" }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <footer class="popover-footer">
          <span class="small-caps">Tails Notification Center</span>
        </footer>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.notification-bell-wrapper {
  position: relative;
  display: inline-flex;
}

.notification-bell {
  position: relative;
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

.notification-bell:hover,
.notification-bell.active {
  color: var(--color-accent);
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.notification-bell.has-unread::after {
  content: "";
  position: absolute;
  inset: 0;
  border-radius: inherit;
  box-shadow: 0 0 0 0 var(--color-accent);
  animation: ping 2s var(--ease-out) infinite;
  pointer-events: none;
  opacity: 0.35;
}

@keyframes ping {
  0% {
    box-shadow: 0 0 0 0 rgba(184, 134, 11, 0.4);
  }
  60% {
    box-shadow: 0 0 0 8px rgba(184, 134, 11, 0);
  }
  100% {
    box-shadow: 0 0 0 8px rgba(184, 134, 11, 0);
  }
}

.unread-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-danger);
  border: 1.5px solid var(--color-background);
  box-shadow: 0 0 0 1px var(--color-danger);
}

/* ============ Popover ============ */
.notification-popover {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  width: 380px;
  max-width: calc(100vw - 32px);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  z-index: 100;
  display: flex;
  flex-direction: column;
  max-height: 560px;
}

.popover-enter-active,
.popover-leave-active {
  transition: all var(--duration-base) var(--ease-out);
}

.popover-enter-from,
.popover-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

.popover-header {
  padding: var(--space-4) var(--space-5) var(--space-3);
  border-bottom: 1px solid var(--color-border);
}

.popover-eyebrow {
  color: var(--color-accent);
  font-size: 10px;
  letter-spacing: 0.18em;
  margin-bottom: 4px;
}

.popover-title {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 500;
  letter-spacing: -0.01em;
  color: var(--color-foreground);
}

/* ============ Tab 切换 ============ */
.tab-strip {
  display: flex;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-muted);
}

.tab-btn {
  flex: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: var(--space-3) var(--space-2);
  background: transparent;
  border: none;
  cursor: pointer;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.03em;
  color: var(--color-muted-foreground);
  position: relative;
  transition: color var(--duration-base) var(--ease-out);
}

.tab-btn:hover {
  color: var(--color-foreground);
}

.tab-btn.active {
  color: var(--color-foreground);
  background: var(--color-card);
}

.tab-btn.active::after {
  content: "";
  position: absolute;
  bottom: -1px;
  left: 20%;
  right: 20%;
  height: 2px;
  background: var(--color-accent);
}

.tab-btn .el-icon {
  font-size: 14px;
}

.tab-count {
  margin-left: 2px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 9px;
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0;
  background: var(--color-border);
  color: var(--color-muted-foreground);
}

.tab-count--unread {
  background: var(--color-accent);
  color: var(--color-accent-foreground);
}

/* ============ 列表 ============ */
.popover-body {
  flex: 1;
  overflow-y: auto;
  max-height: 380px;
}

.list-section {
  padding: var(--space-2);
}

.list-item {
  padding: var(--space-3) var(--space-3);
  border-radius: var(--radius-sm);
  border-bottom: 1px solid var(--color-border);
  transition: background var(--duration-base) var(--ease-out);
}

.list-item:last-child {
  border-bottom: none;
}

.list-item.clickable {
  cursor: pointer;
}

.list-item.clickable:hover {
  background: var(--color-muted);
}

.list-item-head {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: 6px;
}

.list-item-tag {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.12em;
  padding: 2px 6px;
  border-radius: var(--radius-sm);
}

.list-item-tag.warning {
  background: var(--color-accent-soft);
  color: var(--color-accent);
}

.list-item-tag.accent {
  background: var(--color-foreground);
  color: var(--color-card);
}

.list-item-time {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.05em;
  color: var(--color-muted-foreground);
}

.list-item-title {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1.4;
  letter-spacing: -0.005em;
}

.list-item-meta {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-muted-foreground);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.text-muted {
  color: var(--color-muted-foreground);
  font-weight: 400;
  font-family: var(--font-sans);
}

.list-more {
  margin-top: var(--space-2);
  padding: var(--space-3);
  text-align: center;
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--color-accent);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: background var(--duration-base) var(--ease-out);
}

.list-more:hover {
  background: var(--color-accent-soft);
}

/* ============ Empty ============ */
.empty-state {
  padding: var(--space-12) var(--space-5);
  text-align: center;
  color: var(--color-muted-foreground);
}

.empty-mark {
  display: inline-block;
  font-family: var(--font-serif);
  font-size: 24px;
  color: var(--color-border-strong);
  margin-bottom: var(--space-3);
}

.empty-state p {
  font-family: var(--font-serif);
  font-size: 14px;
  font-style: italic;
}

/* ============ Footer ============ */
.popover-footer {
  padding: var(--space-3) var(--space-5);
  border-top: 1px solid var(--color-border);
  text-align: center;
  color: var(--color-muted-foreground);
}

.popover-footer .small-caps {
  font-size: 10px;
  letter-spacing: 0.15em;
}

@media (max-width: 560px) {
  .notification-popover {
    right: -10px;
    width: 320px;
  }
}
</style>
