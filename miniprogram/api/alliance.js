/**
 * 产教联盟相关API接口
 */

const { request } = require('./request')

/**
 * 获取联盟基本信息
 * @returns {Promise} 联盟信息
 */
function getAllianceInfo() {
  return request({
    url: '/alliances/1',
    method: 'GET'
  })
}

/**
 * 获取联盟统计数据
 * @returns {Promise} 统计数据
 */
function getAllianceStats() {
  return request({
    url: '/alliances/statistics',
    method: 'GET'
  })
}

/**
 * 获取联盟成员院校列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.country 国家筛选
 * @returns {Promise} 成员院校列表
 */
function getAllianceMembers(params = {}) {
  return request({
    url: '/alliances/members',
    method: 'GET',
    data: params
  })
}

/**
 * 获取联盟合作企业列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 合作企业列表
 */
function getAllianceCompanies(params = {}) {
  return request({
    url: '/alliances/companies',
    method: 'GET',
    data: params
  })
}

/**
 * 获取联盟新闻动态
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.category 分类筛选
 * @returns {Promise} 新闻列表
 */
function getAllianceNews(params = {}) {
  return request({
    url: '/alliances/news',
    method: 'GET',
    data: params
  })
}

/**
 * 获取联盟合作项目
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.status 状态筛选
 * @returns {Promise} 合作项目列表
 */
function getAllianceProjects(params = {}) {
  return request({
    url: '/alliance/projects',
    method: 'GET',
    data: params
  })
}

/**
 * 获取联盟组织结构
 * @returns {Promise} 组织结构数据
 */
function getAllianceOrganization() {
  return request({
    url: '/alliance/organization',
    method: 'GET'
  })
}

/**
 * 获取联盟成员分类数据
 * @returns {Promise} 成员分类数据
 */
function getAllianceMemberCategories() {
  return request({
    url: '/alliance/member-categories',
    method: 'GET'
  })
}

/**
 * 获取联盟项目分类数据
 * @returns {Promise} 项目分类数据
 */
function getAllianceProjectCategories() {
  return request({
    url: '/alliance/project-categories',
    method: 'GET'
  })
}

module.exports = {
  getAllianceInfo,
  getAllianceStats,
  getAllianceMembers,
  getAllianceCompanies,
  getAllianceNews,
  getAllianceProjects,
  getAllianceOrganization,
  getAllianceMemberCategories,
  getAllianceProjectCategories
}