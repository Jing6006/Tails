import axios from "axios";
import { ElMessage } from "element-plus";
import authManager from "./auth";

//创建axios实例对象
const request = axios.create({
  baseURL: "/api",
  timeout: 10000, // 缩短为10秒，防止长连接挂起导致系统变慢
});

//axios的请求 request 拦截器, 每次请求获取localStorage中的loginUser, 从中获取到token, 在请求头token中携带到服务端
// axios的请求 request 拦截器
request.interceptors.request.use(
  (config) => {
    let loginUser = JSON.parse(localStorage.getItem("loginUser"));
    if (loginUser) {
      // --- 新增：兼容后端字段错位的逻辑 ---
      let realToken = loginUser.token;
      // 如果 token 包含中文（如“员工”），说明后端把 token 和 role 传反了，我们改从 role 字段取
      if (realToken && /[^ -ÿ]/.test(realToken)) {
        realToken = loginUser.role;
      }

      // 只有合法的 Token 字符才允许放入请求头，防止 XMLHttpRequest 报错
      if (realToken && !/[^ -ÿ]/.test(realToken)) {
        config.headers.token = realToken;
      }
      // ----------------------------------
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 使用认证管理器处理 401 错误
request.interceptors.response.use(
  (response) => {
    //成功回调
    console.log("API响应:", response.config.url, response.data);
    return response.data;
  },
  async (error) => {
    //失败回调
    const { response } = error;

    if (response?.status === 401) {
      // 使用认证管理器统一处理 401 错误
      await authManager.handleAuthError();
    } else if (response?.status === 403) {
      ElMessage.error("权限不足，无法访问该资源");
    } else if (response?.status >= 500) {
      ElMessage.error("服务器内部错误，请稍后重试");
    } else if (response?.status) {
      // 其他HTTP错误，尝试从响应中获取错误消息
      const errorData = response.data;
      const errorMsg =
        errorData?.msg || errorData?.message || `请求失败: ${response.status}`;
      ElMessage.error(errorMsg);
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error("网络连接失败，请检查网络设置");
    } else {
      // 其他错误
      ElMessage.error(error.message || "服务器异常");
    }

    return Promise.reject(error);
  }
);

export default request;
