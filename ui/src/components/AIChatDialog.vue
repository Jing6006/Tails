<script setup>
import { ref, computed, watch, nextTick } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Plus,
  Search,
  Service,
  User,
  MagicStick,
  Loading,
  Pointer,
} from "@element-plus/icons-vue";
import * as reportApi from "@/api/report";

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue"]);

const router = useRouter();

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit("update:modelValue", val),
});

const aiQuestion = ref("");
const isAsking = ref(false);
const thinkingText = ref("正在思考中");
const chatScrollbar = ref(null);

const activeSessionId = ref(null);
const sessions = ref([]);
const searchQuery = ref("");

const loadSessions = () => {
  const saved = localStorage.getItem("tails_ai_sessions");
  if (saved) {
    sessions.value = JSON.parse(saved);
    if (sessions.value.length > 0) {
      activeSessionId.value = sessions.value[0].id;
    }
  } else {
    createNewSession();
  }
};

const saveSessions = () => {
  localStorage.setItem("tails_ai_sessions", JSON.stringify(sessions.value));
};

const createNewSession = () => {
  const newSession = {
    id: Date.now(),
    title:
      "新对话 " +
      new Date().toLocaleString([], { hour: "2-digit", minute: "2-digit" }),
    messages: [],
    createTime: new Date().toISOString(),
  };
  sessions.value.unshift(newSession);
  activeSessionId.value = newSession.id;
  saveSessions();
};

const switchSession = (id) => {
  activeSessionId.value = id;
};

const deleteSession = (id) => {
  const index = sessions.value.findIndex((s) => s.id === id);
  if (index !== -1) {
    sessions.value.splice(index, 1);
    if (activeSessionId.value === id) {
      activeSessionId.value =
        sessions.value.length > 0 ? sessions.value[0].id : null;
      if (!activeSessionId.value) createNewSession();
    }
    saveSessions();
  }
};

const filteredSessions = computed(() => {
  if (!searchQuery.value) return sessions.value;
  return sessions.value.filter(
    (s) =>
      s.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      s.messages.some((m) =>
        m.content.toLowerCase().includes(searchQuery.value.toLowerCase())
      )
  );
});

const currentSession = computed(
  () =>
    sessions.value.find((s) => s.id === activeSessionId.value) || {
      messages: [],
    }
);

const scrollToBottom = () => {
  setTimeout(() => {
    if (chatScrollbar.value) {
      const wrap = chatScrollbar.value.$el.querySelector(".el-scrollbar__wrap");
      if (wrap) wrap.scrollTop = wrap.scrollHeight;
    }
  }, 50);
};

const typeResponse = async (fullText, targetMsg) => {
  targetMsg.content = "";
  const speed = fullText.length > 500 ? 5 : fullText.length > 200 ? 10 : 25;
  const words = fullText.split("");
  for (let i = 0; i < words.length; i++) {
    targetMsg.content += words[i];
    if (i % 5 === 0) scrollToBottom();
    await new Promise((resolve) => setTimeout(resolve, speed));
  }
  scrollToBottom();
};

