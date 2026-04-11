const { request } = require("../../../utils/request")

const app = getApp()

function formatMonth(date = new Date()) {
  return `${date.getFullYear()}-${`${date.getMonth() + 1}`.padStart(2, "0")}`
}

function formatLeaveTime(start, end) {
  const startText = `${start || ""}`.replace("T", " ").slice(5, 16)
  const endText = `${end || ""}`.replace("T", " ").slice(5, 16)
  if (!startText || !endText) return "时间不详"
  return `${startText} 至 ${endText}`
}

function normalizeLeaveRecords(list) {
  return (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id || index}`,
    status: Number(item.status ?? 0),
    statusText: Number(item.status ?? 0) === 1 ? "已批准" : (Number(item.status ?? 0) === 2 ? "已驳回" : "待审批"),
    reason: item.reason || "未填写原因",
    periodText: formatLeaveTime(item.startTime, item.endTime)
  }))
}

function normalizePerformanceLogs(list) {
  return (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id || index}`,
    score: Number(item.score || 0),
    reason: item.reason || "无原因",
    createTime: `${item.createTime || ""}`.replace("T", " ").slice(0, 16)
  }))
}

function normalizeMonthlyStats(list) {
  return (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.date || index}`,
    date: item.date || "--",
    checkIn: item.checkIn || "--:--",
    checkOut: item.checkOut || "--:--",
    status: item.status || "--"
  }))
}

Page({
  data: {
    userInfo: null,
    displayName: "未登录",
    roleName: "学生",
    avatarText: "学",
    infoItems: [],
    className: "",
    workStartTime: "09:00",
    workEndTime: "18:00",
    checkCount: 0,
    absentCount: 0,
    monthlyStats: [],
    leaveRecords: [],
    performanceLogs: [],
    performanceScore: 100,
    monthlyStatsCollapsed: true,
    leaveRecordsCollapsed: true,
    logoutLoading: false
  },
  onShow() {
    if (!this.ensureLogin()) return
    const loginUser = app.globalData.loginUser
    const displayName = loginUser.name || loginUser.username || "未登录"
    this.setData({
      userInfo: loginUser,
      displayName,
      roleName: loginUser.roleType || loginUser.role || "学生",
      avatarText: displayName.slice(0, 1),
      infoItems: this.buildInfoItems(loginUser),
      className: loginUser.clazzName || ""
    })
    this.loadProfileData()
  },
  ensureLogin() {
    if (app.globalData.loginUser) return true
    wx.reLaunch({
      url: "/pages/login/index"
    })
    return false
  },
  buildInfoItems(loginUser) {
    const items = [
      { label: "账号", value: loginUser.username || "--" },
      { label: "姓名", value: loginUser.name || "--" },
      { label: "角色", value: loginUser.roleType || loginUser.role || "--" }
    ]
    if (loginUser.clazzName || loginUser.clazzId) {
      items.push({ label: "班级", value: loginUser.clazzName || `班级ID ${loginUser.clazzId}` })
    }
    if (loginUser.phone) {
      items.push({ label: "手机号", value: loginUser.phone })
    }
    return items
  },
  async loadProfileData() {
    try {
      await Promise.all([
        this.loadStudentProfile(),
        this.loadAttendanceConfig(),
        this.loadAttendanceStats(),
        this.loadLeaveRecords(),
        this.loadPerformanceLogs()
      ])
    } finally {
      wx.stopPullDownRefresh()
    }
  },
  async loadStudentProfile() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: `/students/${studentId}`,
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      const student = result.data || {}
      const mergedUser = {
        ...(this.data.userInfo || {}),
        ...student
      }
      this.setData({
        userInfo: mergedUser,
        className: student.clazzName || this.data.className,
        infoItems: this.buildInfoItems(mergedUser),
        performanceScore: Math.max(0, 100 - Number(student.violationScore || 0))
      })
    } catch (error) {
    }
  },
  async loadAttendanceConfig() {
    try {
      const result = await request({
        url: "/mobile/attendance/config",
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      this.setData({
        workStartTime: result.data?.workStartTime || "09:00",
        workEndTime: result.data?.workEndTime || "18:00"
      })
    } catch (error) {
    }
  },
  async loadAttendanceStats() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: "/mobile/attendance/stats",
        data: {
          studentId,
          month: formatMonth()
        },
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      const stats = result.data || {}
      this.setData({
        className: stats.className || this.data.className,
        checkCount: Number(stats.checkCount || 0),
        absentCount: Number(stats.absentCount || 0),
        monthlyStats: normalizeMonthlyStats(stats.monthlyStats)
      })
    } catch (error) {
    }
  },
  async loadLeaveRecords() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: `/mobile/leave/my?studentId=${studentId}`,
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      this.setData({
        leaveRecords: normalizeLeaveRecords(result.data)
      })
    } catch (error) {
    }
  },
  async loadPerformanceLogs() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: `/students/performance/my?studentId=${studentId}`,
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      this.setData({
        performanceLogs: normalizePerformanceLogs(result.data)
      })
    } catch (error) {
    }
  },
  toggleMonthlyStats() {
    this.setData({
      monthlyStatsCollapsed: !this.data.monthlyStatsCollapsed
    })
  },
  toggleLeaveRecords() {
    this.setData({
      leaveRecordsCollapsed: !this.data.leaveRecordsCollapsed
    })
  },
  async handleLogout() {
    if (this.data.logoutLoading) return
    this.setData({ logoutLoading: true })
    try {
      await request({
        url: "/login/logout",
        method: "POST"
      })
    } catch (error) {
    } finally {
      app.clearLoginUser()
      this.setData({ logoutLoading: false })
      wx.showToast({
        title: "已退出登录",
        icon: "success"
      })
      wx.reLaunch({
        url: "/pages/login/index"
      })
    }
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadProfileData()
  }
})
