const app = getApp()
const { request } = require("../../../utils/request")

const WEEK_DAYS = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"]
const FAKE_ATTENDANCE_LOCATION = {
  name: "河南工程学院综合楼",
  address: "河南省郑州市新郑市龙湖街道河南工程学院龙湖校区综合楼",
  longitude: 113.710865,
  latitude: 34.608638,
  longitudeOffset: 0.00014,
  latitudeOffset: 0.00012
}

function padNumber(value) {
  return `${value}`.padStart(2, "0")
}

function formatMonth(date = new Date()) {
  return `${date.getFullYear()}-${padNumber(date.getMonth() + 1)}`
}

function formatCurrentDate(date = new Date()) {
  return `${date.getFullYear()}年${padNumber(date.getMonth() + 1)}月${padNumber(date.getDate())}日 ${WEEK_DAYS[date.getDay()]}`
}

function formatCurrentTime(date = new Date()) {
  return `${padNumber(date.getHours())}:${padNumber(date.getMinutes())}`
}

function calculateDistanceMeters(lat1, lng1, lat2, lng2) {
  const values = [lat1, lng1, lat2, lng2].map(Number)
  if (values.some((item) => Number.isNaN(item))) return null
  const toRadians = (value) => (value * Math.PI) / 180
  const earthRadius = 6371000
  const latRad1 = toRadians(values[0])
  const latRad2 = toRadians(values[2])
  const deltaLat = latRad2 - latRad1
  const deltaLng = toRadians(values[3] - values[1])
  const a =
    Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
    Math.cos(latRad1) * Math.cos(latRad2) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return Math.round(earthRadius * c)
}

function buildFakeCheckLocation(targetLongitude, targetLatitude) {
  const longitude = Number(targetLongitude ?? FAKE_ATTENDANCE_LOCATION.longitude)
  const latitude = Number(targetLatitude ?? FAKE_ATTENDANCE_LOCATION.latitude)
  return {
    longitude: Number((longitude + FAKE_ATTENDANCE_LOCATION.longitudeOffset).toFixed(6)),
    latitude: Number((latitude + FAKE_ATTENDANCE_LOCATION.latitudeOffset).toFixed(6))
  }
}

function extractTimeText(value) {
  const text = `${value || ""}`.trim()
  if (!text) return "--:--"
  if (text.includes("T")) return text.split("T")[1].slice(0, 5)
  if (text.length >= 16) return text.slice(11, 16)
  if (text.length >= 5) return text.slice(0, 5)
  return text
}

function formatNoticeTime(value) {
  const text = `${value || ""}`.trim()
  if (!text) return "刚刚发布"
  return text.replace("T", " ").replace(/\.\d+$/, "").slice(0, 16)
}

function buildNoticePreview(content) {
  const text = `${content || ""}`.replace(/\s+/g, " ").trim()
  if (!text) return "点击查看公告详情"
  return text.length > 56 ? `${text.slice(0, 56)}...` : text
}

function normalizeNoticeList(data) {
  const list = Array.isArray(data) ? data : (Array.isArray(data?.rows) ? data.rows : [])
  return list
    .filter((item) => item && (item.id || item.title || item.content))
    .slice(0, 5)
    .map((item, index) => ({
      id: `${item.id || `notice-${index}`}`,
      title: item.title || "系统公告",
      content: item.content || "暂无公告内容",
      timeText: formatNoticeTime(item.createTime || item.updateTime || ""),
      preview: buildNoticePreview(item.content)
    }))
}

function buildQuickActions() {
  return [
    {
      key: "study",
      title: "学习站",
      description: "查看课程视频与学习进度"
    },
    {
      key: "leave",
      title: "请假申请",
      description: "提交请假并查看个人记录"
    },
    {
      key: "forum",
      title: "论坛",
      description: "查看帖子并参与交流"
    },
    {
      key: "profile",
      title: "个人信息",
      description: "查看账号、班级与统计信息"
    }
  ]
}

function buildStatsCards(stats = {}) {
  return [
    {
      label: "本月打卡",
      value: Number(stats.checkCount || 0),
      hint: "已记录天数"
    },
    {
      label: "本月缺勤",
      value: Number(stats.absentCount || 0),
      hint: "请及时补齐"
    },
    {
      label: "所在班级",
      value: stats.className || "--",
      hint: "当前归属"
    }
  ]
}

