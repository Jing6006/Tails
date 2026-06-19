<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { usePermissionStore } from "@/stores/permission";
import * as echarts from "echarts";
import request from "@/utils/request";
import * as stuApi from "@/api/stu";
import * as deptApi from "@/api/dept";
import * as reportApi from "@/api/report";
import * as forumApi from "@/api/forum";
import * as studyApi from "@/api/study";
import * as logApi from "@/api/log";
import * as portraitApi from "@/api/portrait";

const router = useRouter();
const permissionStore = usePermissionStore();

const loading = ref(false);
const loginUser = computed(() => permissionStore.userInfo || {});
const greetingName = computed(() => loginUser.value.name || "用户");
const roleType = computed(() => loginUser.value.roleType || "");
const clazzId = computed(() => loginUser.value.clazzId);
const isStudent = computed(() => loginUser.value.role === "学员");
const isSuperAdmin = computed(() => roleType.value === "超级管理员");
const isTeacherView = computed(
  () => !isStudent.value && !isSuperAdmin.value && !!clazzId.value
);
const currentMonth = computed(() => new Date().toISOString().slice(0, 7));

const adminSummary = ref({
  clazz: 0,
  emp: 0,
  stu: 0,
  dept: 0,
  attendance: 0,
  forum: 0,
  study: 0,
  log: 0,
});

const teacherSummary = ref({
  clazzName: "我的班级",
  studentCount: 0,
  warningCount: 0,
  highRiskCount: 0,
  averageAttendanceRate: 0,
  averageRiskScore: 0,
  leaveTotal: 0,
  leaveApproved: 0,
  checkInCount: 0,
  checkOutCount: 0,
  totalStudents: 0,
  pendingCheckInCount: 0,
  pendingCheckOutCount: 0,
  attendanceRate: 0,
});

const teacherStudents = ref([]);

const adminClazzChartRef = ref(null);
const adminEmpChartRef = ref(null);
const adminStuChartRef = ref(null);
const adminDeptChartRef = ref(null);
const adminAttendanceChartRef = ref(null);
const adminForumChartRef = ref(null);
const adminStudyChartRef = ref(null);
const adminLogChartRef = ref(null);

const teacherClassChartRef = ref(null);
const teacherDegreeChartRef = ref(null);
const teacherRiskChartRef = ref(null);
const teacherAttendanceChartRef = ref(null);
const teacherWarningTrendChartRef = ref(null);

const charts = {};

const palette = [
  "#b8860b",
  "#1a1a1a",
  "#d4a84b",
  "#6b6b6b",
  "#8e6808",
  "#a8a8a8",
  "#c69a36",
  "#3a3a3a",
];

const sharedTextStyle = {
  fontFamily: '"Source Sans 3", "PingFang SC", system-ui, sans-serif',
};

const sharedTooltip = {
  backgroundColor: "#ffffff",
  borderColor: "#e8e4df",
  textStyle: { color: "#1a1a1a", fontSize: 11 },
  padding: [6, 10],
};

const goldGradient = new echarts.graphic.LinearGradient(0, 0, 0, 1, [
  { offset: 0, color: "#d4a84b" },
  { offset: 1, color: "#b8860b" },
]);

const ensureChart = (key, element) => {
  if (!element) return null;
  if (!charts[key]) {
    charts[key] = echarts.init(element);
  }
  return charts[key];
};

const disposeChart = (key) => {
  if (charts[key]) {
    charts[key].dispose();
    delete charts[key];
  }
};

const initBarChart = (
  key,
  element,
  names,
  data,
  title,
  color = goldGradient
) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: {
      ...sharedTooltip,
      trigger: "axis",
      axisPointer: { type: "shadow" },
    },
    grid: {
      left: "4%",
      right: "4%",
      bottom: "22%",
      top: title ? "16%" : "8%",
      containLabel: true,
    },
    title: title
      ? {
          text: title,
          left: "center",
          top: 0,
          textStyle: {
            fontFamily: sharedTextStyle.fontFamily,
            fontSize: 13,
            fontWeight: 500,
            color: "#1a1a1a",
          },
        }
      : undefined,
    xAxis: {
      type: "category",
      data: names,
      axisLine: { lineStyle: { color: "#e8e4df" } },
      axisTick: { show: false },
      axisLabel: {
        color: "#6b6b6b",
        fontSize: 10,
        interval: 0,
        rotate: names.length > 4 ? 35 : 0,
      },
    },
    yAxis: {
      type: "value",
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: "#a8a8a8", fontSize: 10 },
      splitLine: { lineStyle: { color: "#f0ece6" } },
    },
    series: [
      {
        type: "bar",
        data,
        barMaxWidth: 18,
        itemStyle: { color },
        emphasis: { itemStyle: { color: "#8e6808" } },
      },
    ],
  });
};

