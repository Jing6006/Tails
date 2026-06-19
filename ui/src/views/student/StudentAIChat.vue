<script setup>
import { nextTick, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  ArrowLeft,
  ChatLineRound,
  Delete,
  Promotion,
} from "@element-plus/icons-vue";
import { aiAskApi } from "@/api/studentMobile";

const router = useRouter();

const PRESETS = [
  "学习效率低怎么办？",
  "AI 发展会不会影响 IT 行业？",
  "Agent开发到底是什么？",
  "Java 学习有哪些建议？",
];

const INTRO =
  "你好，我是小T，可以解答你的学习问题，也是你日常学习生活的伙伴，有什么不懂的都可以问我哦～";

const messages = ref([{ id: "intro", role: "assistant", content: INTRO }]);
const input = ref("");
const sending = ref(false);
const scrollEl = ref(null);

const makeId = (prefix) =>
  `${prefix}-${Date.now()}-${Math.floor(Math.random() * 1000)}`;

const scrollToBottom = async () => {
  await nextTick();
  if (scrollEl.value) {
    scrollEl.value.scrollTop = scrollEl.value.scrollHeight + 200;
  }
};

const handleSend = async () => {
  const question = `${input.value || ""}`.trim();
  if (!question) {
    ElMessage.warning("请输入问题");
    return;
  }
  if (sending.value) return;

  const userMsg = { id: makeId("u"), role: "user", content: question };
  const loadingMsg = {
    id: makeId("a"),
    role: "assistant",
    content: "正在思考中...",
    loading: true,
  };
  messages.value = [...messages.value, userMsg, loadingMsg];
  input.value = "";
  sending.value = true;
  await scrollToBottom();

  try {
    const result = await aiAskApi(question);
    if (result?.code !== 1 && result?.code !== 200) {
      throw new Error(result?.msg || "AI 回答失败");
    }
    const answer =
      typeof result.data === "string"
        ? result.data
        : result.data?.answer || JSON.stringify(result.data || "");
    messages.value = messages.value.map((item) =>
      item.id === loadingMsg.id
        ? { ...item, content: answer, loading: false }
        : item
    );
  } catch (error) {
    messages.value = messages.value.map((item) =>
      item.id === loadingMsg.id
        ? {
            ...item,
            content: error?.message || "AI 服务繁忙，请稍后再试",
            loading: false,
            error: true,
          }
        : item
    );
  } finally {
    sending.value = false;
    await scrollToBottom();
  }
};

const handlePreset = (text) => {
  if (sending.value) return;
  input.value = text;
  handleSend();
};

const handleClear = () => {
  messages.value = [{ id: "intro", role: "assistant", content: INTRO }];
};

const handleBack = () => {
  if (window.history.length > 1) {
    router.back();
  } else {
    router.push("/student/mobile");
  }
};

onMounted(() => {
  scrollToBottom();
});
</script>

<template>
  <div class="ai-chat-page">
    <header class="ai-header">
      <el-button text class="back-btn" @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <div class="ai-header-title">
        <el-icon><ChatLineRound /></el-icon>
        <span>AI 智能问答</span>
      </div>
      <el-button text class="clear-btn" @click="handleClear">
        <el-icon><Delete /></el-icon>
        清空
      </el-button>
    </header>

    <div class="ai-body" ref="scrollEl">
      <div class="ai-hero">
        <div class="ai-avatar">小T</div>
        <div class="ai-hero-meta">
          <div class="ai-hero-title">智能学习伙伴</div>
          <div class="ai-hero-desc">基于 DeepSeek，问什么都可以</div>
        </div>
      </div>

      <div class="ai-presets">
        <div class="ai-presets-label">试试问我：</div>
        <div class="ai-preset-list">
          <span
            v-for="preset in PRESETS"
            :key="preset"
            class="ai-preset-chip"
            @click="handlePreset(preset)"
          >
            {{ preset }}
          </span>
        </div>
      </div>

      <div class="ai-messages">
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="ai-message"
          :class="msg.role"
        >
          <div
            class="ai-bubble"
            :class="{ error: msg.error, loading: msg.loading }"
          >
            {{ msg.content }}
          </div>
        </div>
      </div>
    </div>

    <footer class="ai-compose">
      <el-input
        v-model="input"
        placeholder="请输入问题..."
        class="ai-input"
        :disabled="sending"
        @keyup.enter="handleSend"
      />
      <el-button
        type="primary"
        :loading="sending"
        :icon="Promotion"
        @click="handleSend"
      >
        {{ sending ? "发送中" : "发送" }}
      </el-button>
    </footer>
  </div>
</template>

<style scoped>
.ai-chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f0f2f5;
}

.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 32px;
  background: linear-gradient(135deg, #2f7cf6, #5b8ff9);
  color: #fff;
  box-shadow: 0 2px 8px rgba(47, 124, 246, 0.2);
}

.ai-header :deep(.back-btn),
.ai-header :deep(.clear-btn) {
  color: #fff;
}

.ai-header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.ai-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px max(24px, calc(50% - 540px));
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ai-hero {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, #2f7cf6, #5b8ff9);
  color: #fff;
  border-radius: 16px;
  padding: 20px 24px;
}

.ai-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
}

.ai-hero-title {
  font-size: 18px;
  font-weight: 600;
}

.ai-hero-desc {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}

.ai-presets {
  background: #fff;
  border-radius: 16px;
  padding: 16px 20px;
}

.ai-presets-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}

.ai-preset-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.ai-preset-chip {
  padding: 8px 16px;
  background: #f0f5ff;
  color: #2f7cf6;
  border-radius: 999px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.ai-preset-chip:hover {
  background: #2f7cf6;
  color: #fff;
}

.ai-messages {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-message {
  display: flex;
}

.ai-message.user {
  justify-content: flex-end;
}

.ai-bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
}

.ai-message.assistant .ai-bubble {
  background: #fff;
  color: #303133;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(36, 64, 120, 0.05);
}

.ai-message.user .ai-bubble {
  background: #2f7cf6;
  color: #fff;
  border-top-right-radius: 4px;
}

.ai-bubble.loading {
  color: #909399;
  font-style: italic;
}

.ai-bubble.error {
  background: #fff1f0;
  color: #cf1322;
}

.ai-compose {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px max(24px, calc(50% - 540px));
  background: #fff;
  border-top: 1px solid #ebeef5;
}

.ai-input {
  flex: 1;
}

.ai-input :deep(.el-input__wrapper) {
  padding: 6px 14px;
}

@media (max-width: 768px) {
  .ai-header {
    padding: 12px 16px;
  }

  .ai-body {
    padding: 16px;
  }

  .ai-compose {
    padding: 12px 16px;
  }

  .ai-bubble {
    max-width: 80%;
  }
}
</style>
