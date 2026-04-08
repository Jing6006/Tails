const app = getApp()
const { request, uploadFile } = require("../../../utils/request")

function isSuccess(result) {
  return result?.code === 1 || result?.code === 200
}

function normalizeImageList(value) {
  return `${value || ""}`
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean)
}

function normalizeNumber(value) {
  const number = Number(value || 0)
  return Number.isNaN(number) ? 0 : number
}

function buildAvatarText(name) {
  const text = `${name || "同学"}`.trim()
  return text ? text.slice(0, 1) : "同"
}

function buildContentPreview(value) {
  const text = `${value || ""}`.replace(/\s+/g, " ").trim()
  if (!text) return "暂无正文内容"
  return text.length > 68 ? `${text.slice(0, 68)}...` : text
}

function extractSortTime(value) {
  const text = `${value || ""}`.replace("T", " ").trim()
  if (!text) return 0
  const timestamp = new Date(text.replace(/-/g, "/")).getTime()
  return Number.isNaN(timestamp) ? 0 : timestamp
}

function formatPostTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(5, 16) : ""
}

function calculateHotScore({ likeCount, commentCount, viewCount, isTop, isEssence, sortTime }) {
  const now = Date.now()
  const freshnessHours = sortTime ? Math.max(0, (now - sortTime) / 36e5) : 0
  const freshnessBonus = Math.max(0, 18 - Math.min(freshnessHours, 18))
  return Math.round(
    normalizeNumber(likeCount) * 4
      + normalizeNumber(commentCount) * 6
      + normalizeNumber(viewCount) * 0.15
      + normalizeNumber(isTop) * 12
      + normalizeNumber(isEssence) * 10
      + freshnessBonus
  )
}

function buildPermissionHint(canPost, canComment) {
  if (canPost && canComment) return ""
  if (!canPost && !canComment) return "当前仅可浏览与点赞，暂不能发帖和评论。"
  if (!canPost) return "当前可评论和点赞，暂不能发帖。"
  return "当前可发帖和点赞，暂不能评论。"
}

function buildEmptyState(feedMode, keyword, selectedCategory) {
  if (keyword || selectedCategory) {
    return {
      emptyTitle: "没有找到匹配帖子",
      emptyDesc: "换个关键词或分类再试试。"
    }
  }
  if (feedMode === "essence") {
    return {
      emptyTitle: "暂无精华帖子",
      emptyDesc: "优质内容会优先展示在这里。"
    }
  }
  if (feedMode === "latest") {
    return {
      emptyTitle: "暂无最新讨论",
      emptyDesc: "稍后回来看看新的交流内容。"
    }
  }
  if (feedMode === "hot") {
    return {
      emptyTitle: "暂无热议内容",
      emptyDesc: "等大家多参与几轮讨论，这里会更热闹。"
    }
  }
  if (feedMode === "mine") {
    return {
      emptyTitle: "你还没有发过帖子",
      emptyDesc: "点击右下角发帖按钮，开始第一次分享。"
    }
  }
  return {
    emptyTitle: "暂无帖子",
    emptyDesc: "点击右下角加号，发布第一条内容。"
  }
}

function sortPostsByLatest(list) {
  return [...list].sort((left, right) => {
    if ((right.sortTime || 0) !== (left.sortTime || 0)) {
      return (right.sortTime || 0) - (left.sortTime || 0)
    }
    return `${right.id}`.localeCompare(`${left.id}`)
  })
}

function sortPostsByHot(list) {
  return [...list].sort((left, right) => {
    if ((right.hotScore || 0) !== (left.hotScore || 0)) {
      return (right.hotScore || 0) - (left.hotScore || 0)
    }
    return (right.sortTime || 0) - (left.sortTime || 0)
  })
}