const initRoseChart = (key, element, names, data) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const items = names.map((name, index) => ({ name, value: data[index] || 0 }));
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: { ...sharedTooltip, trigger: "item", formatter: "{b}: {c}人" },
    legend: { show: false },
    color: palette,
    series: [
      {
        type: "pie",
        roseType: "area",
        radius: ["20%", "78%"],
        center: ["50%", "52%"],
        data: items,
        label: {
          fontSize: 10,
          color: "#1a1a1a",
          formatter: "{b}",
        },
        labelLine: { length: 4, length2: 6, lineStyle: { color: "#d8d2c8" } },
        itemStyle: { borderColor: "#ffffff", borderWidth: 1 },
      },
    ],
  });
};

const initDonutChart = (key, element, items, title) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const total = items.reduce((sum, item) => sum + (Number(item.value) || 0), 0);
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: {
      ...sharedTooltip,
      trigger: "item",
      formatter: "{b}: {c}人 ({d}%)",
    },
    title: title
      ? {
          text: title,
          left: "center",
          top: 0,
          textStyle: {
            fontFamily: sharedTextStyle.fontFamily,
            fontSize: 13,
            fontWeight: 500,
            color: "#1a1a1a",
          },
        }
      : undefined,
    color: palette,
    series: [
      {
        type: "pie",
        radius: ["55%", "78%"],
        center: ["50%", "56%"],
        data: items,
        label: {
          fontSize: 10,
          color: "#1a1a1a",
          formatter: "{b}\n{d}%",
        },
        labelLine: { length: 4, length2: 6, lineStyle: { color: "#d8d2c8" } },
        itemStyle: { borderColor: "#ffffff", borderWidth: 2 },
      },
    ],
    graphic: {
      type: "text",
      left: "center",
      top: "46%",
      style: {
        text: String(total),
        fontFamily: "Playfair Display, serif",
        fontSize: 22,
        fill: "#1a1a1a",
        textAlign: "center",
      },
    },
  });
};

const initHorizontalBarChart = (key, element, names) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const data = names.map((_, index) => names.length - index);
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: {
      ...sharedTooltip,
      trigger: "axis",
      axisPointer: { type: "shadow" },
      formatter: (params) => params[0].name,
    },
    grid: {
      left: "3%",
      right: "8%",
      bottom: "5%",
      top: "5%",
      containLabel: true,
    },
    xAxis: { type: "value", show: false },
    yAxis: {
      type: "category",
      data: names,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: "#1a1a1a", fontSize: 11 },
    },
    series: [
      {
        type: "bar",
        data,
        barMaxWidth: 10,
        showBackground: true,
        backgroundStyle: { color: "#f5f3f0" },
        itemStyle: { color: "#b8860b", borderRadius: [0, 999, 999, 0] },
      },
    ],
  });
};

const initGaugeChart = (key, element, ratio, footerText) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  chart.setOption({
    textStyle: sharedTextStyle,
    series: [
      {
        type: "gauge",
        radius: "94%",
        center: ["50%", "62%"],
        startAngle: 200,
        endAngle: -20,
        min: 0,
        max: 100,
        splitNumber: 5,
        progress: {
          show: true,
          width: 10,
          itemStyle: { color: "#b8860b" },
        },
        pointer: {
          length: "50%",
          width: 3,
          itemStyle: { color: "#1a1a1a" },
        },
        axisLine: {
          lineStyle: { width: 10, color: [[1, "#f0ece6"]] },
        },
        axisTick: { show: false },
        splitLine: {
          length: 6,
          distance: 2,
          lineStyle: { color: "#d8d2c8", width: 1 },
        },
        axisLabel: {
          color: "#a8a8a8",
          fontSize: 9,
          distance: 8,
        },
        title: { show: false },
        detail: {
          valueAnimation: true,
          offsetCenter: [0, "12%"],
          fontFamily: "Playfair Display, serif",
          fontSize: 24,
          fontWeight: 400,
          color: "#1a1a1a",
          formatter: "{value}%",
        },
        data: [{ value: ratio, name: "通过率" }],
      },
    ],
    graphic: {
      type: "text",
      left: "center",
      bottom: "4%",
      style: {
        text: footerText,
        fontFamily: "IBM Plex Mono, monospace",
        fontSize: 10,
        fill: "#b8860b",
        textAlign: "center",
        letterSpacing: 1.5,
      },
    },
  });
};

