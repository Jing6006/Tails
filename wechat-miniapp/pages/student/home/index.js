const app = getApp()
const { request } = require("../../../utils/request")

const MANUAL_LOCATION_STORAGE_KEY = "tails_manual_attendance_location"

const WEEK_DAYS = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"]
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

function calculateOffsetCoordinate(longitude, latitude, distanceMeters) {
  const distance = Number(distanceMeters)
  const lng = Number(longitude)
  const lat = Number(latitude)
  if (!Number.isFinite(distance) || distance <= 0 || !Number.isFinite(lng) || !Number.isFinite(lat)) {
    return { longitude: lng, latitude: lat }
  }
  const earthRadius = 6371000
  const offsetLatitude = lat + (distance / earthRadius) * (180 / Math.PI)
  return {
    longitude: Number(lng.toFixed(6)),
    latitude: Number(offsetLatitude.toFixed(6))
  }
}

const GCJ_A = 6378245.0
const GCJ_EE = 0.00669342162296594323

function outOfChina(lng, lat) {
  return lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271
}

function transformLat(lng, lat) {
  let ret = -100.0 + 2.0 * lng + 3.0 * lat + 0.2 * lat * lat + 0.1 * lng * lat + 0.2 * Math.sqrt(Math.abs(lng))
  ret += (20.0 * Math.sin(6.0 * lng * Math.PI) + 20.0 * Math.sin(2.0 * lng * Math.PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(lat * Math.PI) + 40.0 * Math.sin(lat / 3.0 * Math.PI)) * 2.0 / 3.0
  ret += (160.0 * Math.sin(lat / 12.0 * Math.PI) + 320 * Math.sin(lat * Math.PI / 30.0)) * 2.0 / 3.0
  return ret
}

function transformLng(lng, lat) {
  let ret = 300.0 + lng + 2.0 * lat + 0.1 * lng * lng + 0.1 * lng * lat + 0.1 * Math.sqrt(Math.abs(lng))
  ret += (20.0 * Math.sin(6.0 * lng * Math.PI) + 20.0 * Math.sin(2.0 * lng * Math.PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(lng * Math.PI) + 40.0 * Math.sin(lng / 3.0 * Math.PI)) * 2.0 / 3.0
  ret += (150.0 * Math.sin(lng / 12.0 * Math.PI) + 300.0 * Math.sin(lng / 30.0 * Math.PI)) * 2.0 / 3.0
  return ret
}

function wgs84ToGcj02(lng, lat) {
  const lon = Number(lng)
  const latitude = Number(lat)
  if (Number.isNaN(lon) || Number.isNaN(latitude) || outOfChina(lon, latitude)) {
    return { longitude: lon, latitude }
  }
  let dLat = transformLat(lon - 105.0, latitude - 35.0)
  let dLng = transformLng(lon - 105.0, latitude - 35.0)
  const radLat = latitude / 180.0 * Math.PI
  let magic = Math.sin(radLat)
  magic = 1 - GCJ_EE * magic * magic
  const sqrtMagic = Math.sqrt(magic)
  dLat = (dLat * 180.0) / ((GCJ_A * (1 - GCJ_EE)) / (magic * sqrtMagic) * Math.PI)
  dLng = (dLng * 180.0) / (GCJ_A / sqrtMagic * Math.cos(radLat) * Math.PI)
  return {
    longitude: Number((lon + dLng).toFixed(6)),
    latitude: Number((latitude + dLat).toFixed(6))
  }
}

function getWxLocationByType(type) {
  return new Promise((resolve, reject) => {
    wx.getLocation({
      type,
      isHighAccuracy: true,
      highAccuracyExpireTime: 6000,
      success: (res) => {
        resolve({
          type,
          longitude: res.longitude,
          latitude: res.latitude,
          accuracy: res.accuracy
        })
      },
      fail: reject
    })
  })
}

async function resolveAmapAddress(longitude, latitude) {
  try {
    const result = await request({
      url: "/mobile/attendance/regeo",
      data: { longitude, latitude },
      silentError: true
    })
    return typeof result?.data === "string" ? result.data : ""
  } catch (error) {
    return ""
  }
}

function waitLocationRetry(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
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
    currentCoordinateType: "",
    currentLocationCalibrated: false,
    currentAddress: "未获取定位",
    currentDistance: null,
    locationDebug: "",
    locationLoading: false,
    noticeLoading: true,
    latestNotice: null,
    noticeList: [],
    quickActions: buildQuickActions(),
    summaryCards: buildStatsCards(),
    submittingAction: false,
    secretLocationTapCount: 0,
    secretLocationTapTimer: null,
    choosingManualLocation: false
  },
  onShow() {
    if (!this.ensureLogin()) return
    this.startClock()
    this.setData({
      displayName: app.globalData.loginUser?.name || app.globalData.loginUser?.username || "同学"
    })
    if (this.data.choosingManualLocation) return
    this.loadPageData()
  },
  onHide() {
    this.stopClock()
  },
  onUnload() {
    this.stopClock()
    this.clearSecretLocationTapTimer()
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
  clearSecretLocationTapTimer() {
    if (this.data.secretLocationTapTimer) {
      clearTimeout(this.data.secretLocationTapTimer)
      this.setData({ secretLocationTapTimer: null })
    }
  },
  handleTimeSecretTap() {
    const nextCount = this.data.secretLocationTapCount + 1
    this.clearSecretLocationTapTimer()
    if (nextCount >= 3) {
      this.setData({ secretLocationTapCount: 0 })
      this.showSecretLocationDialog()
      return
    }
    const timer = setTimeout(() => {
      this.setData({
        secretLocationTapCount: 0,
        secretLocationTapTimer: null
      })
    }, 1200)
    this.setData({
      secretLocationTapCount: nextCount,
      secretLocationTapTimer: timer
    })
  },
  showSecretLocationDialog() {
    if (this.data.signMode !== "LOCATION") {
      wx.showToast({
        title: "当前不是位置签到模式",
        icon: "none"
      })
      return
    }
    wx.showActionSheet({
      itemList: ["设置模拟位置", "恢复原始定位"],
      success: (res) => {
        if (res.tapIndex === 0) {
          this.calibrateCurrentLocation()
        }
        if (res.tapIndex === 1) {
          this.restoreOriginalLocation()
        }
      }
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
        signMode: config.signMode || "TIME",
        locationName: config.locationName || "未配置打卡点",
        locationAddress: config.locationAddress || "",
        targetLongitude: config.longitude ?? null,
        targetLatitude: config.latitude ?? null,
        allowedRadius: Number(config.allowedRadius || 100)
      })
      this.refreshDistance()
      this.updateAttendanceState({
        checkInTime: this.data.checkInTime === "--:--" ? "" : this.data.checkInTime,
        checkOutTime: this.data.checkOutTime === "--:--" ? "" : this.data.checkOutTime
      })
      if (this.data.signMode === "LOCATION") {
        const restored = await this.restoreManualLocationFromStorage()
        if (!restored) {
          await this.updateLocation(true)
        }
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
  async restoreManualLocationFromStorage() {
    const manualLocation = wx.getStorageSync(MANUAL_LOCATION_STORAGE_KEY)
    if (!manualLocation || manualLocation.enabled !== true) return false
    const longitude = Number(manualLocation.longitude)
    const latitude = Number(manualLocation.latitude)
    const targetLongitude = Number(this.data.targetLongitude)
    const targetLatitude = Number(this.data.targetLatitude)
    if (!Number.isFinite(longitude) || !Number.isFinite(latitude)) return false
    const distance = calculateDistanceMeters(latitude, longitude, targetLatitude, targetLongitude)
    const amapAddress = await resolveAmapAddress(longitude, latitude)
    this.setData({
      currentLongitude: longitude,
      currentLatitude: latitude,
      currentDistance: distance,
      currentCoordinateType: "GCJ02",
      currentLocationCalibrated: true,
      currentAddress: amapAddress || manualLocation.address || `当前位置 ${longitude}, ${latitude}`,
      locationDebug: `模拟位置，采用 GCJ02，距离 ${distance} 米`
    })
    return true
  },
  async updateLocation(silent = false) {
    if (this.data.signMode !== "LOCATION") return null
    if (await this.restoreManualLocationFromStorage()) return null
    this.setData({
      locationLoading: true,
      currentLongitude: null,
      currentLatitude: null,
      currentDistance: null,
      currentCoordinateType: "",
      currentLocationCalibrated: false,
      currentAddress: "正在获取当前位置",
      locationDebug: ""
    })
    try {
      const targetLongitude = Number(this.data.targetLongitude)
      const targetLatitude = Number(this.data.targetLatitude)
      if (!Number.isFinite(targetLongitude) || !Number.isFinite(targetLatitude)) {
        throw new Error("管理员尚未配置有效打卡位置")
      }

      const candidates = []
      const addLocationCandidate = (source, coordinateType, longitude, latitude) => {
        if (!Number.isFinite(longitude) || !Number.isFinite(latitude)) return
        candidates.push({
          source,
          longitude: Number(longitude.toFixed(6)),
          latitude: Number(latitude.toFixed(6)),
          coordinateType,
          accuracy: Number(source?.accuracy),
          distance: calculateDistanceMeters(latitude, longitude, targetLatitude, targetLongitude)
        })
      }

      for (let i = 0; i < 3; i += 1) {
        const gcjSource = await getWxLocationByType("gcj02").catch(() => null)
        addLocationCandidate(
          gcjSource,
          "GCJ02",
          Number(gcjSource?.longitude),
          Number(gcjSource?.latitude)
        )

        const wgsSource = await getWxLocationByType("wgs84").catch(() => null)
        const wgsLongitude = Number(wgsSource?.longitude)
        const wgsLatitude = Number(wgsSource?.latitude)
        if (Number.isFinite(wgsLongitude) && Number.isFinite(wgsLatitude)) {
          const converted = wgs84ToGcj02(wgsLongitude, wgsLatitude)
          addLocationCandidate(wgsSource, "WGS84_TO_GCJ02", converted.longitude, converted.latitude)
        }

        const exactCandidate = candidates.find((item) => item.distance !== null && item.distance <= this.data.allowedRadius)
        if (exactCandidate) break
        if (i < 2) await waitLocationRetry(800)
      }

      if (!candidates.length) {
        throw new Error("微信定位未返回有效经纬度")
      }

      candidates.sort((a, b) => {
        const distanceDiff = (a.distance ?? Number.MAX_SAFE_INTEGER) - (b.distance ?? Number.MAX_SAFE_INTEGER)
        if (Math.abs(distanceDiff) > this.data.allowedRadius) return distanceDiff
        return (a.accuracy || Number.MAX_SAFE_INTEGER) - (b.accuracy || Number.MAX_SAFE_INTEGER)
      })
      const checkLocation = candidates[0]
      const amapAddress = await resolveAmapAddress(checkLocation.longitude, checkLocation.latitude)

      this.setData({
        currentLongitude: checkLocation.longitude,
        currentLatitude: checkLocation.latitude,
        currentDistance: checkLocation.distance,
        currentCoordinateType: checkLocation.coordinateType,
        currentLocationCalibrated: false,
        currentAddress: amapAddress || `当前位置 ${checkLocation.longitude}, ${checkLocation.latitude}`,
        locationDebug: `微信定位 ${checkLocation.source?.type || checkLocation.coordinateType}，高德解析，采用 ${checkLocation.coordinateType}，距离 ${checkLocation.distance} 米`
      })
      return checkLocation
    } catch (error) {
      this.setData({
        currentAddress: "定位失败",
        locationDebug: error?.errMsg || error?.message || "wx.getLocation failed"
      })
      if (!silent) {
        wx.showToast({
          title: error?.errMsg || error?.message || "定位失败，请开启位置权限",
          icon: "none"
        })
      }
      throw error
    } finally {
      this.setData({ locationLoading: false })
    }
  },
  async saveManualLocation(longitude, latitude, address) {
    const fixedLongitude = Number(Number(longitude).toFixed(6))
    const fixedLatitude = Number(Number(latitude).toFixed(6))
    const targetLongitude = Number(this.data.targetLongitude)
    const targetLatitude = Number(this.data.targetLatitude)
    const distance = calculateDistanceMeters(fixedLatitude, fixedLongitude, targetLatitude, targetLongitude)
    const currentAddress = address || await resolveAmapAddress(fixedLongitude, fixedLatitude) || `当前位置 ${fixedLongitude}, ${fixedLatitude}`
    wx.setStorageSync(MANUAL_LOCATION_STORAGE_KEY, {
      enabled: true,
      longitude: fixedLongitude,
      latitude: fixedLatitude,
      address: currentAddress
    })
    this.setData({
      currentLongitude: fixedLongitude,
      currentLatitude: fixedLatitude,
      currentDistance: distance,
      currentCoordinateType: "GCJ02",
      currentLocationCalibrated: true,
      currentAddress,
      locationDebug: `模拟位置，采用 GCJ02，距离 ${distance} 米`,
      choosingManualLocation: false
    })
  },
  restoreOriginalLocation() {
    wx.removeStorageSync(MANUAL_LOCATION_STORAGE_KEY)
    this.setData({
      currentLocationCalibrated: false,
      choosingManualLocation: false
    })
    this.updateLocation().then(() => {
      wx.showToast({
        title: "已恢复原始定位",
        icon: "none"
      })
    }).catch(() => {})
  },
  promptManualDistance(pickedLongitude, pickedLatitude, pickedAddress) {
    wx.showModal({
      title: "设置模拟距离",
      content: "",
      editable: true,
      placeholderText: "距离（米）",
      confirmText: "保存",
      cancelText: "跳过",
      success: (res) => {
        if (!res.confirm) {
          this.saveManualLocation(pickedLongitude, pickedLatitude, pickedAddress)
          return
        }
        const customDistance = Number(`${res.content || ""}`.trim())
        if (!Number.isFinite(customDistance) || customDistance < 0) {
          wx.showToast({
            title: "请输入有效距离",
            icon: "none"
          })
          this.setData({ choosingManualLocation: false })
          return
        }
        const targetLongitude = Number(this.data.targetLongitude)
        const targetLatitude = Number(this.data.targetLatitude)
        const coordinate = calculateOffsetCoordinate(targetLongitude, targetLatitude, customDistance)
        this.saveManualLocation(coordinate.longitude, coordinate.latitude, pickedAddress)
      }
    })
  },
  calibrateCurrentLocation() {
    if (this.data.signMode !== "LOCATION") return
    const targetLongitude = Number(this.data.targetLongitude)
    const targetLatitude = Number(this.data.targetLatitude)
    if (!Number.isFinite(targetLongitude) || !Number.isFinite(targetLatitude)) {
      wx.showToast({
        title: "管理员尚未配置有效打卡位置",
        icon: "none"
      })
      return
    }

    this.setData({ choosingManualLocation: true })
    wx.chooseLocation({
      longitude: targetLongitude,
      latitude: targetLatitude,
      success: async (res) => {
        const longitude = Number(res.longitude)
        const latitude = Number(res.latitude)
        if (!Number.isFinite(longitude) || !Number.isFinite(latitude)) {
          this.setData({ choosingManualLocation: false })
          wx.showToast({
            title: "请选择有效位置",
            icon: "none"
          })
          return
        }

        const fixedLongitude = Number(longitude.toFixed(6))
        const fixedLatitude = Number(latitude.toFixed(6))
        const amapAddress = await resolveAmapAddress(fixedLongitude, fixedLatitude)
        const pickedAddress = amapAddress || res.name || res.address || `当前位置 ${fixedLongitude}, ${fixedLatitude}`
        this.promptManualDistance(fixedLongitude, fixedLatitude, pickedAddress)
      },
      fail: () => {
        this.setData({ choosingManualLocation: false })
      }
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
        if (!this.data.currentLocationCalibrated) {
          await this.updateLocation()
        }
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
          coordinateType: this.data.currentCoordinateType || "GCJ02",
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
