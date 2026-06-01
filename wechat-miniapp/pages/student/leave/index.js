const app = getApp()
const { request } = require("../../../utils/request")

function padNumber(value) {
  return `${value}`.padStart(2, "0")
}

function formatDateValue(date = new Date()) {
  return `${date.getFullYear()}-${padNumber(date.getMonth() + 1)}-${padNumber(date.getDate())}`
}

function parseDateTime(value) {
  const text = `${value || ""}`.trim()
  if (!text) return null
  const normalized = text.replace("T", " ").replace(/-/g, "/")
  const timestamp = new Date(normalized).getTime()
  return Number.isNaN(timestamp) ? null : timestamp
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
    reason: item.reason || "未填写原因",
    periodText: formatLeaveTime(item.startTime, item.endTime),
    statusText: Number(item.status ?? 0) === 1 ? "已批准" : (Number(item.status ?? 0) === 2 ? "已驳回" : "待审批")
  }))
}

function composeDateTime(dateValue, timeValue) {
  if (!dateValue || !timeValue) return ""
  return `${dateValue} ${timeValue}:00`
}

Page({
  data: {
    form: {
      startTime: "",
      endTime: "",
      reason: ""
    },
    minStartDate: "",
    startDateValue: "",
    startTimeValue: "09:00",
    endDateValue: "",
    endTimeValue: "18:00",
    submitting: false,
    recordsLoading: false,
    records: []
  },
  onLoad() {
    const today = formatDateValue()
    this.setData({
      minStartDate: today,
      startDateValue: today,
      endDateValue: today
    })
    this.updateSelectedDateTime()
  },
  onShow() {
    if (!this.ensureLogin()) return
    this.loadRecords()
  },
  ensureLogin() {
    if (app.globalData.loginUser) return true
    wx.reLaunch({
      url: "/pages/login/index"
    })
    return false
  },
  handleFieldInput(event) {
    const { field } = event.currentTarget.dataset
    this.setData({
      [`form.${field}`]: event.detail.value || ""
    })
  },
  updateSelectedDateTime() {
    this.setData({
      "form.startTime": composeDateTime(this.data.startDateValue, this.data.startTimeValue),
      "form.endTime": composeDateTime(this.data.endDateValue, this.data.endTimeValue)
    })
  },
  handleDateChange(event) {
    const { field } = event.currentTarget.dataset
    if (!field) return
    const nextValue = event.detail.value || ""
    const patch = {
      [field]: nextValue
    }
    if (field === "startDateValue") {
      const minStartDate = this.data.minStartDate
      if (nextValue && minStartDate && nextValue < minStartDate) {
        wx.showToast({
          title: "开始日期必须从今日开始",
          icon: "none"
        })
        patch[field] = minStartDate
      }
      const effectiveStartDate = patch[field]
      if (this.data.endDateValue && effectiveStartDate && this.data.endDateValue < effectiveStartDate) {
        patch.endDateValue = effectiveStartDate
      }
    }
    this.updateSelectedDateTime()
    this.setData(patch, () => {
      this.updateSelectedDateTime()
    })
  },
  handleTimeChange(event) {
    const { field } = event.currentTarget.dataset
    if (!field) return
    this.setData({
      [field]: event.detail.value || ""
    })
    this.updateSelectedDateTime()
  },
  async loadRecords() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    this.setData({ recordsLoading: true })
    try {
      const result = await request({
        url: `/mobile/leave/my?studentId=${studentId}`,
        silentError: true
      })
      if (result?.code !== 1 && result?.code !== 200) {
        this.setData({ records: [] })
        return
      }
      this.setData({
        records: normalizeLeaveRecords(result.data)
      })
    } catch (error) {
      this.setData({ records: [] })
    } finally {
      this.setData({ recordsLoading: false })
      wx.stopPullDownRefresh()
    }
  },
  async handleSubmit() {
    const { startTime, endTime, reason } = this.data.form
    if (!startTime.trim() || !endTime.trim() || !reason.trim()) {
      wx.showToast({
        title: "请填写完整请假信息",
        icon: "none"
      })
      return
    }
    const startTimestamp = parseDateTime(startTime)
    const endTimestamp = parseDateTime(endTime)
    const todayStartTimestamp = parseDateTime(`${this.data.minStartDate} 00:00:00`)
    if (startTimestamp === null || endTimestamp === null) {
      wx.showToast({
        title: "请检查请假时间格式",
        icon: "none"
      })
      return
    }
    if (todayStartTimestamp !== null && startTimestamp < todayStartTimestamp) {
      wx.showToast({
        title: "开始日期必须从今日开始",
        icon: "none"
      })
      return
    }
    if (endTimestamp < startTimestamp) {
      wx.showToast({
        title: "结束时间不能早于开始时间",
        icon: "none"
      })
      return
    }
    if (this.data.submitting) return
    const loginUser = app.globalData.loginUser || {}
    this.setData({ submitting: true })
    try {
      const result = await request({
        url: "/mobile/leave/apply",
        method: "POST",
        data: {
          studentId: loginUser.id,
          studentName: loginUser.name,
          startTime: startTime.trim(),
          endTime: endTime.trim(),
          reason: reason.trim()
        }
      })
      if (result?.code !== 1 && result?.code !== 200) {
        wx.showToast({
          title: result?.msg || "提交失败",
          icon: "none"
        })
        return
      }
      wx.showToast({
        title: "提交成功",
        icon: "success"
      })
      this.setData({
        form: {
          startTime: "",
          endTime: "",
          reason: ""
        },
        startDateValue: this.data.minStartDate,
        startTimeValue: "09:00",
        endDateValue: this.data.minStartDate,
        endTimeValue: "18:00"
      }, () => {
        this.updateSelectedDateTime()
      })
      this.loadRecords()
    } catch (error) {
    } finally {
      this.setData({ submitting: false })
    }
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadRecords()
  }
})
