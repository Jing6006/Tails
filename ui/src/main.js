import { createApp } from "vue";
import { createPinia } from "pinia";

import App from "./App.vue";
import router from "./router";
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import * as ElementPlusIconsVue from "@element-plus/icons-vue";
import { usePermissionStore } from "@/stores/permission";

// Serif 设计系统：tokens（含 Element Plus 主题覆盖） → 排版工具类 → 全局基础样式
import "./assets/tokens.css";
import "./assets/typography.css";
import "./assets/main.css";

const app = createApp(App);

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

const pinia = createPinia();
app.use(pinia);
app.use(router);
app.use(ElementPlus, { locale: zhCn });

// 在挂载之前同步初始化权限，避免子组件 onMounted 早于 Layout 时拿不到权限
usePermissionStore().initPermissions();

app.mount("#app");
