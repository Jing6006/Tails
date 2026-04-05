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

function buildViewState(allPosts, feedMode, keyword, selectedCategory) {
  const recommendedPosts = allPosts.filter((item) => item.isTop || item.isEssence)
  const regularPosts = allPosts.filter((item) => !item.isTop && !item.isEssence)

  let posts = []
  let listTitle = "最新讨论"

  if (feedMode === "essence") {
    posts = allPosts.filter((item) => item.isEssence)
    listTitle = "精华帖子"
  } else if (feedMode === "latest") {
    posts = sortPostsByLatest(allPosts)
    listTitle = "最新讨论"
  } else {
    posts = regularPosts
    listTitle = "最新讨论"
  }

  const hasVisiblePosts = feedMode === "all"
    ? (recommendedPosts.length > 0 || posts.length > 0)
    : posts.length > 0

  return {
    recommendedPosts: feedMode === "all" ? recommendedPosts : [],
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

function normalizePosts(list) {
  const rows = Array.isArray(list) ? list : []
  return rows.map((item, index) => {
    const imageList = normalizeImageList(item.images)
    const isTop = Number(item.isTop || item.IS_TOP || 0)
    const isEssence = Number(item.isEssence || item.IS_ESSENCE || 0)
    const studentName = item.studentName || item.student_name || "同学"
    const createRaw = item.createTime || item.create_time || ""

    return {
      id: `${item.id || item.ID || index}`,
      title: item.title || "未命名帖子",
      content: item.content || "",
      previewContent: buildContentPreview(item.content),
      images: item.images || "",
      imageList: imageList.slice(0, 3),
      imageOverflow: Math.max(0, imageList.length - 3),
      categoryName: item.categoryName || item.category_name || item.name || item.NAME || "未分类",
      studentName,
      avatarText: buildAvatarText(studentName),
      createTime: formatPostTime(createRaw),
      sortTime: extractSortTime(createRaw),
      viewCount: Number(item.viewCount || 0),
      commentCount: Number(item.commentCount || 0),
      likeCount: Number(item.likeCount || 0),
      isTop,
      isEssence,
      isLiked: !!item.isLiked,
      liking: false,
      featuredLabel: isTop ? "置顶推荐" : (isEssence ? "精选内容" : "")
    }
  })
}

function buildPostRequestData(selectedCategory, keyword) {
  return {
    page: 1,
    pageSize: 100,
    ...(selectedCategory ? { categoryId: Number(selectedCategory) } : {}),
    ...(keyword ? { keyword } : {})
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
    categories: [],
    selectedCategory: "",
    keyword: "",
    feedMode: "all",
    allPosts: [],
    recommendedPosts: [],
    posts: [],
    hasVisiblePosts: false,
    listTitle: "最新讨论",
    emptyTitle: "暂无帖子",
    emptyDesc: "点击右下角加号，发布第一条内容。",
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
    if (!this.initialized) {
      this.initialized = true
      this.loadInitialData()
      return
    }
    Promise.all([
      this.loadPermission(),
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
      this.loadPermission()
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
      this.syncPostSections(normalizePosts(result.data?.rows || result.data || []))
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

    this.updatePostItem(postId, (post) => ({
      ...post,
      liking: true,
      isLiked: nextLiked,
      likeCount: nextLikeCount
    }))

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
    if (!title.trim() || !content.trim() || !categoryId) {
      wx.showToast({
        title: "请填写完整帖子信息",
        icon: "none"
      })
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
          title: title.trim(),
          content: content.trim(),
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
      await this.loadPosts()
      this.syncPostSections(this.data.allPosts, "all")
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