const initRadarChart = (key, element, stats) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const values = [
    stats.postCount || 0,
    stats.commentCount || 0,
    stats.activeUserCount || stats.studentCount || 0,
    stats.likeCount || stats.viewCount || 0,
    stats.bannedCount || 0,
  ];
  const max = Math.max(...values, 10);
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: { ...sharedTooltip },
    radar: {
      indicator: [
        { name: "帖子", max },
        { name: "评论", max },
        { name: "活跃", max },
        { name: "点赞", max },
        { name: "封禁", max },
      ],
      radius: "62%",
      center: ["50%", "52%"],
      splitNumber: 3,
      axisName: { color: "#1a1a1a", fontSize: 10 },
      splitArea: {
        areaStyle: {
          color: ["rgba(184,134,11,0.03)", "rgba(184,134,11,0.06)"],
        },
      },
      splitLine: { lineStyle: { color: "#e8e4df" } },
      axisLine: { lineStyle: { color: "#e8e4df" } },
    },
    series: [
      {
        type: "radar",
        symbolSize: 4,
        lineStyle: { color: "#b8860b", width: 1.5 },
        areaStyle: { color: "rgba(184,134,11,0.18)" },
        itemStyle: { color: "#b8860b" },
        data: [{ value: values, name: "论坛" }],
      },
    ],
  });
};

const initTreemapChart = (key, element, total, categories) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const data = (categories || []).slice(0, 8).map((item, index) => ({
    name: item.name || item.categoryName || `分类${index + 1}`,
    value: item.videoCount || item.count || 1,
    itemStyle: { color: palette[index % palette.length] },
  }));

  if (data.length === 0) {
    chart.setOption({
      textStyle: sharedTextStyle,
      graphic: {
        type: "group",
        left: "center",
        top: "middle",
        children: [
          {
            type: "text",
            style: {
              text: String(total || 0),
              fontFamily: "Playfair Display, serif",
              fontSize: 48,
              fill: "#1a1a1a",
              textAlign: "center",
            },
            top: -10,
          },
          {
            type: "text",
            style: {
              text: "视频资源",
              fontFamily: "IBM Plex Mono, monospace",
              fontSize: 10,
              fill: "#b8860b",
              textAlign: "center",
              letterSpacing: 2,
            },
            top: 36,
          },
        ],
      },
    });
    return;
  }

  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: { ...sharedTooltip, formatter: "{b}: {c}" },
    series: [
      {
        type: "treemap",
        roam: false,
        nodeClick: false,
        breadcrumb: { show: false },
        top: 4,
        bottom: 4,
        left: 4,
        right: 4,
        label: {
          show: true,
          color: "#ffffff",
          fontSize: 11,
          fontWeight: 500,
          formatter: "{b}",
        },
        upperLabel: { show: false },
        itemStyle: { borderColor: "#ffffff", borderWidth: 2, gapWidth: 2 },
        data,
      },
    ],
  });
};

const initLineChart = (key, element, total, title) => {
  const chart = ensureChart(key, element);
  if (!chart) return;
  const xLabels = ["周一", "周二", "周三", "周四", "周五", "周六", "周日"];
  const baseline = Math.max(1, Math.floor((Number(total) || 0) / 7));
  const series = xLabels.map((_, index) =>
    Math.max(
      1,
      baseline + Math.round((Math.sin((index + 1) * 0.9) + 1) * baseline * 0.4)
    )
  );
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: { ...sharedTooltip, trigger: "axis" },
    title: title
      ? {
          text: title,
          left: "center",
          top: 0,
          textStyle: {
            fontFamily: sharedTextStyle.fontFamily,
            fontSize: 13,
            fontWeight: 500,
            color: "#1a1a1a",
          },
        }
      : undefined,
    grid: {
      left: "3%",
      right: "5%",
      bottom: "16%",
      top: title ? "20%" : "10%",
      containLabel: true,
    },
    xAxis: {
      type: "category",
      data: xLabels,
      boundaryGap: false,
      axisLine: { lineStyle: { color: "#e8e4df" } },
      axisTick: { show: false },
      axisLabel: { color: "#6b6b6b", fontSize: 10 },
    },
    yAxis: {
      type: "value",
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: "#a8a8a8", fontSize: 10 },
      splitLine: { lineStyle: { color: "#f0ece6", type: "dashed" } },
    },
    series: [
      {
        type: "line",
        data: series,
        smooth: true,
        symbol: "circle",
        symbolSize: 5,
        lineStyle: { color: "#b8860b", width: 2 },
        itemStyle: { color: "#b8860b" },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(184, 134, 11, 0.25)" },
            { offset: 1, color: "rgba(184, 134, 11, 0)" },
          ]),
        },
      },
    ],
  });
};

