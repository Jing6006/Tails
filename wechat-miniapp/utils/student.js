const STUDY_PROGRESS_PREFIX = "study-video-progress-"
const STUDY_META_PREFIX = "study-video-meta-"

function normalizeList(data) {
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.rows)) return data.rows
  if (Array.isArray(data?.list)) return data.list
  return []
}

function normalizePageData(data) {
  if (Array.isArray(data?.rows)) {
    return { rows: data.rows, total: Number(data.total || data.rows.length || 0) }
  }
  if (Array.isArray(data?.list)) {
    return { rows: data.list, total: Number(data.total || data.list.length || 0) }
  }
  if (Array.isArray(data)) {
    return { rows: data, total: data.length }
  }
  return { rows: [], total: 0 }
}

function normalizeVideo(item, fallbackId) {
  return {
    id: item.id || item.videoId || item.ID || fallbackId,
    title: item.videoTitle || item.title || item.name || item.fileName || "未命名视频",
    coverUrl: item.coverUrl || item.cover || item.thumbnail || item.poster || "",
    categoryName: item.categoryName || item.category || item.typeName || "未分类",
    duration: item.videoDuration || item.duration || item.durationSeconds || 0,
    url: item.videoOssUrl || item.url || item.videoUrl || item.fileUrl || ""
  }
}

function formatDuration(duration) {
  const totalSeconds = Number(duration || 0)
  if (!totalSeconds) return "--"
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = Math.floor(totalSeconds % 60)
  const segments = [hours, minutes, seconds].map((item) => `${item}`.padStart(2, "0"))
  return hours > 0 ? segments.join(":") : segments.slice(1).join(":")
}

function getCurrentStudyUserId() {
  try {
    const app = getApp()
    const userId = app?.globalData?.loginUser?.id
    return userId === undefined || userId === null || userId === "" ? "anonymous" : `${userId}`
  } catch (error) {
    return "anonymous"
  }
}

function buildStorageKey(prefix, videoId) {
  return `${prefix}${getCurrentStudyUserId()}-${videoId}`
}

function buildStudyProgressKey(videoId) {
  return buildStorageKey(STUDY_PROGRESS_PREFIX, videoId)
}

function buildStudyVideoMetaKey(videoId) {
  return buildStorageKey(STUDY_META_PREFIX, videoId)
}

function readStudyProgress(videoId) {
  if (!videoId) return 0
  return Number(wx.getStorageSync(buildStudyProgressKey(videoId)) || 0)
}

function saveStudyProgress(videoId, currentTime) {
  if (!videoId) return
  wx.setStorageSync(buildStudyProgressKey(videoId), Math.floor(currentTime || 0))
}

function clearStudyProgress(videoId) {
  if (!videoId) return
  wx.removeStorageSync(buildStudyProgressKey(videoId))
}

function readStudyVideoMeta(videoId) {
  if (!videoId) return null
  const data = wx.getStorageSync(buildStudyVideoMetaKey(videoId))
  return data && typeof data === "object" ? data : null
}

function saveStudyVideoMeta(video) {
  if (!video?.id) return null
  const existing = readStudyVideoMeta(video.id) || {}
  const duration = Number(video.duration ?? existing.duration ?? 0)
  const resetProgress = !!video.resetProgress
  const maxPositionSeconds = resetProgress
    ? Number(video.maxPositionSeconds || 0)
    : Math.max(Number(existing.maxPositionSeconds || 0), Number(video.maxPositionSeconds || 0))
  const nextVideo = {
    ...existing,
    ...video,
    id: `${video.id}`,
    duration,
    maxPositionSeconds,
    lastPositionSeconds: Number(video.lastPositionSeconds ?? existing.lastPositionSeconds ?? 0),
    updatedAt: Date.now()
  }
  delete nextVideo.resetProgress
  wx.setStorageSync(buildStudyVideoMetaKey(video.id), nextVideo)
  return nextVideo
}

function isCompletedProgress(value) {
  return value === true || Number(value || 0) === 1
}

function clampProgress(value, duration) {
  const progress = Math.max(0, Number(value || 0))
  if (!duration) return progress
  return Math.min(progress, duration)
}

function computeProgressPercent(progress, duration, completed) {
  if (completed) return 100
  if (!progress || !duration) return 0
  return Math.min(99, Math.round((progress / duration) * 100))
}

