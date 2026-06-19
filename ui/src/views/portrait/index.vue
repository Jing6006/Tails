<script setup>
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
  watch,
} from "vue";
import { ElMessage } from "element-plus";
import * as echarts from "echarts";
import { usePermissionStore } from "@/stores/permission";
import { queryAllApi as queryAllClazzApi } from "@/api/clazz";
import {
  queryPortraitOverviewApi,
  queryPortraitRiskDistributionApi,
  queryPortraitClazzRiskRankApi,
  queryPortraitWarningTrendApi,
  queryPortraitStudentsApi,
  queryPortraitStudentDetailApi,
  queryPortraitWarningsApi,
  handlePortraitWarningApi,
} from "@/api/portrait";

const permissionStore = usePermissionStore();
const activeTab = ref("overview");
const overviewLoading = ref(false);
const studentsLoading = ref(false);
const warningsLoading = ref(false);
const clazzOptions = ref([]);
const overview = ref({
  studentCount: 0,
  warningCount: 0,
  highRiskCount: 0,
  averageAttendanceRate: 0,
  averageRiskScore: 0,
});
const riskChartRef = ref(null);
const warningTrendChartRef = ref(null);
const clazzRankChartRef = ref(null);
let riskChart = null;
let warningTrendChart = null;
let clazzRankChart = null;

const month = ref(new Date().toISOString().slice(0, 7));
const studentQuery = ref({
  name: "",
  clazzId: undefined,
  riskLevel: "",
  page: 1,
  pageSize: 10,
});
const warningQuery = ref({
  name: "",
  clazzId: undefined,
  riskLevel: "",
  warningType: "",
  status: "",
  page: 1,
  pageSize: 10,
});
const studentsTotal = ref(0);
const students = ref([]);
const warningsTotal = ref(0);
const warnings = ref([]);
const detailVisible = ref(false);
const detailLoading = ref(false);
const detail = ref(null);

const isSuperAdmin = computed(
  () => permissionStore.userInfo?.roleType === "超级管理员"
);
const defaultClazzId = computed(
  () => permissionStore.userInfo?.clazzId || undefined
);

const buildBaseParams = () => ({ month: month.value });

const applyDefaultScope = () => {
  if (!isSuperAdmin.value && defaultClazzId.value) {
    studentQuery.value.clazzId = defaultClazzId.value;
    warningQuery.value.clazzId = defaultClazzId.value;
  }
};

const loadClazzOptions = async () => {
  const res = await queryAllClazzApi();
  if (res.code === 1) {
    clazzOptions.value = res.data || [];
  }
};

const loadOverview = async () => {
  overviewLoading.value = true;
  try {
    const params = {
      ...buildBaseParams(),
      clazzId: studentQuery.value.clazzId,
    };
    const [overviewRes, distributionRes, rankRes, trendRes] = await Promise.all(
      [
        queryPortraitOverviewApi(params),
        queryPortraitRiskDistributionApi(params),
        queryPortraitClazzRiskRankApi(params),
        queryPortraitWarningTrendApi(params),
      ]
    );

    if (overviewRes.code === 1) {
      overview.value = overviewRes.data || overview.value;
    }
    if (distributionRes.code === 1) {
      renderRiskChart(distributionRes.data || []);
    }
    if (rankRes.code === 1) {
      renderClazzRankChart(rankRes.data || []);
    }
    if (trendRes.code === 1) {
      renderWarningTrendChart(trendRes.data || []);
    }
  } catch (error) {
    ElMessage.error("画像总览加载失败");
  } finally {
    overviewLoading.value = false;
  }
};

const loadStudents = async () => {
  studentsLoading.value = true;
  try {
    const res = await queryPortraitStudentsApi({
      ...buildBaseParams(),
      ...studentQuery.value,
    });
    if (res.code === 1) {
      students.value = res.data?.rows || [];
      studentsTotal.value = res.data?.total || 0;
    }
  } catch (error) {
    ElMessage.error("学员画像加载失败");
  } finally {
    studentsLoading.value = false;
  }
};

const loadWarnings = async () => {
  warningsLoading.value = true;
  try {
    const res = await queryPortraitWarningsApi({
      ...buildBaseParams(),
      ...warningQuery.value,
    });
    if (res.code === 1) {
      warnings.value = res.data?.rows || [];
      warningsTotal.value = res.data?.total || 0;
    }
  } catch (error) {
    ElMessage.error("预警中心加载失败");
  } finally {
    warningsLoading.value = false;
  }
};

