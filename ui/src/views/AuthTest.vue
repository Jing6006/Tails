<template>
  <div class="auth-test">
    <h2>Redis Token 认证测试页面</h2>

    <div class="info-section">
      <h3>当前登录状态</h3>
      <p>是否已登录: {{ authManager.isLoggedIn() ? "是" : "否" }}</p>
      <p>用户角色: {{ authManager.getUserRole() || "未登录" }}</p>
      <p>用户名: {{ authManager.getUserName() || "未登录" }}</p>
    </div>

    <div class="action-section">
      <h3>测试操作</h3>
      <el-button type="primary" @click="testNormalLogout">正常登出</el-button>
      <el-button type="warning" @click="testSilentLogout">静默登出</el-button>
      <el-button type="danger" @click="testAuthError">模拟401错误</el-button>
      <el-button @click="refreshInfo">刷新信息</el-button>
    </div>

    <div class="storage-section">
      <h3>本地存储信息</h3>
      <pre>{{ localStorageInfo }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import authManager from "@/utils/auth";
import request from "@/utils/request";

const localStorageInfo = ref("");

// 刷新本地存储信息显示
const refreshInfo = () => {
  try {
    const loginUser = localStorage.getItem("loginUser");
    localStorageInfo.value = loginUser
      ? JSON.stringify(JSON.parse(loginUser), null, 2)
      : "无登录信息";
  } catch (error) {
    localStorageInfo.value = "解析错误: " + error.message;
  }
};

// 测试正常登出（带确认对话框）
const testNormalLogout = () => {
  authManager.logout(true);
};

// 测试静默登出（不带确认对话框）
const testSilentLogout = () => {
  authManager.logout(false);
};

// 测试401错误处理
const testAuthError = async () => {
  try {
    // 故意使用无效token触发401错误
    const oldToken = localStorage.getItem("loginUser");
    if (oldToken) {
      const userData = JSON.parse(oldToken);
      userData.token = "invalid_token_" + Date.now();
      localStorage.setItem("loginUser", JSON.stringify(userData));
    }

    // 发起一个需要认证的请求
    await request.get("/test-auth");
  } catch (error) {
    console.log("模拟401错误测试完成");
  } finally {
    // 恢复原来的token
    refreshInfo();
  }
};

onMounted(() => {
  refreshInfo();
});
</script>

<style scoped>
.auth-test {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.info-section,
.action-section,
.storage-section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #fafafa;
}

.info-section h3,
.action-section h3,
.storage-section h3 {
  margin-top: 0;
  color: #303133;
}

.action-section .el-button {
  margin-right: 10px;
  margin-bottom: 10px;
}

.storage-section pre {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  overflow-x: auto;
  font-family: "Courier New", monospace;
  font-size: 12px;
  line-height: 1.4;
}
</style>
