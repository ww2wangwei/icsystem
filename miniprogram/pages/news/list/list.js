// 新闻列表页面
const api = require('../../../api/index')
const util = require('../../../utils/util')

Page({
  /**
   * 页面的初始数据
   */
  data: {
    loading: true,
    loadingMore: false,
    searchKeyword: '',
    currentCategory: '',
    categories: [],
    newsList: [],
    currentPage: 1,
    pageSize: 10,
    hasMore: true
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.initPage()
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {
    // 页面显示时可以刷新数据
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh: function () {
    this.refreshData().finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom: function () {
    if (this.data.hasMore && !this.data.loadingMore) {
      this.loadMore()
    }
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage: function () {
    return {
      title: '新闻资讯 - 中印尼产教融合平台',
      path: '/pages/news/list/list'
    }
  },

  /**
   * 初始化页面
   */
  async initPage() {
    try {
      this.setData({ loading: true })
      
      // 并行加载分类和新闻数据
      await Promise.all([
        this.loadCategories(),
        this.loadNewsList(true)
      ])
      
    } catch (error) {
      console.error('页面初始化失败:', error)
      util.showError('页面加载失败，请重试')
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 刷新数据
   */
  async refreshData() {
    try {
      this.setData({
        currentPage: 1,
        newsList: [],
        hasMore: true
      })
      
      await this.loadNewsList(true)
      util.showSuccess('刷新成功')
    } catch (error) {
      console.error('数据刷新失败:', error)
      util.showError('刷新失败，请重试')
    }
  },

  /**
   * 加载新闻分类 - 使用默认分类，不调用后端API
   */
  async loadCategories() {
    // 直接使用默认分类，不需要调用后端API
    this.setData({
      categories: [
        { id: 1, name: '重要新闻' },
        { id: 2, name: '合作项目' },
        { id: 3, name: '技术培训' },
        { id: 4, name: '奖学金' },
        { id: 5, name: '联盟动态' }
      ]
    })
  },

  /**
   * 加载新闻列表
   */
  async loadNewsList(reset = false) {
    try {
      const { currentPage, pageSize, searchKeyword, currentCategory } = this.data
      
      const params = {
        page: reset ? 1 : currentPage,
        size: pageSize
      }
      
      if (searchKeyword) {
        params.keyword = searchKeyword
      }
      
      if (currentCategory) {
        params.category = currentCategory
      }
      
      console.log('发送的API参数:', params)
      const result = await api.news.getNewsList(params)
      console.log('新闻API返回结果:', result)
      
      // 处理新闻数据 - 后端返回的是records字段
      const processedNews = result.records?.map(item => ({
        ...item,
        publishTime: util.getRelativeTime(item.publishTime || item.createTime),
        summary: item.summary || item.content?.substring(0, 100) + '...'
      })) || []
      
      console.log('处理后的新闻数据:', processedNews)
      
      if (reset) {
        this.setData({
          newsList: processedNews,
          currentPage: 2,
          hasMore: processedNews.length >= pageSize
        })
      } else {
        this.setData({
          newsList: [...this.data.newsList, ...processedNews],
          currentPage: currentPage + 1,
          hasMore: processedNews.length >= pageSize
        })
      }
      
    } catch (error) {
      console.error('加载新闻列表失败:', error)
      if (reset) {
        util.showError('加载失败，请重试')
      }
    }
  },

  /**
   * 搜索输入处理
   */
  onSearchInput: util.debounce(function(e) {
    const keyword = e.detail.value.trim()
    this.setData({ searchKeyword: keyword })
    
    // 自动搜索
    if (keyword.length >= 2 || keyword.length === 0) {
      this.performSearch()
    }
  }, 500),

  /**
   * 搜索确认
   */
  onSearch() {
    this.performSearch()
  },

  /**
   * 执行搜索
   */
  async performSearch() {
    try {
      this.setData({
        loading: true,
        currentPage: 1,
        newsList: [],
        hasMore: true
      })
      
      await this.loadNewsList(true)
    } catch (error) {
      console.error('搜索失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 分类切换
   */
  async onCategoryChange(e) {
    const category = e.currentTarget.dataset.category
    
    if (category === this.data.currentCategory) return
    
    try {
      this.setData({
        currentCategory: category,
        loading: true,
        currentPage: 1,
        newsList: [],
        hasMore: true
      })
      
      await this.loadNewsList(true)
    } catch (error) {
      console.error('切换分类失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 加载更多
   */
  async loadMore() {
    if (this.data.loadingMore || !this.data.hasMore) return
    
    try {
      this.setData({ loadingMore: true })
      await this.loadNewsList(false)
    } catch (error) {
      console.error('加载更多失败:', error)
      util.showError('加载失败，请重试')
    } finally {
      this.setData({ loadingMore: false })
    }
  },

  /**
   * 新闻项点击
   */
  onNewsItemTap(e) {
    const { id } = e.currentTarget.dataset
    if (id) {
      wx.navigateTo({
        url: `/pages/news/detail/detail?id=${id}`
      })
    }
  }
})