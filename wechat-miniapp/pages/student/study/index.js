const { request } = require("../../../utils/request")
const {
  normalizeList,
  normalizePageData,
  normalizeVideo,
  formatDuration,
  buildStudyProgressInfo
} = require("../../../utils/student")

const app = getApp()
const PAGE_SIZE = 10
const LOGIN_EXPIRED_MESSAGE = "登录已失效，请重新登录后再进入学习站"

function handleAuthExpired() {
  wx.showToast({
    title: LOGIN_EXPIRED_MESSAGE,
    icon: "none"
  })
}

function isUnauthorizedError(error) {
  return Number(error?.statusCode) === 401
}

function normalizeCategory(item, fallbackId) {
  const id = item.id || item.categoryId || item.ID || fallbackId
  return {
    id: id === undefined || id === null ? "" : `${id}`,
    name: item.categoryName || item.name || item.typeName || "未分类"
  }
}

function pickRemoteProgress(item) {
  return {
    lastPositionSeconds: item.lastPositionSeconds,
    maxPositionSeconds: item.maxPositionSeconds,
    progressPercent: item.progressPercent,
    completed: item.completed,
    lastStudyAt: item.lastStudyAt,
    durationSeconds: item.videoDuration || item.duration || item.durationSeconds || 0
  }
}

function decorateVideo(item, fallbackId, currentCategoryName) {
  const video = normalizeVideo(item, fallbackId)
  const id = `${video.id}`
  const duration = Number(video.duration || 0)
  const progressInfo = buildStudyProgressInfo(id, duration, pickRemoteProgress(item))
  return {
    ...video,
    id,
    categoryName: video.categoryName || currentCategoryName || "未分类",
    duration,
    durationText: formatDuration(duration),
    uploadTime: item.uploadTime || item.createTime || item.updateTime || "",
    ...progressInfo
  }
}

function applyKeywordToVideos(videos, keyword) {
  const value = `${keyword || ""}`.trim().toLowerCase()
  if (!value) return videos
  return videos.filter((item) => `${item.title} ${item.categoryName}`.toLowerCase().includes(value))
}

function isSuccess(result) {
  return result?.code === 1 || result?.code === 200
}

