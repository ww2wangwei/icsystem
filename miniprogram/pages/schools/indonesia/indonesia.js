// 印尼院校页面
const schoolsApi = require('../../../api/schools')
const allianceApi = require('../../../api/alliance')

Page({
  /**
   * 页面的初始数据
   */
  data: {
    // 搜索和筛选
    searchQuery: '',
    typeIndex: 0,
    locationIndex: 0,
    typeOptions: ['全部类型', '公立大学', '私立大学', '职业院校', '技术学院'],
    locationOptions: ['全部地区', '雅加达', '万隆', '泗水', '日惹', '巴厘岛', '其他地区'],
    
    // 院校数据
    schools: [],
    filteredSchools: [],
    loading: true,
    
    // 产教联盟信息
    allianceInfo: {
      name: '国际产教融合联盟',
      description: '致力于搭建职业教育合作平台，推动产教深度融合，促进在职业教育领域的资源共享、师资交流、学生互换、课程共建、标准互认等方面的深度合作。',
      mission: '搭建职业教育合作桥梁，促进产教深度融合，培养适应经济社会发展需求的高素质技术技能人才，推动职业教育国际化发展。',
      vision: '成为职业教育合作的引领者，构建产教融合的国际典范，打造具有全球影响力的职业教育合作平台，为职业教育现代化和国际化发展贡献力量。'
    },
    
    // 联盟统计数据
    allianceStats: {
      universities: 0,
      companies: 0,
      islands: 5
    }
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.loadSchoolsData()
    this.loadAllianceStats()
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 页面显示时刷新数据
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    this.loadSchoolsData()
    this.loadAllianceStats()
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    // 可以实现分页加载
  },

  /**
   * 加载院校数据
   */
  async loadSchoolsData() {
    try {
      this.setData({ loading: true })
      
      const response = await schoolsApi.getIndonesiaSchools({
        page: 1,
        size: 100
      })
      
      if (response && response.data && response.data.records) {
        const schools = response.data.records.map(item => ({
          id: item.id,
          name: item.name || '未知院校',
          englishName: item.englishName || '',
          location: this.formatLocation(item.location),
          schoolNature: this.formatSchoolNature(item.schoolNature),
          allianceStatus: item.allianceStatus || 'not_joined',
          logoUrl: item.logoUrl || '',
          description: item.description || '',
          cooperationNeeds: item.cooperationNeeds || '',
          contactInfo: {
            phone: item.contactPhone || '',
            email: item.contactEmail || '',
            address: item.contactAddress || ''
          }
        }))
        
        this.setData({
          schools: schools,
          filteredSchools: schools
        })
        
        // 更新联盟统计中的院校数量
        this.setData({
          'allianceStats.universities': schools.filter(s => s.allianceStatus === 'joined').length
        })
      } else {
        console.warn('院校数据格式异常:', response)
        this.loadMockData()
      }
    } catch (error) {
      console.error('加载院校数据失败:', error)
      this.loadMockData()
    } finally {
      this.setData({ loading: false })
      wx.stopPullDownRefresh()
    }
  },

  /**
   * 加载联盟统计数据
   */
  async loadAllianceStats() {
    try {
      // 这里可以调用联盟统计API
      // const stats = await allianceApi.getStats()
      
      // 暂时使用模拟数据
      this.setData({
        'allianceStats.companies': 25,
        'allianceStats.islands': 5
      })
    } catch (error) {
      console.error('加载联盟统计数据失败:', error)
    }
  },

  /**
   * 加载模拟数据
   */
  loadMockData() {
    const mockSchools = [
      {
        id: 1,
        name: '印度尼西亚大学',
        englishName: 'University of Indonesia',
        location: '雅加达',
        schoolNature: '公立大学',
        allianceStatus: 'joined',
        logoUrl: '',
        description: '印度尼西亚最古老和最著名的大学之一',
        cooperationNeeds: '师资交流',
        contactInfo: {
          phone: '+62-21-7863479',
          email: 'international@ui.ac.id',
          address: '印度尼西亚雅加达德波克市'
        }
      },
      {
        id: 2,
        name: '万隆理工学院',
        englishName: 'Bandung Institute of Technology',
        location: '万隆',
        schoolNature: '公立大学',
        allianceStatus: 'joined',
        logoUrl: '',
        description: '印尼顶尖的理工科大学',
        cooperationNeeds: '技术合作',
        contactInfo: {
          phone: '+62-22-2500935',
          email: 'info@itb.ac.id',
          address: '印度尼西亚西爪哇省万隆市'
        }
      },
      {
        id: 3,
        name: '日惹国立大学',
        englishName: 'Yogyakarta State University',
        location: '日惹',
        schoolNature: '公立大学',
        allianceStatus: 'not_joined',
        logoUrl: '',
        description: '印尼著名的师范类大学',
        cooperationNeeds: '教育合作',
        contactInfo: {
          phone: '+62-274-586168',
          email: 'info@uny.ac.id',
          address: '印度尼西亚日惹特区'
        }
      }
    ]
    
    this.setData({
      schools: mockSchools,
      filteredSchools: mockSchools,
      'allianceStats.universities': mockSchools.filter(s => s.allianceStatus === 'joined').length
    })
  },

  /**
   * 搜索输入处理
   */
  onSearchInput(e) {
    const query = e.detail.value
    this.setData({ searchQuery: query })
    this.filterSchools()
  },

  /**
   * 类型筛选变化
   */
  onTypeChange(e) {
    const index = parseInt(e.detail.value)
    this.setData({ typeIndex: index })
    this.filterSchools()
  },

  /**
   * 地区筛选变化
   */
  onLocationChange(e) {
    const index = parseInt(e.detail.value)
    this.setData({ locationIndex: index })
    this.filterSchools()
  },

  /**
   * 筛选院校
   */
  filterSchools() {
    const { schools, searchQuery, typeIndex, locationIndex, typeOptions, locationOptions } = this.data
    
    let filtered = schools
    
    // 搜索筛选
    if (searchQuery.trim()) {
      const query = searchQuery.toLowerCase()
      filtered = filtered.filter(school => 
        school.name.toLowerCase().includes(query) ||
        (school.englishName && school.englishName.toLowerCase().includes(query))
      )
    }
    
    // 类型筛选
    if (typeIndex > 0) {
      const selectedType = typeOptions[typeIndex]
      filtered = filtered.filter(school => school.schoolNature === selectedType)
    }
    
    // 地区筛选
    if (locationIndex > 0) {
      const selectedLocation = locationOptions[locationIndex]
      filtered = filtered.filter(school => school.location === selectedLocation)
    }
    
    this.setData({ filteredSchools: filtered })
  },

  /**
   * 点击院校卡片
   */
  onSchoolTap(e) {
    const school = e.currentTarget.dataset.school
    
    // 显示院校详情
    wx.showModal({
      title: school.name,
      content: `${school.englishName}\n\n${school.description}\n\n联系方式：${school.contactInfo.email}`,
      showCancel: false,
      confirmText: '知道了'
    })
  },

  /**
   * 格式化地理位置
   */
  formatLocation(location) {
    const locationMap = {
      'jakarta': '雅加达',
      'bandung': '万隆',
      'surabaya': '泗水',
      'yogyakarta': '日惹',
      'bali': '巴厘岛',
      'java': '爪哇岛',
      'sumatra': '苏门答腊岛',
      'kalimantan': '加里曼丹岛',
      'sulawesi': '苏拉威西岛',
      'papua': '巴布亚岛'
    }
    
    return locationMap[location] || location || '其他地区'
  },

  /**
   * 格式化学校性质
   */
  formatSchoolNature(nature) {
    const natureMap = {
      'public': '公立大学',
      'private': '私立大学',
      'vocational': '职业院校',
      'technical': '技术学院',
      'national-undergraduate': '公立大学',
      'private-undergraduate': '私立大学'
    }
    
    return natureMap[nature] || nature || '未知类型'
  }
})