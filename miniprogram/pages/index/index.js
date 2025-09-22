// 首页逻辑
const api = require('../../api/index')
const util = require('../../utils/util')

Page({
  /**
   * 页面的初始数据
   */
  data: {
    loading: true,
    // 系统配置信息
    systemConfig: {
      systemName: '系统平台',
      siteDescription: '欢迎使用本平台',
      systemLogo: ''
    },
    // 轮播新闻数据
    newsItems: [],
    // 统计数据
    statsData: [
      {
        key: 'universities',
        label: '印尼高校',
        value: '0+',
        trend: '12%',
        iconClass: 'universities'
      },
      {
        key: 'companies',
        label: '印尼中资企业',
        value: '0+',
        trend: '8%',
        iconClass: 'companies'
      },
      {
        key: 'students',
        label: '留学生',
        value: '0+',
        trend: '15%',
        iconClass: 'students'
      },
      {
        key: 'schools',
        label: '中国高校',
        value: '0+',
        trend: '5%',
        iconClass: 'schools'
      }
    ],
    // 产教联盟信息
    allianceInfo: {
      name: '国际产教融合联盟',
      description: '致力于推动职业教育合作，促进产业与教育深度融合，培养国际化技能人才。'
    },
    // 产教联盟统计数据
    allianceStats: {
      universities: 25,
      companies: 180,
      islands: 5
    },
    // 导航项目
    navItems: [
      {
        id: 1,
        title: '产教联盟',
        desc: '国际产教融合联盟，推动职业教育合作发展',
        count: '25+院校',
        iconClass: 'alliance',
        url: '/pages/alliance/alliance'
      },
      {
        id: 2,
        title: '合作院校',
        desc: '提供合作院校详细信息，包括专业设置、课程体系等',
        count: '0所院校',
        iconClass: 'indonesia-schools',
        url: '/pages/schools/indonesia/indonesia'
      },
      {
        id: 3,
        title: '中国高校',
        desc: '汇集中国优质职业院校资源，展示特色专业',
        count: '0所院校',
        iconClass: 'china-schools',
        url: '/pages/schools/china/list/list'
      },
      {
        id: 4,
        title: '留学生服务',
        desc: '为留学生提供来华留学资讯、奖学金信息',
        count: '0学生',
        iconClass: 'students',
        url: '/pages/students/list/list'
      }
    ],

    // 最新资讯
    latestNews: [],
    // 客服状态
    serviceStatus: {
      isOnline: false,
      availableServices: 0,
      averageWaitTime: 0
    }
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    this.initPage()
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady: function () {
    // 页面渲染完成
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {
    // 页面显示时刷新数据
    this.refreshData()
  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide: function () {
    // 页面隐藏
  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload: function () {
    // 页面卸载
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
   * 用户点击右上角分享
   */
  onShareAppMessage: function () {
    return {
      title: '中印尼国际产教融合信息平台',
      path: '/pages/index/index',
      imageUrl: '/assets/images/share-cover.jpg'
    }
  },

  /**
   * 初始化页面
   */
  async initPage() {
    try {
      wx.showLoading({
        title: '加载中...'
      })
      
      // 获取系统配置
      await this.loadSystemConfig()
      
      // 并行加载数据
      await Promise.all([
        this.loadCarouselNews(),
        this.loadStatistics(),
        this.loadLatestNews(),
        this.loadServiceStatus()
      ])
      
    } catch (error) {
      console.error('页面初始化失败:', error)
    } finally {
      wx.hideLoading()
      this.setData({ loading: false })
    }
  },

  /**
   * 刷新数据
   */
  async refreshData() {
    try {
      await Promise.all([
        this.loadStatistics(),
        this.loadLatestNews(),
        this.loadServiceStatus()
      ])
      util.showSuccess('刷新成功')
    } catch (error) {
      console.error('数据刷新失败:', error)
      util.showError('刷新失败，请重试')
    }
  },

  /**
   * 加载轮播新闻
   */
  async loadCarouselNews() {
    try {
      const newsData = await api.news.getCarouselNews(4)
      
      // 处理新闻数据，添加背景色
      const bgColors = [
        '#667eea, #764ba2',
        '#f093fb, #f5576c',
        '#4facfe, #00f2fe',
        '#43e97b, #38f9d7'
      ]
      
      const processedNews = newsData.map((item, index) => ({
        ...item,
        bgColor: bgColors[index % bgColors.length],
        publishTime: util.formatTime(item.publishTime, 'MM-DD')
      }))
      
      this.setData({
        newsItems: processedNews
      })
    } catch (error) {
      console.error('加载轮播新闻失败:', error)
      // 使用默认数据
      this.setData({
        newsItems: [
          {
            id: 1,
            title: '中印尼职业教育合作论坛成功举办',
            summary: '深化两国职业教育合作，共建"一带一路"教育共同体',
            category: '重要新闻',
            publishTime: '01-15',
            bgColor: '#667eea, #764ba2'
          },
          {
            id: 2,
            title: '深圳职业技术学院印尼分校正式启动',
            summary: '首批开设5个专业，预计招收300名印尼学生',
            category: '合作项目',
            publishTime: '01-10',
            bgColor: '#f093fb, #f5576c'
          }
        ]
      })
    }
  },

  /**
   * 加载统计数据
   */
  async loadStatistics() {
    try {
      console.log('=== 开始加载统计数据 ===')
      console.log('API基础URL:', getApp().globalData.apiBase)
      
      // 获取联盟统计数据
      console.log('=== 正在请求联盟统计数据 ===')
      const allianceStats = await api.alliance.getAllianceStats()
      console.log('联盟统计数据完整响应:', JSON.stringify(allianceStats, null, 2))
      console.log('totalCount值:', allianceStats.totalCount)
      console.log('totalCount类型:', typeof allianceStats.totalCount)
      
      // 获取首页统计数据
      console.log('=== 正在请求首页统计数据 ===')
      const overviewStats = await api.public.getOverviewStats()
      console.log('首页统计数据完整响应:', JSON.stringify(overviewStats, null, 2))
      
      // 确保数据类型正确
      const totalCount = Number(allianceStats.totalCount) || 0
      console.log('处理后的totalCount:', totalCount)
      
      // 更新统计数据
      const updatedStats = this.data.statsData.map(item => {
        switch (item.key) {
          case 'universities':
            return { ...item, value: `${overviewStats.indoUniversities || 0}+` }
          case 'companies':
            return { ...item, value: `${overviewStats.chinaCompanies || 0}+` }
          case 'students':
            return { ...item, value: `${overviewStats.students || 0}+` }
          case 'schools':
            return { ...item, value: `${overviewStats.chinaUniversities || 0}+` }
          default:
            return item
        }
      })
      
      // 更新导航项目的计数
      const updatedNavItems = this.data.navItems.map(item => {
        switch (item.id) {
          case 1:
            return { ...item, count: `${totalCount}个成员` }
          case 2:
            return { ...item, count: `${overviewStats.indoUniversities || 0}所院校` }
          case 3:
            return { ...item, count: `${overviewStats.chinaUniversities || 0}所院校` }
          case 4:
            return { ...item, count: `${overviewStats.students || 0}学生` }
          default:
            return item
        }
      })
      
      console.log('=== 更新后的导航项目 ===')
      console.log('产教联盟项目:', updatedNavItems.find(item => item.id === 1))
      
      console.log('=== 调用setData前 ===')
      console.log('当前navItems[0].count:', this.data.navItems[0].count)
      
      this.setData({
        statsData: updatedStats,
        navItems: updatedNavItems
      }, () => {
        console.log('=== setData回调执行 ===')
        console.log('setData后navItems[0].count:', this.data.navItems[0].count)
        console.log('页面数据已更新，应该显示:', this.data.navItems[0].count)
        
        // 强制触发页面重新渲染
        setTimeout(() => {
          console.log('=== 延迟检查页面数据 ===')
          console.log('延迟后navItems[0].count:', this.data.navItems[0].count)
          
          // 如果数据仍然不正确，尝试再次设置
          if (this.data.navItems[0].count !== `${totalCount}个成员`) {
            console.log('=== 数据不一致，重新设置 ===')
            const forceUpdateNavItems = [...this.data.navItems]
            forceUpdateNavItems[0] = { ...forceUpdateNavItems[0], count: `${totalCount}个成员` }
            this.setData({ navItems: forceUpdateNavItems })
          }
        }, 100)
      })
      
      console.log('=== 数据更新完成 ===')
    } catch (error) {
      console.error('=== 加载统计数据失败 ===', error)
      console.error('错误详情:', error.message)
      console.error('错误堆栈:', error.stack)
    }
  },

  /**
   * 加载最新资讯
   */
  async loadLatestNews() {
    try {
      const newsData = await api.news.getNewsList({
        page: 1,
        size: 5
      })
      
      const processedNews = newsData.records?.map(item => ({
        ...item,
        publishTime: util.getRelativeTime(item.publishTime || item.createTime)
      })) || []
      
      this.setData({
        latestNews: processedNews
      })
    } catch (error) {
      console.error('加载最新资讯失败:', error)
    }
  },

  /**
   * 加载客服状态
   */
  async loadServiceStatus() {
    try {
      const status = await api.consultation.getServiceStatus()
      this.setData({
        serviceStatus: status
      })
    } catch (error) {
      console.error('加载客服状态失败:', error)
      // 使用默认状态
      this.setData({
        serviceStatus: {
          isOnline: false,
          availableServices: 0,
          averageWaitTime: 0
        }
      })
    }
  },

  /**
   * 页面导航
   */
  navigateTo(e) {
    const { url } = e.currentTarget.dataset
    if (!url) return
    
    // 检查是否需要登录
    const needLoginPages = [
      '/pages/schools/indonesia/indonesia',
      '/pages/companies/list/list',
      '/pages/schools/china/list/list',
      '/pages/students/list/list'
    ]
    
    if (needLoginPages.includes(url)) {
      util.requireLogin('访问此功能需要先登录').then(isLoggedIn => {
        if (isLoggedIn) {
          wx.navigateTo({ url })
        }
      })
    } else {
      wx.navigateTo({ url })
    }
  },

  /**
   * 加载系统配置
   */
  async loadSystemConfig() {
    try {
      const config = await api.public.getSystemConfig()
      this.setData({
        systemConfig: {
          systemName: config.systemName || '系统平台',
          siteDescription: config.siteDescription || '欢迎使用本平台',
          systemLogo: config.systemLogo || ''
        }
      })
    } catch (error) {
      console.error('加载系统配置失败:', error)
      // 使用默认配置
    }
  },

  /**
   * 处理轮播新闻点击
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