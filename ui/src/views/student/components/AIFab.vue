<script setup>
import { useRouter } from "vue-router";

const router = useRouter();

const handleClick = () => {
  router.push("/student/ai-chat");
};
</script>

<template>
  <div class="ai-fab" @click="handleClick">
    <div class="ai-fab-icon">AI</div>
    <div class="ai-fab-text">问答</div>
  </div>
</template>

<style scoped>
.ai-fab {
  position: fixed;
  right: 24px;
  bottom: 100px;
  z-index: 999;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2f7cf6, #5b8ff9);
  color: #fff;
  box-shadow: 0 8px 20px rgba(47, 124, 246, 0.45);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.15s ease;
  user-select: none;
}

.ai-fab:hover {
  transform: scale(1.05);
}

.ai-fab:active {
  transform: scale(0.95);
}

.ai-fab-icon {
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 1px;
  line-height: 1.1;
}

.ai-fab-text {
  font-size: 10px;
  margin-top: 1px;
  letter-spacing: 1px;
}
</style>