const handleWarning = async (row) => {
  try {
    const res = await handlePortraitWarningApi({
      studentId: row.studentId,
      warningType: row.warningType,
      warningMonth: row.warningMonth,
    });
    if (res.code === 1) {
      ElMessage.success("预警处理成功");
      loadWarnings();
    }
  } catch (error) {
    ElMessage.error("预警处理失败");
  }
};

const openDetail = async (row) => {
  detailVisible.value = true;
  detailLoading.value = true;
  detail.value = null;
  try {
    const res = await queryPortraitStudentDetailApi(
      row.studentId,
      buildBaseParams()
    );
    if (res.code === 1) {
      detail.value = res.data;
    }
  } catch (error) {
    ElMessage.error("画像详情加载失败");
  } finally {
    detailLoading.value = false;
  }
};

const resetStudentQuery = () => {
  studentQuery.value = {
    name: "",
    clazzId: !isSuperAdmin.value ? defaultClazzId.value : undefined,
    riskLevel: "",
    page: 1,
    pageSize: 10,
  };
  loadStudents();
};

const resetWarningQuery = () => {
  warningQuery.value = {
    name: "",
    clazzId: !isSuperAdmin.value ? defaultClazzId.value : undefined,
    riskLevel: "",
    warningType: "",
    status: "",
    page: 1,
    pageSize: 10,
  };
  loadWarnings();
};

const renderRiskChart = async (data) => {
  await nextTick();
  if (!riskChartRef.value) return;
  riskChart?.dispose();
  riskChart = echarts.init(riskChartRef.value);
  riskChart.setOption({
    title: { text: "风险分布", left: "center" },
    tooltip: { trigger: "item" },
    series: [
      {
        type: "pie",
        radius: ["40%", "70%"],
        data,
      },
    ],
  });
};

const renderWarningTrendChart = async (data) => {
  await nextTick();
  if (!warningTrendChartRef.value) return;
  warningTrendChart?.dispose();
  warningTrendChart = echarts.init(warningTrendChartRef.value);
  warningTrendChart.setOption({
    title: { text: "近六月预警趋势", left: "center" },
    tooltip: { trigger: "axis" },
    xAxis: { type: "category", data: data.map((item) => item.month) },
    yAxis: { type: "value" },
    series: [
      {
        type: "line",
        smooth: true,
        data: data.map((item) => item.warningCount),
      },
    ],
  });
};

const renderClazzRankChart = async (data) => {
  await nextTick();
  if (!clazzRankChartRef.value) return;
  clazzRankChart?.dispose();
  clazzRankChart = echarts.init(clazzRankChartRef.value);
  clazzRankChart.setOption({
    title: { text: "班级风险排行", left: "center" },
    tooltip: { trigger: "axis" },
    xAxis: { type: "value" },
    yAxis: {
      type: "category",
      data: data.map((item) => item.clazzName),
    },
    series: [
      {
        type: "bar",
        data: data.map((item) => item.avgRiskScore),
      },
    ],
  });
};

const handleResize = () => {
  riskChart?.resize();
  warningTrendChart?.resize();
  clazzRankChart?.resize();
};

watch(month, () => {
  loadOverview();
  loadStudents();
  loadWarnings();
});

