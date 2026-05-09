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
  if (!text) return "暂无内容"
  return text.length > 48 ? `${text.slice(0, 48)}...` : text
}

function extractSortTime(value) {
  const text = `${value || ""}`.replace("T", " ").trim()
  if (!text) return 0
  const timestamp = new Date(text.replace(/-/g, "/")).getTime()
  return Number.isNaN(timestamp) ? 0 : timestamp
}

function formatPostTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(0, 16) : "刚刚发布"
}

function formatCommentTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(5, 16) : "刚刚评论"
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

function normalizePostDetail(item = {}, currentUserId) {
  const studentName = item.studentName || item.student_name || "同学"
  const imageList = normalizeImageList(item.images)
  const studentId = `${item.studentId || item.student_id || ""}`
  const sortTime = extractSortTime(item.createTime || item.create_time || "")
  const likeCount = normalizeNumber(item.likeCount)
  const commentCount = normalizeNumber(item.commentCount)
  const viewCount = normalizeNumber(item.viewCount)
  const isTop = normalizeNumber(item.isTop || item.IS_TOP)
  const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE)

  return {
    id: `${item.id || item.ID || ""}`,
    title: item.title || "未命名帖子",
    content: item.content || "暂无内容",
    images: item.images || "",
    imageList,
    categoryId: `${item.categoryId || item.category_id || ""}`,
    categoryName: item.categoryName || item.category_name || item.name || item.NAME || "未分类",
    studentId,
    studentName,
    avatarText: buildAvatarText(studentName),
    createTime: formatPostTime(item.createTime || item.create_time || ""),
    commentCount,
    likeCount,
    viewCount,
    hotScore: calculateHotScore({
      likeCount,
      commentCount,
      viewCount,
      isTop,
      isEssence,
      sortTime
    }),
    isTop,
    isEssence,
    isLiked: !!item.isLiked,
    isMine: !!currentUserId && studentId === `${currentUserId}`
  }
}

function normalizeComments(list, currentUserId) {
  return (Array.isArray(list) ? list : []).map((item, index) => {
    const studentName = item.studentName || item.student_name || item.STUDENT_NAME || "同学"
    const studentId = `${item.studentId || item.student_id || item.STUDENT_ID || ""}`
    return {
      id: `${item.id || item.ID || index}`,
      studentName,
      studentId,
      avatarText: buildAvatarText(studentName),
      content: item.content || item.CONTENT || "",
      image: item.image || item.IMAGE || item.images || item.img || "",
      createTime: formatCommentTime(item.createTime || item.create_time || item.CREATE_TIME || ""),
      isMine: !!currentUserId && studentId === `${currentUserId}`
    }
  })
}

function normalizeRelatedPosts(list, currentPostId, currentUserId) {
  return (Array.isArray(list) ? list : [])
    .map((item, index) => {
      const studentName = item.studentName || item.student_name || "同学"
      const sortTime = extractSortTime(item.createTime || item.create_time || "")
      const likeCount = normalizeNumber(item.likeCount)
      const commentCount = normalizeNumber(item.commentCount)
      const viewCount = normalizeNumber(item.viewCount)
      const isTop = normalizeNumber(item.isTop || item.IS_TOP)
      const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE)
      const studentId = `${item.studentId || item.student_id || ""}`

      return {
        id: `${item.id || item.ID || index}`,
        title: item.title || "未命名帖子",
        previewContent: buildContentPreview(item.content),
        categoryName: item.categoryName || item.category_name || item.name || item.NAME || "未分类",
        studentName,
        studentId,
        createTime: formatPostTime(item.createTime || item.create_time || ""),
        likeCount,
        commentCount,
        hotScore: calculateHotScore({
          likeCount,
          commentCount,
          viewCount,
          isTop,
          isEssence,
          sortTime
        }),
        isMine: !!currentUserId && studentId === `${currentUserId}`
      }
    })
    .filter((item) => item.id !== `${currentPostId}`)
    .sort((left, right) => {
      if ((right.hotScore || 0) !== (left.hotScore || 0)) {
        return (right.hotScore || 0) - (left.hotScore || 0)
      }
      return `${right.id}`.localeCompare(`${left.id}`)
    })
}

function buildReplyPrefix(name) {
  return `回复 @${name}：`
}

async function uploadCommentImage(filePath) {
  const result = await uploadFile({
    url: "/upload",
    filePath,
    silentError: true
  })
  if (!isSuccess(result) || !result?.data) {
    throw new Error(result?.msg || "图片上传失败")
  }
  return result.data
}

