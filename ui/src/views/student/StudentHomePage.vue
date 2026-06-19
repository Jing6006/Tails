<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Bell,
  Calendar,
  ChatLineRound,
  Promotion,
  Reading,
  RefreshRight,
  TrophyBase,
} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {
  extractTimeText,
  formatCurrentDate,
  formatCurrentTime,
  formatMonth,
  formatNoticeTime,
  isSuccess,
  normalizeMonthlyStats,
  normalizeNoticeList,
  normalizeNumber,
  parseLoginUser,
} from "@/utils/studentHelpers";
import {
  calculateDistanceMeters,
  getAmapCurrentLocation,
  reverseGeocodeByAmap,
} from "@/utils/amap";

const router = useRouter();
const loginUser = ref(parseLoginUser());

const currentDateText = ref(formatCurrentDate());
const currentTimeText = ref(formatCurrentTime());
let clockTimer = null;

const attendanceConfig = reactive({
  workStartTime: "09:00",
  workEndTime: "18:00",
  signMode: "TIME",
  locationName: "",
  locationAddress: "",
  longitude: null,
  latitude: null,
  allowedRadius: 100,
});

const locationState = reactive({
  loading: false,
  address: "未获取定位",
  longitude: null,
  latitude: null,
  distance: null,
  accuracy: null,
});

const checkInTime = ref("--:--");
const checkOutTime = ref("--:--");
const isLate = ref(false);
const isEarlyLeave = ref(false);
const submittingAttendance = ref(false);

const attendanceStats = reactive({
  checkCount: 0,
  absentCount: 0,
  className: "--",
  monthlyStats: [],
});

const performanceScore = ref(100);
const notices = ref([]);
const noticeLoading = ref(false);
const noticeDetailVisible = ref(false);
const selectedNotice = ref(null);

const attendanceActionType = computed(() => {
  if (checkInTime.value === "--:--") return "IN";
  if (checkOutTime.value === "--:--") return "OUT";
  return "";
});

const isLocationMode = computed(() => attendanceConfig.signMode === "LOCATION");

const isInLocationRange = computed(() => {
  if (!isLocationMode.value) return true;
  if (locationState.distance == null) return false;
  return locationState.distance <= (attendanceConfig.allowedRadius || 100);
});

const locationSummary = computed(() => {
  if (!isLocationMode.value) return "当前为普通签到模式";
  if (locationState.loading) return "正在获取当前位置";
  if (locationState.distance == null) return "请先获取当前位置";
  return `距签到点 ${locationState.distance} 米`;
});

const attendanceActionText = computed(() => {
  if (submittingAttendance.value) return "处理中";
  if (attendanceActionType.value === "IN") return "签到打卡";
  if (attendanceActionType.value === "OUT") return "签退打卡";
  return "今日完成";
});

const attendanceHint = computed(() => {
  if (checkInTime.value !== "--:--" && checkOutTime.value !== "--:--") {
    return `今日已签到 ${checkInTime.value}，已签退 ${checkOutTime.value}`;
  }
  if (checkInTime.value !== "--:--") {
    return `今日已签到 ${checkInTime.value}，请完成签退`;
  }
  if (isLocationMode.value) {
    return "请确认打卡位置、当前位置和当前距离";
  }
  return "点击完成今日签到";
});

const attendanceStatusCards = computed(() => [
  { label: "规定签到时间", value: attendanceConfig.workStartTime },
  { label: "规定签退时间", value: attendanceConfig.workEndTime },
  {
    label: "签到结果",
    value: checkInTime.value,
    tag: isLate.value ? "迟到" : "",
    tagClass: "tag-late",
  },
  {
    label: "签退结果",
    value: checkOutTime.value,
    tag: isEarlyLeave.value ? "早退" : "",
    tagClass: "tag-early",
  },
  {
    label: "打卡模式",
    value: isLocationMode.value ? "位置签到" : "普通签到",
  },
  {
    label: "当前距离",
    value:
      locationState.distance == null ? "--" : `${locationState.distance} 米`,
    tag: isLocationMode.value
      ? isInLocationRange.value
        ? "范围内"
        : "范围外"
      : "",
    tagClass: isInLocationRange.value ? "tag-success" : "tag-danger",
  },
]);

