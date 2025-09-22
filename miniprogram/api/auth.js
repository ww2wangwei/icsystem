/**
 * 用户认证相关API
 */
const request = require('../utils/request')

/**
 * 用户登录
 * @param {Object} data 登录数据
 * @param {string} data.username 用户名
 * @param {string} data.password 密码
 * @param {boolean} data.remember 是否记住登录
 * @returns {Promise} 登录结果
 */
function login(data) {
  return request.post('/auth/login', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 用户注册
 * @param {Object} data 注册数据
 * @param {string} data.username 用户名
 * @param {string} data.password 密码
 * @param {string} data.email 邮箱
 * @param {string} data.phone 手机号
 * @param {string} data.name 姓名
 * @returns {Promise} 注册结果
 */
function register(data) {
  return request.post('/auth/register', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取用户信息
 * @returns {Promise} 用户信息
 */
function getUserInfo() {
  return request.get('/auth/user-info', {}, {
    showError: true
  })
}

/**
 * 更新用户信息
 * @param {Object} data 用户信息
 * @returns {Promise} 更新结果
 */
function updateUserInfo(data) {
  return request.put('/auth/user-info', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 修改密码
 * @param {Object} data 密码数据
 * @param {string} data.oldPassword 旧密码
 * @param {string} data.newPassword 新密码
 * @returns {Promise} 修改结果
 */
function changePassword(data) {
  return request.post('/auth/change-password', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 刷新Token
 * @returns {Promise} 新Token
 */
function refreshToken() {
  return request.post('/auth/refresh-token', {}, {
    showError: false
  })
}

/**
 * 验证Token
 * @returns {Promise} 验证结果
 */
function validateToken() {
  return request.get('/auth/validate-token', {}, {
    showError: false
  })
}

/**
 * 退出登录
 * @returns {Promise} 退出结果
 */
function logout() {
  return request.post('/auth/logout', {}, {
    showLoading: true,
    showError: true
  })
}

module.exports = {
  login,
  register,
  getUserInfo,
  updateUserInfo,
  changePassword,
  refreshToken,
  validateToken,
  logout
}