const initTeacherWarningTrendChart = (data) => {
  const chart = ensureChart(
    "teacherWarningTrend",
    teacherWarningTrendChartRef.value
  );
  if (!chart) return;
  chart.setOption({
    textStyle: sharedTextStyle,
    tooltip: { ...sharedTooltip, trigger: "axis" },
    title: {
      text: "近六月预警趋势",
      left: "center",
      top: 0,
      textStyle: {
        fontFamily: sharedTextStyle.fontFamily,
        fontSize: 13,
        fontWeight: 500,
        color: "#1a1a1a",
      },
    },
    grid: {
      left: "5%",
      right: "5%",
      bottom: "12%",
      top: "20%",
      containLabel: true,
    },
    xAxis: {
      type: "category",
      data: data.map((item) => item.month || ""),
      axisLine: { lineStyle: { color: "#e8e4df" } },
      axisTick: { show: false },
      axisLabel: { color: "#6b6b6b", fontSize: 10 },
    },
    yAxis: {
      type: "value",
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: "#a8a8a8", fontSize: 10 },
      splitLine: { lineStyle: { color: "#f0ece6", type: "dashed" } },
    },
    series: [
      {
        type: "line",
        smooth: true,
        data: data.map((item) => item.warningCount || 0),
        lineStyle: { color: "#b8860b", width: 2 },
        itemStyle: { color: "#b8860b" },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(184, 134, 11, 0.25)" },
            { offset: 1, color: "rgba(184, 134, 11, 0)" },
          ]),
        },
      },
    ],
  });
};

const renderAdminDashboard = async ({
  clazzStats,
  empStats,
  studentTotal,
  degreeStats,
  deptStats,
  leaveStats,
  forumStats,
  studyTotal,
  studyCategories,
  logTotal,
}) => {
  await nextTick();
  initBarChart(
    "adminClazz",
    adminClazzChartRef.value,
    (clazzStats.clazzList || []).slice(0, 8),
    (clazzStats.dataList || []).slice(0, 8)
  );
  initRoseChart(
    "adminEmp",
    adminEmpChartRef.value,
    empStats.jobList || [],
    empStats.dataList || []
  );
  initDonutChart(
    "adminStu",
    adminStuChartRef.value,
    degreeStats.map((item) => ({ value: item.value, name: item.name }))
  );
  initHorizontalBarChart(
    "adminDept",
    adminDeptChartRef.value,
    (deptStats || []).slice(0, 6).map((item) => item.name)
  );
  initGaugeChart(
    "adminAttendance",
    adminAttendanceChartRef.value,
    leaveStats.total > 0
      ? Math.round((leaveStats.approved / leaveStats.total) * 100)
      : 0,
    `通过 ${leaveStats.approved} / 共 ${leaveStats.total}`
  );
  initRadarChart("adminForum", adminForumChartRef.value, forumStats);
  initTreemapChart(
    "adminStudy",
    adminStudyChartRef.value,
    studyTotal,
    studyCategories
  );
  initLineChart("adminLog", adminLogChartRef.value, logTotal);

  adminSummary.value = {
    clazz: (clazzStats.clazzList || []).length,
    emp: (empStats.dataList || []).reduce(
      (sum, value) => sum + (value || 0),
      0
    ),
    stu: studentTotal,
    dept: (deptStats || []).length,
    attendance: leaveStats.total,
    forum: forumStats.postCount || 0,
    study: studyTotal,
    log: logTotal,
  };
};

const renderTeacherDashboard = async ({
  classStats,
  degreeStats,
  portraitOverview,
  riskDistribution,
  warningTrend,
  attendanceStats,
  leaveStats,
  students,
}) => {
  await nextTick();
  initBarChart(
    "teacherClass",
    teacherClassChartRef.value,
    classStats.clazzList || [portraitOverview.clazzName || "我的班级"],
    classStats.dataList || [portraitOverview.studentCount || 0],
    "班级人数"
  );
  initDonutChart(
    "teacherDegree",
    teacherDegreeChartRef.value,
    (degreeStats || []).map((item) => ({ value: item.value, name: item.name })),
    "学历分布"
  );
  initDonutChart(
    "teacherRisk",
    teacherRiskChartRef.value,
    (riskDistribution || []).map((item) => ({
      value: item.value,
      name: item.name,
    })),
    "风险分布"
  );
  initGaugeChart(
    "teacherAttendance",
    teacherAttendanceChartRef.value,
    Math.round(Number(attendanceStats.attendanceRate || 0)),
    `签到 ${attendanceStats.checkInCount || 0} / 应到 ${
      attendanceStats.totalStudents || 0
    }`
  );
  initTeacherWarningTrendChart(warningTrend || []);

  teacherSummary.value = {
    clazzName: classStats.clazzName || "我的班级",
    studentCount: portraitOverview.studentCount || classStats.totalCount || 0,
    warningCount: portraitOverview.warningCount || 0,
    highRiskCount: portraitOverview.highRiskCount || 0,
    averageAttendanceRate: portraitOverview.averageAttendanceRate || 0,
    averageRiskScore: portraitOverview.averageRiskScore || 0,
    leaveTotal: leaveStats.total || 0,
    leaveApproved: leaveStats.approved || 0,
    checkInCount: attendanceStats.checkInCount || 0,
    checkOutCount: attendanceStats.checkOutCount || 0,
    totalStudents: attendanceStats.totalStudents || 0,
    pendingCheckInCount: attendanceStats.pendingCheckInCount || 0,
    pendingCheckOutCount: attendanceStats.pendingCheckOutCount || 0,
    attendanceRate: attendanceStats.attendanceRate || 0,
  };
  teacherStudents.value = students || [];
};

