<script setup>
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import {
  Calendar,
  ChatLineRound,
  Document,
  HomeFilled,
  Reading,
  Refresh,
  School,
  TrophyBase,
  User,
} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {
  buildAvatarText,
  isSuccess,
  normalizeNumber,
  normalizePerformanceLogs,
  parseLoginUser,
} from "@/utils/studentHelpers";

const loginUser = ref(parseLoginUser());
const studentProfile = ref({});
const performanceLogs = ref([]);
const performanceScore = ref(100);
const loading = ref(false);
const logsLoading = ref(false);

const displayName = computed(
  () => studentProfile.value.name || loginUser.value?.name || "同学"
);
const avatarText = computed(() => buildAvatarText(displayName.value));
const roleText = computed(
  () => studentProfile.value.roleType || loginUser.value?.role || "学员"
);
const classText = computed(
  () => studentProfile.value.clazzName || loginUser.value?.clazzName || "未分班"
);

const scoreLabel = computed(() => {
  if (performanceScore.value >= 90) return "表现卓越";
  if (performanceScore.value >= 75) return "表现良好";
  if (performanceScore.value >= 60) return "及格";
  return "需要改进";
});

const profileItems = computed(() => [
  { label: "姓名", value: studentProfile.value.name || "--", icon: User },
  {
    label: "性别",
    value:
      studentProfile.value.gender === 1
        ? "男"
        : studentProfile.value.gender === 2
        ? "女"
        : "--",
    icon: User,
  },
  {
    label: "手机号",
    value: studentProfile.value.phone || "--",
    icon: ChatLineRound,
  },
  { label: "所在班级", value: classText.value, icon: School },
  {
    label: "学号",
    value: studentProfile.value.id || loginUser.value?.id || "--",
    icon: Document,
  },
  {
    label: "入学时间",
    value:
      studentProfile.value.entryDate || studentProfile.value.createTime || "--",
    icon: Calendar,
  },
]);

const fetchProfile = async () => {
  if (!loginUser.value?.id) return;
  loading.value = true;
  try {
    const res = await request.get(`/students/${loginUser.value.id}`);
    if (isSuccess(res)) {
      studentProfile.value = res.data || {};
      performanceScore.value = Math.max(
        0,
        100 - normalizeNumber(res.data?.violationScore)
      );
    }
  } catch (error) {
  } finally {
    loading.value = false;
  }
};

const fetchLogs = async () => {
  if (!loginUser.value?.id) return;
  logsLoading.value = true;
  try {
    const res = await request.get(`/students/performance/my`, {
      params: { studentId: loginUser.value.id },
    });
    performanceLogs.value = isSuccess(res)
      ? normalizePerformanceLogs(res.data)
      : [];
  } catch (error) {
    performanceLogs.value = [];
  } finally {
    logsLoading.value = false;
  }
};

const refresh = async () => {
  await Promise.all([fetchProfile(), fetchLogs()]);
  ElMessage.success("个人信息已刷新");
};

onMounted(() => {
  fetchProfile();
  fetchLogs();
});
</script>

<template>
  <div class="profile-page">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Profile · 个人信息</div>
        <h1 class="page-header__title">关于我</h1>
        <p class="page-header__desc">
          查看基本信息、表现分数与德育记录 — 持续累积你的成长档案。
        </p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="Refresh" @click="refresh">刷新</el-button>
      </div>
    </header>

    <section class="hero-row">
      <article class="identity-card">
        <div class="identity-card__avatar">{{ avatarText }}</div>
        <div class="identity-card__copy">
          <div class="identity-card__name">{{ displayName }}</div>
          <div class="identity-card__role small-caps">
            {{ roleText }} · {{ classText }}
          </div>
          <div class="identity-card__id">
            学号 · {{ studentProfile.id || loginUser.id || "--" }}
          </div>
        </div>
        <div class="identity-card__mark">
          <span class="small-caps">Tails</span>
          <span class="identity-card__year">{{
            new Date().getFullYear()
          }}</span>
        </div>
      </article>

      <article class="score-card">
        <div class="score-card__head">
          <span class="section-label section-label--left"
            ><span>Performance</span></span
          >
          <span class="score-card__label">{{ scoreLabel }}</span>
        </div>
        <div class="score-card__main">
          <div class="score-card__icon">
            <el-icon><TrophyBase /></el-icon>
          </div>
          <div class="score-card__num">
            {{ performanceScore }}
            <span>/ 100</span>
          </div>
        </div>
        <div class="score-card__bar">
          <div
            class="score-card__bar-fill"
            :style="{ width: `${performanceScore}%` }"
          ></div>
        </div>
        <div class="score-card__hint small-caps">
          每一项违规会扣除相应分数，每条德育记录都会同步到此处。
        </div>
      </article>
    </section>

    <section class="info-grid">
      <article class="info-panel" v-loading="loading">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>Basic Info</span></span
          >
          <span class="panel-head__title">基础信息</span>
        </div>
        <ul class="info-list">
          <li v-for="item in profileItems" :key="item.label">
            <span class="info-icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </span>
            <span class="info-label small-caps">{{ item.label }}</span>
            <span class="info-value">{{ item.value }}</span>
          </li>
        </ul>
      </article>

      <article class="logs-panel" v-loading="logsLoading">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>Records</span></span
          >
          <span class="panel-head__title">德育记录</span>
        </div>
        <div class="logs-list">
          <el-empty
            v-if="!logsLoading && !performanceLogs.length"
            description="暂无德育记录"
          />
          <div
            v-for="log in performanceLogs"
            :key="log.id"
            :class="[
              'log-item',
              log.score < 0 ? 'log-item--minus' : 'log-item--plus',
            ]"
          >
            <div class="log-item__score">
              {{ log.score > 0 ? "+" : "" }}{{ log.score }}
            </div>
            <div class="log-item__body">
              <div class="log-item__reason">{{ log.reason }}</div>
              <div class="log-item__time small-caps">{{ log.createTime }}</div>
            </div>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: var(--space-4);
}