const handleAIIntent = (question, answer, msg) => {
  const actions = [];
  const qText = question.toLowerCase();
  const aText = answer.toLowerCase();
  const combinedText = qText + " " + aText;

  const searchKeywords = qText.match(
    /(?:搜|查|找|搜索|查询)(?:一下|名为|叫|姓)?\s*(\S+)/
  );
  if (searchKeywords) {
    const keyword = searchKeywords[1].replace(/[的|员工|学生|学员|班级]/g, "");
    let targetPath = "";
    let targetName = "";

    if (
      qText.includes("员工") ||
      qText.includes("老师") ||
      aText.includes("goto_emp")
    ) {
      targetPath = "/emp";
      targetName = "员工";
    } else if (
      qText.includes("学生") ||
      qText.includes("学员") ||
      aText.includes("goto_stu")
    ) {
      targetPath = "/stu";
      targetName = "学员";
    } else if (qText.includes("班级") || aText.includes("goto_clazz")) {
      targetPath = "/clazz";
      targetName = "班级";
    }

    if (targetPath && keyword) {
      actions.push({
        label: `在${targetName}管理中搜索: "${keyword}"`,
        icon: Search,
        type: "warning",
        handler: () => {
          router.push({ path: targetPath, query: { name: keyword } });
          ElMessage.success(`正在跳转并检索: ${keyword}`);
          visible.value = false;
        },
      });
    }
  }

  if (actions.length === 0) {
    const routes = [
      {
        keywords: ["班级", "教室", "课程"],
        path: "/clazz",
        label: "跳转至班级管理",
      },
      {
        keywords: ["员工", "老师", "入职"],
        path: "/emp",
        label: "跳转至员工管理",
      },
      {
        keywords: ["学员", "学生", "成绩"],
        path: "/stu",
        label: "跳转至学员管理",
      },
      {
        keywords: ["考勤", "打卡", "请假"],
        path: "/attendance",
        label: "跳转至考勤管理",
      },
      {
        keywords: ["日志", "操作记录", "安全"],
        path: "/log",
        label: "查看系统操作日志",
      },
      { keywords: ["部门", "组织"], path: "/dept", label: "管理部门架构" },
    ];

    routes.forEach((route) => {
      if (route.keywords.some((k) => combinedText.includes(k))) {
        actions.push({
          label: route.label,
          icon: Pointer,
          type: "primary",
          handler: () => {
            router.push(route.path);
            visible.value = false;
          },
        });
      }
    });
  }

  msg.actions = actions;
};

const askAI = async () => {
  if (!aiQuestion.value.trim() || isAsking.value) return;

  const question = aiQuestion.value;
  aiQuestion.value = "";

  const userMsg = {
    id: Date.now(),
    role: "user",
    content: question,
    time: new Date().toLocaleTimeString(),
  };
  currentSession.value.messages.push(userMsg);
  scrollToBottom();

  const isRefreshIntent =
    question.includes("刷新") || question.includes("同步");

  if (currentSession.value.messages.length === 1) {
    currentSession.value.title =
      question.substring(0, 15) + (question.length > 15 ? "..." : "");
  }

  isAsking.value = true;
  const assistantMsgIndex = currentSession.value.messages.length;
  const initialAssistantMsg = {
    id: Date.now() + 1,
    role: "assistant",
    content: isRefreshIntent ? "收到，正在为您准备同步指令..." : "",
    time: new Date().toLocaleTimeString(),
    loading: true,
    actions: [],
  };
  currentSession.value.messages.push(initialAssistantMsg);

  const thinkingMsgs = [
    "正在分析数据...",
    "正在组织语言...",
    "正在生成建议...",
    "即将完成...",
  ];
  let msgIdx = 0;
  const thinkingTimer = setInterval(() => {
    thinkingText.value = thinkingMsgs[msgIdx % thinkingMsgs.length];
    msgIdx++;
  }, 2000);

  try {
    const res = await reportApi.askAIApi(question);
    clearInterval(thinkingTimer);

    const session = sessions.value.find((s) => s.id === activeSessionId.value);
    if (!session) throw new Error("会话不存在");

    const updatedMsg = {
      ...session.messages[assistantMsgIndex],
      loading: false,
    };
    session.messages.splice(assistantMsgIndex, 1, updatedMsg);

    if (res && res.code === 1) {
      isAsking.value = false;
      await typeResponse(
        res.data || "未收到有效回复",
        session.messages[assistantMsgIndex]
      );
      handleAIIntent(
        question,
        res.data || "",
        session.messages[assistantMsgIndex]
      );
    } else {
      isAsking.value = false;
      updatedMsg.content =
        "抱歉，服务暂时出现异常：" + (res?.msg || "未知错误");
      session.messages.splice(assistantMsgIndex, 1, updatedMsg);
    }
  } catch (error) {
    clearInterval(thinkingTimer);
    isAsking.value = false;

    const session = sessions.value.find((s) => s.id === activeSessionId.value);
    if (session && session.messages[assistantMsgIndex]) {
      let errorText = "网络连接失败，请检查您的网络设置后重试。";
      if (error.code === "ECONNABORTED" || error.message?.includes("timeout")) {
        errorText = "请求超时，AI 响应时间过长，请稍后重试。";
      } else if (error.response) {
        errorText = `服务异常(${error.response.status})：${
          error.response.data?.msg || "未知错误"
        }`;
      } else if (error.message) {
        errorText = `请求失败：${error.message}`;
      }
      const errorMsg = {
        ...session.messages[assistantMsgIndex],
        loading: false,
        content: errorText,
      };
      session.messages.splice(assistantMsgIndex, 1, errorMsg);
    }
  } finally {
    saveSessions();
  }
};