Page({
  data: {
    currentUserId: "",
    postId: "",
    post: null,
    comments: [],
    relatedPosts: [],
    commentInput: "",
    commentImage: "",
    replyTarget: "",
    loading: true,
    canComment: true,
    submitting: false,
    liking: false,
    deletingPost: false,
    deletingCommentId: "",
    uploadingCommentImage: false
  },
  onLoad(options) {
    const postId = `${options?.id || ""}`
    this.setData({ postId })
  },
  onShow() {
    if (!this.ensureLogin()) return
    this.setData({
      currentUserId: `${app.globalData.loginUser?.id || ""}`
    })
    this.loadDetail()
    this.loadPermission()
  },
  ensureLogin() {
    if (app.globalData.loginUser) return true
    wx.reLaunch({ url: "/pages/login/index" })
    return false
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
      this.setData({
        canComment: result.data?.canComment !== false
      })
    } catch (error) {
    }
  },
  async loadDetail() {
    if (!this.data.postId) {
      this.setData({ loading: false })
      return
    }

    const studentId = app.globalData.loginUser?.id
    this.setData({ loading: true })

    try {
      const [postResult, commentResult] = await Promise.all([
        request({
          url: `/mobile/forum/posts/${this.data.postId}`,
          data: studentId ? { studentId } : {},
          silentError: true
        }),
        request({
          url: `/mobile/forum/comments/${this.data.postId}`,
          silentError: true
        })
      ])

      const comments = isSuccess(commentResult) ? normalizeComments(commentResult.data || [], this.data.currentUserId) : []
      const post = isSuccess(postResult)
        ? {
            ...normalizePostDetail(postResult.data || {}, this.data.currentUserId),
            commentCount: Math.max(normalizeNumber(postResult.data?.commentCount), comments.length)
          }
        : null

      this.setData({
        post,
        comments,
        relatedPosts: [],
        loading: false
      })

      if (post?.title) {
        wx.setNavigationBarTitle({ title: "帖子详情" })
      }

      if (post?.categoryId) {
        this.loadRelatedPosts(post.categoryId)
      }
    } catch (error) {
      this.setData({
        post: null,
        comments: [],
        relatedPosts: [],
        loading: false
      })
    }
  },
  async loadRelatedPosts(categoryId) {
    const studentId = app.globalData.loginUser?.id
    if (!categoryId) {
      this.setData({ relatedPosts: [] })
      return
    }

    try {
      const result = await request({
        url: "/mobile/forum/posts",
        data: {
          page: 1,
          pageSize: 6,
          categoryId: Number(categoryId),
          ...(studentId ? { studentId } : {})
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        this.setData({ relatedPosts: [] })
        return
      }
      const relatedPosts = normalizeRelatedPosts(result.data?.rows || result.data || [], this.data.postId, this.data.currentUserId)
      this.setData({
        relatedPosts: relatedPosts.slice(0, 3)
      })
    } catch (error) {
      this.setData({ relatedPosts: [] })
    }
  },
  handlePreviewImage(event) {
    const current = `${event.currentTarget.dataset.current || ""}`
    const urlsText = `${event.currentTarget.dataset.urls || ""}`
    const urls = urlsText
      .split(",")
      .map((item) => item.trim())
      .filter(Boolean)
    if (!current || !urls.length) return
    wx.previewImage({ current, urls })
  },
  handleScrollToComments() {
    wx.pageScrollTo({
      selector: "#commentSection",
      duration: 260
    })
  },
  handleCommentInput(event) {
    this.setData({ commentInput: event.detail.value || "" })
  },
  handleReplyComment(event) {
    const name = `${event.currentTarget.dataset.name || "同学"}`.trim() || "同学"
    const prefix = buildReplyPrefix(name)
    const currentValue = `${this.data.commentInput || ""}`.trim()
    const nextInput = currentValue
      ? (currentValue.startsWith(prefix) ? currentValue : `${prefix}${currentValue}`)
      : prefix

    this.setData({
      replyTarget: name,
      commentInput: nextInput
    })

    wx.pageScrollTo({
      selector: "#composePanel",
      duration: 260
    })
  },
  handleCancelReply() {
    const prefix = this.data.replyTarget ? buildReplyPrefix(this.data.replyTarget) : ""
    const nextInput = prefix && `${this.data.commentInput || ""}`.startsWith(prefix)
      ? `${this.data.commentInput || ""}`.slice(prefix.length).trim()
      : this.data.commentInput

    this.setData({
      replyTarget: "",
      commentInput: nextInput
    })
  },
  handleTapRelatedPost(event) {
    const id = `${event.currentTarget.dataset.id || ""}`
    if (!id || id === this.data.postId) return
    wx.redirectTo({
      url: `/pages/student/forum-detail/index?id=${id}`
    })
  },
  handleChooseCommentImage() {
    if (!this.data.canComment) {
      wx.showToast({ title: "当前账号暂无评论权限", icon: "none" })
      return
    }
    if (this.data.uploadingCommentImage) return
    wx.chooseMedia({
      count: 1,
      mediaType: ["image"],
      sizeType: ["compressed"],
      sourceType: ["album", "camera"],
      success: async (res) => {
        const filePath = res.tempFiles?.[0]?.tempFilePath
        if (!filePath) return
        this.setData({ uploadingCommentImage: true })
        wx.showLoading({ title: "上传中", mask: true })
        try {
          const imageUrl = await uploadCommentImage(filePath)
          this.setData({ commentImage: imageUrl })
        } catch (error) {
          wx.showToast({
            title: error?.message || "图片上传失败",
            icon: "none"
          })
        } finally {
          wx.hideLoading()
          this.setData({ uploadingCommentImage: false })
        }
      }
    })
  },
  handleRemoveCommentImage() {
    this.setData({ commentImage: "" })
  },
  async handleSubmitComment() {
    if (!this.data.canComment) {
      wx.showToast({ title: "当前账号暂无评论权限", icon: "none" })
      return
    }

    const content = `${this.data.commentInput || ""}`.trim()
    if (!content && !this.data.commentImage) {
      wx.showToast({ title: "请输入评论内容或上传图片", icon: "none" })
      return
    }
    if (this.data.submitting || this.data.uploadingCommentImage || !this.data.postId) return

    this.setData({ submitting: true })

    try {
      const loginUser = app.globalData.loginUser || {}
      const result = await request({
        url: "/mobile/forum/comments",
        method: "POST",
        data: {
          postId: Number(this.data.postId),
          studentId: loginUser.id,
          studentName: loginUser.name || loginUser.username || "同学",
          content,
          image: this.data.commentImage || undefined
        },
        silentError: true
      })

      if (!isSuccess(result)) {
        throw new Error(result?.msg || "评论失败")
      }

      wx.showToast({
        title: "评论成功",
        icon: "success"
      })

      this.setData({
        commentInput: "",
        commentImage: "",
        replyTarget: ""
      })
      this.loadDetail()
    } catch (error) {
      wx.showToast({
        title: error?.message || "评论失败",
        icon: "none"
      })
    } finally {
      this.setData({ submitting: false })
    }
  },
  async handleLike() {
    if (!this.data.post || this.data.liking) return

    this.setData({ liking: true })

    try {
      const result = await request({
        url: "/mobile/forum/posts/like",
        method: "POST",
        data: {
          postId: Number(this.data.post.id),
          studentId: app.globalData.loginUser?.id
        },
        silentError: true
      })

      if (!isSuccess(result)) {
        throw new Error(result?.msg || "点赞失败")
      }

      const nextLiked = !this.data.post.isLiked
      const nextLikeCount = Math.max(0, normalizeNumber(this.data.post.likeCount) + (nextLiked ? 1 : -1))
      this.setData({
        post: {
          ...this.data.post,
          isLiked: nextLiked,
          likeCount: nextLikeCount
        }
      })
    } catch (error) {
      wx.showToast({
        title: error?.message || "点赞失败",
        icon: "none"
      })
    } finally {
      this.setData({ liking: false })
    }
  },
  async handleDeletePost() {
    if (!this.data.post?.id || this.data.deletingPost) return

    const confirmed = await new Promise((resolve) => {
      wx.showModal({
        title: "删除帖子",
        content: "删除后不可恢复，确认删除这篇帖子吗？",
        success: (res) => resolve(!!res.confirm),
        fail: () => resolve(false)
      })
    })

    if (!confirmed) return

    this.setData({ deletingPost: true })
    wx.showLoading({ title: "删除中", mask: true })

    try {
      const result = await request({
        url: `/mobile/forum/posts/${this.data.post.id}`,
        method: "DELETE",
        data: {
          studentId: app.globalData.loginUser?.id
        },
        silentError: true
      })
      if (!isSuccess(result)) {
        throw new Error(result?.msg || "删除失败")
      }
      wx.showToast({ title: "删除成功", icon: "success" })
      setTimeout(() => {
        wx.navigateBack()
      }, 500)
    } catch (error) {
      wx.showToast({
        title: error?.message || "删除失败",
        icon: "none"
      })
    } finally {
      wx.hideLoading()
      this.setData({ deletingPost: false })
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
        comments: this.data.comments.filter((item) => `${item.id}` !== commentId),
        post: this.data.post
          ? {
              ...this.data.post,
              commentCount: Math.max(0, normalizeNumber(this.data.post.commentCount) - 1)
            }
          : this.data.post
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
  }
})
