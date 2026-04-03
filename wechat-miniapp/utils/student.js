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

module.exports = {
  normalizeList,
  normalizePageData,
  normalizeVideo,
  formatDuration
}