const recentMonthlyStats = computed(() =>
  attendanceStats.monthlyStats.slice(-7).reverse()
);

const quickLinks = [
  {
    label: "学习站",
    desc: "继续学习视频与课程",
    icon: Reading,
    path: "/student/study",
  },
  {
    label: "论坛",
    desc: "查看同学帖子与讨论",
    icon: ChatLineRound,
    path: "/student/forum",
  },
  {
    label: "请假申请",
    desc: "提交假条 / 查看审批",
    icon: Calendar,
    path: "/student/leave",
  },
];

const tickClock = () => {
  currentDateText.value = formatCurrentDate();
  currentTimeText.value = formatCurrentTime();
};

const refreshDistance = () => {
  if (
    attendanceConfig.longitude == null ||
    attendanceConfig.latitude == null ||
    locationState.longitude == null ||
    locationState.latitude == null
  ) {
    locationState.distance = null;
    return;
  }

  locationState.distance = calculateDistanceMeters(
    locationState.latitude,
    locationState.longitude,
    attendanceConfig.latitude,
    attendanceConfig.longitude
  );
};

const fetchAttendanceConfig = async () => {
  try {
    const res = await request.get("/mobile/attendance/config");
    if (!isSuccess(res)) return;
    attendanceConfig.workStartTime = res.data?.workStartTime || "09:00";
    attendanceConfig.workEndTime = res.data?.workEndTime || "18:00";
    attendanceConfig.signMode = res.data?.signMode || "TIME";
    attendanceConfig.locationName = res.data?.locationName || "";
    attendanceConfig.locationAddress = res.data?.locationAddress || "";
    attendanceConfig.longitude = res.data?.longitude ?? null;
    attendanceConfig.latitude = res.data?.latitude ?? null;
    attendanceConfig.allowedRadius = res.data?.allowedRadius || 100;
    refreshDistance();
  } catch (error) {}
};

const updateLocation = async () => {
  if (!isLocationMode.value) return;

  locationState.loading = true;
  try {
    const currentLocation = await getAmapCurrentLocation();
    locationState.longitude = Number(currentLocation.longitude.toFixed(6));
    locationState.latitude = Number(currentLocation.latitude.toFixed(6));
    locationState.accuracy = currentLocation.accuracy;
    locationState.address = currentLocation.address || "";
    if (!locationState.address) {
      locationState.address = await reverseGeocodeByAmap(
        locationState.longitude,
        locationState.latitude
      );
    }
    refreshDistance();
  } catch (error) {
    locationState.address = error.message || "定位失败";
    ElMessage.warning(locationState.address);
  } finally {
    locationState.loading = false;
  }
};

const fetchTodayStatus = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get("/mobile/attendance/today", {
      params: { studentId: loginUser.value.id },
    });
    const data = isSuccess(res) ? res.data || {} : {};
    checkInTime.value = extractTimeText(data.checkInTime);
    checkOutTime.value = extractTimeText(data.checkOutTime);
    isLate.value =
      checkInTime.value !== "--:--" &&
      checkInTime.value > attendanceConfig.workStartTime;
    isEarlyLeave.value =
      checkOutTime.value !== "--:--" &&
      checkOutTime.value < attendanceConfig.workEndTime;
  } catch (error) {
    checkInTime.value = "--:--";
    checkOutTime.value = "--:--";
  }
};

const fetchAttendanceStats = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get("/mobile/attendance/stats", {
      params: { studentId: loginUser.value.id, month: formatMonth() },
    });
    if (!isSuccess(res)) return;
    attendanceStats.checkCount = normalizeNumber(res.data?.checkCount);
    attendanceStats.absentCount = normalizeNumber(res.data?.absentCount);
    attendanceStats.className =
      res.data?.className || attendanceStats.className;
    attendanceStats.monthlyStats = normalizeMonthlyStats(
      res.data?.monthlyStats
    );
  } catch (error) {}
};

