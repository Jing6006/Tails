App({
  globalData: {
    baseUrl: "http://localhost:8081",
    loginUser: null,
    token: ""
  },
  onLaunch() {
    const loginUser = this.normalizeLoginUser(wx.getStorageSync("loginUser") || null)
    const token = this.resolveToken(loginUser)
    this.globalData.loginUser = token ? loginUser : null
    this.globalData.token = token
    if (token) {
      wx.setStorageSync("loginUser", loginUser)
    } else {
      wx.removeStorageSync("loginUser")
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
  hasLoginSession() {
    return !!(this.globalData.loginUser && this.globalData.token)
  },
  setLoginUser(loginUser) {
    const normalizedLoginUser = this.normalizeLoginUser(loginUser)
    const token = this.resolveToken(normalizedLoginUser)
    this.globalData.loginUser = token ? normalizedLoginUser : null
    this.globalData.token = token
    if (token) {
      wx.setStorageSync("loginUser", normalizedLoginUser)
    } else {
      wx.removeStorageSync("loginUser")
    }
  },
  clearLoginUser() {
    this.globalData.loginUser = null
    this.globalData.token = ""
    wx.removeStorageSync("loginUser")
  }
})
