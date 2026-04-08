const { request } = require("../../utils/request")

const app = getApp()

Page({
  data: {
    form: {
      username: "",
      password: ""
    },
    loading: false,
    errorMessage: ""
  },
  onShow() {
    if (app.hasLoginSession()) {
      wx.switchTab({
        url: "/pages/student/home/index"
      })
    }
  },
  handleInput(event) {
    const { field } = event.currentTarget.dataset
    this.setData({
      [`form.${field}`]: event.detail.value,
      errorMessage: ""
    })
  },
  async handleLogin() {
    const { username, password } = this.data.form
    if (!username.trim() || !password.trim()) {
      this.setData({ errorMessage: "请输入账号和密码" })
      return
    }
    this.setData({ loading: true, errorMessage: "" })
    try {
      const result = await request({
        url: "/login",
        method: "POST",
        data: {
          username: username.trim(),
          password: password.trim()
        }
      })
      if ((result?.code !== 1 && result?.code !== 200) || !result?.data) {
        this.setData({
          errorMessage: result?.msg || "登录失败，请稍后重试"
        })
        return
      }
      app.setLoginUser(result.data)
      if (!app.hasLoginSession()) {
        this.setData({
          errorMessage: "登录返回缺少有效凭证，请联系管理员"
        })
        return
      }
      wx.showToast({
        title: "登录成功",
        icon: "success"
      })
      wx.switchTab({
        url: "/pages/student/home/index"
      })
    } catch (error) {
      this.setData({
        errorMessage: error?.data?.msg || error?.errMsg || "登录失败，请检查网络或账号密码"
      })
    } finally {
      this.setData({ loading: false })
    }
  }
})
