// 小程序入口文件
const api = require('./api/index')

App({
  /**
   * 小程序初始化完成时触发，全局只触发一次
   */
  onLaunch: function () {
    console.log('小程序启动')
    
    // 延迟执行，确保App实例完全初始化
    setTimeout(() => {
      // 获取系统配置
      this.loadSystemConfig()
      
      // 检查登录状态
      this.checkLoginStatus()
      
      // 获取系统信息
      this.getSystemInfo()
    }, 100)
  },

  /**
   * 小程序启动，或从后台进入前台显示时触发
   */
  onShow: function (options) {
    console.log('小程序显示')
  },

  /**
   * 小程序从前台进入后台时触发
   */
  onHide: function () {
    console.log('小程序隐藏')
  },

  /**
   * 小程序发生脚本错误或 API 调用报错时触发
   */
  onError: function (msg) {
    console.error('小程序错误:', msg)
  },

  /**
   * 检查用户登录状态
   */
  checkLoginStatus: function() {
    const token = wx.getStorageSync('token')
    if (token) {
      // 验证token有效性
      this.validateToken(token)
    }
  },

  /**
   * 验证token有效性
   */
  validateToken: function(token) {
    wx.request({
      url: this.globalData.apiBase + '/auth/validate-token',
      method: 'GET',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.success) {
          this.globalData.isLoggedIn = true
          this.globalData.userInfo = res.data.data
        } else {
          // token无效，清除本地存储
          wx.removeStorageSync('token')
          this.globalData.isLoggedIn = false
          this.globalData.userInfo = null
        }
      },
      fail: () => {
        wx.removeStorageSync('token')
        this.globalData.isLoggedIn = false
        this.globalData.userInfo = null
      }
    })
  },

  /**
   * 获取系统信息
   */
  getSystemInfo: function() {
    wx.getSystemInfo({
      success: (res) => {
        this.globalData.systemInfo = res
        console.log('系统信息:', res)
      }
    })
  },

  /**
   * 加载系统配置
   */
  loadSystemConfig: function() {
    api.public.getSystemConfig().then(res => {
      if (res && res.systemName) {
        // 更新全局配置
        this.globalData.systemConfig = res
        this.globalData.appConfig.name = res.systemName
        
        // 动态设置导航栏标题
        wx.setNavigationBarTitle({
          title: res.systemName
        })
        
        console.log('系统配置加载成功:', res)
      }
    }).catch(err => {
      console.error('获取系统配置失败:', err)
      // 使用默认配置
      this.globalData.systemConfig = {
        systemName: '系统平台',
        systemLogo: '',
        siteDescription: '欢迎使用本平台'
      }
      // 设置默认导航栏标题
      wx.setNavigationBarTitle({
        title: '系统平台'
      })
    })
  },

  /**
   * 全局数据
   */
  globalData: {
    // API基础地址 - 连接到真实的SpringBoot后端
    apiBase: 'http://localhost:8080/api',
    
    // 用户登录状态
    isLoggedIn: false,
    
    // 用户信息
    userInfo: null,
    
    // 系统信息
    systemInfo: null,
    
    // 系统配置
    systemConfig: {
      systemName: '系统平台',
      systemLogo: '',
      siteDescription: '欢迎使用本平台',
      contactEmail: '',
      contactPhone: '',
      contactAddress: '',
      systemCopyright: ''
    },
    
    // 应用配置
    appConfig: {
      name: '系统平台',
      version: '1.0.0'
    }
  }
})