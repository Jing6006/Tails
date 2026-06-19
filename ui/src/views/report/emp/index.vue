<script setup>
import { onMounted, ref, nextTick } from "vue";
import * as echarts from "echarts";
import { queryEmpJobDataApi, queryEmpGenderDataApi } from "@/api/report";

const chart1Ref = ref(null);
const chart2Ref = ref(null);

//钩子函数 - 加载报表
onMounted(async () => {
  console.log("员工统计页面挂载完成");
  await nextTick();
  console.log("开始调用接口获取数据...");
  try {
    await loadJobChart();
    await loadGenderChart();
  } catch (err) {
    console.error("加载报表数据过程中出现错误:", err);
  }
});

//获取职位统计报表
const loadJobChart = async () => {
  console.log("正在请求职位数据...");
  try {
    const result = await queryEmpJobDataApi();
    console.log("职位数据接口返回:", result);
    if (result && result.code === 1 && result.data) {
      const jobList = result.data.jobList || [];
      const dataList = result.data.dataList || [];
      initJobChart(jobList, dataList);
    } else {
      console.warn("职位数据返回异常:", result);
    }
  } catch (err) {
    console.error("请求职位数据失败:", err);
  }
};

//获取性别统计报表
const loadGenderChart = async () => {
  console.log("正在请求性别数据...");
  try {
    const result = await queryEmpGenderDataApi();
    console.log("性别数据接口返回:", result);
    if (result && result.code === 1 && result.data) {
      initGenderChart(result.data);
    } else {
      console.warn("性别数据返回异常:", result);
    }
  } catch (err) {
    console.error("请求性别数据失败:", err);
  }
};

function initJobChart(jobList, dataList) {
  if (!chart1Ref.value) return;
  const myChart = echarts.init(chart1Ref.value);
  myChart.setOption({
    textStyle: {
      fontFamily: '"Source Sans 3", "PingFang SC", system-ui, sans-serif',
    },
    title: {
      text: "员工职位统计",
      left: "center",
      textStyle: {
        fontFamily: "Playfair Display, serif",
        fontWeight: 400,
        fontSize: 18,
      },
    },
    tooltip: {
      trigger: "axis",
      backgroundColor: "#fff",
      borderColor: "#e8e4df",
      textStyle: { color: "#1a1a1a", fontSize: 12 },
    },
    xAxis: {
      data: jobList,
      axisLine: { lineStyle: { color: "#e8e4df" } },
      axisLabel: { color: "#6b6b6b" },
    },
    yAxis: {
      axisLine: { show: false },
      splitLine: { lineStyle: { color: "#f0ece6" } },
      axisLabel: { color: "#6b6b6b" },
    },
    series: [
      {
        name: "人数",
        type: "bar",
        data: dataList,
        barMaxWidth: 32,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "#d4a84b" },
            { offset: 1, color: "#b8860b" },
          ]),
        },
      },
    ],
  });
}

function initGenderChart(genderDataList) {
  if (!chart2Ref.value) return;
  const myChart = echarts.init(chart2Ref.value);
  myChart.setOption({
    textStyle: {
      fontFamily: '"Source Sans 3", "PingFang SC", system-ui, sans-serif',
    },
    title: {
      text: "员工性别统计",
      left: "center",
      textStyle: {
        fontFamily: "Playfair Display, serif",
        fontWeight: 400,
        fontSize: 18,
      },
    },
    tooltip: {
      trigger: "item",
      backgroundColor: "#fff",
      borderColor: "#e8e4df",
      textStyle: { color: "#1a1a1a", fontSize: 12 },
    },
    legend: {
      top: "10%",
      left: "center",
      icon: "circle",
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: "#6b6b6b" },
    },
    color: ["#b8860b", "#1a1a1a", "#d4a84b", "#6b6b6b"],
    series: [
      {
        name: "性别",
        type: "pie",
        radius: ["42%", "70%"],
        data: genderDataList,
        label: { color: "#1a1a1a", fontSize: 12 },
        labelLine: { lineStyle: { color: "#d8d2c8" } },
        itemStyle: { borderColor: "#ffffff", borderWidth: 2 },
      },
    ],
  });
}
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Report · 员工报表</div>
        <h1 class="page-header__title">员工统计</h1>
        <p class="page-header__desc">员工职位与性别分布统计视图。</p>
      </div>
    </header>

    <div class="report-main">
      <div class="report_container" ref="chart1Ref"></div>
      <div class="report_container" ref="chart2Ref"></div>
    </div>
  </div>
</template>

<style scoped>
.report-main {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-5);
}

.report_container {
  height: 480px;
  min-width: 0;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
}

@media (max-width: 960px) {
  .report-main {
    grid-template-columns: 1fr;
  }
}
</style>