const deleteMessage = (index) => {
  currentSession.value.messages.splice(index, 1);
  saveSessions();
};

const copyMessage = (content) => {
  navigator.clipboard.writeText(content).then(() => {
    ElMessage.success("已复制到剪贴板");
  });
};

watch(visible, (val) => {
  if (val && sessions.value.length === 0) {
    loadSessions();
  } else if (val) {
    nextTick(() => scrollToBottom());
  }
});
</script>

<template>
  <el-dialog
    v-model="visible"
    title="Tails 智能 AI 助手"
    width="900px"
    top="10vh"
    class="tails-ai-dialog fixed-size-dialog"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="tails-ai-wrapper">
      <aside class="tails-ai-sidebar">
        <div class="ai-sidebar-header">
          <el-button class="new-chat-btn" @click="createNewSession">
            <el-icon><Plus /></el-icon>
            <span>开启新对话</span>
          </el-button>
          <el-input
            v-model="searchQuery"
            placeholder="搜索历史…"
            :prefix-icon="Search"
            clearable
            class="history-search"
          />
        </div>
        <el-scrollbar class="history-list-wrapper">
          <div
            v-for="session in filteredSessions"
            :key="session.id"
            :class="[
              'history-item',
              { active: activeSessionId === session.id },
            ]"
            @click="switchSession(session.id)"
          >
            <div class="hist-info">
              <div class="hist-title">{{ session.title }}</div>
              <div class="hist-time">
                {{ new Date(session.id).toLocaleDateString() }}
              </div>
            </div>
            <span class="hist-delete" @click.stop="deleteSession(session.id)"
              >删除</span
            >
          </div>
        </el-scrollbar>
      </aside>

      <main class="tails-ai-main">
        <div class="chat-header">
          <div class="active-session-title">
            <span class="title-text">{{ currentSession.title }}</span>
            <el-tag size="small" class="msg-count">
              {{ currentSession.messages.length }} 条消息
            </el-tag>
          </div>
        </div>

        <el-scrollbar ref="chatScrollbar" class="chat-content">
          <div class="message-list" role="log" aria-live="polite">
            <div v-if="currentSession.messages.length === 0" class="chat-empty">
              <div class="empty-animation">
                <div class="circle-glow"></div>
                <el-icon class="magic-icon"><MagicStick /></el-icon>
              </div>
              <h3>您好，我是 Tails 智能助手</h3>
              <p>
                基于 DeepSeek 模型，我可以帮您分析数据、起草通知或解答管理难题。
              </p>
              <div class="suggestion-group">
                <div class="suggestion-label">您可以试着问我：</div>
                <div class="suggestion-chips">
                  <button
                    class="chip-btn"
                    @click="aiQuestion = '如何提高学员出勤率？'"
                  >
                    "如何提高学员出勤率？"
                  </button>
                  <button
                    class="chip-btn"
                    @click="aiQuestion = '帮我分析当前班级分布'"
                  >
                    "帮我分析当前班级分布"
                  </button>
                  <button
                    class="chip-btn"
                    @click="aiQuestion = '生成一份新员工入职通知模板'"
                  >
                    "入职通知模板"
                  </button>
                </div>
              </div>
            </div>

            <div
              v-for="(msg, index) in currentSession.messages"
              :key="msg.id || index"
              :class="['message-item', msg.role]"
            >
              <div class="message-avatar">
                <el-icon v-if="msg.role === 'assistant'" :size="20">
                  <Service />
                </el-icon>
                <el-icon v-else :size="20"><User /></el-icon>
              </div>
              <div class="message-bubble-wrapper">
                <div class="message-bubble">
                  <div v-if="msg.loading" class="typing-indicator">
                    <div class="dots">
                      <span></span><span></span><span></span>
                    </div>
                    <span class="thinking-text">{{ thinkingText }}</span>
                  </div>
                  <div
                    v-else
                    class="message-text"
                    v-html="(msg.content || '').replace(/\n/g, '<br>')"
                  ></div>

                  <div
                    v-if="msg.actions && msg.actions.length > 0"
                    class="message-action-bar"
                  >
                    <div class="action-hint">
                      检测到相关指令，您可以点击执行
                    </div>
                    <div class="action-buttons">
                      <el-button
                        v-for="(action, aIdx) in msg.actions"
                        :key="aIdx"
                        size="small"
                        :icon="action.icon"
                        @click="action.handler"
                        >{{ action.label }}</el-button
                      >
                    </div>
                  </div>
                </div>
                <div class="message-footer">
                  <span class="message-time">{{ msg.time }}</span>
                  <div class="message-actions" v-if="!msg.loading">
                    <span class="action-link" @click="copyMessage(msg.content)"
                      >复制</span
                    >
                    <span class="action-link" @click="deleteMessage(index)"
                      >删除</span
                    >
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-scrollbar>

        <div class="chat-input-wrapper">
          <div class="input-container-outer">
            <div class="input-container">
              <el-input
                v-model="aiQuestion"
                placeholder="输入问题，Ctrl + Enter 快速发送…"
                type="textarea"
                :autosize="{ minRows: 1, maxRows: 6 }"
                resize="none"
                class="main-chat-input"
                @keyup.enter.ctrl="askAI"
              />
              <div class="input-footer">
                <div class="input-hints">Ctrl + Enter 发送</div>
                <div v-if="isAsking" class="status-typing">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  AI 思考中
                </div>
                <el-button
                  class="send-btn"
                  :loading="isAsking"
                  :disabled="!aiQuestion.trim()"
                  @click="askAI"
                  >发送</el-button
                >
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </el-dialog>
</template>

