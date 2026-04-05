const app = getApp()
const { request } = require("../../../utils/request")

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
    startDateValue: "",
    startTimeValue: "09:00",
    endDateValue: "",
    endTimeValue: "18:00",
    submitting: false,
    recordsLoading: false,
    records: []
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
    this.setData({
      [field]: event.detail.value || ""
    })
    this.updateSelectedDateTime()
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
        startDateValue: "",
        startTimeValue: "09:00",
        endDateValue: "",
        endTimeValue: "18:00"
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
