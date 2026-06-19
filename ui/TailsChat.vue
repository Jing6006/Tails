<template>
  <div class="chat-container">
    <header class="chat-header">Tails培训机构智能AI助手</header>
    <div class="chat-body">
      <div class="chat-sidebar">
        <van-button type="primary" @click="startNewConversation"
          >+开启新对话</van-button
        >
        <input type="text" placeholder="搜索历史记录..." />
        <div class="conversation-item">
          <van-icon name="chat-o" />你好 你叫什么<br />2025/12/30
        </div>
      </div>
      <div class="chat-main">
        <div class="message-list">
          <div class="message-item user-message">
            <van-image
              round
              fit="cover"
              src="https://placehold.co/40x40"
              alt="用户头像"
            />
            <div class="message-content">
              <p>你好 你叫什么</p>
              <span>16:25:26</span>
            </div>
          </div>
          <div class="message-item bot-message">
            <van-image
              round
              fit="cover"
              src="https://placehold.co/40x40"
              alt="AI助手头像"
            />
            <div class="message-content">
              <p>
                你好呀！我是小T～今天又离梦想更近一步了吗？😊
                我是你的智能学习伙伴，随时准备帮你解答问题、制定计划或者一起梳理知识点～有什么学习上的困惑，尽管告诉我吧！✨
              </p>
              <span>16:25:26</span>
            </div>
          </div>
        </div>
        <div class="input-area">
          <input
            type="text"
            placeholder="输入问题，Ctrl + Enter 快速发送..."
            v-model="message"
            @keyup.ctrl.enter="sendMessage"
          />
          <button @click="sendMessage">发送</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      message: "",
    };
  },
  methods: {
    startNewConversation() {
      // 新对话逻辑
    },
    sendMessage() {
      // 发送消息逻辑
    },
  },
};
</script>

<style scoped>
.chat-container {
  display: flex;
  height: 100%;
}

.chat-header {
  background-color: #f8f9fa;
  padding: 10px;
  font-size: 18px;
  border-bottom: 1px solid #e9ecef;
}

.chat-body {
  display: flex;
  flex-direction: row;
  height: calc(100% - 40px);
}

.chat-sidebar {
  width: 250px;
  background-color: #f8f9fa;
  padding: 10px;
  border-right: 1px solid #e9ecef;
}

.conversation-item {
  margin-top: 10px;
  padding: 10px;
  background-color: #fff;
  border-radius: 5px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.message-item {
  display: flex;
  margin-bottom: 10px;
}

.user-message .message-content {
  background-color: #0d6efd;
  color: #fff;
  padding: 10px;
  border-radius: 10px;
  margin-left: 10px;
}

.bot-message .message-content {
  background-color: #f8f9fa;
  color: #333;
  padding: 10px;
  border-radius: 10px;
  margin-left: 10px;
}

.input-area {
  display: flex;
  padding: 10px;
  border-top: 1px solid #e9ecef;
}

.input-area input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  margin-right: 10px;
}

.input-area button {
  padding: 10px 20px;
  background-color: #0d6efd;
  color: #fff;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
</style>