<style scoped>
.tails-ai-dialog :deep(.el-dialog) {
  height: 82vh;
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  box-shadow: var(--shadow-lg);
}

.tails-ai-dialog :deep(.el-dialog__header) {
  padding: var(--space-5) var(--space-6);
  margin-right: 0;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-card);
}

.tails-ai-dialog :deep(.el-dialog__title) {
  font-family: var(--font-serif);
  font-size: var(--font-size-xl);
  font-weight: 500;
  letter-spacing: -0.01em;
  color: var(--color-foreground);
}

.tails-ai-dialog :deep(.el-dialog__body) {
  flex: 1;
  padding: 0;
  overflow: hidden;
}

:deep(.fixed-size-dialog) {
  min-height: 600px !important;
  max-height: 82vh !important;
}

:deep(.fixed-size-dialog .el-dialog__body) {
  display: flex !important;
  flex-direction: column !important;
  height: auto !important;
  min-height: 500px !important;
}

.tails-ai-wrapper {
  display: flex;
  background: var(--color-background);
  flex: 1;
  overflow: hidden;
  min-height: 500px;
  max-height: calc(82vh - 80px);
}

/* ===== 侧栏 ===== */
.tails-ai-sidebar {
  width: 260px;
  background: var(--color-card);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
}

.ai-sidebar-header {
  padding: var(--space-5) var(--space-4);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  border-bottom: 1px solid var(--color-border);
}

.new-chat-btn {
  width: 100% !important;
  height: 40px !important;
  border-radius: var(--radius-md) !important;
  background: var(--color-foreground) !important;
  border: 1px solid var(--color-foreground) !important;
  color: var(--color-card) !important;
  font-family: var(--font-sans) !important;
  font-size: 13px !important;
  font-weight: 500 !important;
  letter-spacing: 0.05em !important;
  transition: all var(--duration-base) var(--ease-out) !important;
  box-shadow: none !important;
}

.new-chat-btn:hover {
  background: var(--color-accent) !important;
  border-color: var(--color-accent) !important;
  color: var(--color-accent-foreground) !important;
  transform: translateY(-1px) !important;
  box-shadow: var(--shadow-sm) !important;
}

.new-chat-btn :deep(.el-icon) {
  color: inherit !important;
}

.history-search :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  background: var(--color-muted);
  box-shadow: none !important;
  border: 1px solid var(--color-border);
  transition: all var(--duration-base) var(--ease-out);
}

.history-search :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-accent);
  background: var(--color-card);
}

.history-list-wrapper {
  flex: 1;
}

.history-item {
  padding: var(--space-3) var(--space-4);
  margin: 2px var(--space-3);
  border-radius: var(--radius-sm);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: var(--space-3);
  transition: background var(--duration-base) var(--ease-out);
  position: relative;
}

