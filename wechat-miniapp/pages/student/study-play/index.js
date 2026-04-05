const { request } = require("../../../utils/request")
const {
  normalizeVideo,
  formatDuration,
  readStudyProgress,
  saveStudyProgress,
  clearStudyProgress,
  readStudyVideoMeta,
  saveStudyVideoMeta,
  hasRemoteStudyProgress,
  normalizeRemoteStudyProgress
} = require("../../../utils/student")

const app = getApp()
const MOCK_VIDEO = {
  id: "mock-101",
  title: "前端演示视频",
  categoryName: "演示模式",
  duration: 900,
  coverUrl: "",
  url: ""
}
const PROGRESS_SYNC_INTERVAL = 12000

function isSuccess(result) {
  return result?.code === 1 || result?.code === 200
}

function clampProgress(value, duration) {
  const progress = Math.max(0, Number(value || 0))
  if (!duration) return progress
  return Math.min(progress, duration)
}

Page({
  data: {
    videoId: "",
    videoInfo: null,
    loading: true,
    errorMessage: "",
    progressPercent: 0,
    progressText: "0%",
    lastPositionText: "尚未开始",
    continueAt: 0,
    reachedEnd: false,
    useMockData: false,
    backendHint: ""
  },
  onLoad(options) {
    const videoId = options?.videoId ? `${options.videoId}` : ""
    if (!videoId) {
      this.setData({
        loading: false,
        errorMessage: "缺少视频参数"
      })
      return
    }
    this.lastMetaSyncTime = 0
    this.lastReportedMaxPosition = 0
    this.lastReportedLastPosition = 0
    this.lastSyncTimestamp = 0
    this.pendingSync = false
    this.setData({
      videoId,
      continueAt: readStudyProgress(videoId),
      useMockData: options?.mock === "1"
    })
    if (options?.mock === "1") {
      this.loadMockVideo(options)
      return
    }
    this.loadVideoDetail(options)
  },
  onReady() {
    this.videoCtx = wx.createVideoContext("studyVideo", this)
  },
  onShow() {
    if (!app.globalData.loginUser) {
      wx.reLaunch({
        url: "/pages/login/index"
      })
    }
  },
  onHide() {
    this.persistVideoMeta(this.data.videoInfo)
    this.syncProgress({ force: true })
  },
  onUnload() {
    this.persistVideoMeta(this.data.videoInfo)
    this.syncProgress({ force: true })
  },
  persistVideoMeta(videoInfo, extra = {}) {
    if (!videoInfo?.id || this.data.useMockData) return
    const nextMeta = {
      id: `${videoInfo.id}`,
      title: videoInfo.title,
      categoryName: videoInfo.categoryName,
      coverUrl: videoInfo.coverUrl || "",
      duration: Number(videoInfo.duration || 0),
      url: videoInfo.url || "",
      lastOpenedAt: Date.now(),
      lastPositionSeconds: Number(extra.lastPositionSeconds ?? this.data.continueAt ?? 0),
      maxPositionSeconds: Number(extra.maxPositionSeconds ?? this.buildProgressPayload().maxPositionSeconds ?? 0),
      lastStudyAt: extra.lastStudyAt || new Date().toISOString()
    }
    if (typeof extra.completed === "boolean") {
      nextMeta.completed = extra.completed
    }
    if (extra.resetProgress) {
      nextMeta.resetProgress = true
    }
    saveStudyVideoMeta(nextMeta)
  },
  loadMockVideo(options = {}) {
    const continueAt = readStudyProgress(this.data.videoId)
    const duration = Number(MOCK_VIDEO.duration || 0)
    const progressPercent = duration ? Math.min(100, Math.round((continueAt / duration) * 100)) : 0
    const title = options.title ? decodeURIComponent(options.title) : MOCK_VIDEO.title
    const categoryName = options.categoryName ? decodeURIComponent(options.categoryName) : MOCK_VIDEO.categoryName

    this.setData({
      loading: false,
      errorMessage: "",
      backendHint: "当前后端鉴权未通过，这里先展示播放页前端效果。",
      videoInfo: {
        ...MOCK_VIDEO,
        id: this.data.videoId,
        title,
        categoryName,
        durationText: formatDuration(duration)
      },
      continueAt,
      progressPercent,
      progressText: `${progressPercent}%`,
      lastPositionText: continueAt ? `上次看到 ${formatDuration(continueAt)}` : "尚未开始",
      reachedEnd: false,
      useMockData: true
    })
    wx.setNavigationBarTitle({
      title
    })
  },
  async loadVideoDetail(options = {}) {
    this.setData({
      loading: true,
      errorMessage: "",
      backendHint: ""
    })
    try {
      const result = await request({
        url: `/student/video-station/videos/${this.data.videoId}`,
        silentError: true
      })
      if (!isSuccess(result) || !result?.data) {
        throw new Error(result?.msg || "视频详情加载失败")
      }
      const video = normalizeVideo(result.data, this.data.videoId)
      const duration = Number(video.duration || 0)
      const localProgress = readStudyProgress(this.data.videoId)
      const localMeta = readStudyVideoMeta(this.data.videoId) || {}
      const remoteProgress = hasRemoteStudyProgress(result.data)
        ? normalizeRemoteStudyProgress(result.data, duration)
        : null
      const localWatched = Math.max(localProgress, Number(localMeta.maxPositionSeconds || 0))
      const remoteWatched = remoteProgress ? Number(remoteProgress.maxPositionSeconds || 0) : 0
      const continueAt = remoteProgress && remoteWatched >= localWatched
        ? Number(remoteProgress.resumeSeconds || 0)
        : localProgress
      const watchedSeconds = Math.max(localWatched, remoteWatched)
      const reachedEnd = !!(remoteProgress?.completed || localMeta.completed)
      const progressPercent = reachedEnd
        ? 100
        : (duration ? Math.min(99, Math.round((watchedSeconds / duration) * 100)) : 0)
      const lastPositionText = reachedEnd
        ? "已学完本视频"
        : (continueAt ? `上次看到 ${formatDuration(continueAt)}` : (watchedSeconds ? `已观看到 ${formatDuration(watchedSeconds)}` : "尚未开始"))
      const videoInfo = {
        ...video,
        id: `${video.id}`,
        title: options.title ? decodeURIComponent(options.title) : video.title,
        categoryName: options.categoryName ? decodeURIComponent(options.categoryName) : (video.categoryName || result.data.categoryName || "学习视频"),
        duration,
        durationText: formatDuration(duration)
      }

      this.lastReportedMaxPosition = watchedSeconds
      this.lastReportedLastPosition = continueAt
      this.lastSyncTimestamp = Date.now()
      if (localWatched > remoteWatched && !this.data.useMockData) {
        this.pendingSync = true
      }
      if (continueAt > 0) {
        saveStudyProgress(this.data.videoId, continueAt)
      }
      this.setData({
        loading: false,
        videoInfo,
        continueAt,
        progressPercent,
        progressText: `${progressPercent}%`,
        lastPositionText,
        reachedEnd,
        useMockData: false
      })
      this.persistVideoMeta(videoInfo, {
        completed: reachedEnd,
        lastPositionSeconds: continueAt,
        maxPositionSeconds: watchedSeconds,
        lastStudyAt: result.data.lastStudyAt || localMeta.lastStudyAt || ""
      })
      wx.setNavigationBarTitle({
        title: videoInfo.title || "视频播放"
      })
      if (localWatched > remoteWatched) {
        this.syncProgress({ force: true })
      }
    } catch (error) {
      if (error?.statusCode === 401) {
        this.loadMockVideo(options)
        return
      }
      this.setData({
        loading: false,
        videoInfo: null,
        errorMessage: error.message || "视频详情加载失败"
      })
      wx.showToast({
        title: error.message || "加载失败",
        icon: "none"
      })
    }
  },
  handleLoadedMetadata(event) {
    const duration = Number(event.detail.duration || this.data.videoInfo?.duration || 0)
    if (!duration) return
    const continueAt = Math.min(this.data.continueAt || 0, duration)
    const progressPercent = continueAt ? Math.min(100, Math.round((continueAt / duration) * 100)) : this.data.progressPercent
    this.setData({
      "videoInfo.duration": duration,
      "videoInfo.durationText": formatDuration(duration),
      continueAt,
      progressPercent,
      progressText: `${progressPercent}%`,
      lastPositionText: this.data.reachedEnd ? "已学完本视频" : (continueAt ? `上次看到 ${formatDuration(continueAt)}` : this.data.lastPositionText)
    })
    this.persistVideoMeta({
      ...this.data.videoInfo,
      duration
    }, {
      completed: this.data.reachedEnd,
      lastPositionSeconds: continueAt,
      maxPositionSeconds: Math.max(this.lastReportedMaxPosition || 0, continueAt)
    })
    if (continueAt > 0 && this.videoCtx && !this.data.useMockData) {
      this.videoCtx.seek(continueAt)
    }
  },
  handleTimeUpdate(event) {
    const currentTime = Number(event.detail.currentTime || 0)
    const duration = Number(event.detail.duration || this.data.videoInfo?.duration || 0)
    if (!duration) return
    const currentProgress = Math.floor(currentTime)
    const maxProgress = Math.max(this.lastReportedMaxPosition || 0, currentProgress)
    const progressPercent = Math.min(100, Math.round((maxProgress / duration) * 100))

    this.setData({
      continueAt: currentProgress,
      progressPercent,
      progressText: `${progressPercent}%`,
      lastPositionText: currentTime ? `已观看到 ${formatDuration(currentProgress)}` : "尚未开始",
      reachedEnd: false
    })
    if (currentProgress > 0) {
      saveStudyProgress(this.data.videoId, currentProgress)
      this.persistVideoMeta({
        ...this.data.videoInfo,
        duration
      }, {
        completed: false,
        lastPositionSeconds: currentProgress,
        maxPositionSeconds: maxProgress
      })
      this.pendingSync = true
      this.syncProgress()
      if (!this.lastMetaSyncTime || Date.now() - this.lastMetaSyncTime > 15000) {
        this.lastMetaSyncTime = Date.now()
      }
    }
  },
  buildProgressPayload() {
    const duration = Number(this.data.videoInfo?.duration || 0)
    const meta = readStudyVideoMeta(this.data.videoId) || {}
    const completed = !!this.data.reachedEnd || !!meta.completed
    const lastPositionSeconds = completed ? 0 : clampProgress(this.data.continueAt || meta.lastPositionSeconds || 0, duration)
    const maxPositionSeconds = completed
      ? duration
      : Math.max(lastPositionSeconds, clampProgress(meta.maxPositionSeconds || this.lastReportedMaxPosition || 0, duration))
    return {
      lastPositionSeconds,
      maxPositionSeconds,
      durationSeconds: duration,
      completed
    }
  },
  async syncProgress({ force = false } = {}) {
    if (this.data.useMockData || !this.data.videoInfo?.id || !app.globalData.loginUser) return
    const payload = this.buildProgressPayload()
    if (!payload.durationSeconds) return
    const advanced = payload.maxPositionSeconds - (this.lastReportedMaxPosition || 0)
    const now = Date.now()
    if (!force && !this.pendingSync) return
    if (!force && advanced < PROGRESS_SYNC_INTERVAL && now - (this.lastSyncTimestamp || 0) < PROGRESS_SYNC_INTERVAL) {
      return
    }
    this.pendingSync = false
    try {
      const result = await request({
        url: `/student/video-station/videos/${this.data.videoId}/progress`,
        method: "POST",
        data: {
          ...payload,
          resetProgress: force && !payload.completed && payload.lastPositionSeconds === 0 && payload.maxPositionSeconds === 0
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "学习进度同步失败")
      }
      this.lastReportedMaxPosition = payload.maxPositionSeconds
      this.lastReportedLastPosition = payload.lastPositionSeconds
      this.lastSyncTimestamp = now
      this.persistVideoMeta(this.data.videoInfo, {
        completed: payload.completed,
        lastPositionSeconds: payload.lastPositionSeconds,
        maxPositionSeconds: payload.maxPositionSeconds
      })
    } catch (error) {
      this.pendingSync = true
    }
  },
  handleResumePlay() {
    if (this.data.useMockData || !this.videoCtx || !this.data.continueAt) return
    this.videoCtx.seek(this.data.continueAt)
    this.videoCtx.play()
  },
  handleRestartPlay() {
    clearStudyProgress(this.data.videoId)
    this.pendingSync = true
    this.lastReportedMaxPosition = 0
    this.lastReportedLastPosition = 0
    this.setData({
      continueAt: 0,
      progressPercent: 0,
      progressText: "0%",
      lastPositionText: "已从头开始",
      reachedEnd: false
    })
    this.persistVideoMeta(this.data.videoInfo, {
      completed: false,
      lastPositionSeconds: 0,
      maxPositionSeconds: 0,
      resetProgress: true
    })
    this.syncProgress({ force: true })
    if (!this.data.useMockData && this.videoCtx) {
      this.videoCtx.seek(0)
      this.videoCtx.play()
    }
  },
  handleEnded() {
    const duration = Number(this.data.videoInfo?.duration || 0)
    this.pendingSync = true
    this.setData({
      reachedEnd: true,
      progressPercent: 100,
      progressText: "100%",
      lastPositionText: "已学完本视频",
      continueAt: 0
    })
    clearStudyProgress(this.data.videoId)
    this.persistVideoMeta(this.data.videoInfo, {
      completed: true,
      lastPositionSeconds: 0,
      maxPositionSeconds: duration
    })
    this.syncProgress({ force: true })
  },
  handleRetry() {
    this.setData({ useMockData: false })
    this.loadVideoDetail({
      title: this.data.videoInfo?.title ? encodeURIComponent(this.data.videoInfo.title) : "",
      categoryName: this.data.videoInfo?.categoryName ? encodeURIComponent(this.data.videoInfo.categoryName) : ""
    })
  }
})
