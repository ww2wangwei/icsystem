/**
 * 学生相关API
 */
const request = require('../utils/request')

/**
 * 获取学生列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.keyword 关键词
 * @param {string} params.major 专业
 * @param {string} params.school 学校
 * @param {string} params.status 状态
 * @returns {Promise} 学生列表
 */
function getStudentsList(params = {}) {
  const defaultParams = {
    page: 1,
    size: 10
  }
  
  return request.get('/students/list', { ...defaultParams, ...params }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取学生详情
 * @param {number} id 学生ID
 * @returns {Promise} 学生详情
 */
function getStudentDetail(id) {
  return request.get(`/students/${id}`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 搜索学生
 * @param {Object} params 搜索参数
 * @param {string} params.keyword 关键词
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 搜索结果
 */
function searchStudents(params) {
  return request.get('/students/search', params, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取学生统计信息
 * @returns {Promise} 统计信息
 */
function getStudentStats() {
  return request.get('/students/stats', {}, {
    showError: true
  })
}

/**
 * 获取奖学金信息
 * @param {Object} params 查询参数
 * @returns {Promise} 奖学金列表
 */
function getScholarships(params = {}) {
  return request.get('/students/scholarships', params, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取就业指导信息
 * @param {Object} params 查询参数
 * @returns {Promise} 就业指导列表
 */
function getCareerGuidance(params = {}) {
  return request.get('/students/career-guidance', params, {
    showLoading: true,
    showError: true
  })
}

module.exports = {
  getStudentsList,
  getStudentDetail,
  searchStudents,
  getStudentStats,
  getScholarships,
  getCareerGuidance
}