.history-item:hover {
  background: var(--color-muted);
}

.history-item.active {
  background: var(--color-accent-soft);
}

.history-item.active::before {
  content: "";
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 2px;
  height: 60%;
  background: var(--color-accent);
  border-radius: 0 2px 2px 0;
}

.hist-info {
  flex: 1;
  min-width: 0;
}

.hist-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-foreground);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}

.hist-time {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.05em;
  color: var(--color-muted-foreground);
  margin-top: 3px;
}

.hist-delete {
  opacity: 0;
  font-size: 11px;
  color: var(--color-danger);
  padding: 2px 6px;
  border-radius: var(--radius-sm);
  transition: all var(--duration-base) var(--ease-out);
  cursor: pointer;
}

.history-item:hover .hist-delete {
  opacity: 1;
}

/* ===== 主聊天区 ===== */
.tails-ai-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--color-background);
  min-width: 0;
  overflow: hidden;
}

.chat-header {
  height: 60px;
  padding: 0 var(--space-6);
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-card);
}

.active-session-title {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  min-width: 0;
}

.title-text {
  font-family: var(--font-serif);
  font-weight: 500;
  color: var(--color-foreground);
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  letter-spacing: -0.01em;
}

.msg-count {
  font-family: var(--font-mono) !important;
  font-size: 10px !important;
  padding: 2px 8px !important;
  border-radius: var(--radius-sm) !important;
  background: var(--color-accent-soft) !important;
  color: var(--color-accent) !important;
  border: none !important;
  letter-spacing: 0.05em;
}

.chat-content {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.message-list {
  padding: var(--space-8) var(--space-6);
  max-width: 780px;
  margin: 0 auto;
}

.message-item {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-6);
  animation: msgIn 0.3s var(--ease-out);
}

.message-item.user {
  flex-direction: row-reverse;
}

@keyframes msgIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  display: flex !important;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.assistant .message-avatar {
  background: var(--color-foreground);
  color: var(--color-card);
}

.user .message-avatar {
  background: var(--color-accent-soft);
  color: var(--color-accent);
  border: 1px solid var(--color-border);
}

.message-bubble-wrapper {
  max-width: 85%;
  display: flex;
  flex-direction: column;
}

.user .message-bubble-wrapper {
  align-items: flex-end;
}

.message-bubble {
  padding: var(--space-3) var(--space-4);
  border-radius: var(--radius-md);
  font-size: 14px;
  line-height: var(--leading-relaxed);
  word-wrap: break-word;
}

.assistant .message-bubble {
  background: var(--color-card);
  color: var(--color-foreground);
  border: 1px solid var(--color-border);
  border-top-left-radius: 4px;
}

.user .message-bubble {
  background: var(--color-foreground);
  color: var(--color-card);
  border-top-right-radius: 4px;
}

.user .message-text {
  color: var(--color-card);
}

.message-text {
  word-break: break-word;
  white-space: pre-wrap;
}

.message-action-bar {
  margin-top: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: var(--color-accent-soft);
  border-radius: var(--radius-md);
  border: 1px dashed var(--color-accent);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.action-hint {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--color-accent);
  font-weight: 500;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}

.message-footer {
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: var(--space-3);
  font-size: 11px;
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
  letter-spacing: 0.05em;
}

.user .message-footer {
  flex-direction: row-reverse;
}

.message-actions {
  display: flex;
  gap: var(--space-2);
  opacity: 0;
  transition: opacity var(--duration-base) var(--ease-out);
}

.message-item:hover .message-actions {
  opacity: 1;
}

.action-link {
  cursor: pointer;
  color: var(--color-muted-foreground);
  transition: color var(--duration-base) var(--ease-out);
}

.action-link:hover {
  color: var(--color-accent);
}

/* ===== 输入区 ===== */
.chat-input-wrapper {
  padding: var(--space-5) var(--space-6) var(--space-6);
  background: var(--color-card);
  border-top: 1px solid var(--color-border);
  flex-shrink: 0;
}

.input-container-outer {
  max-width: 780px;
  margin: 0 auto;
}

.input-container {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 4px;
  transition: all var(--duration-base) var(--ease-out);
}

