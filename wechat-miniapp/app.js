App({
  globalData: {
    baseUrl: "http://localhost:8081/api",
    loginUser: null,
    token: ""
  },
  onLaunch() {
    const loginUser = wx.getStorageSync("loginUser") || null
    this.globalData.loginUser = loginUser
    this.globalData.token = this.resolveToken(loginUser)
  },
  resolveToken(loginUser) {
    if (!loginUser) return ""
    let realToken = loginUser.token || ""
    if (realToken && /[^\x00-\xff]/.test(realToken)) {
      realToken = loginUser.role || ""
    }
    return /^[\x00-\xff]*$/.test(realToken) ? realToken : ""
  },
  setLoginUser(loginUser) {
    this.globalData.loginUser = loginUser || null
    this.globalData.token = this.resolveToken(loginUser)
    wx.setStorageSync("loginUser", loginUser || "")
  }
})
