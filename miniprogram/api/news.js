/**
 * 新闻资讯相关API
 */
const request = require('../utils/request')

/**
 * 获取新闻列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @param {string} params.category 分类
 * @param {string} params.keyword 关键词
 * @returns {Promise} 新闻列表
 */
function getNewsList(params = {}) {
  const defaultParams = {
    page: 1,
    size: 10
  }
  
  return request.get('/news/page', { 
    page: params.page || 1,
    size: params.size || 10,
    title: params.keyword,
    category: params.category
    // 移除status参数，获取所有新闻
  }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取新闻详情
 * @param {number} id 新闻ID
 * @returns {Promise} 新闻详情
 */
function getNewsDetail(id) {
  return request.get(`/news/${id}`, {}, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取轮播新闻
 * @param {number} limit 数量限制
 * @returns {Promise} 轮播新闻列表
 */
function getCarouselNews(limit = 4) {
  return request.get('/news/carousel', { limit }, {
    showError: true
  })
}

/**
 * 获取新闻分类 - 暂时不使用分类功能
 * @returns {Promise} 空数组
 */
function getNewsCategories() {
  return Promise.resolve([])
}

/**
 * 获取热门新闻
 * @param {number} limit 数量限制
 * @returns {Promise} 热门新闻列表
 */
function getHotNews(limit = 5) {
  return request.get('/news/hot', { limit }, {
    showError: true
  })
}

/**
 * 获取推荐新闻
 * @param {number} limit 数量限制
 * @returns {Promise} 推荐新闻列表
 */
function getRecommendNews(limit = 5) {
  return request.get('/news/recommend', { limit }, {
    showError: true
  })
}

/**
 * 搜索新闻
 * @param {Object} params 搜索参数
 * @param {string} params.keyword 关键词
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 搜索结果
 */
function searchNews(params) {
  return request.get('/news/search', params, {
    showLoading: true,
    showError: true
  })
}

module.exports = {
  getNewsList,
  getNewsDetail,
  getCarouselNews,
  getNewsCategories,
  getHotNews,
  getRecommendNews,
  searchNews
}