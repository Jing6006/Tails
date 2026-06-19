<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { Calendar, Clock, Plus, Refresh } from "@element-plus/icons-vue";
import request from "@/utils/request";
import {
  composeDateTime,
  isSuccess,
  padNumber,
  normalizeLeaveRecords,
  parseLoginUser,
} from "@/utils/studentHelpers";

const loginUser = ref(parseLoginUser());

const records = ref([]);
const recordsLoading = ref(false);
const submitting = ref(false);

const leaveForm = reactive({
  startDate: "",
  startTime: "09:00",
  endDate: "",
  endTime: "18:00",
  reason: "",
});

const minStartDate = computed(() => {
  const today = new Date();
  return `${today.getFullYear()}-${padNumber(today.getMonth() + 1)}-${padNumber(
    today.getDate()
  )}`;
});

const parseDateTimeValue = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return null;
  const timestamp = new Date(
    text.replace("T", " ").replace(/-/g, "/")
  ).getTime();
  return Number.isNaN(timestamp) ? null : timestamp;
};

const resetForm = () => {
  leaveForm.startDate = minStartDate.value;
  leaveForm.startTime = "09:00";
  leaveForm.endDate = minStartDate.value;
  leaveForm.endTime = "18:00";
  leaveForm.reason = "";
};

const stats = computed(() => {
  const all = records.value;
  return {
    total: all.length,
    pending: all.filter((r) => r.status === 0).length,
    approved: all.filter((r) => r.status === 1).length,
    rejected: all.filter((r) => r.status === 2).length,
  };
});

const fetchRecords = async () => {
  if (!loginUser.value?.id) return;
  recordsLoading.value = true;
  try {
    const res = await request.get("/mobile/leave/my", {
      params: { studentId: loginUser.value.id },
    });
    records.value = isSuccess(res) ? normalizeLeaveRecords(res.data) : [];
  } catch (error) {
    records.value = [];
  } finally {
    recordsLoading.value = false;
  }
};

const submit = async () => {
  const startTime = composeDateTime(leaveForm.startDate, leaveForm.startTime);
  const endTime = composeDateTime(leaveForm.endDate, leaveForm.endTime);
  if (!startTime || !endTime || !leaveForm.reason.trim()) {
    ElMessage.warning("请填写完整请假信息");
    return;
  }
  const startTimestamp = parseDateTimeValue(startTime);
  const endTimestamp = parseDateTimeValue(endTime);
  const todayStartTimestamp = parseDateTimeValue(
    `${minStartDate.value} 00:00:00`
  );
  if (startTimestamp === null || endTimestamp === null) {
    ElMessage.warning("请检查请假时间格式");
    return;
  }
  if (todayStartTimestamp !== null && startTimestamp < todayStartTimestamp) {
    ElMessage.warning("开始日期必须从今日开始");
    return;
  }
  if (endTimestamp < startTimestamp) {
    ElMessage.warning("结束时间不能早于开始时间");
    return;
  }
  if (submitting.value) return;
  submitting.value = true;
  try {
    const res = await request.post("/mobile/leave/apply", {
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
      startTime,
      endTime,
      reason: leaveForm.reason.trim(),
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "提交失败");
      return;
    }
    ElMessage.success("请假申请已提交");
    resetForm();
    fetchRecords();
  } catch (error) {
  } finally {
    submitting.value = false;
  }
};

onMounted(() => {
  resetForm();
  fetchRecords();
});
</script>

