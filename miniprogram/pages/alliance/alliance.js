const { 
  getAllianceInfo, 
  getAllianceStats, 
  getAllianceMemberCategories, 
  getAllianceProjectCategories,
  getAllianceProjects
} = require('../../api/alliance')

Page({
  data: {
    // 手风琴状态管理
    accordionStates: {
      info: false,
      contact: false,
      organization: false,
      projects: true
    },
    
    // 联盟信息，从API获取
    allianceInfo: {
      name: '',
      englishName: '',
      description: '',
      establishDate: '',
      logoUrl: '',
      website: '',
      mission: '',
      vision: '',
      status: '',
      contactInfo: {
        address: '',
        phone: '',
        email: ''
      }
    },
    stats: {
      memberCount: 0,
      projectCount: 0,
      cooperationCount: 0
    },
    // 组织结构数据 - 硬编码设置
    organizationStructure: [
      {
        name: '理事会',
        icon: '🏛️',
        role: '决策机构',
        description: '联盟最高决策机构，负责重大事项决策和战略规划'
      },
      {
        name: '秘书处',
        icon: '📋',
        role: '执行机构',
        description: '日常事务执行机构，负责联盟运营和协调工作'
      },
      {
        name: '专业委员会',
        icon: '🔬',
        role: '咨询机构',
        description: '专业领域咨询机构，提供技术指导和专业建议'
      }
    ],
    // 联盟成员分类数据 - 从API动态获取
    memberCategories: [],
    // 合作项目分类数据 - 从API动态获取
    projectCategories: [],
    
    // 合作项目数据
    projects: [],
    projectsLoaded: false, // 项目数据加载状态
    loading: true,
    refreshing: false,
    headerOpacity: 0,
    pageAnimation: {},
    showScrollTop: false
  },

  onLoad() {
    this.loadAllianceData()
    
    // 添加页面入场动画
    this.animatePageEntrance()
  },

  onPullDownRefresh() {
    this.setData({ refreshing: true })
    this.loadAllianceData().finally(() => {
      wx.stopPullDownRefresh()
      this.setData({ refreshing: false })
    })
  },

  /**
   * 页面入场动画
   */
  animatePageEntrance() {
    const animation = wx.createAnimation({
      duration: 800,
      timingFunction: 'ease-out'
    })
    
    animation.opacity(1).translateY(0).step()
    
    this.setData({
      pageAnimation: animation.export()
    })
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    wx.showToast({
      title: '已加载全部内容',
      icon: 'none'
    })
  },

  /**
   * 页面滚动事件
   */
  onPageScroll(e) {
    const scrollTop = e.scrollTop
    const showScrollTop = scrollTop > 300
    
    // 根据滚动位置调整页面头部透明度
    if (scrollTop > 100) {
      this.setData({
        headerOpacity: Math.min(scrollTop / 200, 1),
        showScrollTop: showScrollTop
      })
    } else {
      this.setData({
        headerOpacity: 0,
        showScrollTop: showScrollTop
      })
    }
  },

  /**
   * 回到顶部
   */
  scrollToTop() {
    wx.pageScrollTo({
      scrollTop: 0,
      duration: 500
    })
  },

  /**
   * 加载联盟数据
   */
  async loadAllianceData() {
    try {
      this.setData({ loading: true })
      
      // 并行加载所有数据
      const [allianceRes, statsRes, memberCategoriesRes, projectCategoriesRes, projectsRes] = await Promise.allSettled([
        getAllianceInfo(),
        getAllianceStats(),
        getAllianceMemberCategories(),
        getAllianceProjectCategories(),
        getAllianceProjects({ allianceId: 1 })
      ])

      // 处理联盟信息
      if (allianceRes.status === 'fulfilled' && allianceRes.value.code === 200) {
        const allianceData = allianceRes.value.data;
        this.setData({
          allianceInfo: {
            name: allianceData.name || '',
            englishName: allianceData.englishName || '',
            description: allianceData.description || '',
            establishDate: allianceData.establishedDate || '',
            logoUrl: allianceData.logoUrl || '',
            website: allianceData.website || '',
            mission: allianceData.mission || '',
            vision: allianceData.vision || '',
            status: allianceData.status || '',
            contactInfo: {
              address: allianceData.contactAddress || '',
              phone: allianceData.contactPhone || '',
              email: allianceData.contactEmail || ''
            }
          }
        })
      }

      // 处理统计数据
      if (statsRes.status === 'fulfilled' && statsRes.value.code === 200) {
        const statsData = statsRes.value.data;
        this.setData({
          stats: {
            memberCount: statsData.totalCount || 0,
            projectCount: statsData.projectCount || 0,
            cooperationCount: statsData.cooperationCount || 0
          }
        })
        
        // 同时更新成员分类数据，使用统计接口返回的真实数据
        const memberCategories = [
          {
            id: 'china_university',
            name: '中国高校',
            icon: 'university',
            color: '#4A90E2',
            members: new Array(statsData.chinaUniversities || 0).fill({})
          },
          {
            id: 'indonesia_university', 
            name: '印尼高校',
            icon: 'university',
            color: '#50C878',
            members: new Array(statsData.indoUniversities || 0).fill({})
          },
          {
            id: 'china_company',
            name: '中资企业',
            icon: 'company',
            color: '#9B59B6',
            members: new Array(statsData.chinaCompanies || 0).fill({})
          }
        ];
        
        this.setData({
          memberCategories: memberCategories
        })
      }

      // 组织结构数据已硬编码，无需从API获取

      // 处理成员分类数据 - 已在统计数据处理中完成，这里保留作为备用
      if (memberCategoriesRes.status === 'fulfilled' && memberCategoriesRes.value.code === 200 && !this.data.memberCategories.length) {
        this.setData({
          memberCategories: memberCategoriesRes.value.data || []
        })
      }

      // 处理项目分类数据
      if (projectCategoriesRes.status === 'fulfilled' && projectCategoriesRes.value.code === 200) {
        this.setData({
          projectCategories: projectCategoriesRes.value.data || []
        })
      }

      // 处理项目数据
      if (projectsRes.status === 'fulfilled' && projectsRes.value.code === 200) {
        const projectsData = projectsRes.value.data || []
        
        console.log('项目API响应:', projectsRes.value)
        console.log('获取到的项目数据:', projectsData)
        console.log('项目数据数量:', projectsData.length)
        
        // 将项目数据转换为页面期望的格式
        const transformedProjects = this.transformProjectsData(projectsData)
        
        console.log('转换后的项目数据:', transformedProjects)
        console.log('转换后项目数量:', transformedProjects.length)
        
        this.setData({
          projects: transformedProjects,
          projectsLoaded: true
        })
        
        // 如果没有项目数据，显示提示
        if (transformedProjects.length === 0) {
          console.warn('没有获取到项目数据')
        }
      } else {
        console.error('项目API请求失败:', projectsRes)
        this.setData({
          projects: [],
          projectsLoaded: true
        })
      }

      // 停止下拉刷新
      wx.stopPullDownRefresh()
      
      wx.showToast({
        title: '数据加载完成',
        icon: 'success',
        duration: 1000
      })

    } catch (error) {
      console.error('加载联盟数据失败:', error)
      wx.showToast({
        title: '加载失败，请重试',
        icon: 'none'
      })
      // 停止下拉刷新
      wx.stopPullDownRefresh()
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 访问官网
   */
  visitWebsite() {
    const { website } = this.data.allianceInfo
    if (!website) {
      wx.showToast({
        title: '官网地址暂未设置',
        icon: 'none'
      })
      return
    }

    wx.setClipboardData({
      data: website,
      success() {
        wx.showToast({
          title: '网址已复制',
          icon: 'success'
        })
      }
    })
  },



  /**
   * 转换项目数据为页面期望的分类格式
   */
  /**
   * 转换项目数据为页面显示格式
   * @param {Array} projectsData - 原始项目数据数组
   * @returns {Array} 转换后的项目数据数组
   */
  transformProjectsData(projectsData) {
    if (!Array.isArray(projectsData)) {
      console.warn('项目数据不是数组格式:', projectsData)
      return []
    }

    return projectsData.map(project => {
      if (!project || typeof project !== 'object') {
        console.warn('无效的项目数据:', project)
        return null
      }

      try {
        // 安全地转换项目数据
        const transformedProject = {
          id: project.id || 0,
          name: project.projectName || '未命名项目',
          status: this.getStatusText(project.projectStatus),
          statusClass: this.getStatusClass(project.projectStatus),
          type: this.getTypeText(project.projectType),
          duration: this.formatDuration(project.startDate, project.endDate),
          budget: this.formatBudget(project.budget),
          description: project.description || '暂无项目描述',
          participants: this.parseParticipants(project.participatingOrganizations),
          achievements: this.parseAchievements(project.achievements)
        }
        
        return transformedProject
      } catch (error) {
        console.error('转换项目数据时出错:', error, project)
        return null
      }
    }).filter(project => project !== null) // 过滤掉转换失败的项目
  },

  /**
   * 格式化预算金额
   * @param {number} budget - 预算金额
   * @returns {string} 格式化后的预算字符串
   */
  formatBudget(budget) {
    if (!budget || budget <= 0) {
      return ''
    }
    
    // 将预算转换为万元单位
    const budgetInWan = budget / 10000
    if (budgetInWan >= 1) {
      return `${budgetInWan.toFixed(1)}万元`
    } else {
      return `${budget}元`
    }
  },

  /**
   * 解析参与方信息
   * @param {string} participatingOrganizations - 参与方字符串
   * @returns {Array} 参与方数组
   */
  parseParticipants(participatingOrganizations) {
    if (!participatingOrganizations || typeof participatingOrganizations !== 'string') {
      return []
    }
    
    return participatingOrganizations
      .split(',')
      .map(p => p.trim())
      .filter(p => p.length > 0)
  },

  /**
   * 解析成果信息
   * @param {string} achievements - 成果字符串
   * @returns {Array} 成果数组
   */
  parseAchievements(achievements) {
    if (!achievements || typeof achievements !== 'string') {
      return []
    }
    
    return achievements
      .split('\n')
      .map(a => a.trim())
      .filter(a => a.length > 0)
  },

  /**
   * 获取状态文本
   */
  getStatusText(status) {
    const statusMap = {
      'planning': '规划中',
      'in_progress': '进行中', 
      'completed': '已完成',
      'suspended': '已暂停',
      'cancelled': '已取消'
    }
    return statusMap[status] || '未知状态'
  },

  /**
   * 获取状态样式类
   */
  getStatusClass(status) {
    const classMap = {
      'planning': 'status-planning',
      'in_progress': 'status-ongoing',
      'completed': 'status-completed',
      'suspended': 'status-suspended',
      'cancelled': 'status-cancelled'
    }
    return classMap[status] || 'status-unknown'
  },

  /**
   * 获取类型文本
   */
  getTypeText(type) {
    const typeMap = {
      'research': '科研项目',
      'training': '培训项目',
      'cooperation': '合作项目',
      'exchange': '交流项目',
      'other': '其他'
    }
    return typeMap[type] || '其他'
  },

  /**
   * 格式化项目持续时间
   */
  formatDuration(startDate, endDate) {
    if (!startDate && !endDate) {
      return '时间待定'
    }
    
    const start = startDate ? new Date(startDate).toLocaleDateString('zh-CN') : '待定'
    const end = endDate ? new Date(endDate).toLocaleDateString('zh-CN') : '待定'
    
    return `${start} - ${end}`
  },

  /**
   * 查看项目详情
   * @param {Object} e - 事件对象
   */
  viewProjectDetail(e) {
    try {
      const projectId = e.currentTarget.dataset.id
      if (!projectId) {
        wx.showToast({
          title: '项目ID无效',
          icon: 'error',
          duration: 2000
        })
        return
      }

      console.log('查看项目详情:', projectId)
      
      // 显示开发中提示
      wx.showModal({
        title: '功能开发中',
        content: '项目详情页面正在开发中，敬请期待！',
        showCancel: false,
        confirmText: '知道了'
      })
      
      // 项目详情页面跳转待实现
      // wx.navigateTo({
      //   url: `/pages/project-detail/project-detail?id=${projectId}`
      // })
    } catch (error) {
      console.error('查看项目详情时出错:', error)
      wx.showToast({
        title: '操作失败',
        icon: 'error',
        duration: 2000
      })
    }
  },

  /**
    * 查看成员详情
    */
   viewMemberDetail(e) {
     const { memberName } = e.currentTarget.dataset
     wx.showToast({
       title: `查看${memberName}详情`,
       icon: 'none'
     })
   },

   /**
    * 数据统计点击事件
    */
   onStatTap(e) {
     const { type } = e.currentTarget.dataset
     let title = ''
     switch(type) {
       case 'members':
         title = '联盟成员统计'
         break
       case 'projects':
         title = '合作项目统计'
         break
       case 'results':
         title = '合作成果统计'
         break
     }
     wx.showToast({
       title,
       icon: 'none'
     })
   },

   /**
    * 复制地址
    */
   copyAddress() {
     wx.setClipboardData({
       data: this.data.allianceInfo.contactInfo.address,
       success: () => {
         wx.showToast({
           title: '地址已复制',
           icon: 'success'
         })
       }
     })
   },

   /**
    * 复制邮箱
    */
   copyEmail() {
     wx.setClipboardData({
       data: this.data.allianceInfo.contactInfo.email,
       success: () => {
         wx.showToast({
           title: '邮箱已复制',
           icon: 'success'
         })
       }
     })
   },

   /**
    * 拨打电话
    */
   callPhone() {
     wx.makePhoneCall({
       phoneNumber: this.data.allianceInfo.contactInfo.phone
     })
   },

   /**
    * 切换组织层级展开状态
    */


   /**
    * 切换成员分类展开状态
    */
   toggleMemberCategory(e) {
     const { index } = e.currentTarget.dataset
     const key = `memberCategories[${index}].expanded`
     this.setData({
       [key]: !this.data.memberCategories[index].expanded
     })
   },

   /**
    * 切换项目分类展开状态
    */


   /**
    * 切换手风琴状态
    */
   toggleAccordion(e) {
     const { type } = e.currentTarget.dataset
     const key = `accordionStates.${type}`
     this.setData({
       [key]: !this.data.accordionStates[type]
     })
   }
 })