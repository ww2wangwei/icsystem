/**
 * 网络请求工具类
 * 封装微信小程序的网络请求，提供统一的错误处理和token管理
 */

// 延迟获取app实例，避免在模块加载时app未初始化的问题
function getAppInstance() {
  return getApp()
}

/**
 * 发起网络请求
 * @param {Object} options 请求配置
 * @param {string} options.url 请求地址
 * @param {string} options.method 请求方法
 * @param {Object} options.data 请求数据
 * @param {Object} options.header 请求头
 * @param {boolean} options.showLoading 是否显示加载提示
 * @param {boolean} options.showError 是否显示错误提示
 * @returns {Promise} 请求Promise
 */
function request(options = {}) {
  return new Promise((resolve, reject) => {
    const {
      url,
      method = 'GET',
      data = {},
      header = {},
      showLoading = false,
      showError = true
    } = options

    // 显示加载提示
    if (showLoading) {
      wx.showLoading({
        title: '加载中...',
        mask: true
      })
    }

    // 构建完整的请求URL
    const fullUrl = url.startsWith('http') ? url : getAppInstance().globalData.apiBase + url

    // 构建请求头
    const requestHeader = {
      'Content-Type': 'application/json',
      ...header
    }

    // 添加认证token
    const token = wx.getStorageSync('token')
    if (token) {
      requestHeader['Authorization'] = 'Bearer ' + token
    }

    // 发起请求
    wx.request({
      url: fullUrl,
      method: method.toUpperCase(),
      data: data,
      header: requestHeader,
      timeout: 10000,
      success: (res) => {
        if (showLoading) {
          wx.hideLoading()
        }

        // 处理HTTP状态码
        if (res.statusCode >= 200 && res.statusCode < 300) {
          // 处理业务状态码 - 适配SpringBoot后端返回格式
          if (res.data && res.data.code !== undefined) {
            if (res.data.code === 200) {
              resolve(res.data.data || res.data)
            } else {
              const error = new Error(res.data.message || '请求失败')
              error.code = res.data.code
              error.data = res.data
              
              if (showError) {
                wx.showToast({
                  title: res.data.message || '请求失败',
                  icon: 'none',
                  duration: 2000
                })
              }
              
              reject(error)
            }
          } else {
            resolve(res.data)
          }
        } else if (res.statusCode === 401) {
          // token过期或无效
          handleAuthError()
          reject(new Error('登录已过期，请重新登录'))
        } else if (res.statusCode === 403) {
          if (showError) {
            wx.showToast({
              title: '没有访问权限',
              icon: 'none',
              duration: 2000
            })
          }
          reject(new Error('没有访问权限'))
        } else if (res.statusCode === 404) {
          if (showError) {
            wx.showToast({
              title: '请求的资源不存在',
              icon: 'none',
              duration: 2000
            })
          }
          reject(new Error('请求的资源不存在'))
        } else if (res.statusCode >= 500) {
          if (showError) {
            wx.showToast({
              title: '服务器错误，请稍后重试',
              icon: 'none',
              duration: 2000
            })
          }
          reject(new Error('服务器错误'))
        } else {
          const errorMsg = res.data?.message || `请求失败 (${res.statusCode})`
          if (showError) {
            wx.showToast({
              title: errorMsg,
              icon: 'none',
              duration: 2000
            })
          }
          reject(new Error(errorMsg))
        }
      },
      fail: (err) => {
        if (showLoading) {
          wx.hideLoading()
        }

        console.error('网络请求失败:', err)
        
        let errorMsg = '网络连接失败'
        if (err.errMsg) {
          if (err.errMsg.includes('timeout')) {
            errorMsg = '请求超时，请检查网络连接'
          } else if (err.errMsg.includes('fail')) {
            errorMsg = '网络连接失败，请检查网络设置'
          }
        }

        if (showError) {
          wx.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          })
        }

        reject(new Error(errorMsg))
      }
    })
  })
}

