App({
  globalData: {
    baseUrl: "http://localhost:8081",
    loginUser: null,
    token: ""
  },
  onLaunch() {
    const loginUser = this.normalizeLoginUser(wx.getStorageSync("loginUser") || null)
    this.globalData.loginUser = loginUser
    this.globalData.token = this.resolveToken(loginUser)
    if (loginUser) {
      wx.setStorageSync("loginUser", loginUser)
    }
  },
  normalizeLoginUser(loginUser) {
    if (!loginUser || typeof loginUser !== "object") return null
    if (loginUser.data && typeof loginUser.data === "object") {
      return loginUser.data
    }
    return loginUser
  },
  resolveToken(loginUser) {
    if (!loginUser) return ""
    const realToken = loginUser.token || loginUser.data?.token || ""
    return typeof realToken === "string" ? realToken.trim() : ""
  },
  setLoginUser(loginUser) {
    const normalizedLoginUser = this.normalizeLoginUser(loginUser)
    this.globalData.loginUser = normalizedLoginUser
    this.globalData.token = this.resolveToken(normalizedLoginUser)
    wx.setStorageSync("loginUser", normalizedLoginUser || "")
  },
  clearLoginUser() {
    this.globalData.loginUser = null
    this.globalData.token = ""
    wx.removeStorageSync("loginUser")
  }
})