.input-container:focus-within {
  border-color: var(--color-accent);
  box-shadow: 0 0 0 3px var(--color-accent-soft);
}

.main-chat-input :deep(.el-textarea__inner) {
  border: none !important;
  box-shadow: none !important;
  padding: var(--space-3) var(--space-4) !important;
  font-size: 14px !important;
  font-family: var(--font-sans) !important;
  color: var(--color-foreground) !important;
  background: transparent !important;
  min-height: 44px !important;
  resize: none !important;
}

.main-chat-input :deep(.el-textarea__inner)::placeholder {
  color: var(--color-subtle-foreground) !important;
}

.input-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px var(--space-3) 0;
  margin-top: 4px;
  border-top: 1px solid var(--color-border);
}

.input-hints {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--color-muted-foreground);
}

.status-typing {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.05em;
  color: var(--color-accent);
  display: flex;
  align-items: center;
  gap: 6px;
}

.send-btn {
  height: 32px !important;
  padding: 0 var(--space-4) !important;
  border-radius: var(--radius-sm) !important;
  font-family: var(--font-sans) !important;
  font-weight: 500 !important;
  font-size: 12px !important;
  letter-spacing: 0.1em !important;
  background: var(--color-accent) !important;
  border: none !important;
  color: var(--color-accent-foreground) !important;
  transition: all var(--duration-base) var(--ease-out) !important;
}

.send-btn:hover:not(:disabled) {
  background: var(--color-accent-secondary) !important;
  transform: translateY(-1px);
  box-shadow: var(--shadow-accent) !important;
}

.send-btn:disabled {
  background: var(--color-border-strong) !important;
  cursor: not-allowed;
}

/* ===== 思考指示器 ===== */
.typing-indicator {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: 2px 0;
}

.dots {
  display: flex;
  gap: 4px;
}

.dots span {
  width: 5px;
  height: 5px;
  background: var(--color-accent);
  border-radius: 50%;
  animation: dotPulse 1.4s infinite;
  opacity: 0.4;
}

.dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes dotPulse {
  0%,
  100% {
    transform: scale(1);
    opacity: 0.4;
  }
  50% {
    transform: scale(1.3);
    opacity: 1;
  }
}

.thinking-text {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.05em;
  color: var(--color-muted-foreground);
  font-style: italic;
}

/* ===== 空状态 ===== */
.chat-empty {
  text-align: center;
  padding: var(--space-16) var(--space-5);
}

.empty-animation {
  position: relative;
  width: 64px;
  height: 64px;
  margin: 0 auto var(--space-6);
  display: flex;
  align-items: center;
  justify-content: center;
}

.circle-glow {
  position: absolute;
  width: 100%;
  height: 100%;
  background: radial-gradient(
    circle,
    var(--color-accent-soft) 0%,
    transparent 70%
  );
  border-radius: 50%;
  animation: glow 3s ease-in-out infinite;
}

.magic-icon {
  font-size: 32px;
  color: var(--color-accent);
  z-index: 1;
}

@keyframes glow {
  0%,
  100% {
    transform: scale(0.85);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.15);
    opacity: 0.85;
  }
}

.chat-empty h3 {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 400;
  color: var(--color-foreground);
  margin-bottom: var(--space-3);
  letter-spacing: -0.02em;
}

.chat-empty p {
  color: var(--color-muted-foreground);
  font-size: 14px;
  max-width: 420px;
  margin: 0 auto var(--space-6);
  line-height: var(--leading-relaxed);
}

.suggestion-group {
  margin-top: var(--space-8);
  background: var(--color-card);
  padding: var(--space-5) var(--space-6);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.suggestion-label {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.15em;
  text-transform: uppercase;
  color: var(--color-muted-foreground);
  margin-bottom: var(--space-3);
  text-align: center;
}

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: var(--space-2);
}

.chip-btn {
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
  background: var(--color-card);
  color: var(--color-foreground);
  font-size: 12px;
  font-family: var(--font-sans);
  font-weight: 500;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.chip-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
  background: var(--color-accent-soft);
}

@media (max-width: 768px) {
  .tails-ai-sidebar {
    display: none;
  }
  .message-list {
    padding: var(--space-4);
  }
  .chat-input-wrapper {
    padding: var(--space-3);
  }
}
</style>
