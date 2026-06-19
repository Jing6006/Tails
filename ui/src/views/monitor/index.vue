<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
import { ElMessage } from "element-plus";
import {
  Monitor,
  Cpu,
  Coin,
  FolderOpened,
  Timer,
  DataAnalysis,
  Connection,
} from "@element-plus/icons-vue";
import * as echarts from "echarts";
import {
  getServerInfoApi,
  getJvmInfoApi,
  getDatabaseInfoApi,
  getSystemInfoApi,
  getRedisInfoApi,
} from "@/api/monitor";

// 服务器信息
const serverInfo = ref({});
const jvmInfo = ref({});
const dbInfo = ref({});
const systemInfo = ref({});
const redisInfo = ref({});

// 图表实例
const cpuChartRef = ref(null);
const memoryChartRef = ref(null);
const jvmMemoryChartRef = ref(null);
let cpuChart = null;
let memoryChart = null;
let jvmMemoryChart = null;

// 定时器
let refreshTimer = null;

// 加载监控数据
const loadMonitorData = async () => {
  try {
    const [serverRes, jvmRes, dbRes, sysRes, redisRes] = await Promise.all([
      getServerInfoApi(),
      getJvmInfoApi(),
      getDatabaseInfoApi(),
      getSystemInfoApi(),
      getRedisInfoApi(),
    ]);

    if (serverRes.code === 1) {
      serverInfo.value = serverRes.data;
      setTimeout(() => {
        initCpuChart();
        initMemoryChart();
      }, 100);
    }

    if (jvmRes.code === 1) {
      jvmInfo.value = jvmRes.data;
      setTimeout(() => {
        initJvmMemoryChart();
      }, 100);
    }

    if (dbRes.code === 1) {
      dbInfo.value = dbRes.data;
    }

    if (sysRes.code === 1) {
      systemInfo.value = sysRes.data;
    }

    if (redisRes.code === 1) {
      redisInfo.value = redisRes.data;
    }
  } catch (error) {
    ElMessage.error("加载监控数据失败");
  }
};

// 初始化 CPU 使用率图表
const initCpuChart = () => {
  if (!cpuChartRef.value) return;

  if (!cpuChart) {
    cpuChart = echarts.init(cpuChartRef.value);
  }

  const usage = serverInfo.value.cpuUsage || 0;

  const option = {
    tooltip: {
      formatter: "{b}: {c}%",
    },
    series: [
      {
        name: "CPU使用率",
        type: "gauge",
        radius: "90%",
        startAngle: 200,
        endAngle: -20,
        min: 0,
        max: 100,
        splitNumber: 10,
        itemStyle: {
          color: usage > 80 ? "#b03434" : usage > 60 ? "#d4a84b" : "#b8860b",
        },
        progress: {
          show: true,
          width: 20,
        },
        pointer: {
          show: false,
        },
        axisLine: {
          lineStyle: {
            width: 20,
            color: [[1, "#e5e5e5"]],
          },
        },
        axisTick: {
          show: false,
        },
        splitLine: {
          show: false,
        },
        axisLabel: {
          show: false,
        },
        title: {
          show: true,
          offsetCenter: [0, "70%"],
          fontSize: 14,
          color: "#666",
        },
        detail: {
          valueAnimation: true,
          formatter: "{value}%",
          fontSize: 28,
          fontWeight: "bold",
          offsetCenter: [0, "0%"],
        },
        data: [
          {
            value: usage.toFixed(1),
            name: "CPU使用率",
          },
        ],
      },
    ],
  };

  cpuChart.setOption(option);
};

