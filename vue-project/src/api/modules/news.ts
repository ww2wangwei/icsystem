import request from '../request';

/**
 * 新闻管理API
 */
export default {
  /**
   * 获取新闻列表
   * @param params 查询参数
   * @returns 新闻列表
   */
  getNews(params?: any): Promise<{ records: any[], total: number }> {
    return request.get('/news/page', params);
  },

  /**
   * 获取新闻详情
   * @param id 新闻ID
   * @returns 新闻详情
   */
  getNewsById(id: string): Promise<any> {
    return request.get(`/news/${id}`);
  },

  /**
   * 创建新闻
   * @param data 新闻数据
   * @returns 创建结果
   */
  createNews(data: any): Promise<any> {
    return request.post('/news', data);
  },

  /**
   * 更新新闻
   * @param id 新闻ID
   * @param data 新闻数据
   * @returns 更新结果
   */
  updateNews(id: string, data: any): Promise<any> {
    return request.put(`/news/${id}`, data);
  },

  /**
   * 删除新闻
   * @param id 新闻ID
   * @returns 删除结果
   */
  deleteNews(id: string): Promise<any> {
    return request.delete(`/news/${id}`);
  },

  /**
   * 批量删除新闻
   * @param ids 新闻ID数组
   * @returns 删除结果
   */
  batchDeleteNews(ids: string[]): Promise<any> {
    return request.delete('/news/batch', { data: { ids } });
  },

  /**
   * 获取新闻分类列表
   * @param params 查询参数
   * @returns 分类列表
   */
  getNewsCategories(params?: any): Promise<{ list: any[], total: number }> {
    return request.get('/news-category/page', params);
  },

  /**
   * 创建新闻分类
   * @param data 分类数据
   * @returns 创建结果
   */
  createNewsCategory(data: any): Promise<any> {
    return request.post('/news-category', data);
  },

  /**
   * 更新新闻分类
   * @param id 分类ID
   * @param data 分类数据
   * @returns 更新结果
   */
  updateNewsCategory(id: string, data: any): Promise<any> {
    return request.put(`/news-category/${id}`, data);
  },

  /**
   * 删除新闻分类
   * @param id 分类ID
   * @returns 删除结果
   */
  deleteNewsCategory(id: string): Promise<any> {
    return request.delete(`/news-category/${id}`);
  },

  /**
   * 获取热门新闻
   * @param limit 数量限制
   * @returns 热门新闻列表
   */
  getHotNews(limit: number = 10): Promise<any[]> {
    return request.get('/news/hot', { limit });
  },

  /**
   * 获取新闻阅读统计
   * @param params 查询参数
   * @returns 阅读统计数据
   */
  getNewsReadStats(params?: any): Promise<any> {
    return request.get('/news/statistics', params);
  },

  /**
   * 获取最新新闻
   * @param limit 数量限制
   * @returns 最新新闻列表
   */
  getLatestNews(limit: number = 10): Promise<any[]> {
    return request.get('/news/latest', { limit });
  },

  /**
   * 获取高亮新闻
   * @param limit 数量限制
   * @returns 高亮新闻列表
   */
  getFeaturedNews(limit: number = 10): Promise<any[]> {
    return request.get('/news/highlight', { limit });
  },

  /**
   * 获取滚动新闻（首页轮播图）
   * @param limit 数量限制
   * @returns 滚动新闻列表
   */
  getCarouselNews(limit: number = 4): Promise<any[]> {
    return request.get('/news/carousel', { limit });
  },

  /**
   * 搜索新闻
   * @param keyword 搜索关键字
   * @param params 其他查询参数
   * @returns 搜索结果
   */
  searchNews(keyword: string, params?: any): Promise<{ list: any[], total: number }> {
    return request.get('/news/search', { keyword, ...params });
  },

  /**
   * 根据分类获取新闻
   * @param category 分类编码
   * @param params 查询参数
   * @returns 新闻列表
   */
  getNewsByCategory(category: string, params?: any): Promise<{ list: any[], total: number }> {
    return request.get(`/news/category/${category}`, params);
  },

  /**
   * 发布新闻
   * @param id 新闻ID
   * @returns 发布结果
   */
  publishNews(id: string): Promise<any> {
    return request.put(`/news/${id}/publish`);
  },

  /**
   * 下线新闻
   * @param id 新闻ID
   * @returns 下线结果
   */
  unpublishNews(id: string): Promise<any> {
    return request.put(`/news/${id}/unpublish`);
  },

  /**
   * 设置新闻高亮
   * @param id 新闻ID
   * @param featured 是否高亮
   * @returns 设置结果
   */
  setNewsFeatured(id: string, featured: boolean): Promise<any> {
    return request.put(`/news/${id}/featured`, { featured });
  },

  /**
   * 获取所有启用的分类
   * @returns 启用的分类列表
   */
  getEnabledCategories(): Promise<any[]> {
    return request.get('/news-category/enabled');
  },

  /**
   * 获取分类树形结构
   * @returns 分类树形结构
   */
  getCategoryTree(): Promise<any[]> {
    return request.get('/news-category/tree');
  },

  /**
   * 批量删除分类
   * @param ids 分类ID数组
   * @returns 删除结果
   */
  batchDeleteCategories(ids: string[]): Promise<any> {
    return request.delete('/news-category/batch', { data: { ids } });
  },

  /**
   * 更新分类状态
   * @param id 分类ID
   * @param status 状态
   * @returns 更新结果
   */
  updateCategoryStatus(id: string, status: number): Promise<any> {
    return request.put(`/news-category/${id}/status`, null, { params: { status } });
  },

  /**
   * 获取分类统计信息
   * @returns 分类统计信息
   */
  getCategoryStatistics(): Promise<any> {
    return request.get('/news-category/statistics');
  }
};