onMounted(async () => {
  permissionStore.initPermissions();
  applyDefaultScope();
  await loadClazzOptions();
  await Promise.all([loadOverview(), loadStudents(), loadWarnings()]);
  window.addEventListener("resize", handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", handleResize);
  riskChart?.dispose();
  warningTrendChart?.dispose();
  clazzRankChart?.dispose();
});
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Portrait · 画像</div>
        <h1 class="page-header__title">学员成长画像</h1>
        <p class="page-header__desc">
          综合出勤、违纪与学习情况，给出风险预警与画像分析。
        </p>
      </div>
      <div class="page-header__actions">
        <el-date-picker
          v-model="month"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择月份"
        />
      </div>
    </header>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="画像总览" name="overview">
        <div v-loading="overviewLoading">
          <div class="overview-cards">
            <el-card class="metric-card"
              ><div class="metric-label">学员总数</div>
              <div class="metric-value">
                {{ overview.studentCount || 0 }}
              </div></el-card
            >
            <el-card class="metric-card"
              ><div class="metric-label">预警人数</div>
              <div class="metric-value danger">
                {{ overview.warningCount || 0 }}
              </div></el-card
            >
            <el-card class="metric-card"
              ><div class="metric-label">高风险人数</div>
              <div class="metric-value warning">
                {{ overview.highRiskCount || 0 }}
              </div></el-card
            >
            <el-card class="metric-card"
              ><div class="metric-label">平均出勤率</div>
              <div class="metric-value success">
                {{ overview.averageAttendanceRate || 0 }}%
              </div></el-card
            >
            <el-card class="metric-card"
              ><div class="metric-label">平均风险分</div>
              <div class="metric-value primary">
                {{ overview.averageRiskScore || 0 }}
              </div></el-card
            >
          </div>
          <div class="chart-grid">
            <el-card><div ref="riskChartRef" class="chart-box"></div></el-card>
            <el-card
              ><div ref="warningTrendChartRef" class="chart-box"></div
            ></el-card>
            <el-card class="chart-card-full"
              ><div ref="clazzRankChartRef" class="chart-box"></div
            ></el-card>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="学员画像" name="students">
        <el-card>
          <el-form :inline="true">
            <el-form-item label="姓名"
              ><el-input
                v-model="studentQuery.name"
                clearable
                placeholder="请输入姓名"
            /></el-form-item>
            <el-form-item label="班级">
              <el-select
                v-model="studentQuery.clazzId"
                clearable
                placeholder="全部班级"
                :disabled="!isSuperAdmin"
              >
                <el-option
                  v-for="item in clazzOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="风险等级">
              <el-select
                v-model="studentQuery.riskLevel"
                clearable
                placeholder="全部等级"
              >
                <el-option label="高风险" value="高风险" />
                <el-option label="中风险" value="中风险" />
                <el-option label="低风险" value="低风险" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="
                  studentQuery.page = 1;
                  loadStudents();
                "
                >查询</el-button
              >
              <el-button @click="resetStudentQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="students" v-loading="studentsLoading" border stripe>
            <el-table-column
              prop="studentName"
              label="学员姓名"
              min-width="120"
            />
            <el-table-column prop="clazzName" label="班级" min-width="120" />
            <el-table-column
              prop="attendanceRate"
              label="出勤率"
              min-width="100"
            />
            <el-table-column
              prop="leaveCount"
              label="请假次数"
              min-width="100"
            />
            <el-table-column
              prop="disciplineScore"
              label="纪律扣分"
              min-width="100"
            />
            <el-table-column
              prop="engagementScore"
              label="活跃分"
              min-width="100"
            />
            <el-table-column prop="riskScore" label="风险分" min-width="100" />
            <el-table-column prop="riskLevel" label="风险等级" min-width="100">
              <template #default="{ row }">
                <el-tag
                  :type="
                    row.riskLevel === '高风险'
                      ? 'danger'
                      : row.riskLevel === '中风险'
                      ? 'warning'
                      : 'success'
                  "
                  >{{ row.riskLevel }}</el-tag
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="warningTags"
              label="预警标签"
              min-width="220"
            />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="openDetail(row)"
                  >详情</el-button
                >
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              v-model:current-page="studentQuery.page"
              v-model:page-size="studentQuery.pageSize"
              :total="studentsTotal"
              background
              layout="total, prev, pager, next, sizes"
              @current-change="loadStudents"
              @size-change="
                () => {
                  studentQuery.page = 1;
                  loadStudents();
                }
              "
            />
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="预警中心" name="warnings">
        <el-card>
          <el-form :inline="true">
            <el-form-item label="姓名"
              ><el-input
                v-model="warningQuery.name"
                clearable
                placeholder="请输入姓名"
            /></el-form-item>
            <el-form-item label="班级">
              <el-select
                v-model="warningQuery.clazzId"
                clearable
                placeholder="全部班级"
                :disabled="!isSuperAdmin"
              >
                <el-option
                  v-for="item in clazzOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="风险等级">
              <el-select
                v-model="warningQuery.riskLevel"
                clearable
                placeholder="全部等级"
              >
                <el-option label="高风险" value="高风险" />
                <el-option label="中风险" value="中风险" />
                <el-option label="低风险" value="低风险" />
              </el-select>
            </el-form-item>
            <el-form-item label="预警类型">
              <el-select
                v-model="warningQuery.warningType"
                clearable
                placeholder="全部类型"
              >
                <el-option label="出勤预警" value="出勤预警" />
                <el-option label="纪律预警" value="纪律预警" />
                <el-option label="请假预警" value="请假预警" />
                <el-option label="活跃度预警" value="活跃度预警" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-select
                v-model="warningQuery.status"
                clearable
                placeholder="全部状态"
              >
                <el-option label="未处理" value="未处理" />
                <el-option label="已处理" value="已处理" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="
                  warningQuery.page = 1;
                  loadWarnings();
                "
                >查询</el-button
              >
              <el-button @click="resetWarningQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="warnings" v-loading="warningsLoading" border stripe>
            <el-table-column
              prop="studentName"
              label="学员姓名"
              min-width="120"
            />
            <el-table-column prop="clazzName" label="班级" min-width="120" />
            <el-table-column
              prop="warningType"
              label="预警类型"
              min-width="120"
            />
            <el-table-column
              prop="warningTitle"
              label="预警标题"
              min-width="160"
            />
            <el-table-column
              prop="warningReason"
              label="预警原因"
              min-width="220"
            />
            <el-table-column prop="riskLevel" label="风险等级" min-width="100">
              <template #default="{ row }">
                <el-tag
                  :type="
                    row.riskLevel === '高风险'
                      ? 'danger'
                      : row.riskLevel === '中风险'
                      ? 'warning'
                      : 'success'
                  "
                  >{{ row.riskLevel }}</el-tag
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="warningMonth"
              label="预警月份"
              min-width="120"
            />
            <el-table-column prop="status" label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag
                  :type="row.status === '已处理' ? 'success' : 'warning'"
                  >{{ row.status }}</el-tag
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="handlerName"
              label="处理人"
              min-width="120"
            />
            <el-table-column
              prop="handledTime"
              label="处理时间"
              min-width="180"
            />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  link
                  :disabled="row.status === '已处理'"
                  @click="handleWarning(row)"
                  >处理</el-button
                >
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              v-model:current-page="warningQuery.page"
              v-model:page-size="warningQuery.pageSize"
              :total="warningsTotal"
              background
              layout="total, prev, pager, next, sizes"
              @current-change="loadWarnings"
              @size-change="
                () => {
                  warningQuery.page = 1;
                  loadWarnings();
                }
              "
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="detailVisible" title="学员画像详情" width="720px">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="学员">{{
              detail.studentName
            }}</el-descriptions-item>
            <el-descriptions-item label="班级">{{
              detail.clazzName
            }}</el-descriptions-item>
            <el-descriptions-item label="月份">{{
              detail.month
            }}</el-descriptions-item>
            <el-descriptions-item label="风险等级">{{
              detail.riskLevel
            }}</el-descriptions-item>
            <el-descriptions-item label="出勤天数">{{
              detail.checkCount
            }}</el-descriptions-item>
            <el-descriptions-item label="缺勤天数">{{
              detail.absentCount
            }}</el-descriptions-item>
            <el-descriptions-item label="出勤率"
              >{{ detail.attendanceRate }}%</el-descriptions-item
            >
            <el-descriptions-item label="请假次数">{{
              detail.leaveCount
            }}</el-descriptions-item>
            <el-descriptions-item label="纪律扣分">{{
              detail.disciplineScore
            }}</el-descriptions-item>
            <el-descriptions-item label="活跃分">{{
              detail.engagementScore
            }}</el-descriptions-item>
            <el-descriptions-item label="发帖数">{{
              detail.postCount
            }}</el-descriptions-item>
            <el-descriptions-item label="评论数">{{
              detail.commentCount
            }}</el-descriptions-item>
            <el-descriptions-item label="点赞数">{{
              detail.likeCount
            }}</el-descriptions-item>
            <el-descriptions-item label="风险分">{{
              detail.riskScore
            }}</el-descriptions-item>
            <el-descriptions-item label="预警标签" :span="2">{{
              detail.warningTags || "-"
            }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.overview-cards {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: var(--space-4);
  margin-bottom: var(--space-4);
}

.metric-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
}

.metric-label {
  font-family: var(--font-mono);
  color: var(--color-muted-foreground);
  font-size: 10px;
  letter-spacing: 0.15em;
  text-transform: uppercase;
  margin-bottom: var(--space-2);
}

.metric-value {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 400;
  color: var(--color-foreground);
  letter-spacing: -0.02em;
  line-height: 1;
}

.metric-value.primary {
  color: var(--color-accent);
}

.metric-value.success {
  color: var(--color-success);
}

.metric-value.warning {
  color: var(--color-warning);
}

.metric-value.danger {
  color: var(--color-danger);
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-4);
}

.chart-card-full {
  grid-column: 1 / -1;
}

.chart-box {
  height: 320px;
}

.pager {
  margin-top: var(--space-4);
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .overview-cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
