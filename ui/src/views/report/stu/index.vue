<script setup>
import { onMounted, ref, nextTick } from "vue";
import * as echarts from "echarts";
import {
  queryStudentCountDataApi,
  queryStudentDegreeDataApi,
} from "@/api/report";

const chart1Ref = ref(null);
const chart2Ref = ref(null);

//钩子函数 - 加载报表
onMounted(async () => {
  await nextTick();
  loadStudentCountChart();
  loadDegreeChart();
});

//获取班级人数报表
const loadStudentCountChart = async () => {
  const result = await queryStudentCountDataApi();
  if (result.code === 1 && result.data) {
    const clazzList = result.data.clazzList || [];
    const dataList = result.data.dataList || [];
    initStudentCountChart(clazzList, dataList);
  }
};

//获取学历统计报表
const loadDegreeChart = async () => {
  const result = await queryStudentDegreeDataApi();
  if (result.code === 1 && result.data) {
    initDegreeChart(result.data);
  }
};

//班级人数统计报表
function initStudentCountChart(clazzList, dataList) {
  if (!chart1Ref.value) return;
  const myChart = echarts.init(chart1Ref.value);
  myChart.setOption({
    textStyle: {
      fontFamily: '"Source Sans 3", "PingFang SC", system-ui, sans-serif',
    },
    title: {
      text: "班级人数统计",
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
      data: clazzList,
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

function initDegreeChart(degreeDataList) {
  if (!chart2Ref.value) return;
  const myChart = echarts.init(chart2Ref.value);
  myChart.setOption({
    textStyle: {
      fontFamily: '"Source Sans 3", "PingFang SC", system-ui, sans-serif',
    },
    title: {
      text: "学员学历统计",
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
    color: ["#b8860b", "#1a1a1a", "#d4a84b", "#6b6b6b", "#8e6808", "#a8a8a8"],
    series: [
      {
        name: "学历",
        type: "pie",
        radius: ["42%", "70%"],
        data: degreeDataList,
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
        <div class="page-header__eyebrow">Report · 学员报表</div>
        <h1 class="page-header__title">学员统计</h1>
        <p class="page-header__desc">班级人数与学员学历分布统计视图。</p>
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