const loadAdminDashboard = async () => {
  const [
    clazzRes,
    empRes,
    stuRes,
    degreeRes,
    deptRes,
    leaveRes,
    forumRes,
    videoRes,
    catRes,
    logRes,
  ] = await Promise.all([
    reportApi.queryStudentCountDataApi(),
    reportApi.queryEmpJobDataApi(),
    stuApi.queryPageApi("", "", "", 1, 1),
    reportApi.queryStudentDegreeDataApi(),
    deptApi.queryAllApi(),
    request.get("/mobile/leave/list", { params: { page: 1, pageSize: 1000 } }),
    forumApi.getForumStatsApi(),
    studyApi.getStudyVideoPageApi({ page: 1, pageSize: 1 }),
    studyApi.getStudyCategoryListApi(),
    logApi.queryPageApi(1, 1),
  ]);

  const leaveRows = leaveRes?.code === 1 ? leaveRes.data?.rows || [] : [];
  await renderAdminDashboard({
    clazzStats: clazzRes?.code === 1 ? clazzRes.data || {} : {},
    empStats: empRes?.code === 1 ? empRes.data || {} : {},
    studentTotal: stuRes?.code === 1 ? stuRes.data?.total || 0 : 0,
    degreeStats:
      degreeRes?.code === 1 && Array.isArray(degreeRes.data)
        ? degreeRes.data
        : [],
    deptStats:
      deptRes?.code === 1 && Array.isArray(deptRes.data) ? deptRes.data : [],
    leaveStats: {
      total: leaveRows.length,
      approved: leaveRows.filter((item) => item.status === 1).length,
    },
    forumStats: forumRes?.code === 1 ? forumRes.data || {} : {},
    studyTotal:
      videoRes?.code === 1
        ? videoRes.data?.total || (videoRes.data?.rows || []).length || 0
        : 0,
    studyCategories:
      catRes?.code === 1 && Array.isArray(catRes.data) ? catRes.data : [],
    logTotal: logRes?.code === 1 ? logRes.data?.total || 0 : 0,
  });
};

const filterTeacherLeaveRows = (rows) => {
  const currentClazzName = teacherSummary.value.clazzName;
  return (rows || []).filter((item) => {
    if (item.clazzId && Number(item.clazzId) === Number(clazzId.value))
      return true;
    if (item.clazzName && currentClazzName)
      return item.clazzName === currentClazzName;
    return false;
  });
};

const loadTeacherDashboard = async () => {
  const params = { month: currentMonth.value, clazzId: clazzId.value };
  const [
    classRes,
    degreeRes,
    overviewRes,
    riskRes,
    warningTrendRes,
    studentsRes,
    attendanceRes,
    leaveRes,
  ] = await Promise.all([
    reportApi.queryEmpClassStudentCountApi(clazzId.value),
    reportApi.queryEmpClassStudentDegreeApi(clazzId.value),
    portraitApi.queryPortraitOverviewApi(params),
    portraitApi.queryPortraitRiskDistributionApi(params),
    portraitApi.queryPortraitWarningTrendApi(params),
    portraitApi.queryPortraitStudentsApi({ ...params, page: 1, pageSize: 5 }),
    request.get("/mobile/attendance/class-today-stats"),
    request.get("/mobile/leave/list", { params: { page: 1, pageSize: 1000 } }),
  ]);

  const classStats = classRes?.code === 1 ? classRes.data || {} : {};
  const leaveRows = leaveRes?.code === 1 ? leaveRes.data?.rows || [] : [];
  teacherSummary.value.clazzName =
    classStats.clazzName || teacherSummary.value.clazzName;
  const teacherLeaveRows = filterTeacherLeaveRows(leaveRows);

  await renderTeacherDashboard({
    classStats,
    degreeStats:
      degreeRes?.code === 1 && Array.isArray(degreeRes.data)
        ? degreeRes.data
        : [],
    portraitOverview: overviewRes?.code === 1 ? overviewRes.data || {} : {},
    riskDistribution:
      riskRes?.code === 1 && Array.isArray(riskRes.data) ? riskRes.data : [],
    warningTrend:
      warningTrendRes?.code === 1 && Array.isArray(warningTrendRes.data)
        ? warningTrendRes.data
        : [],
    attendanceStats: attendanceRes?.code === 1 ? attendanceRes.data || {} : {},
    leaveStats: {
      total: teacherLeaveRows.length,
      approved: teacherLeaveRows.filter((item) => item.status === 1).length,
    },
    students:
      studentsRes?.code === 1 && Array.isArray(studentsRes.data?.rows)
        ? studentsRes.data.rows
        : [],
  });
};