/**
 * 处理认证错误
 */
function handleAuthError() {
  // 清除本地存储的用户信息
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
  
  // 更新全局状态
  const app = getAppInstance()
  app.globalData.isLoggedIn = false
  app.globalData.userInfo = null

  // 提示用户重新登录
  wx.showModal({
    title: '登录过期',
    content: '您的登录已过期，请重新登录',
    showCancel: false,
    success: () => {
      // 跳转到登录页面
      wx.navigateTo({
        url: '/pages/user/login/login'
      })
    }
  })
}

/**
 * GET请求
 * @param {string} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他选项
 * @returns {Promise} 请求Promise
 */
function get(url, data = {}, options = {}) {
  // 将参数拼接到URL中
  if (Object.keys(data).length > 0) {
    const params = Object.keys(data)
      .filter(key => data[key] !== undefined && data[key] !== null && data[key] !== '')
      .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(data[key])}`)
      .join('&')
    url += (url.includes('?') ? '&' : '?') + params
  }

  console.log('GET请求URL:', getAppInstance().globalData.apiBase + url)
  console.log('GET请求参数:', data)

  return request({
    url,
    method: 'GET',
    ...options
  })
}

/**
 * POST请求
 * @param {string} url 请求地址
 * @param {Object} data 请求数据
 * @param {Object} options 其他选项
 * @returns {Promise} 请求Promise
 */
function post(url, data = {}, options = {}) {
  return request({
    url,
    method: 'POST',
    data,
    ...options
  })
}

/**
 * PUT请求
 * @param {string} url 请求地址
 * @param {Object} data 请求数据
 * @param {Object} options 其他选项
 * @returns {Promise} 请求Promise
 */
function put(url, data = {}, options = {}) {
  return request({
    url,
    method: 'PUT',
    data,
    ...options
  })
}

/**
 * DELETE请求
 * @param {string} url 请求地址
 * @param {Object} data 请求数据
 * @param {Object} options 其他选项
 * @returns {Promise} 请求Promise
 */
function del(url, data = {}, options = {}) {
  return request({
    url,
    method: 'DELETE',
    data,
    ...options
  })
}

/**
 * 文件上传
 * @param {string} url 上传地址
 * @param {string} filePath 文件路径
 * @param {string} name 文件对应的key
 * @param {Object} formData 其他表单数据
 * @param {Object} options 其他选项
 * @returns {Promise} 上传Promise
 */
function upload(url, filePath, name = 'file', formData = {}, options = {}) {
  return new Promise((resolve, reject) => {
    const { showLoading = true, showError = true } = options

    if (showLoading) {
      wx.showLoading({
        title: '上传中...',
        mask: true
      })
    }

    // 构建完整的上传URL
    const fullUrl = url.startsWith('http') ? url : app.globalData.apiBase + url

    // 构建请求头
    const header = {}
    const token = wx.getStorageSync('token')
    if (token) {
      header['Authorization'] = 'Bearer ' + token
    }

    wx.uploadFile({
      url: fullUrl,
      filePath: filePath,
      name: name,
      formData: formData,
      header: header,
      success: (res) => {
        if (showLoading) {
          wx.hideLoading()
        }

        try {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data.data || data)
          } else {
            if (showError) {
              wx.showToast({
                title: data.message || '上传失败',
                icon: 'none',
                duration: 2000
              })
            }
            reject(new Error(data.message || '上传失败'))
          }
        } catch (e) {
          if (showError) {
            wx.showToast({
              title: '上传失败',
              icon: 'none',
              duration: 2000
            })
          }
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        if (showLoading) {
          wx.hideLoading()
        }

        console.error('文件上传失败:', err)
        
        if (showError) {
          wx.showToast({
            title: '上传失败，请重试',
            icon: 'none',
            duration: 2000
          })
        }

        reject(new Error('上传失败'))
      }
    })
  })
}

module.exports = {
  request,
  get,
  post,
  put,
  delete: del,
  upload
}