// 初始化内存使用图表
const initMemoryChart = () => {
  if (!memoryChartRef.value) return;

  if (!memoryChart) {
    memoryChart = echarts.init(memoryChartRef.value);
  }

  const usage = serverInfo.value.memoryUsage || 0;

  const option = {
    tooltip: {
      formatter: "{b}: {c}%",
    },
    series: [
      {
        name: "内存使用率",
        type: "gauge",
        radius: "90%",
        startAngle: 200,
        endAngle: -20,
        min: 0,
        max: 100,
        splitNumber: 10,
        itemStyle: {
          color: usage > 80 ? "#b03434" : usage > 60 ? "#d4a84b" : "#b8860b",
        },
        progress: {
          show: true,
          width: 20,
        },
        pointer: {
          show: false,
        },
        axisLine: {
          lineStyle: {
            width: 20,
            color: [[1, "#e5e5e5"]],
          },
        },
        axisTick: {
          show: false,
        },
        splitLine: {
          show: false,
        },
        axisLabel: {
          show: false,
        },
        title: {
          show: true,
          offsetCenter: [0, "70%"],
          fontSize: 14,
          color: "#666",
        },
        detail: {
          valueAnimation: true,
          formatter: "{value}%",
          fontSize: 28,
          fontWeight: "bold",
          offsetCenter: [0, "0%"],
        },
        data: [
          {
            value: usage.toFixed(1),
            name: "内存使用率",
          },
        ],
      },
    ],
  };

  memoryChart.setOption(option);
};

// 初始化 JVM 内存图表
const initJvmMemoryChart = () => {
  if (!jvmMemoryChartRef.value) return;

  if (!jvmMemoryChart) {
    jvmMemoryChart = echarts.init(jvmMemoryChartRef.value);
  }

  const heapUsage = jvmInfo.value.heapUsage || 0;

  const option = {
    tooltip: {
      formatter: "{b}: {c}%",
    },
    series: [
      {
        name: "JVM堆内存",
        type: "gauge",
        radius: "90%",
        startAngle: 200,
        endAngle: -20,
        min: 0,
        max: 100,
        splitNumber: 10,
        itemStyle: {
          color:
            heapUsage > 80 ? "#b03434" : heapUsage > 60 ? "#d4a84b" : "#b8860b",
        },
        progress: {
          show: true,
          width: 20,
        },
        pointer: {
          show: false,
        },
        axisLine: {
          lineStyle: {
            width: 20,
            color: [[1, "#e5e5e5"]],
          },
        },
        axisTick: {
          show: false,
        },
        splitLine: {
          show: false,
        },
        axisLabel: {
          show: false,
        },
        title: {
          show: true,
          offsetCenter: [0, "70%"],
          fontSize: 14,
          color: "#666",
        },
        detail: {
          valueAnimation: true,
          formatter: "{value}%",
          fontSize: 28,
          fontWeight: "bold",
          offsetCenter: [0, "0%"],
        },
        data: [
          {
            value: heapUsage.toFixed(1),
            name: "堆内存使用",
          },
        ],
      },
    ],
  };

  jvmMemoryChart.setOption(option);
};

// 处理窗口大小变化
const handleWindowResize = () => {
  if (cpuChart) cpuChart.resize();
  if (memoryChart) memoryChart.resize();
  if (jvmMemoryChart) jvmMemoryChart.resize();
};

onMounted(() => {
  loadMonitorData();

  // 每5秒刷新一次
  refreshTimer = setInterval(loadMonitorData, 5000);

  // 监听窗口大小变化
  window.addEventListener("resize", handleWindowResize);
});

onBeforeUnmount(() => {
  // 清除定时器
  if (refreshTimer) {
    clearInterval(refreshTimer);
    refreshTimer = null;
  }

  // 移除窗口监听
  window.removeEventListener("resize", handleWindowResize);

  // 销毁图表
  if (cpuChart) {
    cpuChart.dispose();
    cpuChart = null;
  }
  if (memoryChart) {
    memoryChart.dispose();
    memoryChart = null;
  }
  if (jvmMemoryChart) {
    jvmMemoryChart.dispose();
    jvmMemoryChart = null;
  }
});
</script>