const loadDashboard = async () => {
  loading.value = true;
  try {
    if (isTeacherView.value) {
      await loadTeacherDashboard();
      return;
    }
    await loadAdminDashboard();
  } finally {
    loading.value = false;
  }
};

const handleResize = () => {
  Object.values(charts).forEach((chart) => chart?.resize());
};

const goRoute = (path) => router.push(path);

onMounted(async () => {
  permissionStore.initPermissions();
  await loadDashboard();
  window.addEventListener("resize", handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", handleResize);
  Object.keys(charts).forEach(disposeChart);
});
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <header class="dashboard-header">
      <div class="header-left">
        <div class="section-label section-label--left">
          <span>{{
            isTeacherView ? "Teacher · 我的班级" : "Dashboard · 数据大盘"
          }}</span>
        </div>
        <h1 class="dashboard-title">您好，{{ greetingName }}</h1>
        <p v-if="isTeacherView" class="dashboard-subtitle">
          当前仅展示
          {{ teacherSummary.clazzName }} 的学员画像、学历分布、考勤与预警数据。
        </p>
      </div>
      <div class="header-right">
        <span class="small-caps">As Of</span>
        <span class="meta-value">{{ new Date().toLocaleDateString() }}</span>
      </div>
    </header>

    <template v-if="isTeacherView">
      <section class="teacher-hero-grid">
        <article class="stat-card stat-card--accent">
          <span class="stat-label">班级人数</span>
          <strong class="stat-value">{{ teacherSummary.studentCount }}</strong>
          <span class="stat-meta">{{ teacherSummary.clazzName }}</span>
        </article>
        <article class="stat-card">
          <span class="stat-label">平均出勤率</span>
          <strong class="stat-value"
            >{{ teacherSummary.averageAttendanceRate }}%</strong
          >
          <span class="stat-meta">画像月均表现</span>
        </article>
        <article class="stat-card">
          <span class="stat-label">预警人数</span>
          <strong class="stat-value">{{ teacherSummary.warningCount }}</strong>
          <span class="stat-meta"
            >其中高风险 {{ teacherSummary.highRiskCount }} 人</span
          >
        </article>
        <article class="stat-card">
          <span class="stat-label">今日签到率</span>
          <strong class="stat-value"
            >{{ teacherSummary.attendanceRate }}%</strong
          >
          <span class="stat-meta">
            已签到 {{ teacherSummary.checkInCount }} / 应到
            {{ teacherSummary.totalStudents }}
          </span>
        </article>
      </section>

      <section class="teacher-main-grid">
        <article
          class="panel-card panel-card--chart"
          @click="goRoute('/portrait')"
        >
          <div class="panel-card__head">
            <div>
              <span class="report-eyebrow small-caps">Portrait · 学员画像</span>
              <h3 class="report-title">班级风险分布</h3>
            </div>
            <span class="panel-card__meta"
              >平均风险 {{ teacherSummary.averageRiskScore }}</span
            >
          </div>
          <div ref="teacherRiskChartRef" class="report-chart"></div>
        </article>

        <article
          class="panel-card panel-card--chart"
          @click="goRoute('/attendance')"
        >
          <div class="panel-card__head">
            <div>
              <span class="report-eyebrow small-caps"
                >Attendance · 考勤打卡</span
              >
              <h3 class="report-title">今日班级签到概览</h3>
            </div>
            <span class="panel-card__meta">
              待签到 {{ teacherSummary.pendingCheckInCount }} 人
            </span>
          </div>
          <div ref="teacherAttendanceChartRef" class="report-chart"></div>
        </article>

        <article class="panel-card panel-card--chart" @click="goRoute('/stu')">
          <div class="panel-card__head">
            <div>
              <span class="report-eyebrow small-caps">Class · 班级学员</span>
              <h3 class="report-title">班级人数与学历</h3>
            </div>
            <span class="panel-card__meta">仅展示本班数据</span>
          </div>
          <div class="teacher-dual-chart">
            <div ref="teacherClassChartRef" class="report-chart"></div>
            <div ref="teacherDegreeChartRef" class="report-chart"></div>
          </div>
        </article>

        <article
          class="panel-card panel-card--chart"
          @click="goRoute('/portrait')"
        >
          <div class="panel-card__head">
            <div>
              <span class="report-eyebrow small-caps">Warning · 预警趋势</span>
              <h3 class="report-title">近六月预警变化</h3>
            </div>
            <span class="panel-card__meta">
              请假 {{ teacherSummary.leaveApproved }} /
              {{ teacherSummary.leaveTotal }} 已审批
            </span>
          </div>
          <div ref="teacherWarningTrendChartRef" class="report-chart"></div>
        </article>
      </section>

      <section class="teacher-students-card panel-card">
        <div class="panel-card__head">
          <div>
            <span class="report-eyebrow small-caps">Students · 我的学员</span>
            <h3 class="report-title">班级重点学员速览</h3>
          </div>
          <span class="panel-card__meta" @click="goRoute('/portrait')"
            >查看完整画像</span
          >
        </div>
        <div class="teacher-student-list">
          <article
            v-for="student in teacherStudents"
            :key="student.studentId"
            class="teacher-student-item"
          >
            <div class="teacher-student-item__title">
              <strong>{{ student.studentName }}</strong>
              <span>{{ student.riskLevel || "暂无等级" }}</span>
            </div>
            <div class="teacher-student-item__meta">
              出勤率 {{ student.attendanceRate || 0 }}% · 请假
              {{ student.leaveCount || 0 }} 次 · 活跃
              {{ student.engagementScore || 0 }}
            </div>
            <div class="teacher-student-item__tags">
              {{ student.warningTags || "暂无预警标签" }}
            </div>
          </article>
          <div v-if="teacherStudents.length === 0" class="empty-state">
            当前班级暂无画像数据。
          </div>
        </div>
      </section>
    </template>

    <section v-else class="reports-grid">
      <article class="report-card" @click="goRoute('/clazz')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Class · 班级</span>
            <span class="report-count">{{ adminSummary.clazz }}</span>
          </div>
          <h3 class="report-title">班级人数分布</h3>
        </div>
        <div ref="adminClazzChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/emp')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Staff · 员工</span>
            <span class="report-count">{{ adminSummary.emp }}</span>
          </div>
          <h3 class="report-title">员工职位玫瑰</h3>
        </div>
        <div ref="adminEmpChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/stu')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Students · 学员</span>
            <span class="report-count">{{ adminSummary.stu }}</span>
          </div>
          <h3 class="report-title">学员学历圆环</h3>
        </div>
        <div ref="adminStuChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/dept')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Dept · 部门</span>
            <span class="report-count">{{ adminSummary.dept }}</span>
          </div>
          <h3 class="report-title">部门组织清单</h3>
        </div>
        <div ref="adminDeptChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/attendance')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Attend · 考勤</span>
            <span class="report-count">{{ adminSummary.attendance }}</span>
          </div>
          <h3 class="report-title">请假审批仪表</h3>
        </div>
        <div ref="adminAttendanceChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/forum')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Forum · 论坛</span>
            <span class="report-count">{{ adminSummary.forum }}</span>
          </div>
          <h3 class="report-title">论坛活跃雷达</h3>
        </div>
        <div ref="adminForumChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/admin/study')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Study · 学习站</span>
            <span class="report-count">{{ adminSummary.study }}</span>
          </div>
          <h3 class="report-title">视频分类树图</h3>
        </div>
        <div ref="adminStudyChartRef" class="report-chart"></div>
      </article>

      <article class="report-card" @click="goRoute('/log')">
        <div class="report-head">
          <div class="report-meta">
            <span class="report-eyebrow small-caps">Logs · 日志</span>
            <span class="report-count">{{ adminSummary.log }}</span>
          </div>
          <h3 class="report-title">操作日志趋势</h3>
        </div>
        <div ref="adminLogChartRef" class="report-chart"></div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 72px - var(--space-8) * 2);
  padding: 0;
  gap: var(--space-4);
}