<template>
  <div class="leave-page">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Leave · 请假申请</div>
        <h1 class="page-header__title">请假与审批</h1>
        <p class="page-header__desc">
          提交假条，等待班主任审批 — 在这里也可以查看历史申请的状态。
        </p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="Refresh" @click="fetchRecords">刷新</el-button>
      </div>
    </header>

    <section class="leave-stats">
      <div class="stat-card">
        <div class="stat-card__num">{{ stats.total }}</div>
        <div class="stat-card__label small-caps">申请总数</div>
      </div>
      <div class="stat-card">
        <div class="stat-card__num">{{ stats.pending }}</div>
        <div class="stat-card__label small-caps">审批中</div>
      </div>
      <div class="stat-card">
        <div class="stat-card__num stat-card__num--gold">
          {{ stats.approved }}
        </div>
        <div class="stat-card__label small-caps">已批准</div>
      </div>
      <div class="stat-card">
        <div class="stat-card__num">{{ stats.rejected }}</div>
        <div class="stat-card__label small-caps">已驳回</div>
      </div>
    </section>

    <section class="leave-grid">
      <article class="form-panel">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>New Request</span></span
          >
          <span class="panel-head__title">新增请假申请</span>
        </div>
        <el-form label-position="top" :model="leaveForm" class="leave-form">
          <div class="form-row">
            <el-form-item label="开始日期">
              <el-date-picker
                v-model="leaveForm.startDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择日期"
                :disabled-date="
                  (date) =>
                    date.getTime() <
                    new Date(`${minStartDate} 00:00:00`).getTime()
                "
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="开始时间">
              <el-time-picker
                v-model="leaveForm.startTime"
                value-format="HH:mm"
                format="HH:mm"
                placeholder="HH:mm"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="结束日期">
              <el-date-picker
                v-model="leaveForm.endDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择日期"
                :disabled-date="
                  (date) => {
                    const baseline = leaveForm.startDate || minStartDate;
                    return (
                      date.getTime() <
                      new Date(`${baseline} 00:00:00`).getTime()
                    );
                  }
                "
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="结束时间">
              <el-time-picker
                v-model="leaveForm.endTime"
                value-format="HH:mm"
                format="HH:mm"
                placeholder="HH:mm"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          <el-form-item label="请假事由">
            <el-input
              v-model="leaveForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请简要说明请假原因，便于审批通过"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :icon="Plus"
              :loading="submitting"
              @click="submit"
              class="submit-btn"
            >
              提交申请
            </el-button>
          </el-form-item>
        </el-form>
      </article>

      <article class="records-panel">
        <div class="panel-head">
          <span class="section-label section-label--left"
            ><span>History</span></span
          >
          <span class="panel-head__title">我的申请记录</span>
        </div>
        <div class="records-list" v-loading="recordsLoading">
          <el-empty
            v-if="!recordsLoading && !records.length"
            description="暂无请假记录"
          />
          <div
            v-for="row in records"
            :key="row.id"
            :class="['record-card', `record-card--status-${row.status}`]"
          >
            <div class="record-card__head">
              <span :class="['record-status', `record-status--${row.status}`]">
                {{ row.statusText }}
              </span>
              <span class="record-card__period small-caps">
                <el-icon><Calendar /></el-icon>
                {{ row.periodText }}
              </span>
            </div>
            <p class="record-card__reason">{{ row.reason }}</p>
            <div class="record-card__time small-caps">
              <span
                ><el-icon><Clock /></el-icon> 开始 {{ row.startText }}</span
              >
              <span
                ><el-icon><Clock /></el-icon> 结束 {{ row.endText }}</span
              >
            </div>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.leave-page {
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

.leave-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-4);
}

.stat-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-5);
}

.stat-card__num {
  font-family: var(--font-serif);
  font-size: 32px;
  color: var(--color-foreground);
  line-height: 1;
}

.stat-card__num--gold {
  color: var(--color-accent);
}

.stat-card__label {
  margin-top: 8px;
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--color-muted-foreground);
}

.leave-grid {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: var(--space-5);
}

.form-panel,
.records-panel {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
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

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-3);
}

.submit-btn {
  width: 100%;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  max-height: 540px;
  overflow-y: auto;
}

.record-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  padding: var(--space-4);
  background: var(--color-background);
  display: flex;
  flex-direction: column;
  gap: 8px;
  transition: box-shadow var(--duration-base) var(--ease-out);
}

.record-card:hover {
  box-shadow: var(--shadow-sm);
}

.record-card--status-1 {
  border-left: 2px solid var(--color-accent);
}

.record-card--status-2 {
  border-left: 2px solid #b3261e;
}

.record-card--status-0 {
  border-left: 2px solid var(--color-muted-foreground);
}

.record-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.record-status {
  font-size: 11px;
  padding: 3px 10px;
  letter-spacing: 0.1em;
  border-radius: 2px;
  background: var(--color-muted);
  color: var(--color-foreground);
  font-family: var(--font-sans);
}

.record-status--1 {
  background: var(--color-accent);
  color: var(--color-card);
}

.record-status--2 {
  background: #fde9e6;
  color: #b3261e;
}

.record-card__period {
  font-size: 11px;
  letter-spacing: 0.12em;
  color: var(--color-muted-foreground);
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.record-card__reason {
  margin: 0;
  font-size: 14px;
  color: var(--color-foreground);
  line-height: 1.6;
}

.record-card__time {
  display: flex;
  gap: var(--space-4);
  flex-wrap: wrap;
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.record-card__time .el-icon {
  vertical-align: middle;
  margin-right: 4px;
  color: var(--color-accent);
}

@media (max-width: 1100px) {
  .leave-grid {
    grid-template-columns: 1fr;
  }
  .leave-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 700px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
