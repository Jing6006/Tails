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
const MOCK_CATEGORIES = [
  { id: "mock-1", name: "入门课程" },
  { id: "mock-2", name: "实战训练" },
  { id: "mock-3", name: "面试提升" }
]
const MOCK_VIDEOS = {
  "mock-1": [
    {
      id: "mock-101",
      title: "Java 基础快速回顾",
      categoryName: "入门课程",
      duration: 1320,
      uploadTime: "演示数据"
    },
    {
      id: "mock-102",
      title: "Spring Boot 项目结构认识",
      categoryName: "入门课程",
      duration: 1680,
      uploadTime: "演示数据"
    }
  ],
  "mock-2": [
    {
      id: "mock-201",
      title: "小程序前后端联调实战",
      categoryName: "实战训练",
      duration: 1860,
      uploadTime: "演示数据"
    },
    {
      id: "mock-202",
      title: "接口鉴权问题排查",
      categoryName: "实战训练",
      duration: 1440,
      uploadTime: "演示数据"
    }
  ],
  "mock-3": [
    {
      id: "mock-301",
      title: "常见 Java 面试题拆解",
      categoryName: "面试提升",
      duration: 1500,
      uploadTime: "演示数据"
    }
  ]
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

function buildMockVideos(categoryId) {
  return (MOCK_VIDEOS[categoryId] || []).map((item, index) => decorateVideo(item, `${categoryId}-${index}`, item.categoryName))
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
    emptyDesc: "当前分类暂时没有可学习的视频",
    useMockData: false,
    authExpired: false,
    backendHint: ""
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
    if (app.globalData.loginUser) return true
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
  fillMockData(message) {
    const categories = MOCK_CATEGORIES
    const activeCategoryId = categories[0].id
    const allVideos = buildMockVideos(activeCategoryId)
    this.setData({
      useMockData: true,
      authExpired: true,
      backendHint: message || "当前后端鉴权未通过，先展示前端演示数据",
      categories,
      activeCategoryId,
      currentCategoryName: categories[0].name,
      page: 2,
      total: allVideos.length,
      loading: false,
      loadingMore: false,
      keyword: ""
    })
    this.syncDisplayVideos(allVideos, "")
    wx.stopPullDownRefresh()
  },
  async loadCategories() {
    this.setData({
      loading: true,
      loadingMore: false,
      emptyTitle: "正在加载学习内容",
      emptyDesc: "请稍候...",
      authExpired: false,
      backendHint: ""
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
          useMockData: false,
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
        useMockData: false,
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
      if (error?.statusCode === 401) {
        this.fillMockData("学习接口返回 401，可能是 token 未带上或已过期")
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
    const { activeCategoryId, page, pageSize, allVideos, currentCategoryName, useMockData, keyword } = this.data
    if (!activeCategoryId) {
      this.setData({
        loading: false,
        loadingMore: false
      })
      return
    }

    if (useMockData) {
      const nextVideos = buildMockVideos(activeCategoryId)
      this.setData({
        total: nextVideos.length,
        page: 2,
        loading: false,
        loadingMore: false
      })
      this.syncDisplayVideos(nextVideos, keyword)
      wx.stopPullDownRefresh()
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
      if (error?.statusCode === 401) {
        this.fillMockData("视频列表接口返回 401，已切换为演示内容")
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
    if (this.data.useMockData) return false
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
    if (this.data.useMockData) {
      query.push("mock=1")
    }
    wx.navigateTo({
      url: `/pages/student/study-play/index?${query.join("&")}`
    })
  },
  handleRelogin() {
    app.clearLoginUser()
    wx.reLaunch({
      url: "/pages/login/index"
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