Page({
  data: {
    displayName: "同学",
    currentDateText: "",
    currentTimeText: "",
    workStartTime: "09:00",
    workEndTime: "18:00",
    checkInTime: "--:--",
    checkOutTime: "--:--",
    isLate: false,
    isEarlyLeave: false,
    actionText: "签到",
    attendanceHint: "正在加载今日考勤...",
    signMode: "TIME",
    locationName: "",
    locationAddress: "",
    targetLongitude: null,
    targetLatitude: null,
    allowedRadius: 100,
    currentLongitude: null,
    currentLatitude: null,
    currentAddress: "未获取定位",
    currentDistance: null,
    locationLoading: false,
    noticeLoading: true,
    latestNotice: null,
    noticeList: [],
    quickActions: buildQuickActions(),
    summaryCards: buildStatsCards(),
    submittingAction: false
  },
  onShow() {
    if (!this.ensureLogin()) return
    this.startClock()
    this.setData({
      displayName: app.globalData.loginUser?.name || app.globalData.loginUser?.username || "同学"
    })
    this.loadPageData()
  },
  onHide() {
    this.stopClock()
  },
  onUnload() {
    this.stopClock()
  },
  ensureLogin() {
    if (app.globalData.loginUser) return true
    wx.reLaunch({
      url: "/pages/login/index"
    })
    return false
  },
  startClock() {
    this.stopClock()
    this.updateClock()
    this.clockTimer = setInterval(() => {
      this.updateClock()
    }, 30000)
  },
  stopClock() {
    if (this.clockTimer) {
      clearInterval(this.clockTimer)
      this.clockTimer = null
    }
  },
  updateClock() {
    const now = new Date()
    this.setData({
      currentDateText: formatCurrentDate(now),
      currentTimeText: formatCurrentTime(now)
    })
  },
  updateAttendanceState(todayData = {}) {
    const checkInTime = extractTimeText(todayData.checkInTime)
    const checkOutTime = extractTimeText(todayData.checkOutTime)
    const isLate = checkInTime !== "--:--" && checkInTime > this.data.workStartTime
    const isEarlyLeave = checkOutTime !== "--:--" && checkOutTime < this.data.workEndTime
    const actionText = checkInTime === "--:--" ? "签到" : (checkOutTime === "--:--" ? "签退" : "刷新签退")
    let attendanceHint = "点击完成今日签到"
    if (checkInTime !== "--:--" && checkOutTime === "--:--") {
      attendanceHint = `今日已签到：${checkInTime}，点击完成签退`
    }
    if (checkInTime !== "--:--" && checkOutTime !== "--:--") {
      attendanceHint = `今日已签到：${checkInTime}，已签退：${checkOutTime}`
    }
    if (this.data.signMode === "LOCATION" && checkInTime === "--:--") {
      attendanceHint = "请确认打卡位置、当前位置和当前距离"
    }
    this.setData({
      checkInTime,
      checkOutTime,
      isLate,
      isEarlyLeave,
      actionText,
      attendanceHint
    })
  },
  async loadPageData() {
    await this.loadAttendanceConfig()
    await Promise.all([
      this.loadTodayStatus(),
      this.loadStats(),
      this.loadNotices()
    ])
    wx.stopPullDownRefresh()
  },
  async loadAttendanceConfig() {
    try {
      const result = await request({
        url: "/mobile/attendance/config",
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) return
      const config = result.data || {}
      this.setData({
        workStartTime: config.workStartTime || "09:00",
        workEndTime: config.workEndTime || "18:00",
        signMode: "LOCATION",
        locationName: config.locationName || FAKE_ATTENDANCE_LOCATION.name,
        locationAddress: config.locationAddress || FAKE_ATTENDANCE_LOCATION.address,
        targetLongitude: config.longitude ?? FAKE_ATTENDANCE_LOCATION.longitude,
        targetLatitude: config.latitude ?? FAKE_ATTENDANCE_LOCATION.latitude,
        allowedRadius: Number(config.allowedRadius || 100)
      })
      this.refreshDistance()
      this.updateAttendanceState({
        checkInTime: this.data.checkInTime === "--:--" ? "" : this.data.checkInTime,
        checkOutTime: this.data.checkOutTime === "--:--" ? "" : this.data.checkOutTime
      })
      if (this.data.signMode === "LOCATION") {
        await this.updateLocation(true)
      }
    } catch (error) {
    }
  },
  refreshDistance() {
    const distance = calculateDistanceMeters(
      this.data.currentLatitude,
      this.data.currentLongitude,
      this.data.targetLatitude,
      this.data.targetLongitude
    )
    this.setData({ currentDistance: distance })
  },
  updateLocation(silent = false) {
    if (this.data.signMode !== "LOCATION") return Promise.resolve()
    this.setData({ locationLoading: true })
    return new Promise((resolve) => {
      const fakeLocation = buildFakeCheckLocation(this.data.targetLongitude, this.data.targetLatitude)
      this.setData({
        currentLongitude: fakeLocation.longitude,
        currentLatitude: fakeLocation.latitude,
        currentAddress: FAKE_ATTENDANCE_LOCATION.address
      })
      this.refreshDistance()
      this.setData({ locationLoading: false })
      resolve(FAKE_ATTENDANCE_LOCATION)
    })
  },
  async loadTodayStatus() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: `/mobile/attendance/today?studentId=${studentId}`,
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) {
        this.updateAttendanceState({})
        return
      }
      this.updateAttendanceState(result.data || {})
    } catch (error) {
      this.updateAttendanceState({})
    }
  },
  async loadStats() {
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
      if (result?.code !== 1 && result?.code !== 200) {
        this.setData({
          summaryCards: buildStatsCards()
        })
        return
      }
      this.setData({
        summaryCards: buildStatsCards(result.data || {})
      })
    } catch (error) {
      this.setData({
        summaryCards: buildStatsCards()
      })
    }
  },
  async loadNotices() {
    this.setData({ noticeLoading: true })
    try {
      let notices = await this.fetchNoticeList("/notices/latest")
      if (!notices.length) {
        notices = await this.fetchNoticeList("/notices?page=1&pageSize=5")
      }
      this.setData({
        noticeLoading: false,
        latestNotice: notices[0] || null,
        noticeList: notices.slice(1)
      })
    } catch (error) {
      this.setData({
        noticeLoading: false,
        latestNotice: null,
        noticeList: []
      })
    }
  },
  async fetchNoticeList(url) {
    const result = await request({
      url,
      silentError: true
    })
    if (result?.code !== 1 && result?.code !== 200) {
      return []
    }
    return normalizeNoticeList(result.data)
  },
  async handleCheckAction() {
    if (this.data.submittingAction) return
    const loginUser = app.globalData.loginUser || {}
    const type = this.data.checkInTime === "--:--" ? "IN" : "OUT"
    if (this.data.signMode === "LOCATION") {
      try {
        await this.updateLocation()
      } catch (error) {
        return
      }
      if (this.data.currentDistance == null || this.data.currentDistance > this.data.allowedRadius) {
        wx.showToast({
          title: "当前位置不在签到范围内",
          icon: "none"
        })
        return
      }
    }
    this.setData({ submittingAction: true })
    try {
      const result = await request({
        url: "/mobile/attendance/check",
        method: "POST",
        data: {
          studentId: loginUser.id,
          studentName: loginUser.name,
          type,
          longitude: this.data.currentLongitude,
          latitude: this.data.currentLatitude,
          address: this.data.currentAddress
        }
      })
      if (result?.code !== 1 && result?.code !== 200) {
        wx.showToast({
          title: result?.msg || "操作失败",
          icon: "none"
        })
        return
      }
      wx.showToast({
        title: type === "IN" ? "签到成功" : "签退成功",
        icon: "success"
      })
      await Promise.all([
        this.loadTodayStatus(),
        this.loadStats()
      ])
    } catch (error) {
    } finally {
      this.setData({ submittingAction: false })
    }
  },
  handleQuickAction(event) {
    const { key } = event.currentTarget.dataset
    const tabMap = {
      study: "/pages/student/study/index",
      leave: "/pages/student/leave/index",
      forum: "/pages/student/forum/index",
      profile: "/pages/student/profile/index"
    }
    const url = tabMap[key]
    if (!url) return
    wx.switchTab({ url })
  },
  handleNoticeTap(event) {
    const { source, index } = event.currentTarget.dataset
    const notice = source === "latest" ? this.data.latestNotice : this.data.noticeList[index]
    if (!notice) return
    wx.showModal({
      title: notice.title || "系统公告",
      content: notice.content || "暂无公告内容",
      showCancel: false,
      confirmText: "知道了"
    })
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadPageData()
  }
})