const fetchProfileScore = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(`/students/${loginUser.value.id}`);
    if (!isSuccess(res)) return;
    performanceScore.value = Math.max(
      0,
      100 - normalizeNumber(res.data?.violationScore)
    );
  } catch (error) {}
};

const fetchNotices = async () => {
  noticeLoading.value = true;
  try {
    let res = await request.get("/notices/latest");
    let list = isSuccess(res) ? normalizeNoticeList(res.data) : [];
    if (!list.length) {
      res = await request.get("/notices", { params: { page: 1, pageSize: 6 } });
      list = isSuccess(res) ? normalizeNoticeList(res.data) : [];
    }
    notices.value = list.slice(0, 4);
  } catch (error) {
    notices.value = [];
  } finally {
    noticeLoading.value = false;
  }
};

const handleAttendanceAction = async () => {
  if (
    !loginUser.value?.id ||
    !attendanceActionType.value ||
    submittingAttendance.value
  )
    return;

  if (isLocationMode.value) {
    await updateLocation();
    if (!isInLocationRange.value) {
      ElMessage.warning("当前位置不在签到范围内");
      return;
    }
  }

  submittingAttendance.value = true;
  try {
    const res = await request.post("/mobile/attendance/check", {
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
      type: attendanceActionType.value,
      longitude: locationState.longitude,
      latitude: locationState.latitude,
      address: locationState.address,
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "操作失败");
      return;
    }
    ElMessage.success(
      attendanceActionType.value === "IN" ? "签到成功" : "签退成功"
    );
    await Promise.all([fetchTodayStatus(), fetchAttendanceStats()]);
  } catch (error) {
  } finally {
    submittingAttendance.value = false;
  }
};

const openNoticeDetail = (notice) => {
  selectedNotice.value = notice;
  noticeDetailVisible.value = true;
};

const goTo = (path) => router.push(path);

onMounted(async () => {
  tickClock();
  clockTimer = setInterval(tickClock, 30000);
  await fetchAttendanceConfig();
  if (isLocationMode.value) {
    await updateLocation();
  }
  await Promise.all([
    fetchTodayStatus(),
    fetchAttendanceStats(),
    fetchProfileScore(),
    fetchNotices(),
  ]);
});

onUnmounted(() => {
  if (clockTimer) clearInterval(clockTimer);
});
</script>

