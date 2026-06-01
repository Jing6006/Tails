const app = getApp()
const { request } = require("../../../utils/request")

function isSuccess(result) {
  return result?.code === 1 || result?.code === 200
}

function makeMessageId(prefix) {
  return `${prefix}-${Date.now()}-${Math.floor(Math.random() * 1000)}`
}

const PRESETS = [
  "学习效率低怎么办？",
  "ai发展到底会不会影响it行业？",
  "爬虫技术是否合法？",
  "Java 学习有哪些建议？"
]

Page({
  data: {
    messages: [
      {
        id: "intro",
        role: "assistant",
        content: "你好，我是小T，可以解答你的学习问题，也是你的生活日常学习的伙伴，有什么不懂的都可以问我哦，快试试问我吧～",
        time: ""
      }
    ],
    input: "",
    sending: false,
    presets: PRESETS,
    scrollIntoView: ""
  },
  onShow() {
    if (!app.hasLoginSession || !app.hasLoginSession()) {
      if (!app.globalData.loginUser) {
        wx.reLaunch({ url: "/pages/login/index" })
      }
    }
  },
  handleInput(event) {
    this.setData({ input: event.detail.value || "" })
  },
  handlePreset(event) {
    const value = `${event.currentTarget.dataset.value || ""}`
    if (!value || this.data.sending) return
    this.setData({ input: value })
    this.handleSend()
  },
  scrollToBottom() {
    const last = this.data.messages[this.data.messages.length - 1]
    if (!last) return
    this.setData({ scrollIntoView: `msg-${last.id}` })
  },
  async handleSend() {
    const question = `${this.data.input || ""}`.trim()
    if (!question) {
      wx.showToast({ title: "请输入问题", icon: "none" })
      return
    }
    if (this.data.sending) return

    const userMsg = {
      id: makeMessageId("u"),
      role: "user",
      content: question,
      time: ""
    }
    const loadingMsg = {
      id: makeMessageId("a"),
      role: "assistant",
      content: "正在思考中...",
      time: "",
      loading: true
    }

    this.setData({
      messages: [...this.data.messages, userMsg, loadingMsg],
      input: "",
      sending: true
    })
    this.scrollToBottom()

    try {
      const result = await request({
        url: "/ai/ask",
        method: "POST",
        data: {
          question,
          clientType: "miniapp"
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "AI 回答失败")
      }
      const answer = typeof result.data === "string" ? result.data : (result.data?.answer || JSON.stringify(result.data || ""))
      const nextMessages = this.data.messages.map((item) => {
        if (item.id === loadingMsg.id) {
          return { ...item, content: answer, loading: false }
        }
        return item
      })
      this.setData({ messages: nextMessages })
    } catch (error) {
      const nextMessages = this.data.messages.map((item) => {
        if (item.id === loadingMsg.id) {
          return { ...item, content: error?.message || "AI 服务繁忙，请稍后再试", loading: false, error: true }
        }
        return item
      })
      this.setData({ messages: nextMessages })
    } finally {
      this.setData({ sending: false })
      this.scrollToBottom()
    }
  },
  handleClear() {
    this.setData({
      messages: [
        {
          id: "intro",
          role: "assistant",
          content: "你好，我是小T，可以解答你的学习问题，也是你的生活日常学习的伙伴，有什么不懂的都可以问我哦，快试试问我吧～",
          time: ""
        }
      ]
    })
  }
})