function buildDisplayProgress({ resumeSeconds = 0, maxPositionSeconds = 0, duration = 0, completed = false, progressPercent = 0, lastStudyAt = "" }) {
  const watchedSeconds = completed ? (duration || maxPositionSeconds || resumeSeconds) : Math.max(maxPositionSeconds, resumeSeconds)
  const nextProgressPercent = completed ? 100 : Math.min(99, Number(progressPercent || 0))
  return {
    progress: watchedSeconds,
    resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    progressPercent: nextProgressPercent,
    completed,
    lastStudyAt,
    progressStatus: completed ? "已学完" : (watchedSeconds > 0 ? `继续学习 ${nextProgressPercent}%` : "未开始"),
    progressHint: completed
      ? "本视频已完成"
      : (resumeSeconds > 0 ? `上次看到 ${formatDuration(resumeSeconds)}` : (watchedSeconds > 0 ? `已观看到 ${formatDuration(watchedSeconds)}` : "点击开始学习"))
  }
}

function buildLocalStudyProgressInfo(videoId, duration) {
  const resumeSeconds = readStudyProgress(videoId)
  const meta = readStudyVideoMeta(videoId) || {}
  const completed = !!meta.completed
  const total = Number(duration || meta.duration || 0)
  const watchedSeconds = completed
    ? (total || Number(meta.maxPositionSeconds || resumeSeconds || 0))
    : Math.max(resumeSeconds, Number(meta.maxPositionSeconds || 0))
  return buildDisplayProgress({
    resumeSeconds: completed ? 0 : resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    duration: total,
    completed,
    progressPercent: computeProgressPercent(watchedSeconds, total, completed),
    lastStudyAt: meta.lastStudyAt || ""
  })
}

function hasRemoteStudyProgress(progress) {
  if (!progress || typeof progress !== "object") return false
  return !!progress.lastStudyAt || isCompletedProgress(progress.completed) || Number(progress.lastPositionSeconds || 0) > 0 || Number(progress.maxPositionSeconds || 0) > 0 || Number(progress.progressPercent || 0) > 0
}

function normalizeRemoteStudyProgress(progress, duration) {
  const total = Number(progress?.durationSeconds || duration || 0)
  const completed = isCompletedProgress(progress?.completed)
  const resumeSeconds = completed ? 0 : clampProgress(progress?.lastPositionSeconds, total)
  const watchedSeconds = completed
    ? (total || clampProgress(progress?.maxPositionSeconds, total) || resumeSeconds)
    : Math.max(resumeSeconds, clampProgress(progress?.maxPositionSeconds, total))
  const progressPercent = computeProgressPercent(watchedSeconds, total, completed)
  return buildDisplayProgress({
    resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    duration: total,
    completed,
    progressPercent: Number(progress?.progressPercent || progressPercent),
    lastStudyAt: progress?.lastStudyAt || ""
  })
}

function buildStudyProgressInfo(videoId, duration, remoteProgress) {
  if (hasRemoteStudyProgress(remoteProgress)) {
    return normalizeRemoteStudyProgress(remoteProgress, duration)
  }
  return buildLocalStudyProgressInfo(videoId, duration)
}

function listStudyRecords() {
  let keys = []
  try {
    keys = wx.getStorageInfoSync().keys || []
  } catch (error) {
    return []
  }

  const scopedPrefix = `${STUDY_META_PREFIX}${getCurrentStudyUserId()}-`
  return keys
    .filter((key) => key.startsWith(scopedPrefix))
    .map((key) => {
      const meta = wx.getStorageSync(key)
      if (!meta || typeof meta !== "object") return null
      const videoId = `${meta.id || key.slice(scopedPrefix.length)}`
      const progressInfo = buildStudyProgressInfo(videoId, meta.duration)
      return {
        ...meta,
        id: videoId,
        duration: Number(meta.duration || 0),
        durationText: formatDuration(meta.duration),
        ...progressInfo
      }
    })
    .filter(Boolean)
    .sort((a, b) => Number(b.lastOpenedAt || b.updatedAt || 0) - Number(a.lastOpenedAt || a.updatedAt || 0))
}

module.exports = {
  normalizeList,
  normalizePageData,
  normalizeVideo,
  formatDuration,
  buildStudyProgressKey,
  buildStudyVideoMetaKey,
  readStudyProgress,
  saveStudyProgress,
  clearStudyProgress,
  readStudyVideoMeta,
  saveStudyVideoMeta,
  hasRemoteStudyProgress,
  normalizeRemoteStudyProgress,
  buildStudyProgressInfo,
  listStudyRecords
}