<template>
  <div class="student-home">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Attendance · 考勤打卡</div>
        <h1 class="page-header__title">欢迎回来</h1>
        <p class="page-header__desc">
          在这里完成今日打卡，查看签到位置、月度出勤和最新公告。
        </p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="RefreshRight" @click="updateLocation"
          >刷新定位</el-button
        >
      </div>
    </header>

    <section class="hero-grid">
      <article class="hero-card check-card">
        <div class="check-card__top">
          <span class="small-caps">Today</span>
          <span class="check-card__date">{{ currentDateText }}</span>
        </div>
        <div class="check-card__clock">{{ currentTimeText }}</div>
        <p class="check-card__hint">{{ attendanceHint }}</p>

        <div v-if="isLocationMode" class="location-panel">
          <div class="location-panel__row">
            <span class="location-panel__label">打卡位置</span>
            <span class="location-panel__value">{{
              attendanceConfig.locationName || "未配置打卡点"
            }}</span>
          </div>
          <div class="location-panel__row">
            <span class="location-panel__label">当前位置</span>
            <span class="location-panel__value">{{
              locationState.address || "未获取定位"
            }}</span>
          </div>
          <div class="location-panel__row">
            <span class="location-panel__label">当前距离</span>
            <span
              class="location-panel__value location-panel__value--distance"
              >{{ locationSummary }}</span
            >
          </div>
        </div>

        <button
          class="check-btn"
          :class="{ disabled: !attendanceActionType }"
          :disabled="!attendanceActionType || submittingAttendance"
          @click="handleAttendanceAction"
        >
          <span class="check-btn__label">{{ attendanceActionText }}</span>
          <span class="check-btn__caption small-caps">
            {{
              attendanceActionType === "IN"
                ? "Check in"
                : attendanceActionType === "OUT"
                ? "Check out"
                : "Done"
            }}
          </span>
        </button>

        <div class="check-status">
          <div
            v-for="card in attendanceStatusCards"
            :key="card.label"
            class="status-cell"
          >
            <span class="status-cell__label small-caps">{{ card.label }}</span>
            <div class="status-cell__value">
              <span>{{ card.value }}</span>
              <span v-if="card.tag" :class="['status-tag', card.tagClass]">{{
                card.tag
              }}</span>
            </div>
          </div>
        </div>
      </article>

      <article class="hero-card stats-card">
        <div class="stats-head">
          <span class="section-label section-label--left"
            ><span>This Month</span></span
          >
          <span class="stats-class">{{ attendanceStats.className }}</span>
        </div>
        <div class="stats-figures">
          <div class="figure">
            <div class="figure__num">{{ attendanceStats.checkCount }}</div>
            <div class="figure__label small-caps">出勤天数</div>
          </div>
          <div class="figure-divider"></div>
          <div class="figure">
            <div class="figure__num figure__num--alt">
              {{ attendanceStats.absentCount }}
            </div>
            <div class="figure__label small-caps">缺勤天数</div>
          </div>
        </div>
        <div class="stats-score">
          <div class="stats-score__head">
            <el-icon class="stats-score__icon"><TrophyBase /></el-icon>
            <span class="small-caps">表现分</span>
          </div>
          <div class="stats-score__bar">
            <div
              class="stats-score__bar-fill"
              :style="{ width: `${performanceScore}%` }"
            ></div>
          </div>
          <div class="stats-score__value">
            {{ performanceScore }} <span>/ 100</span>
          </div>
        </div>

        <div class="stats-history">
          <div class="stats-history__head small-caps">最近 7 天</div>
          <ul class="stats-history__list">
            <li v-if="!recentMonthlyStats.length" class="empty-row">
              本月暂无打卡记录
            </li>
            <li v-for="row in recentMonthlyStats" :key="row.id">
              <span class="day">{{ row.date?.slice(5) || "--" }}</span>
              <span class="time">{{ row.checkIn }} → {{ row.checkOut }}</span>
              <span class="state">{{ row.status }}</span>
            </li>
          </ul>
        </div>
      </article>
    </section>

    <section class="bottom-grid">
      <article class="panel quick-panel">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>Shortcuts</span></span
          >
          <span class="panel-head__title">快捷通道</span>
        </div>
        <div class="quick-grid">
          <button
            v-for="item in quickLinks"
            :key="item.path"
            class="quick-card"
            @click="goTo(item.path)"
          >
            <span class="quick-card__icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </span>
            <span class="quick-card__copy">
              <span class="quick-card__label">{{ item.label }}</span>
              <span class="quick-card__desc">{{ item.desc }}</span>
            </span>
            <el-icon class="quick-card__arrow"><Promotion /></el-icon>
          </button>
        </div>
      </article>

      <article class="panel notice-panel">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>Notices</span></span
          >
          <span class="panel-head__title">系统公告</span>
        </div>
        <ul class="notice-list" v-loading="noticeLoading">
          <li v-if="!noticeLoading && !notices.length" class="empty-row">
            暂无公告
          </li>
          <li
            v-for="notice in notices"
            :key="notice.id"
            class="notice-item"
            @click="openNoticeDetail(notice)"
          >
            <span class="notice-item__bell"
              ><el-icon><Bell /></el-icon
            ></span>
            <div class="notice-item__body">
              <div class="notice-item__title">{{ notice.title }}</div>
              <div class="notice-item__preview">{{ notice.preview }}</div>
              <div class="notice-item__time small-caps">
                {{ notice.timeText }}
              </div>
            </div>
          </li>
        </ul>
      </article>
    </section>

    <el-dialog
      v-model="noticeDetailVisible"
      :title="selectedNotice?.title || '公告详情'"
      width="600px"
      append-to-body
      destroy-on-close
    >
      <div class="notice-detail-meta small-caps">
        {{
          selectedNotice
            ? formatNoticeTime(
                selectedNotice.createTime || selectedNotice.timeText
              )
            : ""
        }}
      </div>
      <el-divider />
      <div
        class="notice-detail-content"
        v-html="(selectedNotice?.content || '').replace(/\n/g, '<br>')"
      ></div>
      <template #footer>
        <el-button @click="noticeDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.student-home {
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

