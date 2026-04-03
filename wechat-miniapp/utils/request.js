const app = getApp()

function getBaseUrl() {
  return app.globalData.baseUrl || "http://localhost:8081/api"
}

function request(options) {
  const { url, method = "GET", data = {}, header = {} } = options
  const token = app.globalData.token || ""

  return new Promise((resolve, reject) => {
    wx.request({
      url: `${getBaseUrl()}${url}`,
      method,
      data,
      timeout: 10000,
      header: {
        "content-type": "application/json",
        ...(token ? { token } : {}),
        ...header
      },
      success(res) {
        const result = res.data
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(result)
          return
        }
        wx.showToast({
          title: result?.msg || "请求失败",
          icon: "none"
        })
        reject(res)
      },
      fail(error) {
        wx.showToast({
          title: "网络连接失败",
          icon: "none"
        })
        reject(error)
      }
    })
  })
}

module.exports = {
  request
}
