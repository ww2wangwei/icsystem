// 用户登录/注册页面 - 参考Vue前台设计
const api = require('../../../api/index.js')

Page({
  /**
   * 页面的初始数据
   */
  data: {
    // 当前标签页
    currentTab: 'login',
    
    // 加载状态
    loading: false,
    
    // 密码显示状态
    showPassword: false,
    showRegisterPassword: false,
    showConfirmPassword: false,
    
    // 用户类型选项
    userTypeOptions: [
      { label: '留学生', value: 'student' },
      { label: '中方院校', value: 'china_university' },
      { label: '印尼院校', value: 'indonesia_university' },
      { label: '印尼中资企业', value: 'china_company' }
    ],
    
    // 登录表单数据
    loginForm: {
      userType: '',
      userTypeIndex: -1,
      username: '',
      password: '',
      rememberMe: false
    },
    
    // 注册表单数据
    registerForm: {
      userType: '',
      userTypeIndex: -1,
      username: '',
      phone: '',
      email: '',
      password: '',
      confirmPassword: ''
    }
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    console.log('登录页面加载，当前标签页:', this.data.currentTab)
  },

  /**
   * 切换标签页
   */
  switchTab: function(e) {
    const tab = e.currentTarget.dataset.tab
    console.log('切换标签页到:', tab)
    this.setData({
      currentTab: tab
    })
    this.resetForms()
  },

  /**
   * 切换到登录页面
   */
  switchToLogin: function() {
    this.setData({
      currentTab: 'login'
    })
  },

  /**
   * 重置表单数据
   */
  resetForms: function() {
    this.setData({
      loginForm: {
        userType: '',
        userTypeIndex: -1,
        username: '',
        password: '',
        rememberMe: false
      },
      registerForm: {
        userType: '',
        userTypeIndex: -1,
        username: '',
        phone: '',
        email: '',
        password: '',
        confirmPassword: ''
      },
      showPassword: false,
      showRegisterPassword: false,
      showConfirmPassword: false
    })
  },

  /**
   * 登录表单用户类型选择
   */
  onUserTypeChange: function(e) {
    const index = parseInt(e.detail.value)
    const userType = this.data.userTypeOptions[index]
    this.setData({
      'loginForm.userType': userType.value,
      'loginForm.userTypeIndex': index
    })
  },

  /**
   * 注册表单用户类型选择
   */
  onRegisterUserTypeChange: function(e) {
    const index = parseInt(e.detail.value)
    const userType = this.data.userTypeOptions[index]
    this.setData({
      'registerForm.userType': userType.value,
      'registerForm.userTypeIndex': index
    })
  },

  /**
   * 登录表单输入处理
   */
  onLoginInput: function(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    this.setData({
      [`loginForm.${field}`]: value
    })
  },

  /**
   * 注册表单输入处理
   */
  onRegisterInput: function(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    this.setData({
      [`registerForm.${field}`]: value
    })
  },

  /**
   * 记住我选择变化
   */
  onRememberMeChange: function(e) {
    const checked = e.detail.value.length > 0
    this.setData({
      'loginForm.rememberMe': checked
    })
  },

  /**
   * 切换登录密码显示状态
   */
  togglePassword: function() {
    const newState = !this.data.showPassword
    console.log('切换登录密码显示状态:', newState ? '显示' : '隐藏')
    this.setData({
      showPassword: newState
    })
  },

  /**
   * 切换注册密码显示状态
   */
  toggleRegisterPassword: function() {
    const newState = !this.data.showRegisterPassword
    this.setData({
      showRegisterPassword: newState
    })
  },

  /**
   * 切换确认密码显示状态
   */
  toggleConfirmPassword: function() {
    const newState = !this.data.showConfirmPassword
    this.setData({
      showConfirmPassword: newState
    })
  },

  /**
   * 表单验证
   */
  validateLoginForm: function() {
    const { userType, username, password } = this.data.loginForm
    
    if (!userType) {
      wx.showToast({
        title: '请选择用户类型',
        icon: 'none'
      })
      return false
    }
    
    if (!username || username.trim().length < 3) {
      wx.showToast({
        title: '用户名至少需要3个字符',
        icon: 'none'
      })
      return false
    }
    
    if (!password || password.length < 6) {
      wx.showToast({
        title: '密码至少需要6个字符',
        icon: 'none'
      })
      return false
    }
    
    return true
  },

  /**
   * 注册表单验证
   */
  validateRegisterForm: function() {
    const { userType, username, phone, email, password, confirmPassword } = this.data.registerForm
    
    if (!userType) {
      wx.showToast({
        title: '请选择用户类型',
        icon: 'none'
      })
      return false
    }
    
    if (!username || username.trim().length < 3) {
      wx.showToast({
        title: '用户名至少需要3个字符',
        icon: 'none'
      })
      return false
    }
    
    // 用户名格式验证
    if (!/^[a-zA-Z0-9_\u4e00-\u9fa5]+$/.test(username)) {
      wx.showToast({
        title: '用户名只能包含字母、数字、下划线和中文',
        icon: 'none'
      })
      return false
    }
    
    // 手机号验证
    if (!phone || !/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({
        title: '请输入正确的手机号格式',
        icon: 'none'
      })
      return false
    }
    
    // 邮箱验证
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      wx.showToast({
        title: '请输入正确的邮箱格式',
        icon: 'none'
      })
      return false
    }
    
    // 密码验证
    if (!password || password.length < 6) {
      wx.showToast({
        title: '密码长度至少需要6位',
        icon: 'none'
      })
      return false
    }
    
    if (!/^(?=.*[a-zA-Z])(?=.*\d)/.test(password)) {
      wx.showToast({
        title: '密码必须包含字母和数字',
        icon: 'none'
      })
      return false
    }
    
    // 确认密码验证
    if (password !== confirmPassword) {
      wx.showToast({
        title: '两次输入的密码不一致',
        icon: 'none'
      })
      return false
    }
    
    return true
  },

  /**
   * 处理登录提交
   */
  handleLogin: async function(e) {
    console.log('登录表单提交')
    
    if (!this.validateLoginForm()) {
      return
    }
    
    this.setData({ loading: true })
    
    try {
      const { username, password, rememberMe } = this.data.loginForm
      
      // 调用登录API
      const result = await api.auth.login({
        username: username.trim(),
        password: password
      })
      
      console.log('登录API返回结果:', result)
      
      // 登录成功
      wx.showToast({
        title: '登录成功！',
        icon: 'success'
      })
      
      // 保存用户信息到本地存储
      if (rememberMe) {
        wx.setStorageSync('userInfo', result)
      }
      
      // 延迟返回上一页
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
      
    } catch (error) {
      console.error('登录失败:', error)
      wx.showToast({
        title: error.message || '登录失败，请稍后重试',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 处理注册提交
   */
  handleRegister: async function(e) {
    console.log('注册表单提交')
    
    if (!this.validateRegisterForm()) {
      return
    }
    
    this.setData({ loading: true })
    
    try {
      const { userType, username, phone, email, password } = this.data.registerForm
      
      // 用户类型映射 - 修复映射以匹配后端期望的整数类型
      const userTypeMap = {
        'admin': 0,
        'china_university': 1,
        'indonesia_university': 2,
        'china_company': 3,
        'student': 4
      }
      
      const registerData = {
        username: username.trim(),
        password: password,
        confirmPassword: password,
        nickname: username.trim(),
        email: email.trim(),
        phone: phone.trim(),
        userType: userTypeMap[userType] || 4
      }
      
      console.log('注册数据:', registerData)
      
      // 调用注册API
      await api.auth.register(registerData)
      
      wx.showToast({
        title: '注册成功，即将自动登录...',
        icon: 'success'
      })
      
      // 注册成功后自动登录
      setTimeout(async () => {
        try {
          const loginResult = await api.auth.login({
            username: username.trim(),
            password: password
          })
          
          console.log('自动登录成功:', loginResult)
          wx.navigateBack()
          
        } catch (loginError) {
          console.error('自动登录失败:', loginError)
          wx.showToast({
            title: '自动登录失败，请手动登录',
            icon: 'none'
          })
          this.switchToLogin()
        }
      }, 1500)
      
    } catch (error) {
      console.error('注册失败:', error)
      wx.showToast({
        title: error.message || '注册失败，用户名或邮箱可能已被使用',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  }
})