.dashboard-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--space-6);
  flex-shrink: 0;
}

.header-left {
  min-width: 0;
}

.dashboard-header .section-label {
  margin-bottom: var(--space-2);
}

.dashboard-header .section-label > span {
  font-size: 10px;
}

.dashboard-title {
  font-family: var(--font-serif);
  font-size: clamp(22px, 2.4vw, 28px);
  font-weight: 400;
  line-height: 1.1;
  letter-spacing: -0.02em;
  color: var(--color-foreground);
}

.dashboard-subtitle {
  margin-top: var(--space-2);
  max-width: 720px;
  color: var(--color-muted-foreground);
  line-height: 1.6;
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: baseline;
  gap: var(--space-2);
  padding-left: var(--space-5);
  border-left: 1px solid var(--color-border);
}

.header-right .small-caps {
  color: var(--color-muted-foreground);
  font-size: 10px;
  letter-spacing: 0.18em;
}

.meta-value {
  font-family: var(--font-serif);
  font-size: 14px;
  color: var(--color-foreground);
  letter-spacing: -0.01em;
}

.reports-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  grid-template-rows: repeat(2, minmax(0, 1fr));
  gap: var(--space-3);
  min-height: 0;
}

.report-card,
.panel-card,
.stat-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.report-card,
.panel-card {
  padding: var(--space-4);
}