function buildViewState(allPosts, feedMode, keyword, selectedCategory) {
  const recommendedPosts = sortPostsByLatest(allPosts.filter((item) => item.isTop || item.isEssence)).slice(0, 3)
  const hotCandidates = sortPostsByHot(allPosts.filter((item) => !item.isTop && !item.isEssence))
  const hotPosts = hotCandidates.filter((item) => !recommendedPosts.some((post) => post.id === item.id)).slice(0, 3)

  let posts = []
  let listTitle = "最新更新"

  if (feedMode === "essence") {
    posts = sortPostsByLatest(allPosts.filter((item) => item.isEssence))
    listTitle = "精华帖子"
  } else if (feedMode === "latest") {
    posts = sortPostsByLatest(allPosts)
    listTitle = "最新讨论"
  } else if (feedMode === "hot") {
    posts = sortPostsByHot(allPosts)
    listTitle = "热度榜单"
  } else if (feedMode === "mine") {
    posts = sortPostsByLatest(allPosts.filter((item) => item.isMine))
    listTitle = "我的帖子"
  } else {
    const hiddenIds = new Set([...recommendedPosts, ...hotPosts].map((item) => item.id))
    posts = sortPostsByLatest(allPosts.filter((item) => !hiddenIds.has(item.id)))
    listTitle = "最新更新"
  }

  const hasVisiblePosts = feedMode === "all"
    ? (recommendedPosts.length > 0 || hotPosts.length > 0 || posts.length > 0)
    : posts.length > 0

  return {
    recommendedPosts: feedMode === "all" ? recommendedPosts : [],
    hotPosts: feedMode === "all" ? hotPosts : [],
    posts,
    hasVisiblePosts,
    listTitle,
    ...buildEmptyState(feedMode, keyword, selectedCategory)
  }
}

function normalizeCategories(list) {
  const rows = Array.isArray(list) ? list : []
  return rows.map((item, index) => ({
    id: Number(item.id ?? item.ID ?? index + 1),
    name: item.name || item.NAME || "未命名"
  }))
}

function normalizeForumStats(data = {}) {
  return {
    totalPosts: normalizeNumber(data.totalPosts),
    totalComments: normalizeNumber(data.totalComments),
    categoryCount: normalizeNumber(data.categoryCount),
    featuredPostCount: normalizeNumber(data.featuredPostCount),
    activeUsers: normalizeNumber(data.activeUsers),
    myPostCount: normalizeNumber(data.myPostCount),
    myCommentCount: normalizeNumber(data.myCommentCount),
    myReceivedLikeCount: normalizeNumber(data.myReceivedLikeCount)
  }
}

function normalizePosts(list, currentUserId) {
  const rows = Array.isArray(list) ? list : []
  const normalizedUserId = `${currentUserId || ""}`

  return rows.map((item, index) => {
    const imageList = normalizeImageList(item.images)
    const isTop = normalizeNumber(item.isTop || item.IS_TOP)
    const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE)
    const studentName = item.studentName || item.student_name || "同学"
    const studentId = `${item.studentId || item.student_id || ""}`
    const createRaw = item.createTime || item.create_time || ""
    const sortTime = extractSortTime(createRaw)
    const likeCount = normalizeNumber(item.likeCount)
    const commentCount = normalizeNumber(item.commentCount)
    const viewCount = normalizeNumber(item.viewCount)
    const hotScore = calculateHotScore({
      likeCount,
      commentCount,
      viewCount,
      isTop,
      isEssence,
      sortTime
    })

    return {
      id: `${item.id || item.ID || index}`,
      title: item.title || "未命名帖子",
      content: item.content || "",
      previewContent: buildContentPreview(item.content),
      images: item.images || "",
      imageList: imageList.slice(0, 3),
      imageOverflow: Math.max(0, imageList.length - 3),
      categoryId: `${item.categoryId || item.category_id || ""}`,
      categoryName: item.categoryName || item.category_name || item.name || item.NAME || "未分类",
      studentId,
      studentName,
      avatarText: buildAvatarText(studentName),
      createTime: formatPostTime(createRaw),
      sortTime,
      viewCount,
      commentCount,
      likeCount,
      hotScore,
      isTop,
      isEssence,
      isLiked: !!item.isLiked,
      liking: false,
      isMine: !!normalizedUserId && studentId === normalizedUserId,
      featuredLabel: isTop ? "置顶推荐" : (isEssence ? "精选内容" : ""),
      hotLabel: hotScore >= 60 ? "热议中" : (hotScore >= 35 ? "讨论中" : "")
    }
  })
}

