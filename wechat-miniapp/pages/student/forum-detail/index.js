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

function formatPostTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(0, 16) : "刚刚发布"
}

function formatCommentTime(value) {
  const text = `${value || ""}`.replace("T", " ").replace(/\.\d+$/, "").trim()
  return text ? text.slice(5, 16) : "刚刚评论"
}

function normalizePostDetail(item = {}) {
  const studentName = item.studentName || item.student_name || "同学"
  const imageList = normalizeImageList(item.images)
  return {
    id: `${item.id || item.ID || ""}`,
    title: item.title || "未命名帖子",
    content: item.content || "暂无内容",
    images: item.images || "",
    imageList,
    categoryName: item.categoryName || item.category_name || item.name || item.NAME || "未分类",
    studentName,
    avatarText: buildAvatarText(studentName),
    createTime: formatPostTime(item.createTime || item.create_time || ""),
    commentCount: Number(item.commentCount || 0),
    likeCount: Number(item.likeCount || 0),
    viewCount: Number(item.viewCount || 0),
    isTop: Number(item.isTop || item.IS_TOP || 0),
    isEssence: Number(item.isEssence || item.IS_ESSENCE || 0),
    isLiked: !!item.isLiked
  }
}

function normalizeComments(list) {
  return (Array.isArray(list) ? list : []).map((item, index) => {
    const studentName = item.studentName || item.student_name || item.STUDENT_NAME || "同学"
    return {
      id: `${item.id || item.ID || index}`,
      studentName,
      avatarText: buildAvatarText(studentName),
      content: item.content || item.CONTENT || "",
      image: item.image || item.IMAGE || item.images || item.img || "",
      createTime: formatCommentTime(item.createTime || item.create_time || item.CREATE_TIME || "")
    }
  })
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
    postId: "",
    post: null,
    comments: [],
    commentInput: "",
    commentImage: "",
    loading: true,
    canComment: true,
    submitting: false,
    liking: false,
    uploadingCommentImage: false
  },
  onLoad(options) {
    const postId = `${options?.id || ""}`
    this.setData({ postId })
  },
  onShow() {
    if (!this.ensureLogin()) return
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
    this.setData({ loading: true })
    try {
      const [postResult, commentResult] = await Promise.all([
        request({
          url: `/mobile/forum/posts/${this.data.postId}`,
          silentError: true
        }),
        request({
          url: `/mobile/forum/comments/${this.data.postId}`,
          silentError: true
        })
      ])

      const comments = isSuccess(commentResult) ? normalizeComments(commentResult.data || []) : []
      const post = isSuccess(postResult)
        ? {
            ...normalizePostDetail(postResult.data || {}),
            commentCount: Math.max(Number(postResult.data?.commentCount || 0), comments.length)
          }
        : null

      this.setData({
        post,
        comments,
        loading: false
      })
      if (post?.title) {
        wx.setNavigationBarTitle({ title: "帖子详情" })
      }
    } catch (error) {
      this.setData({
        post: null,
        comments: [],
        loading: false
      })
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
    const content = this.data.commentInput.trim()
    if (!content && !this.data.commentImage) {
      wx.showToast({ title: "请输入评论内容或上传图片", icon: "none" })
      return
    }
    if (this.data.submitting || this.data.uploadingCommentImage) return
    const loginUser = app.globalData.loginUser || {}
    this.setData({ submitting: true })
    try {
      const result = await request({
        url: "/mobile/forum/comments",
        method: "POST",
        data: {
          postId: Number(this.data.postId),
          content,
          image: this.data.commentImage,
          studentId: loginUser.id,
          studentName: loginUser.name || loginUser.username || "同学"
        }
      })
      if (!isSuccess(result)) {
        wx.showToast({ title: result?.msg || "评论失败", icon: "none" })
        return
      }
      wx.showToast({ title: "评论成功", icon: "success" })
      this.setData({
        commentInput: "",
        commentImage: ""
      })
      await this.loadDetail()
      this.handleScrollToComments()
    } catch (error) {
    } finally {
      this.setData({ submitting: false })
    }
  },
  async handleLike() {
    if (this.data.liking || !this.data.post) return
    const loginUser = app.globalData.loginUser || {}
    const previousPost = { ...this.data.post }
    const nextLiked = !previousPost.isLiked

    this.setData({
      liking: true,
      post: {
        ...previousPost,
        isLiked: nextLiked,
        likeCount: Math.max(0, previousPost.likeCount + (nextLiked ? 1 : -1))
      }
    })

    try {
      const result = await request({
        url: "/mobile/forum/like",
        method: "POST",
        data: {
          postId: Number(this.data.postId),
          studentId: loginUser.id
        }
      })
      if (!isSuccess(result)) {
        this.setData({ post: previousPost })
        wx.showToast({ title: result?.msg || "操作失败", icon: "none" })
        return
      }
      this.loadDetail()
    } catch (error) {
      this.setData({ post: previousPost })
    } finally {
      this.setData({ liking: false })
    }
  }
})
