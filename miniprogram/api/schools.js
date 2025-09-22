/**
 * 院校相关API
 */
const request = require('../utils/request')

/**
 * 获取印尼院校列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.keyword 关键词
 * @param {string} params.province 省份
 * @param {string} params.type 院校类型
 * @returns {Promise} 院校列表
 */
function getIndonesiaSchools(params = {}) {
  const defaultParams = {
    page: 1,
    size: 10
  }
  
  return request.get('/indonesia-schools/list', { ...defaultParams, ...params }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取印尼院校详情
 * @param {number} id 院校ID
 * @returns {Promise} 院校详情
 */
function getIndonesiaSchoolDetail(id) {
  return request.get(`/indonesia-schools/${id}`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取中国院校列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.keyword 关键词
 * @param {string} params.province 省份
 * @param {string} params.type 院校类型
 * @returns {Promise} 院校列表
 */
function getChinaSchools(params = {}) {
  const defaultParams = {
    page: 1,
    size: 10
  }
  
  return request.get('/china-schools/list', { ...defaultParams, ...params }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取中国院校详情
 * @param {number} id 院校ID
 * @returns {Promise} 院校详情
 */
function getChinaSchoolDetail(id) {
  return request.get(`/china-schools/${id}`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 搜索院校
 * @param {Object} params 搜索参数
 * @param {string} params.keyword 关键词
 * @param {string} params.type 院校类型 (indonesia|china)
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 搜索结果
 */
function searchSchools(params) {
  return request.get('/schools/search', params, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取院校统计信息
 * @returns {Promise} 统计信息
 */
function getSchoolStats() {
  return request.get('/schools/stats', {}, {
    showError: true
  })
}

/**
 * 获取院校专业列表
 * @param {number} schoolId 院校ID
 * @param {string} schoolType 院校类型 (indonesia|china)
 * @returns {Promise} 专业列表
 */
function getSchoolMajors(schoolId, schoolType) {
  return request.get(`/${schoolType}-schools/${schoolId}/majors`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取院校合作项目
 * @param {number} schoolId 院校ID
 * @param {string} schoolType 院校类型 (indonesia|china)
 * @returns {Promise} 合作项目列表
 */
function getSchoolProjects(schoolId, schoolType) {
  return request.get(`/${schoolType}-schools/${schoolId}/projects`, {}, {
    showLoading: true,
    showError: true
  })
}

module.exports = {
  getIndonesiaSchools,
  getIndonesiaSchoolDetail,
  getChinaSchools,
  getChinaSchoolDetail,
  searchSchools,
  getSchoolStats,
  getSchoolMajors,
  getSchoolProjects
}