function buildPostRequestData(selectedCategory, keyword) {
  const loginUser = app.globalData.loginUser || {}
  return {
    page: 1,
    pageSize: 100,
    ...(selectedCategory ? { categoryId: Number(selectedCategory) } : {}),
    ...(keyword ? { keyword } : {}),
    ...(loginUser.id ? { studentId: loginUser.id } : {})
  }
}

async function uploadImages(tempFiles = []) {
  const imageUrls = []
  for (const file of tempFiles) {
    const result = await uploadFile({
      url: "/upload",
      filePath: file.tempFilePath,
      silentError: true
    })
    if (!isSuccess(result) || !result?.data) {
      throw new Error(result?.msg || "图片上传失败")
    }
    imageUrls.push(result.data)
  }
  return imageUrls
}

Page({
  data: {
    currentUserId: "",
    categories: [],
    selectedCategory: "",
    keyword: "",
    feedMode: "all",
    allPosts: [],
    recommendedPosts: [],
    hotPosts: [],
    posts: [],
    hasVisiblePosts: false,
    listTitle: "最新更新",
    emptyTitle: "暂无帖子",
    emptyDesc: "点击右下角加号，发布第一条内容。",
    forumStats: normalizeForumStats(),
    canPost: true,
    canComment: true,
    permissionHint: "",
    loading: false,
    postFormVisible: false,
    postForm: {
      title: "",
      content: "",
      categoryId: "",
      images: []
    },
    publishing: false,
    uploadingPostImages: false
  },
  onShow() {
    if (!this.ensureLogin()) return

    const currentUserId = `${app.globalData.loginUser?.id || ""}`
    this.setData({ currentUserId })

    if (!this.initialized) {
      this.initialized = true
      this.loadInitialData()
      return
    }

    Promise.all([
      this.loadPermission(),
      this.loadStats(),
      this.loadPosts()
    ])
  },
  ensureLogin() {
    if (app.globalData.loginUser) return true
    wx.reLaunch({ url: "/pages/login/index" })
    return false
  },
  syncPostSections(nextAllPosts = this.data.allPosts, nextFeedMode = this.data.feedMode) {
    const nextState = buildViewState(nextAllPosts, nextFeedMode, this.data.keyword, this.data.selectedCategory)
    this.setData({
      allPosts: nextAllPosts,
      feedMode: nextFeedMode,
      ...nextState
    })
  },
  updatePostItem(postId, updater) {
    const nextAllPosts = this.data.allPosts.map((item) => {
      if (`${item.id}` !== `${postId}`) return item
      return updater({ ...item })
    })
    this.syncPostSections(nextAllPosts)
  },
  async loadInitialData() {
    await Promise.all([
      this.loadCategories(),
      this.loadPermission(),
      this.loadStats()
    ])
    await this.loadPosts()
    wx.stopPullDownRefresh()
  },
  async loadCategories() {
    try {
      const result = await request({
        url: "/mobile/forum/categories",
        silentError: true
      })
      if (!isSuccess(result)) {
        this.setData({ categories: [] })
        return
      }
      const categories = normalizeCategories(result.data?.rows || result.data || [])
      this.setData({ categories })
    } catch (error) {
      this.setData({ categories: [] })
    }
  },
  async loadPermission() {
    const userId = app.globalData.loginUser?.id
    if (!userId) return
    try {
      const result = await request({
        url: `/mobile/forum/permission/${userId}`,
        silentError: true
      })
      if (!isSuccess(result)) return
      const canPost = result.data?.canPost !== false
      const canComment = result.data?.canComment !== false
      this.setData({
        canPost,
        canComment,
        permissionHint: buildPermissionHint(canPost, canComment)
      })
    } catch (error) {
    }
  },
  async loadStats() {
    const userId = app.globalData.loginUser?.id
    try {
      const result = await request({
        url: "/mobile/forum/stats",
        data: userId ? { studentId: userId } : {},
        silentError: true
      })
      if (!isSuccess(result)) {
        this.setData({ forumStats: normalizeForumStats() })
        return
      }
      this.setData({
        forumStats: normalizeForumStats(result.data || {})
      })
    } catch (error) {
      this.setData({ forumStats: normalizeForumStats() })
    }
  },
  async loadPosts() {
    this.setData({ loading: true })
    try {
      const result = await request({
        url: "/mobile/forum/posts",
        data: buildPostRequestData(this.data.selectedCategory, this.data.keyword),
        silentError: true
      })
      if (!isSuccess(result)) {
        this.syncPostSections([])
        return
      }
      this.syncPostSections(normalizePosts(result.data?.rows || result.data || [], this.data.currentUserId))
    } catch (error) {
      this.syncPostSections([])
    } finally {
      this.setData({ loading: false })
      wx.stopPullDownRefresh()
    }
  },
  handleKeywordInput(event) {
    this.setData({ keyword: event.detail.value || "" })
  },
  handleSearch() {
    this.loadPosts()
  },
  handleClearSearch() {
    if (!this.data.keyword && !this.data.selectedCategory) return
    this.setData({
      keyword: "",
      selectedCategory: ""
    })
    this.loadPosts()
  },
  handleSelectCategory(event) {
    const { id } = event.currentTarget.dataset
    this.setData({
      selectedCategory: `${id || ""}` === `${this.data.selectedCategory}` ? "" : `${id || ""}`
    })
    this.loadPosts()
  },
  handleSelectFeedMode(event) {
    const { mode } = event.currentTarget.dataset
    if (!mode || mode === this.data.feedMode) return
    this.syncPostSections(this.data.allPosts, mode)
  },
  handleViewPost(event) {
    const { id } = event.currentTarget.dataset
    if (!id) return
    wx.navigateTo({
      url: `/pages/student/forum-detail/index?id=${id}`
    })
  },
  async handleLikePost(event) {
    const postId = `${event.currentTarget.dataset.id || ""}`
    if (!postId) return

    const currentPost = this.data.allPosts.find((item) => `${item.id}` === postId)
    if (!currentPost || currentPost.liking) return

    const loginUser = app.globalData.loginUser || {}
    const nextLiked = !currentPost.isLiked
    const nextLikeCount = Math.max(0, currentPost.likeCount + (nextLiked ? 1 : -1))
    const shouldUpdateMineLikes = currentPost.isMine
    const previousMineLikes = this.data.forumStats.myReceivedLikeCount

    this.updatePostItem(postId, (post) => ({
      ...post,
      liking: true,
      isLiked: nextLiked,
      likeCount: nextLikeCount
    }))

    if (shouldUpdateMineLikes) {
      this.setData({
        "forumStats.myReceivedLikeCount": Math.max(0, previousMineLikes + (nextLiked ? 1 : -1))
      })
    }

    try {
      const result = await request({
        url: "/mobile/forum/like",
        method: "POST",
        data: {
          postId: Number(postId),
          studentId: loginUser.id
        }
      })
      if (!isSuccess(result)) {
        this.updatePostItem(postId, (post) => ({
          ...post,
          liking: false,
          isLiked: currentPost.isLiked,
          likeCount: currentPost.likeCount
        }))
        if (shouldUpdateMineLikes) {
          this.setData({ "forumStats.myReceivedLikeCount": previousMineLikes })
        }
        wx.showToast({ title: result?.msg || "操作失败", icon: "none" })
        return
      }
      this.updatePostItem(postId, (post) => ({
        ...post,
        liking: false
      }))
    } catch (error) {
      this.updatePostItem(postId, (post) => ({
        ...post,
        liking: false,
        isLiked: currentPost.isLiked,
        likeCount: currentPost.likeCount
      }))
      if (shouldUpdateMineLikes) {
        this.setData({ "forumStats.myReceivedLikeCount": previousMineLikes })
      }
    }
  },
  handleOpenPostForm() {
    if (!this.data.canPost) {
      wx.showToast({
        title: "当前账号暂无发帖权限",
        icon: "none"
      })
      return
    }
    if (!this.data.categories.length) {
      this.loadCategories()
    }
    this.setData({ postFormVisible: true })
  },
  handleClosePostForm() {
    this.setData({ postFormVisible: false })
  },
  handleStopPropagation() {
  },
  handleSelectPublishCategory(event) {
    const { id } = event.currentTarget.dataset
    this.setData({
      "postForm.categoryId": `${id || ""}`
    })
  },
  handlePostFieldInput(event) {
    const { field } = event.currentTarget.dataset
    this.setData({
      [`postForm.${field}`]: event.detail.value || ""
    })
  },
  handlePreviewSelectedPostImage(event) {
    const { current } = event.currentTarget.dataset
    const urls = this.data.postForm.images || []
    if (!current || !urls.length) return
    wx.previewImage({ current, urls })
  },
  handleRemovePostImage(event) {
    const index = Number(event.currentTarget.dataset.index)
    if (Number.isNaN(index)) return
    const nextImages = [...this.data.postForm.images]
    nextImages.splice(index, 1)
    this.setData({
      "postForm.images": nextImages
    })
  },
  handleChoosePostImages() {
    if (!this.data.canPost) {
      wx.showToast({ title: "当前账号暂无发帖权限", icon: "none" })
      return
    }
    if (this.data.uploadingPostImages) return

    const remainCount = 9 - this.data.postForm.images.length
    if (remainCount <= 0) {
      wx.showToast({ title: "最多上传 9 张图片", icon: "none" })
      return
    }

    wx.chooseMedia({
      count: Math.min(remainCount, 9),
      mediaType: ["image"],
      sizeType: ["compressed"],
      sourceType: ["album", "camera"],
      success: async (res) => {
        const tempFiles = res.tempFiles || []
        if (!tempFiles.length) return
        this.setData({ uploadingPostImages: true })
        wx.showLoading({ title: "上传中", mask: true })
        try {
          const imageUrls = await uploadImages(tempFiles)
          this.setData({
            "postForm.images": [...this.data.postForm.images, ...imageUrls]
          })
        } catch (error) {
          wx.showToast({
            title: error?.message || "图片上传失败",
            icon: "none"
          })
        } finally {
          wx.hideLoading()
          this.setData({ uploadingPostImages: false })
        }
      }
    })
  },
  async handlePublish() {
    const { title, content, categoryId, images } = this.data.postForm
    const cleanTitle = `${title || ""}`.trim()
    const cleanContent = `${content || ""}`.trim()

    if (!cleanTitle || !cleanContent || !categoryId) {
      wx.showToast({
        title: "请填写完整帖子信息",
        icon: "none"
      })
      return
    }
    if (cleanTitle.length > 50) {
      wx.showToast({ title: "标题最多 50 个字", icon: "none" })
      return
    }
    if (cleanContent.length > 2000) {
      wx.showToast({ title: "正文最多 2000 个字", icon: "none" })
      return
    }
    if (this.data.publishing || this.data.uploadingPostImages) return

    const loginUser = app.globalData.loginUser || {}
    this.setData({ publishing: true })
    try {
      const result = await request({
        url: "/mobile/forum/posts",
        method: "POST",
        data: {
          title: cleanTitle,
          content: cleanContent,
          categoryId: Number(categoryId),
          images: (images || []).join(","),
          studentId: loginUser.id,
          studentName: loginUser.name || loginUser.username || "同学"
        }
      })
      if (!isSuccess(result)) {
        wx.showToast({
          title: result?.msg || "发布失败",
          icon: "none"
        })
        return
      }

      wx.showToast({ title: "发布成功", icon: "success" })
      this.setData({
        postFormVisible: false,
        postForm: {
          title: "",
          content: "",
          categoryId: "",
          images: []
        }
      })

      await Promise.all([
        this.loadStats(),
        this.loadPosts()
      ])
      this.syncPostSections(this.data.allPosts, "mine")
    } catch (error) {
    } finally {
      this.setData({ publishing: false })
    }
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadInitialData()
  }
})