.hero-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: var(--space-5);
}

.hero-card,
.panel {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
}

.hero-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.check-card {
  border-top: 2px solid var(--color-accent);
}

.check-card__top,
.stats-head,
.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.check-card__clock {
  font-family: var(--font-serif);
  font-size: 72px;
  line-height: 1;
}

.check-card__hint,
.notice-item__preview,
.notice-item__time,
.empty-row {
  color: var(--color-muted-foreground);
}

.location-panel {
  padding: 16px;
  border-radius: var(--radius-md);
  background: var(--color-accent-soft);
}

.location-panel__row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 8px 0;
  line-height: 1.5;
}

.location-panel__row + .location-panel__row {
  border-top: 1px solid rgba(47, 124, 246, 0.12);
}

.location-panel__label {
  flex: 0 0 auto;
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.location-panel__value {
  min-width: 0;
  color: var(--color-foreground);
  font-size: 14px;
  font-weight: 600;
  text-align: right;
}

.location-panel__value--distance {
  color: var(--color-accent);
}

.check-btn {
  align-self: flex-start;
  display: inline-flex;
  flex-direction: column;
  gap: 4px;
  padding: 14px 32px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--color-accent);
  color: var(--color-card);
  cursor: pointer;
}

.check-btn.disabled {
  background: var(--color-muted);
  color: var(--color-muted-foreground);
  cursor: not-allowed;
}

.check-status {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-3);
  padding-top: var(--space-3);
  border-top: 1px solid var(--color-border);
}

.status-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.status-cell__value {
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-family: var(--font-serif);
  font-size: 18px;
}

.status-tag {
  font-family: var(--font-sans);
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
}

.tag-late,
.tag-danger {
  background: #fde9e6;
  color: #b3261e;
}

.tag-early {
  background: #fef3da;
  color: #8a6300;
}

.tag-success {
  background: #e8f7eb;
  color: #257942;
}

.stats-figures {
  display: flex;
  align-items: center;
  gap: var(--space-5);
  padding: var(--space-3) 0;
  border-top: 1px solid var(--color-border);
  border-bottom: 1px solid var(--color-border);
}

.figure {
  flex: 1;
  text-align: center;
}

.figure__num {
  font-family: var(--font-serif);
  font-size: 38px;
}

.figure__num--alt,
.stats-score__icon {
  color: var(--color-accent);
}

.figure-divider {
  width: 1px;
  height: 40px;
  background: var(--color-border);
}

.stats-score__bar {
  height: 6px;
  margin-top: 8px;
  background: var(--color-muted);
  border-radius: 6px;
  overflow: hidden;
}

.stats-score__bar-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--color-accent), #d9a93f);
}

.stats-history {
  margin-top: auto;
  border-top: 1px solid var(--color-border);
  padding-top: var(--space-3);
}

.stats-history__list,
.notice-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.stats-history__list li {
  display: grid;
  grid-template-columns: 50px 1fr auto;
  gap: 8px;
  padding: 4px 0;
}

.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-5);
}

.panel {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.quick-grid {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.quick-card,
.notice-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: transparent;
  cursor: pointer;
}

.quick-card__icon,
.notice-item__bell {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft);
  color: var(--color-accent);
}

.quick-card__copy,
.notice-item__body {
  flex: 1;
  min-width: 0;
}

.quick-card__label,
.notice-item__title {
  font-family: var(--font-serif);
  color: var(--color-foreground);
}

.notice-detail-content {
  white-space: pre-line;
  line-height: var(--leading-relaxed);
}

@media (max-width: 1100px) {
  .hero-grid,
  .bottom-grid {
    grid-template-columns: 1fr;
  }

  .check-status {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
