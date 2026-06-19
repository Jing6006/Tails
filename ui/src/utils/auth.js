import { logoutApi } from "@/api/login";
import router from "@/router";
import { ElMessage, ElMessageBox } from "element-plus";

class AuthManager {
  constructor() {
    this.isLoggingOut = false;
    this.authErrorPromise = null;
  }

  async logout(showConfirm = true) {
    if (this.isLoggingOut) return;

    try {
      this.isLoggingOut = true;

      if (showConfirm) {
        await ElMessageBox.confirm("确认退出登录吗?", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
      }

      await logoutApi();
    } catch (error) {
      if (error !== "cancel") {
        console.warn("登出接口调用失败:", error);
      }
    } finally {
      localStorage.removeItem("loginUser");
      this.isLoggingOut = false;

      if (showConfirm) {
        ElMessage.success("退出登录成功");
      }

      if (router.currentRoute.value.path !== "/login") {
        router.push("/login");
      }
    }
  }

  isLoggedIn() {
    const loginUser = this.getCurrentUser();
    return !!(loginUser.token && loginUser.role);
  }

  getCurrentUser() {
    try {
      return JSON.parse(localStorage.getItem("loginUser") || "{}");
    } catch (error) {
      console.error("解析登录用户信息失败:", error);
      return {};
    }
  }

  getUserRole() {
    return this.getCurrentUser().role || "";
  }

  getUserName() {
    return this.getCurrentUser().name || "";
  }

  async handleAuthError() {
    if (this.isLoggingOut) return;
    if (this.authErrorPromise) return this.authErrorPromise;

    this.authErrorPromise = (async () => {
      try {
        await ElMessageBox.confirm(
          "您的登录状态已失效，请重新登录",
          "登录失效",
          {
            confirmButtonText: "重新登录",
            cancelButtonText: "取消",
            type: "warning",
            closeOnClickModal: false,
            closeOnPressEscape: false,
            showClose: true,
          }
        );
      } catch (error) {
        console.log("用户取消重新登录");
      } finally {
        await logoutApi().catch(() => {});
        localStorage.removeItem("loginUser");

        if (router.currentRoute.value.path !== "/login") {
          router.push("/login");
        }

        this.authErrorPromise = null;
      }
    })();

    return this.authErrorPromise;
  }
}

export default new AuthManager();
