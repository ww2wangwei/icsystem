/**
 * 小程序网络请求封装
 */

// 基础配置
const config = {
  baseUrl: 'http://localhost:8080/api', // 后端服务地址
  timeout: 10000, // 请求超时时间
  header: {
    'Content-Type': 'application/json'
  }
}

/**
 * 网络请求封装
 * @param {Object} options 请求配置
 * @param {string} options.url 请求地址
 * @param {string} options.method 请求方法
 * @param {Object} options.data 请求数据
 * @param {Object} options.header 请求头
 * @returns {Promise} 请求结果
 */
function request(options) {
  return new Promise((resolve, reject) => {
    // 显示加载提示
    wx.showLoading({
      title: '加载中...',
      mask: true
    })

    // 构建完整的请求URL
    const url = options.url.startsWith('http') ? options.url : config.baseUrl + options.url
    
    // 合并请求头
    const header = Object.assign({}, config.header, options.header || {})
    
    // 添加token（如果存在）
    const token = wx.getStorageSync('token')
    if (token) {
      header['Authorization'] = `Bearer ${token}`
    }

    wx.request({
      url: url,
      method: options.method || 'GET',
      data: options.data || {},
      header: header,
      timeout: options.timeout || config.timeout,
      success: (res) => {
        wx.hideLoading()
        
        // 请求成功
        if (res.statusCode === 200) {
          // 检查业务状态码
          if (res.data && res.data.code !== undefined) {
            if (res.data.code === 200 || res.data.code === 0) {
              resolve(res.data)
            } else {
              // 业务错误
              const message = res.data.message || '请求失败'
              wx.showToast({
                title: message,
                icon: 'none',
                duration: 2000
              })
              reject(new Error(message))
            }
          } else {
            // 没有业务状态码，直接返回数据
            resolve(res.data)
          }
        } else if (res.statusCode === 401) {
          // 未授权，清除token并跳转登录
          wx.removeStorageSync('token')
          wx.showToast({
            title: '请先登录',
            icon: 'none',
            duration: 2000
          })
          // 跳转到登录页面
          setTimeout(() => {
            wx.navigateTo({
              url: '/pages/user/login/login'
            })
          }, 1500)
          reject(new Error('未授权'))
        } else {
          // 其他HTTP错误
          const message = `请求失败 (${res.statusCode})`
          wx.showToast({
            title: message,
            icon: 'none',
            duration: 2000
          })
          reject(new Error(message))
        }
      },
      fail: (err) => {
        wx.hideLoading()
        
        let message = '网络请求失败'
        
        // 根据错误类型给出不同提示
        if (err.errMsg) {
          if (err.errMsg.includes('timeout')) {
            message = '请求超时，请检查网络连接'
          } else if (err.errMsg.includes('fail')) {
            message = '网络连接失败，请检查网络设置'
          }
        }
        
        wx.showToast({
          title: message,
          icon: 'none',
          duration: 2000
        })
        
        reject(err)
      }
    })
  })
}

/**
 * GET请求
 * @param {string} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise} 请求结果
 */
function get(url, data = {}, options = {}) {
  return request({
    url,
    method: 'GET',
    data,
    ...options
  })
}

/**
 * POST请求
 * @param {string} url 请求地址
 * @param {Object} data 请求数据
 * @param {Object} options 其他配置
 * @returns {Promise} 请求结果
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
 * @param {Object} options 其他配置
 * @returns {Promise} 请求结果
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
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise} 请求结果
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
 * 设置基础URL
 * @param {string} baseUrl 基础URL
 */
function setBaseUrl(baseUrl) {
  config.baseUrl = baseUrl
}

/**
 * 设置默认请求头
 * @param {Object} header 请求头
 */
function setHeader(header) {
  Object.assign(config.header, header)
}

module.exports = {
  request,
  get,
  post,
  put,
  delete: del,
  setBaseUrl,
  setHeader
}