.report-card {
  display: flex;
  flex-direction: column;
  cursor: pointer;
  min-height: 0;
  overflow: hidden;
  transition: border-top-color var(--duration-base) var(--ease-out),
    box-shadow var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
}

.report-card:hover,
.panel-card--chart:hover {
  border-top-color: var(--color-accent);
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.report-head,
.panel-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: var(--space-3);
  margin-bottom: var(--space-2);
  padding-bottom: var(--space-2);
  border-bottom: 1px solid var(--color-border);
}

.report-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-2);
  margin-bottom: 4px;
}

.report-eyebrow {
  color: var(--color-accent);
  font-size: 9px;
  letter-spacing: 0.16em;
}

.report-count {
  font-family: var(--font-serif);
  font-size: 18px;
  color: var(--color-foreground);
  font-weight: 500;
  letter-spacing: -0.01em;
  line-height: 1;
}

.report-title {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 500;
  color: var(--color-foreground);
  letter-spacing: -0.01em;
  line-height: 1.3;
}

.report-chart {
  flex: 1;
  width: 100%;
  min-height: 0;
}

.panel-card--chart {
  display: flex;
  flex-direction: column;
  min-height: 320px;
  cursor: pointer;
  transition: border-top-color var(--duration-base) var(--ease-out),
    box-shadow var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
}

.panel-card__meta {
  flex-shrink: 0;
  font-size: 12px;
  color: var(--color-muted-foreground);
}

.teacher-hero-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-3);
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  padding: var(--space-4);
  border-top-color: var(--color-accent);
}

.stat-card--accent {
  background: linear-gradient(
      135deg,
      rgba(184, 134, 11, 0.08),
      rgba(212, 168, 75, 0.02)
    ),
    var(--color-card);
}

.stat-label {
  font-size: 11px;
  letter-spacing: 0.14em;
  color: var(--color-muted-foreground);
  text-transform: uppercase;
}

.stat-value {
  font-family: var(--font-serif);
  font-size: 30px;
  font-weight: 500;
  line-height: 1;
  color: var(--color-foreground);
}

.stat-meta {
  font-size: 13px;
  color: var(--color-muted-foreground);
}

.teacher-main-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-3);
}

.teacher-dual-chart {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-3);
  flex: 1;
  min-height: 0;
}

.teacher-students-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.teacher-student-list {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: var(--space-3);
}

.teacher-student-item {
  padding: var(--space-3);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: #faf8f4;
}

.teacher-student-item__title {
  display: flex;
  justify-content: space-between;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
  font-size: 13px;
  color: var(--color-foreground);
}

.teacher-student-item__meta {
  font-size: 12px;
  line-height: 1.6;
  color: var(--color-muted-foreground);
}

.teacher-student-item__tags {
  margin-top: var(--space-2);
  font-size: 12px;
  line-height: 1.6;
  color: var(--color-accent);
}

.empty-state {
  grid-column: 1 / -1;
  padding: var(--space-6);
  text-align: center;
  color: var(--color-muted-foreground);
}

@media (max-width: 1280px) {
  .reports-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    grid-template-rows: repeat(3, minmax(220px, 1fr));
  }

  .teacher-hero-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .teacher-student-list {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 960px) {
  .reports-grid,
  .teacher-main-grid,
  .teacher-dual-chart {
    grid-template-columns: 1fr;
  }

  .teacher-student-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-right {
    border-left: none;
    padding-left: 0;
  }

  .reports-grid,
  .teacher-hero-grid,
  .teacher-student-list {
    grid-template-columns: 1fr;
  }
}
</style>
