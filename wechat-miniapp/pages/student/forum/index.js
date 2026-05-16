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

function formatCommentTime(value) {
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

function formatBanEndTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(0, 16) : ""
}

function buildPermissionHint(canPost, canComment, isBanned, banReason, banEndTime) {
  if (isBanned) {
    const parts = ["当前账号已被封禁，暂不能发帖和评论。"]
    if (banReason) {
      parts.push(`原因：${banReason}`)
    }
    if (banEndTime) {
      parts.push(`解封时间：${banEndTime}`)
    } else {
      parts.push("封禁时长：永久")
    }
    return parts.join(" ")
  }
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
    if (normalizeNumber(right.isTop) !== normalizeNumber(left.isTop)) {
      return normalizeNumber(right.isTop) - normalizeNumber(left.isTop)
    }
    if (normalizeNumber(right.isEssence) !== normalizeNumber(left.isEssence)) {
      return normalizeNumber(right.isEssence) - normalizeNumber(left.isEssence)
    }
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
    const hiddenIds = new Set(recommendedPosts.map((item) => item.id))
    posts = sortPostsByLatest(allPosts.filter((item) => !hiddenIds.has(item.id)))
    listTitle = "最新更新"
  }

  const hasVisiblePosts = feedMode === "all"
    ? (recommendedPosts.length > 0 || posts.length > 0)
    : posts.length > 0

  return {
    recommendedPosts: feedMode === "all" ? recommendedPosts : [],
    hotPosts: [],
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

function normalizeMyComments(list, postMap = {}) {
  return (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id || item.ID || index}`,
    postId: `${item.postId || item.post_id || item.topicId || item.topic_id || ""}`,
    postTitle: item.postTitle || item.post_title || postMap[`${item.postId || item.post_id || item.topicId || item.topic_id || ""}`]?.title || "帖子评论",
    previewContent: buildContentPreview(item.content || item.CONTENT || ""),
    createTime: formatCommentTime(item.createTime || item.create_time || item.CREATE_TIME || "")
  }))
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
    isBanned: false,
    banReason: "",
    banEndTime: "",
    permissionHint: "",
    loading: false,
    myForumVisible: false,
    myPosts: [],
    myComments: [],
    deletingPostId: "",
    deletingCommentId: "",
    postFormVisible: false,
    postForm: {
      title: "",
      content: "",
      categoryId: "",
      images: []
    },
    publishing: false,
    uploadingPostImages: false,
    unreadCount: 0,
    notificationsVisible: false,
    notifications: [],
    notificationsLoading: false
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
      this.loadPosts(),
      this.loadUnreadCount()
    ])

    if (this.data.myForumVisible) {
      this.loadMyForumData()
    }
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
      myPosts: sortPostsByLatest(nextAllPosts.filter((item) => item.isMine)),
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
      this.loadStats(),
      this.loadUnreadCount()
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
      const isBanned = Number(result.data?.isBanned || 0) === 1
      const banReason = `${result.data?.banReason || ""}`.trim()
      const banEndTime = formatBanEndTime(result.data?.banEndTime)
      this.setData({
        canPost,
        canComment,
        isBanned,
        banReason,
        banEndTime,
        permissionHint: buildPermissionHint(canPost, canComment, isBanned, banReason, banEndTime)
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
  async loadMyForumData() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return

    try {
      const [postResult, commentResult] = await Promise.all([
        request({
          url: "/mobile/forum/mine/posts",
          data: {
            studentId,
            page: 1,
            pageSize: 100
          },
          silentError: true
        }),
        request({
          url: "/mobile/forum/mine/comments",
          data: {
            studentId,
            page: 1,
            pageSize: 100
          },
          silentError: true
        })
      ])

      const myPosts = isSuccess(postResult)
        ? normalizePosts(postResult.data || [], this.data.currentUserId)
        : sortPostsByLatest(this.data.allPosts.filter((item) => item.isMine))
      const postMap = myPosts.reduce((accumulator, item) => {
        accumulator[item.id] = item
        return accumulator
      }, {})

      this.setData({
        myPosts: sortPostsByLatest(myPosts),
        myComments: isSuccess(commentResult) ? normalizeMyComments(commentResult.data || [], postMap) : []
      })
    } catch (error) {
      this.setData({
        myPosts: sortPostsByLatest(this.data.allPosts.filter((item) => item.isMine)),
        myComments: []
      })
    }
  },
  handleKeywordInput(event) {
    this.setData({ keyword: event.detail.value || "" })
  },
  handleSearch() {
    this.loadPosts()
  },
  handleClearSearch() {
    this.setData({ keyword: "" })
    this.loadPosts()
  },
  handleSelectCategory(event) {
    const categoryId = `${event.currentTarget.dataset.id || ""}`
    this.setData({ selectedCategory: categoryId })
    this.loadPosts()
  },
  handleSelectFeedMode(event) {
    const mode = `${event.currentTarget.dataset.mode || "all"}`
    this.syncPostSections(this.data.allPosts, mode)
  },
  handleViewPost(event) {
    const id = `${event.currentTarget.dataset.id || ""}`
    if (!id) return
    wx.navigateTo({
      url: `/pages/student/forum-detail/index?id=${id}`
    })
  },
  handleViewMyCommentPost(event) {
    const postId = `${event.currentTarget.dataset.postId || ""}`
    if (!postId) return
    this.handleCloseMyForum()
    wx.navigateTo({
      url: `/pages/student/forum-detail/index?id=${postId}`
    })
  },
  async handleLikePost(event) {
    const postId = `${event.currentTarget.dataset.id || ""}`
    if (!postId) return

    const target = this.data.allPosts.find((item) => `${item.id}` === postId)
    if (!target || target.liking) return

    this.updatePostItem(postId, (item) => ({ ...item, liking: true }))

    try {
      const result = await request({
        url: "/mobile/forum/posts/like",
        method: "POST",
        data: {
          postId: Number(postId),
          studentId: app.globalData.loginUser?.id
        },
        silentError: true
      })

      if (!isSuccess(result)) {
        throw new Error(result?.msg || "点赞失败")
      }

      this.updatePostItem(postId, (item) => {
        const nextLiked = !item.isLiked
        const nextLikeCount = Math.max(0, normalizeNumber(item.likeCount) + (nextLiked ? 1 : -1))
        const nextHotScore = calculateHotScore({
          likeCount: nextLikeCount,
          commentCount: item.commentCount,
          viewCount: item.viewCount,
          isTop: item.isTop,
          isEssence: item.isEssence,
          sortTime: item.sortTime
        })
        return {
          ...item,
          isLiked: nextLiked,
          likeCount: nextLikeCount,
          hotScore: nextHotScore,
          hotLabel: nextHotScore >= 60 ? "热议中" : (nextHotScore >= 35 ? "讨论中" : ""),
          liking: false
        }
      })
    } catch (error) {
      this.updatePostItem(postId, (item) => ({ ...item, liking: false }))
      wx.showToast({
        title: error?.message || "点赞失败",
        icon: "none"
      })
    }
  },
  handleOpenMyForum() {
    this.setData({ myForumVisible: true })
    this.loadMyForumData()
  },
  handleCloseMyForum() {
    this.setData({ myForumVisible: false })
  },
  async handleDeletePost(event) {
    const postId = `${event.currentTarget.dataset.id || ""}`
    if (!postId || this.data.deletingPostId) return

    const confirmed = await new Promise((resolve) => {
      wx.showModal({
        title: "删除帖子",
        content: "删除后不可恢复，确认删除这篇帖子吗？",
        success: (res) => resolve(!!res.confirm),
        fail: () => resolve(false)
      })
    })

    if (!confirmed) return

    this.setData({ deletingPostId: postId })
    wx.showLoading({ title: "删除中", mask: true })

    try {
      const result = await request({
        url: `/mobile/forum/posts/${postId}`,
        method: "DELETE",
        data: {
          studentId: app.globalData.loginUser?.id
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "删除失败")
      }

      const nextPosts = this.data.allPosts.filter((item) => `${item.id}` !== postId)
      this.syncPostSections(nextPosts)
      this.setData({
        myComments: this.data.myComments.filter((item) => `${item.postId}` !== postId)
      })
      wx.showToast({ title: "删除成功", icon: "success" })
    } catch (error) {
      wx.showToast({
        title: error?.message || "删除失败",
        icon: "none"
      })
    } finally {
      wx.hideLoading()
      this.setData({ deletingPostId: "" })
    }
  },
  async handleDeleteComment(event) {
    const commentId = `${event.currentTarget.dataset.id || ""}`
    if (!commentId || this.data.deletingCommentId) return

    const confirmed = await new Promise((resolve) => {
      wx.showModal({
        title: "删除评论",
        content: "删除后不可恢复，确认删除这条评论吗？",
        success: (res) => resolve(!!res.confirm),
        fail: () => resolve(false)
      })
    })

    if (!confirmed) return

    this.setData({ deletingCommentId: commentId })
    wx.showLoading({ title: "删除中", mask: true })

    try {
      const result = await request({
        url: `/mobile/forum/comments/${commentId}`,
        method: "DELETE",
        data: {
          studentId: app.globalData.loginUser?.id
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "删除失败")
      }
      this.setData({
        myComments: this.data.myComments.filter((item) => `${item.id}` !== commentId)
      })
      wx.showToast({ title: "删除成功", icon: "success" })
    } catch (error) {
      wx.showToast({
        title: error?.message || "删除失败",
        icon: "none"
      })
    } finally {
      wx.hideLoading()
      this.setData({ deletingCommentId: "" })
    }
  },
  handleOpenPostForm() {
    if (!this.data.canPost) {
      wx.showToast({ title: "当前账号暂无发帖权限", icon: "none" })
      return
    }
    this.setData({ postFormVisible: true })
  },
  handleClosePostForm() {
    if (this.data.publishing || this.data.uploadingPostImages) return
    this.setData({
      postFormVisible: false,
      postForm: {
        title: "",
        content: "",
        categoryId: "",
        images: []
      }
    })
  },
  handleStopPropagation() {
  },
  handlePostFieldInput(event) {
    const field = `${event.currentTarget.dataset.field || ""}`
    if (!field) return
    const value = event.detail.value || ""
    this.setData({
      [`postForm.${field}`]: value
    })
  },
  handleSelectPublishCategory(event) {
    const categoryId = `${event.currentTarget.dataset.id || ""}`
    this.setData({
      "postForm.categoryId": categoryId
    })
  },
  handleChoosePostImages() {
    if (this.data.uploadingPostImages) return
    const remainCount = 6 - this.data.postForm.images.length
    if (remainCount <= 0) {
      wx.showToast({ title: "最多上传 6 张图片", icon: "none" })
      return
    }

    wx.chooseMedia({
      count: remainCount,
      mediaType: ["image"],
      sizeType: ["compressed"],
      sourceType: ["album", "camera"],
      success: async (res) => {
        const tempFiles = Array.isArray(res.tempFiles) ? res.tempFiles : []
        if (!tempFiles.length) return
        this.setData({ uploadingPostImages: true })
        wx.showLoading({ title: "上传中", mask: true })
        try {
          const imageUrls = await uploadImages(tempFiles)
          this.setData({
            "postForm.images": [...this.data.postForm.images, ...imageUrls].slice(0, 6)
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
  handleRemovePostImage(event) {
    const index = Number(event.currentTarget.dataset.index)
    if (Number.isNaN(index)) return
    const nextImages = [...this.data.postForm.images]
    nextImages.splice(index, 1)
    this.setData({
      "postForm.images": nextImages
    })
  },
  async handleSubmitPost() {
    if (!this.data.canPost) {
      wx.showToast({ title: "当前账号暂无发帖权限", icon: "none" })
      return
    }
    if (this.data.publishing || this.data.uploadingPostImages) return

    const title = `${this.data.postForm.title || ""}`.trim()
    const content = `${this.data.postForm.content || ""}`.trim()
    const categoryId = `${this.data.postForm.categoryId || ""}`

    if (!title) {
      wx.showToast({ title: "请输入帖子标题", icon: "none" })
      return
    }
    if (!content) {
      wx.showToast({ title: "请输入帖子内容", icon: "none" })
      return
    }
    if (!categoryId) {
      wx.showToast({ title: "请选择帖子分类", icon: "none" })
      return
    }

    this.setData({ publishing: true })
    wx.showLoading({ title: "发布中", mask: true })

    try {
      const loginUser = app.globalData.loginUser || {}
      const result = await request({
        url: "/mobile/forum/posts",
        method: "POST",
        data: {
          title,
          content,
          categoryId: Number(categoryId),
          studentId: loginUser.id,
          studentName: loginUser.name || loginUser.username || "同学",
          images: this.data.postForm.images.join(",")
        },
        silentError: true
      })

      if (!isSuccess(result)) {
        throw new Error(result?.msg || "发布失败")
      }

      wx.showToast({
        title: "发布成功",
        icon: "success"
      })
      this.handleClosePostForm()
      await Promise.all([
        this.loadStats(),
        this.loadPosts()
      ])
    } catch (error) {
      wx.showToast({
        title: error?.message || "发布失败",
        icon: "none"
      })
    } finally {
      wx.hideLoading()
      this.setData({ publishing: false })
    }
  },
  onPullDownRefresh() {
    if (!this.ensureLogin()) {
      wx.stopPullDownRefresh()
      return
    }
    this.loadInitialData()
  },
  async loadUnreadCount() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      const result = await request({
        url: "/mobile/forum/notifications/unread-count",
        data: { studentId },
        silentError: true
      })
      if (!isSuccess(result)) return
      this.setData({ unreadCount: normalizeNumber(result.data?.unread) })
    } catch (error) {
    }
  },
  async loadNotifications() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    this.setData({ notificationsLoading: true })
    try {
      const result = await request({
        url: "/mobile/forum/notifications/list",
        data: { studentId, page: 1, pageSize: 50 },
        silentError: true
      })
      const list = isSuccess(result) ? (Array.isArray(result.data) ? result.data : []) : []
      const notifications = list.map((item, index) => ({
        id: `${item.id || index}`,
        type: item.type || "comment",
        postId: `${item.postId || ""}`,
        commentId: `${item.commentId || ""}`,
        fromUserId: `${item.fromUserId || ""}`,
        fromUserName: item.fromUserName || "同学",
        contentPreview: item.contentPreview || "",
        postTitle: item.postTitle || (item.type === "ban" || item.type === "unban" ? "论坛权限通知" : "帖子"),
        isRead: normalizeNumber(item.isRead) === 1,
        createTime: formatCommentTime(item.createTime || "")
      }))
      this.setData({ notifications })
    } catch (error) {
      this.setData({ notifications: [] })
    } finally {
      this.setData({ notificationsLoading: false })
    }
  },
  handleOpenNotifications() {
    this.setData({ notificationsVisible: true })
    this.loadNotifications()
  },
  handleCloseNotifications() {
    this.setData({ notificationsVisible: false })
    this.loadUnreadCount()
  },
  async handleTapNotification(event) {
    const id = `${event.currentTarget.dataset.id || ""}`
    const postId = `${event.currentTarget.dataset.postId || ""}`
    const type = `${event.currentTarget.dataset.type || ""}`
    const studentId = app.globalData.loginUser?.id
    if (id && studentId) {
      try {
        await request({
          url: `/mobile/forum/notifications/${id}/read?studentId=${encodeURIComponent(studentId)}`,
          method: "PUT",
          silentError: true
        })
      } catch (error) {
      }
    }
    if (type === "ban" || type === "unban" || !postId) {
      this.loadNotifications()
      this.loadPermission()
      this.loadUnreadCount()
      return
    }
    this.setData({ notificationsVisible: false })
    wx.navigateTo({
      url: `/pages/student/forum-detail/index?id=${postId}`
    })
  },
  async handleMarkAllRead() {
    const studentId = app.globalData.loginUser?.id
    if (!studentId) return
    try {
      await request({
        url: `/mobile/forum/notifications/read-all?studentId=${encodeURIComponent(studentId)}`,
        method: "PUT",
        silentError: true
      })
      const notifications = this.data.notifications.map((item) => ({ ...item, isRead: true }))
      this.setData({ notifications, unreadCount: 0 })
      wx.showToast({ title: "已全部标记已读", icon: "success" })
    } catch (error) {
    }
  }
})
