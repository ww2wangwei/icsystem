/**
 * 公共API接口
 */
const request = require('../utils/request')

/**
 * 获取首页概览统计数据
 * @returns {Promise} 统计数据
 */
function getOverviewStats() {
  return request.get('/statistics/overview', {}, {
    showError: true
  })
}

/**
 * 获取联盟统计数据（已废弃，请使用alliance.js中的方法）
 * @returns {Promise} 统计数据
 */
function getAllianceStats() {
  return request.get('/statistics/overview', {}, {
    showError: true
  })
}

/**
 * 获取系统配置
 * @returns {Promise} 系统配置
 */
function getSystemConfig() {
  return request.get('/system/config/public', {}, {
    showError: true
  })
}

/**
 * 获取轮播图
 * @returns {Promise} 轮播图列表
 */
function getBanners() {
  return request.get('/public/banners', {}, {
    showError: true
  })
}

/**
 * 获取公告信息
 * @param {number} limit 数量限制
 * @returns {Promise} 公告列表
 */
function getAnnouncements(limit = 5) {
  return request.get('/public/announcements', { limit }, {
    showError: true
  })
}

/**
 * 获取友情链接
 * @returns {Promise} 友情链接列表
 */
function getFriendLinks() {
  return request.get('/public/friend-links', {}, {
    showError: true
  })
}

/**
 * 获取联系方式
 * @returns {Promise} 联系方式信息
 */
function getContactInfo() {
  return request.get('/public/contact-info', {}, {
    showError: true
  })
}

/**
 * 提交反馈
 * @param {Object} data 反馈数据
 * @param {string} data.type 反馈类型
 * @param {string} data.content 反馈内容
 * @param {string} data.contact 联系方式
 * @returns {Promise} 提交结果
 */
function submitFeedback(data) {
  return request.post('/public/feedback', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取常见问题
 * @returns {Promise} 常见问题列表
 */
function getFAQ() {
  return request.get('/public/faq', {}, {
    showError: true
  })
}

module.exports = {
  getOverviewStats,
  getAllianceStats,
  getSystemConfig,
  getBanners,
  getAnnouncements,
  getFriendLinks,
  getContactInfo,
  submitFeedback,
  getFAQ
}