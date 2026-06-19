<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { loginApi } from "@/api/login";
import { usePermissionStore } from "@/stores/permission";

const router = useRouter();
const permissionStore = usePermissionStore();

const loginForm = ref({ username: "", password: "" });
const fieldErrors = ref({ username: "", password: "" });
const showPassword = ref(false);
const loading = ref(false);
const errorMessage = ref("");
let errorTimer = null;

const loginRules = {
  username: {
    label: "用户名",
    min: 3,
    max: 20,
  },
  password: {
    label: "密码",
    min: 3,
    max: 32,
  },
};

const showError = (message, duration = 3000) => {
  errorMessage.value = message;
  if (errorTimer) clearTimeout(errorTimer);
  errorTimer = setTimeout(() => (errorMessage.value = ""), duration);
};

const validateField = (field) => {
  const rule = loginRules[field];
  const value = String(loginForm.value[field] || "").trim();
  let message = "";

  if (!value) {
    message = `请输入${rule.label}`;
  } else if (value.length < rule.min) {
    message = `输入格式有误，${rule.label}不能低于${rule.min}个字符`;
  } else if (value.length > rule.max) {
    message = `输入格式有误，${rule.label}不能超过${rule.max}个字符`;
  } else if (/[\u4e00-\u9fa5]/.test(value)) {
    message = `输入格式有误，${rule.label}不能包含中文`;
  }

  fieldErrors.value[field] = message;
  return !message;
};

const validateLoginForm = () => {
  const usernameValid = validateField("username");
  const passwordValid = validateField("password");
  const firstError = fieldErrors.value.username || fieldErrors.value.password;

  if (firstError) {
    showError(firstError);
  }

  return usernameValid && passwordValid;
};

