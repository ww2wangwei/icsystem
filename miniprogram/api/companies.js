/**
 * 企业相关API
 */
const request = require('../utils/request')

/**
 * 获取企业列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.keyword 关键词
 * @param {string} params.industry 行业
 * @param {string} params.province 省份
 * @param {string} params.scale 企业规模
 * @returns {Promise} 企业列表
 */
function getCompaniesList(params = {}) {
  const defaultParams = {
    page: 1,
    size: 10
  }
  
  return request.get('/companies/list', { ...defaultParams, ...params }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取企业详情
 * @param {number} id 企业ID
 * @returns {Promise} 企业详情
 */
function getCompanyDetail(id) {
  return request.get(`/companies/${id}`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 搜索企业
 * @param {Object} params 搜索参数
 * @param {string} params.keyword 关键词
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 搜索结果
 */
function searchCompanies(params) {
  return request.get('/companies/search', params, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取企业统计信息
 * @returns {Promise} 统计信息
 */
function getCompanyStats() {
  return request.get('/companies/stats', {}, {
    showError: true
  })
}

/**
 * 获取企业招聘信息
 * @param {number} companyId 企业ID
 * @returns {Promise} 招聘信息列表
 */
function getCompanyJobs(companyId) {
  return request.get(`/companies/${companyId}/jobs`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取企业合作项目
 * @param {number} companyId 企业ID
 * @returns {Promise} 合作项目列表
 */
function getCompanyProjects(companyId) {
  return request.get(`/companies/${companyId}/projects`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取行业分类
 * @returns {Promise} 行业分类列表
 */
function getIndustries() {
  return request.get('/companies/industries', {}, {
    showError: true
  })
}

/**
 * 获取企业规模分类
 * @returns {Promise} 规模分类列表
 */
function getCompanyScales() {
  return request.get('/companies/scales', {}, {
    showError: true
  })
}

/**
 * 获取热门企业
 * @param {number} limit 数量限制
 * @returns {Promise} 热门企业列表
 */
function getHotCompanies(limit = 5) {
  return request.get('/companies/hot', { limit }, {
    showError: true
  })
}

module.exports = {
  getCompaniesList,
  getCompanyDetail,
  searchCompanies,
  getCompanyStats,
  getCompanyJobs,
  getCompanyProjects,
  getIndustries,
  getCompanyScales,
  getHotCompanies
}