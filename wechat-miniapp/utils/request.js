const app = getApp()
let authRedirecting = false

function getBaseUrl() {
  return app.globalData.baseUrl || "http://localhost:8081"
}

function handleUnauthorized() {
  if (authRedirecting) return
  authRedirecting = true
  if (typeof app.clearLoginUser === "function") {
    app.clearLoginUser()
  }
  const pages = getCurrentPages()
  const currentRoute = pages[pages.length - 1]?.route || ""
  if (currentRoute !== "pages/login/index") {
    wx.showToast({
      title: "登录已失效，请重新登录",
      icon: "none"
    })
    setTimeout(() => {
      wx.reLaunch({
        url: "/pages/login/index"
      })
    }, 200)
  }
  setTimeout(() => {
    authRedirecting = false
  }, currentRoute === "pages/login/index" ? 500 : 1200)
}

function buildRequestError(res, result) {
  const fallbackMessage =
    result?.msg ||
    result?.message ||
    result?.error ||
    (typeof result === "string" ? result : "请求失败")

  return {
    statusCode: res.statusCode,
    data: result,
    msg: fallbackMessage,
    message: fallbackMessage
  }
}

function appendQuery(url, data = {}) {
  const query = Object.entries(data)
    .filter(([, value]) => value !== undefined && value !== null && value !== "")
    .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
    .join("&")

  if (!query) return url
  return `${url}${url.includes("?") ? "&" : "?"}${query}`
}

function request(options) {
  const { url, method = "GET", data = {}, header = {}, silentError = false } = options
  const token = app.globalData.token || ""
  const normalizedMethod = `${method || "GET"}`.toUpperCase()
  const requestUrl = normalizedMethod === "GET" || normalizedMethod === "DELETE" ? appendQuery(url, data) : url
  const requestData = normalizedMethod === "GET" || normalizedMethod === "DELETE" ? {} : data

  return new Promise((resolve, reject) => {
    wx.request({
      url: `${getBaseUrl()}${requestUrl}`,
      method: normalizedMethod,
      data: requestData,
      timeout: 10000,
      header: {
        "content-type": "application/json",
        ...(token ? { token } : {}),
        ...header
      },
      success(res) {
        const result = res.data
        if (res.statusCode >= 200 && res.statusCode < 300) {
          if (result && typeof result === "object" && "code" in result && result.code !== 1 && result.code !== 200) {
            const error = buildRequestError(res, result)
            if (!silentError) {
              wx.showToast({
                title: error.msg,
                icon: "none"
              })
            }
            reject(error)
            return
          }
          resolve(result)
          return
        }
        if (res.statusCode === 401) {
          handleUnauthorized()
          reject(buildRequestError(res, result))
          return
        }
        if (!silentError) {
          const error = buildRequestError(res, result)
          wx.showToast({
            title: error.msg,
            icon: "none"
          })
        }
        reject(buildRequestError(res, result))
      },
      fail(error) {
        if (!silentError) {
          wx.showToast({
            title: "网络连接失败",
            icon: "none"
          })
        }
        reject(error)
      }
    })
  })
}

function uploadFile(options) {
  const { url, filePath, name = "file", formData = {}, header = {}, silentError = false } = options
  const token = app.globalData.token || ""

  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: `${getBaseUrl()}${url}`,
      filePath,
      name,
      formData,
      header: {
        ...(token ? { token } : {}),
        ...header
      },
      success(res) {
        let result = res.data
        if (typeof result === "string") {
          try {
            result = JSON.parse(result)
          } catch (error) {
          }
        }
        if (res.statusCode >= 200 && res.statusCode < 300) {
          if (result && typeof result === "object" && "code" in result && result.code !== 1 && result.code !== 200) {
            const error = buildRequestError(res, result)
            if (!silentError) {
              wx.showToast({
                title: error.msg,
                icon: "none"
              })
            }
            reject(error)
            return
          }
          resolve(result)
          return
        }
        if (res.statusCode === 401) {
          handleUnauthorized()
          reject(buildRequestError(res, result))
          return
        }
        if (!silentError) {
          const error = buildRequestError(res, result)
          wx.showToast({
            title: error.msg,
            icon: "none"
          })
        }
        reject(buildRequestError(res, result))
      },
      fail(error) {
        if (!silentError) {
          wx.showToast({
            title: "上传失败，请稍后重试",
            icon: "none"
          })
        }
        reject(error)
      }
    })
  })
}

module.exports = {
  request,
  uploadFile
}