<template>
  <div class="page-shell">
    <!-- 页面标题 -->
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Monitor · 系统监控</div>
        <h1 class="page-header__title">系统监控仪表盘</h1>
        <p class="page-header__desc">
          服务器实时资源、JVM、磁盘与系统信息总览。
        </p>
      </div>
    </header>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ serverInfo.cpuUsage || 0 }}%</div>
            <div class="stat-label small-caps">CPU 使用率</div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ serverInfo.memoryUsage || 0 }}%</div>
            <div class="stat-label small-caps">内存使用率</div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon><FolderOpened /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ serverInfo.diskUsage || 0 }}%</div>
            <div class="stat-label small-caps">磁盘使用率</div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value small">
              {{ serverInfo.systemUptime || "-" }}
            </div>
            <div class="stat-label small-caps">运行时间</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <el-icon><Cpu /></el-icon>
              <span>CPU使用率</span>
            </div>
          </template>
          <div ref="cpuChartRef" style="height: 250px"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <el-icon><Coin /></el-icon>
              <span>内存使用率</span>
            </div>
          </template>
          <div ref="memoryChartRef" style="height: 250px"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <el-icon><DataAnalysis /></el-icon>
              <span>JVM堆内存</span>
            </div>
          </template>
          <div ref="jvmMemoryChartRef" style="height: 250px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据库和Redis信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <el-icon><Connection /></el-icon>
              <span>数据库连接池</span>
            </div>
          </template>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="连接状态">
              <el-tag
                :type="
                  dbInfo.connectionStatus === '正常' ? 'success' : 'danger'
                "
                size="small"
              >
                {{ dbInfo.connectionStatus || "未知" }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="数据库类型">{{
              dbInfo.databaseProductName || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="活跃连接">{{
              dbInfo.activeConnections || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="空闲连接">{{
              dbInfo.idleConnections || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="总连接数">{{
              dbInfo.totalConnections || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="最大连接数">{{
              dbInfo.maximumPoolSize || 0
            }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <el-icon><Coin /></el-icon>
              <span>Redis缓存</span>
            </div>
          </template>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="连接状态">
              <el-tag
                :type="
                  redisInfo.connectionStatus === '已连接'
                    ? 'success'
                    : redisInfo.connectionStatus === '未配置'
                    ? 'info'
                    : 'danger'
                "
                size="small"
              >
                {{ redisInfo.connectionStatus || "未知" }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="Redis版本">{{
              redisInfo.redisVersion || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="已用内存">{{
              redisInfo.usedMemory || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="连接数">{{
              redisInfo.connectedClients || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="Key数量">{{
              redisInfo.keyCount || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="命中率">
              <el-tag
                :type="
                  redisInfo.hitRate > 80
                    ? 'success'
                    : redisInfo.hitRate > 50
                    ? 'warning'
                    : 'danger'
                "
                size="small"
              >
                {{ redisInfo.hitRate || 0 }}%
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- JVM详细信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :span="24">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <el-icon><DataAnalysis /></el-icon>
              <span>JVM详细信息</span>
            </div>
          </template>
          <el-descriptions :column="4" border size="small">
            <el-descriptions-item label="JVM名称">{{
              jvmInfo.jvmName || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="JVM版本">{{
              jvmInfo.jvmVersion || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="运行时间">{{
              jvmInfo.jvmUptime || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="Java版本">{{
              jvmInfo.javaVersion || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="最大内存">{{
              jvmInfo.maxMemory || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="已用内存">{{
              jvmInfo.usedMemory || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="空闲内存">{{
              jvmInfo.freeMemory || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="内存使用率"
              >{{ jvmInfo.memoryUsage || 0 }}%</el-descriptions-item
            >
            <el-descriptions-item label="线程数量">{{
              jvmInfo.threadCount || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="守护线程">{{
              jvmInfo.daemonThreadCount || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="峰值线程">{{
              jvmInfo.peakThreadCount || 0
            }}</el-descriptions-item>
            <el-descriptions-item label="已加载类">{{
              jvmInfo.loadedClassCount || 0
            }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-row {
  margin-bottom: var(--space-5);
}

.stat-card {
  padding: var(--space-5);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  gap: var(--space-4);
  transition: box-shadow var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  background: var(--color-accent-soft);
  color: var(--color-accent);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 400;
  letter-spacing: -0.02em;
  color: var(--color-foreground);
  line-height: 1;
}

.stat-value.small {
  font-size: 14px;
  word-break: break-all;
}

.stat-label {
  margin-top: 6px;
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.chart-row,
.info-row {
  margin-bottom: var(--space-5);
}

.chart-card,
.info-card {
  border-radius: var(--radius-lg);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 500;
  color: var(--color-foreground);
  letter-spacing: -0.01em;
}

.card-header .el-icon {
  color: var(--color-accent);
}
</style>