const handleLogin = async () => {
  if (!validateLoginForm()) {
    return;
  }
  loading.value = true;
  errorMessage.value = "";
  try {
    const result = await loginApi(loginForm.value);
    if (result.code === 1) {
      ElMessage.success("登录成功");
      localStorage.setItem("loginUser", JSON.stringify(result.data));
      permissionStore.initPermissions();
      setTimeout(() => {
        if (result.data.role === "学员") router.push("/student/home");
        else if (result.data.role === "员工") router.push("/");
      }, 600);
    } else {
      showError(result.msg || "用户名或密码错误");
    }
  } catch (err) {
    console.error("登录错误:", err);
    if (err.response) {
      showError(
        err.response.data?.msg || `登录失败: ${err.response.status}`,
        5000
      );
    } else if (err.request) {
      showError("网络连接失败，请检查后端服务是否启动", 5000);
    } else {
      showError(err.message || "登录过程中发生错误", 5000);
    }
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="login-page">
    <!-- 纸纹噪点 + 鎏金氛围 -->
    <div class="paper-texture" aria-hidden="true"></div>
    <div class="ambient-glow" aria-hidden="true"></div>

    <div class="login-frame">
      <!-- 左：品牌叙事 -->
      <aside class="brand-pane">
        <header class="brand-header">
          <div class="brand-mark">
            <span class="brand-mark-glyph">T</span>
          </div>
          <div class="brand-eyebrow small-caps">Tails · Est. 2025</div>
        </header>

        <div class="brand-body">
          <div class="section-label section-label--left">
            <span>培训机构学员管理系统</span>
          </div>
          <h1 class="brand-title serif-display">
            以严谨<br />
            &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;与温度<br />
            &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;治学。
          </h1>
          <p class="brand-tagline">
            一处可信的工作台，让考勤、班级、学习站与论坛在同一份秩序下流转。
          </p>

          <blockquote class="brand-quote">
            <p>
              真正的优雅，不是装饰之繁，而是删繁就简后，仍能让每一行字、每一份记录得其所。
            </p>
          </blockquote>
        </div>

        <footer class="brand-footer">
          <span class="small-caps">A Management Suite</span>
          <span class="rule-line short" aria-hidden="true"></span>
          <span class="small-caps">For Tutors &amp; Students</span>
        </footer>
      </aside>

      <!-- 右：登录卡 -->
      <main class="form-pane">
        <div class="form-card">
          <div class="form-eyebrow small-caps accent">Sign In</div>
          <h2 class="form-title serif-display size-section">欢迎回来</h2>
          <p class="form-subtitle">请输入您的账号信息，以继续访问工作台。</p>

          <transition name="alert">
            <div v-if="errorMessage" class="error-alert" role="alert">
              <svg
                viewBox="0 0 20 20"
                fill="currentColor"
                width="16"
                height="16"
                aria-hidden="true"
              >
                <path
                  fill-rule="evenodd"
                  d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z"
                  clip-rule="evenodd"
                />
              </svg>
              <span>{{ errorMessage }}</span>
            </div>
          </transition>

          <form @submit.prevent="handleLogin" class="login-form" novalidate>
            <div class="field">
              <label for="username" class="field-label small-caps"
                >用户名</label
              >
              <input
                id="username"
                v-model="loginForm.username"
                type="text"
                placeholder="请输入用户名"
                :class="['field-input', { 'is-invalid': fieldErrors.username }]"
                autocomplete="username"
                aria-describedby="username-error"
                :aria-invalid="Boolean(fieldErrors.username)"
                @input="validateField('username')"
                @blur="validateField('username')"
              />
              <p
                v-if="fieldErrors.username"
                id="username-error"
                class="field-error"
              >
                {{ fieldErrors.username }}
              </p>
            </div>

            <div class="field">
              <label for="password" class="field-label small-caps">密码</label>
              <div class="password-wrapper">
                <input
                  id="password"
                  v-model="loginForm.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="请输入密码"
                  :class="[
                    'field-input',
                    { 'is-invalid': fieldErrors.password },
                  ]"
                  autocomplete="current-password"
                  aria-describedby="password-error"
                  :aria-invalid="Boolean(fieldErrors.password)"
                  @input="validateField('password')"
                  @blur="validateField('password')"
                />
                <button
                  type="button"
                  class="password-toggle"
                  :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                  @click="showPassword = !showPassword"
                >
                  <svg
                    v-if="showPassword"
                    xmlns="http://www.w3.org/2000/svg"
                    width="18"
                    height="18"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="1.6"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  >
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
                    <circle cx="12" cy="12" r="3" />
                  </svg>
                  <svg
                    v-else
                    xmlns="http://www.w3.org/2000/svg"
                    width="18"
                    height="18"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="1.6"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  >
                    <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                    <path
                      d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"
                    />
                    <path
                      d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61"
                    />
                    <line x1="2" x2="22" y1="2" y2="22" />
                  </svg>
                </button>
              </div>
              <p
                v-if="fieldErrors.password"
                id="password-error"
                class="field-error"
              >
                {{ fieldErrors.password }}
              </p>
            </div>

            <button type="submit" class="submit-btn" :disabled="loading">
              <span class="submit-btn-text">
                {{ loading ? "登 录 中" : "登 录" }}
              </span>
              <svg
                v-if="!loading"
                xmlns="http://www.w3.org/2000/svg"
                width="16"
                height="16"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="1.6"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M5 12h14" />
                <path d="m12 5 7 7-7 7" />
              </svg>
            </button>
          </form>

          <div class="form-footnote">
            <span class="small-caps">Need help?</span>
            <span class="text-muted">请联系系统管理员开通账号或重置密码。</span>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  background: var(--color-background);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 纸纹噪点：极淡的 SVG 噪点叠加，营造印刷感 */
.paper-texture {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.4;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='160' height='160'><filter id='n'><feTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='2' stitchTiles='stitch'/><feColorMatrix values='0 0 0 0 0.65 0 0 0 0 0.55 0 0 0 0 0.35 0 0 0 0.06 0'/></filter><rect width='100%25' height='100%25' filter='url(%23n)'/></svg>");
  background-size: 160px 160px;
}

/* 鎏金氛围：右下方放置极淡的金色暖光 */
.ambient-glow {
  position: absolute;
  right: -200px;
  top: -200px;
  width: 720px;
  height: 720px;
  pointer-events: none;
  background: radial-gradient(
    circle,
    rgba(184, 134, 11, 0.08) 0%,
    rgba(184, 134, 11, 0) 60%
  );
  filter: blur(20px);
}

.login-frame {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: var(--space-20);
  width: 100%;
  max-width: 1180px;
  padding: var(--space-12) var(--space-12);
}

/* ============ 左侧 · 品牌叙事 ============ */
.brand-pane {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: var(--space-12);
  padding-block: var(--space-6);
}

.brand-header {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.brand-mark {
  width: 52px;
  height: 52px;
  border: 1px solid var(--color-foreground);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.brand-mark::after {
  content: "";
  position: absolute;
  inset: 4px;
  border: 1px solid var(--color-accent);
}

.brand-mark-glyph {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1;
  z-index: 1;
}

.brand-eyebrow {
  color: var(--color-muted-foreground);
}

.brand-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
  max-width: 480px;
}

.brand-title {
  font-size: clamp(40px, 4.6vw, 64px);
  font-weight: 400;
  line-height: 1.08;
  letter-spacing: -0.02em;
}

.brand-tagline {
  font-size: var(--font-size-base);
  color: var(--color-muted-foreground);
  line-height: var(--leading-relaxed);
  max-width: 38ch;
}

.brand-quote {
  position: relative;
  margin-top: var(--space-6);
  padding: var(--space-6) var(--space-8);
  border-left: 1px solid var(--color-border);
}

.brand-quote::before {
  content: "\201C";
  position: absolute;
  top: -8px;
  left: -2px;
  font-family: var(--font-serif);
  font-size: 64px;
  line-height: 1;
  color: var(--color-accent);
  opacity: 0.5;
}

.brand-quote p {
  font-family: var(--font-serif);
  font-size: var(--font-size-lg);
  line-height: 1.6;
  color: var(--color-foreground);
  font-style: italic;
}

.brand-footer {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  color: var(--color-muted-foreground);
}

.brand-footer .rule-line.short {
  flex: 1;
  max-width: 80px;
}

/* ============ 右侧 · 登录表单 ============ */
.form-pane {
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-card {
  width: 100%;
  max-width: 420px;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  padding: var(--space-12) var(--space-10) var(--space-10);
  box-shadow: var(--shadow-md);
}

.form-eyebrow {
  margin-bottom: var(--space-3);
}

.form-title {
  font-size: 36px;
  margin-bottom: var(--space-3);
}

.form-subtitle {
  font-size: var(--font-size-sm);
  color: var(--color-muted-foreground);
  line-height: var(--leading-relaxed);
  margin-bottom: var(--space-8);
}

.error-alert {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: 10px 14px;
  margin-bottom: var(--space-5);
  background: rgba(176, 52, 52, 0.06);
  border: 1px solid rgba(176, 52, 52, 0.3);
  border-left: 2px solid var(--color-danger);
  font-size: var(--font-size-sm);
  color: var(--color-danger);
}

.alert-enter-active,
.alert-leave-active {
  transition: opacity var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
}

.alert-enter-from,
.alert-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.field {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.field-label {
  color: var(--color-foreground);
}

.field-input {
  width: 100%;
  height: 44px;
  padding: 0 14px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  font-family: var(--font-sans);
  font-size: var(--font-size-base);
  color: var(--color-foreground);
  letter-spacing: 0.01em;
  transition: all var(--duration-fast) var(--ease-out);
  outline: none;
}

.field-input::placeholder {
  color: var(--color-subtle-foreground);
  opacity: 0.6;
}

.field-input:hover {
  border-color: var(--color-border-strong);
}

.field-input:focus {
  border-color: var(--color-accent);
  box-shadow: 0 0 0 3px var(--color-accent-soft);
}

.field-input.is-invalid {
  border-color: var(--color-danger);
  box-shadow: 0 0 0 3px rgba(176, 52, 52, 0.08);
}

.field-error {
  margin: 0;
  color: var(--color-danger);
  font-size: var(--font-size-xs);
  line-height: 1.5;
}

.password-wrapper {
  position: relative;
}

.password-wrapper .field-input {
  padding-right: 44px;
}

.password-toggle {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: var(--color-muted-foreground);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: color var(--duration-base) var(--ease-out),
    background var(--duration-base) var(--ease-out);
}

.password-toggle:hover {
  color: var(--color-accent);
  background: var(--color-accent-soft);
}

.submit-btn {
  margin-top: var(--space-3);
  height: 48px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: var(--color-accent);
  color: var(--color-accent-foreground);
  border: none;
  border-radius: var(--radius-md);
  font-family: var(--font-sans);
  font-size: var(--font-size-base);
  font-weight: 500;
  letter-spacing: 0.08em;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
  box-shadow: var(--shadow-sm);
}

.submit-btn-text {
  display: inline-block;
}

.submit-btn:hover:not(:disabled) {
  background: var(--color-accent-secondary);
  box-shadow: var(--shadow-accent);
  transform: translateY(-1px);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.submit-btn svg {
  transition: transform var(--duration-base) var(--ease-out);
}

.submit-btn:hover:not(:disabled) svg {
  transform: translateX(3px);
}

.form-footnote {
  margin-top: var(--space-8);
  padding-top: var(--space-5);
  border-top: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  font-size: var(--font-size-sm);
  line-height: var(--leading-relaxed);
}

/* ============ 响应式 ============ */
@media (max-width: 960px) {
  .login-frame {
    grid-template-columns: 1fr;
    gap: var(--space-12);
    max-width: 480px;
    padding: var(--space-8) var(--space-6);
  }

  .brand-pane {
    gap: var(--space-6);
  }

  .brand-title {
    font-size: clamp(32px, 8vw, 44px);
  }

  .brand-quote {
    display: none;
  }
}

@media (max-width: 560px) {
  .form-card {
    padding: var(--space-8) var(--space-6);
  }

  .form-title {
    font-size: 28px;
  }
}
</style>