Page({
  data: {
    categories: [],
    activeCategoryId: "",
    currentCategoryName: "",
    allVideos: [],
    videos: [],
    keyword: "",
    page: 1,
    pageSize: PAGE_SIZE,
    total: 0,
    loading: false,
    loadingMore: false,
    emptyTitle: "暂无学习内容",
    emptyDesc: "当前分类暂时没有可学习的视频"
  },
  onShow() {
    if (!this.ensureLogin()) return
    if (!this.initialized) {
      this.initialized = true
      this.loadCategories()
      return
    }
    this.refreshVideoProgress()
  },
  ensureLogin() {
    if (app.hasLoginSession()) return true
    wx.reLaunch({
      url: "/pages/login/index"
    })
    return false
  },
  refreshVideoProgress() {
    const refreshedVideos = this.data.allVideos.map((item, index) => decorateVideo(item, item.id || index + 1, item.categoryName))
    this.syncDisplayVideos(refreshedVideos, this.data.keyword)
  },
  syncDisplayVideos(allVideos, keyword) {
    const videos = applyKeywordToVideos(allVideos, keyword)
    const hasKeyword = !!`${keyword || ""}`.trim()
    this.setData({
      allVideos,
      videos,
      emptyTitle: hasKeyword && !videos.length ? "未找到相关视频" : "暂无学习内容",
      emptyDesc: hasKeyword && !videos.length ? "试试换个关键词，或继续上拉加载更多。" : "当前分类暂时没有可学习的视频"
    })
  },
  async loadCategories() {
    this.setData({
      loading: true,
      loadingMore: false,
      emptyTitle: "正在加载学习内容",
      emptyDesc: "请稍候..."
    })
    try {
      const result = await request({
        url: "/student/video-station/categories",
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "分类加载失败")
      }
      const categories = normalizeList(result.data || result)
        .map((item, index) => normalizeCategory(item, index + 1))
        .filter((item) => item.id)

      if (!categories.length) {
        this.setData({
          categories: [],
          activeCategoryId: "",
          currentCategoryName: "",
          allVideos: [],
          videos: [],
          page: 1,
          total: 0,
          loading: false,
          keyword: "",
          emptyTitle: "暂无学习分类",
          emptyDesc: "管理员还没有发布可学习的视频分类"
        })
        return
      }

      this.setData({
        categories,
        activeCategoryId: categories[0].id,
        currentCategoryName: categories[0].name,
        allVideos: [],
        videos: [],
        keyword: "",
        page: 1,
        total: 0
      })
      await this.loadVideos({ reset: true })
    } catch (error) {
      if (isUnauthorizedError(error)) {
        this.setData({
          loading: false,
          loadingMore: false,
          allVideos: [],
          videos: [],
          total: 0,
          emptyTitle: "登录已失效",
          emptyDesc: "请重新登录后查看学习内容"
        })
        handleAuthExpired()
        return
      }
      this.setData({
        loading: false,
        loadingMore: false,
        allVideos: [],
        videos: [],
        total: 0,
        emptyTitle: "学习内容加载失败",
        emptyDesc: error.message || "请下拉重试"
      })
      if (error?.message) {
        wx.showToast({
          title: error.message,
          icon: "none"
        })
      }
    } finally {
      wx.stopPullDownRefresh()
    }
  },
  async loadVideos({ reset = false } = {}) {
    const { activeCategoryId, page, pageSize, allVideos, currentCategoryName, keyword } = this.data
    if (!activeCategoryId) {
      this.setData({
        loading: false,
        loadingMore: false
      })
      return
    }

    const nextPage = reset ? 1 : page
    this.setData(
      reset
        ? {
            loading: true,
            loadingMore: false
          }
        : {
            loadingMore: true
          }
    )

    try {
      const result = await request({
        url: "/student/video-station/videos",
        data: {
          page: nextPage,
          pageSize,
          categoryId: activeCategoryId
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "视频列表加载失败")
      }

      const pageData = normalizePageData(result.data || result)
      const fetchedVideos = pageData.rows.map((item, index) => decorateVideo(item, `${nextPage}-${index}`, currentCategoryName))
      const nextAllVideos = reset ? fetchedVideos : allVideos.concat(fetchedVideos)

      this.setData({
        total: pageData.total,
        page: nextPage + 1,
        loading: false,
        loadingMore: false,
        emptyTitle: "暂无学习内容",
        emptyDesc: "当前分类暂时没有可学习的视频"
      })
      this.syncDisplayVideos(nextAllVideos, keyword)
    } catch (error) {
      if (isUnauthorizedError(error)) {
        this.setData({
          loading: false,
          loadingMore: false,
          emptyTitle: "登录已失效",
          emptyDesc: "请重新登录后继续学习"
        })
        handleAuthExpired()
        return
      }
      if (reset) {
        this.setData({
          allVideos: [],
          videos: [],
          total: 0,
          loading: false,
          loadingMore: false,
          emptyTitle: "学习内容加载失败",
          emptyDesc: error.message || "请下拉重试"
        })
      } else {
        this.setData({ loadingMore: false })
        wx.showToast({
          title: error.message || "加载更多失败",
          icon: "none"
        })
      }
    } finally {
      wx.stopPullDownRefresh()
    }
  },
  hasMore() {
    return this.data.allVideos.length < this.data.total
  },
  handleCategoryTap(event) {
    const { id, name } = event.currentTarget.dataset
    if (!id || id === this.data.activeCategoryId || this.data.loading) return
    this.setData({
      activeCategoryId: id,
      currentCategoryName: name || "",
      allVideos: [],
      videos: [],
      keyword: "",
      page: 1,
      total: 0
    })
    this.loadVideos({ reset: true })
  },
  handleKeywordInput(event) {
    const keyword = event.detail.value || ""
    this.setData({ keyword })
    this.syncDisplayVideos(this.data.allVideos, keyword)
  },
  handleClearKeyword() {
    this.setData({ keyword: "" })
    this.syncDisplayVideos(this.data.allVideos, "")
  },
  handleVideoTap(event) {
    const { id, title, categoryName } = event.currentTarget.dataset
    if (!id) return
    const query = [`videoId=${id}`]
    if (title) {
      query.push(`title=${encodeURIComponent(title)}`)
    }
    if (categoryName) {
      query.push(`categoryName=${encodeURIComponent(categoryName)}`)
    }
    wx.navigateTo({
      url: `/pages/student/study-play/index?${query.join("&")}`
    })
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadCategories()
  },
  onReachBottom() {
    if (this.data.loading || this.data.loadingMore || !this.hasMore()) return
    this.loadVideos()
  }
})