.hero-row {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: var(--space-5);
}

.identity-card {
  position: relative;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-6) var(--space-7);
  display: flex;
  align-items: center;
  gap: var(--space-5);
  overflow: hidden;
}

.identity-card::before {
  content: "";
  position: absolute;
  inset: auto -40px -60px auto;
  width: 200px;
  height: 200px;
  border: 1px solid var(--color-accent);
  border-radius: 50%;
  opacity: 0.15;
}

.identity-card__avatar {
  width: 80px;
  height: 80px;
  border: 1px solid var(--color-foreground);
  background: var(--color-accent-soft);
  color: var(--color-foreground);
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 36px;
  flex-shrink: 0;
  position: relative;
}

.identity-card__avatar::after {
  content: "";
  position: absolute;
  inset: 4px;
  border: 1px solid var(--color-accent);
}

.identity-card__copy {
  flex: 1;
  min-width: 0;
}

.identity-card__name {
  font-family: var(--font-serif);
  font-size: 32px;
  color: var(--color-foreground);
  line-height: 1.1;
  letter-spacing: -0.02em;
}

.identity-card__role {
  margin-top: 6px;
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--color-accent);
}

.identity-card__id {
  margin-top: 8px;
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-muted-foreground);
}

.identity-card__mark {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  font-size: 11px;
  letter-spacing: 0.2em;
  color: var(--color-muted-foreground);
  position: relative;
  z-index: 1;
}

.identity-card__year {
  font-family: var(--font-serif);
  font-size: 24px;
  color: var(--color-foreground);
  letter-spacing: 0;
}

.score-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.score-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.score-card__label {
  font-family: var(--font-serif);
  font-size: 16px;
  color: var(--color-foreground);
}

.score-card__main {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.score-card__icon {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 1px solid var(--color-accent);
  color: var(--color-accent);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.score-card__num {
  font-family: var(--font-serif);
  font-size: 54px;
  color: var(--color-foreground);
  letter-spacing: -0.03em;
  line-height: 1;
}

.score-card__num span {
  color: var(--color-muted-foreground);
  font-size: 16px;
  letter-spacing: 0;
}

.score-card__bar {
  position: relative;
  height: 4px;
  background: var(--color-muted);
}

.score-card__bar-fill {
  position: absolute;
  inset: 0 auto 0 0;
  background: linear-gradient(90deg, var(--color-accent), #d9a93f);
}

.score-card__hint {
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-5);
}

.info-panel,
.logs-panel {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  min-height: 320px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: var(--space-2);
  border-bottom: 1px solid var(--color-border);
}

.panel-head__title {
  font-family: var(--font-serif);
  font-size: 18px;
  color: var(--color-foreground);
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-list li {
  display: grid;
  grid-template-columns: 32px 100px 1fr;
  align-items: center;
  gap: var(--space-2);
  padding: 10px 0;
  border-bottom: 1px dashed var(--color-border);
}

.info-list li:last-child {
  border-bottom: none;
}

.info-icon {
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--color-accent-soft);
  color: var(--color-accent);
  border-radius: 50%;
  font-size: 13px;
}

.info-label {
  font-size: 11px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.info-value {
  font-family: var(--font-serif);
  font-size: 15px;
  color: var(--color-foreground);
}

.logs-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  max-height: 400px;
  overflow-y: auto;
}

.log-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3);
  background: var(--color-background);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
}

.log-item--plus {
  border-left: 2px solid var(--color-accent);
}

.log-item--minus {
  border-left: 2px solid #b3261e;
}

.log-item__score {
  width: 56px;
  height: 56px;
  border: 1px solid var(--color-border);
  border-radius: 50%;
  font-family: var(--font-serif);
  font-size: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--color-card);
  flex-shrink: 0;
}

.log-item--plus .log-item__score {
  color: var(--color-accent);
  border-color: var(--color-accent);
}

.log-item--minus .log-item__score {
  color: #b3261e;
  border-color: #b3261e;
}

.log-item__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.log-item__reason {
  font-size: 14px;
  color: var(--color-foreground);
  line-height: 1.5;
}

.log-item__time {
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

@media (max-width: 1100px) {
  .hero-row,
  .info-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .identity-card {
    flex-direction: column;
    align-items: flex-start;
    text-align: left;
  }
  .info-list li {
    grid-template-columns: 32px 90px 1fr;
  }
}
</style>
