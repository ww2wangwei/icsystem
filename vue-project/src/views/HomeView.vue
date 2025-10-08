<template>
  <div class="home">
    <!-- 英雄区域 -->
    <section class="hero-section bg-gradient-to-br from-blue-600 via-purple-600 to-indigo-700 text-white py-16 md:py-24 relative overflow-hidden">
      <div class="container mx-auto px-4 relative z-10">
        <div class="max-w-4xl mx-auto text-center">
          <h1 class="text-3xl md:text-4xl lg:text-5xl font-bold mb-6 leading-tight">
            {{ systemConfig.siteName }}
          </h1>
          <p class="text-xl md:text-2xl mb-8 opacity-90 leading-relaxed">
            {{ systemConfig.siteDescription }}
          </p>
          <div class="flex flex-wrap justify-center gap-4">
            <button class="bg-white text-blue-600 hover:bg-gray-100 px-6 py-3 rounded-full text-sm font-medium transition-colors">
              培训项目
            </button>
            <button class="bg-white text-purple-600 hover:bg-gray-100 px-6 py-3 rounded-full text-sm font-medium transition-colors">
              合作报名
            </button>
            <button class="bg-transparent border-2 border-white hover:bg-white/10 text-white px-6 py-3 rounded-full text-sm font-medium transition-colors">
              高级合作
            </button>
          </div>
        </div>

        <!-- 背景装饰 -->
        <div class="absolute top-0 right-0 w-64 h-64 bg-white/10 rounded-full blur-3xl -mr-20 -mt-20"></div>
        <div class="absolute bottom-0 left-0 w-80 h-80 bg-white/5 rounded-full blur-3xl -ml-20 -mb-20"></div>
      </div>
    </section>

    <!-- 滚动新闻区域 -->
    <div class="scroll-notice bg-gradient-to-r from-blue-600 to-purple-600 rounded-xl p-6 mt-6 mx-4 relative overflow-hidden shadow-lg">
      <div class="flex items-center justify-between">
        <div class="flex items-center">
          <div class="left-label flex items-center text-white mr-6">
            <i class="fa fa-newspaper-o text-yellow-300 mr-2 text-lg"></i>
            <span class="font-semibold text-lg">联盟新闻</span>
          </div>
        </div>
        <router-link to="/news" class="text-white hover:text-yellow-300 transition-colors text-sm font-medium flex items-center" title="查看更多新闻">
          <span>查看更多</span>
          <i class="fa fa-arrow-right ml-1"></i>
        </router-link>
      </div>
      
      <!-- 新闻轮播容器 -->
      <div class="overflow-hidden flex-1 h-48 md:h-56 rounded-xl relative">
        <div ref="newsCarousel" class="flex transition-transform duration-500 ease-in-out w-full h-full" :style="{ transform: `translateX(-${currentNewsIndex * 100}%)` }">
          <!-- 动态渲染新闻轮播 -->
          <div 
            v-for="(newsItem, index) in newsItems" 
            :key="newsItem.id"
            class="carousel-slide min-w-full flex-shrink-0 relative"
          >
            <div :class="[
              'w-full h-full rounded-xl flex items-center justify-center relative overflow-hidden',
              index === 0 ? 'bg-gradient-to-br from-blue-900 to-indigo-800' :
              index === 1 ? 'bg-gradient-to-br from-green-900 to-teal-800' :
              index === 2 ? 'bg-gradient-to-br from-purple-900 to-pink-800' :
              'bg-gradient-to-br from-orange-900 to-red-800'
            ]">
              <!-- 新闻图标 -->
              <div class="absolute top-6 left-6 w-16 h-16 flex items-center justify-center bg-white/20 rounded-full">
                <i :class="[
                  'text-white text-2xl',
                  getCategoryIcon(newsItem.category)
                ]"></i>
              </div>
              
              <!-- 主要内容 -->
              <div class="text-center text-white px-8">
                <div class="mb-2">
                  <span :class="[
                    'text-black px-3 py-1 rounded-full text-xs font-bold',
                    getCategoryColor(newsItem.category)
                  ]">{{ newsItem.category }}</span>
                </div>
                <h3 class="text-2xl md:text-3xl font-bold mb-3">{{ newsItem.title }}</h3>
                <p class="text-lg opacity-90 mb-4">{{ newsItem.summary || '最新新闻更新' }}</p>
                <div class="flex justify-center gap-4 text-sm">
                  <span class="bg-white/20 px-3 py-1 rounded-full">{{ formatDate(newsItem.publishTime) }}</span>
                  <span class="bg-white/20 px-3 py-1 rounded-full">联盟平台</span>
                </div>
              </div>
              
              <!-- 装饰元素 -->
              <div class="absolute top-0 right-0 w-32 h-32 bg-white/5 rounded-full blur-2xl"></div>
              <div class="absolute bottom-0 left-0 w-24 h-24 bg-white/5 rounded-full blur-xl"></div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 控制按钮 -->
      <div class="absolute right-6 top-1/2 transform -translate-y-1/2 flex gap-3">
        <button @click="prevNews" class="w-10 h-10 flex items-center justify-center bg-white/20 backdrop-blur-sm rounded-full hover:bg-white/30 transition-all duration-300 text-white" title="上一条新闻">
          <i class="fa fa-angle-left text-lg"></i>
        </button>
        <button @click="nextNews" class="w-10 h-10 flex items-center justify-center bg-white/20 backdrop-blur-sm rounded-full hover:bg-white/30 transition-all duration-300 text-white" title="下一条新闻">
          <i class="fa fa-angle-right text-lg"></i>
        </button>
      </div>
      
      <!-- 轮播指示器 -->
      <div class="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex gap-3">
        <button 
          v-for="(item, index) in newsItems" 
          :key="index"
          @click="goToNews(index)"
          :class="['w-3 h-3 rounded-full bg-white transition-all duration-300', currentNewsIndex === index ? 'opacity-100' : 'opacity-50 hover:opacity-75']"
          :title="`第${index + 1}条新闻`"
        ></button>
      </div>
    </div>

    <!-- 数据概览 -->
    <section class="py-8 -mt-6 relative z-20">
      <div class="container mx-auto px-4">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 md:gap-6">
          <!-- 数据卡片1 -->
          <div class="bg-white rounded-xl shadow-sm p-4 md:p-6 transform transition-transform hover:-translate-y-1">
            <div class="flex items-start justify-between mb-2">
              <div class="bg-blue-100 p-2 rounded-lg">
                <i class="fa fa-university text-blue-500"></i>
              </div>
              <span class="text-green-500 text-xs font-medium flex items-center">
                <i class="fa fa-arrow-up mr-1"></i> 12%
              </span>
            </div>
            <div class="text-2xl md:text-3xl font-bold mb-1">{{ getPersonalizedStats.universities }}</div>
            <div class="text-gray-500 text-sm">印尼院校</div>
          </div>

          <!-- 数据卡片2 -->
          <div class="bg-white rounded-xl shadow-sm p-4 md:p-6 transform transition-transform hover:-translate-y-1">
            <div class="flex items-start justify-between mb-2">
              <div class="bg-green-100 p-2 rounded-lg">
                <i class="fa fa-building text-green-500"></i>
              </div>
              <span class="text-green-500 text-xs font-medium flex items-center">
                <i class="fa fa-arrow-up mr-1"></i> 8%
              </span>
            </div>
            <div class="text-2xl md:text-3xl font-bold mb-1">{{ getPersonalizedStats.companies }}</div>
            <div class="text-gray-500 text-sm">印尼中资企业</div>
          </div>

          <!-- 数据卡片3 -->
          <div class="bg-white rounded-xl shadow-sm p-4 md:p-6 transform transition-transform hover:-translate-y-1">
            <div class="flex items-start justify-between mb-2">
              <div class="bg-purple-100 p-2 rounded-lg">
                <i class="fa fa-users text-purple-500"></i>
              </div>
              <span class="text-green-500 text-xs font-medium flex items-center">
                <i class="fa fa-arrow-up mr-1"></i> 15%
              </span>
            </div>
            <div class="text-2xl md:text-3xl font-bold mb-1">{{ getPersonalizedStats.students }}</div>
            <div class="text-gray-500 text-sm">留学生</div>
          </div>

          <!-- 数据卡片4 -->
          <div class="bg-white rounded-xl shadow-sm p-4 md:p-6 transform transition-transform hover:-translate-y-1">
            <div class="flex items-start justify-between mb-2">
              <div class="bg-orange-100 p-2 rounded-lg">
                <i class="fa fa-university text-orange-500"></i>
              </div>
              <span class="text-green-500 text-xs font-medium flex items-center">
                <i class="fa fa-arrow-up mr-1"></i> 5%
              </span>
            </div>
            <div class="text-2xl md:text-3xl font-bold mb-1">{{ getPersonalizedStats.jobs }}</div>
            <div class="text-gray-500 text-sm">中国高校</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 功能模块区 -->
    <section class="py-12 md:py-16 bg-gray-50">
      <div class="container mx-auto px-4">
        <div class="text-center mb-12">
          <h2 class="text-2xl md:text-3xl lg:text-4xl font-bold text-gray-800 mb-4">平台核心功能</h2>
          <p class="text-gray-600 max-w-2xl mx-auto">为中印尼职业教育合作提供全方位的信息服务与资源对接</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 md:gap-8">
          <!-- 功能卡片1 -->
          <div class="bg-white rounded-xl shadow-sm overflow-hidden flex flex-col md:flex-row group transition-all duration-300 hover:shadow-md">
            <div class="md:w-1/3 bg-blue-50 p-6 flex items-center justify-center">
              <div class="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center group-hover:scale-110 transition-transform">
                <i class="fa fa-university text-blue-500 text-2xl"></i>
              </div>
            </div>
            <div class="md:w-2/3 p-6">
              <div class="flex justify-between items-start mb-3">
                <h3 class="text-xl font-semibold text-gray-800">印尼院校</h3>
                <span class="bg-blue-50 text-blue-500 text-xs px-2 py-1 rounded-full">{{ getPersonalizedStats.universities }}所院校</span>
              </div>
              <p class="text-gray-600 text-sm mb-4">提供印尼职业院校详细信息，包括专业设置、课程体系、合作需求等，助力中印尼院校对接合作。</p>
              <router-link to="/indonesia-universities" class="text-blue-500 hover:text-blue-600 text-sm font-medium flex items-center w-fit">
                查看详情 <i class="fa fa-arrow-right ml-1 text-xs"></i>
              </router-link>
            </div>
          </div>

          <!-- 功能卡片2 -->
          <div class="bg-white rounded-xl shadow-sm overflow-hidden flex flex-col md:flex-row group transition-all duration-300 hover:shadow-md">
            <div class="md:w-1/3 bg-green-50 p-6 flex items-center justify-center">
              <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center group-hover:scale-110 transition-transform">
                <i class="fa fa-building text-green-500 text-2xl"></i>
              </div>
            </div>
            <div class="md:w-2/3 p-6">
              <div class="flex justify-between items-start mb-3">
                <h3 class="text-xl font-semibold text-gray-800">中资企业</h3>
                <span class="bg-green-50 text-green-500 text-xs px-2 py-1 rounded-full">{{ getPersonalizedStats.companies }}家企业</span>
              </div>
              <p class="text-gray-600 text-sm mb-4">展示在印尼的中资企业信息及人才需求，搭建院校人才培养与企业用人需求的对接桥梁。</p>
              <router-link to="/china-companies" class="text-green-500 hover:text-green-600 text-sm font-medium flex items-center w-fit">
                查看详情 <i class="fa fa-arrow-right ml-1 text-xs"></i>
              </router-link>
            </div>
          </div>

          <!-- 功能卡片3 -->
          <div class="bg-white rounded-xl shadow-sm overflow-hidden flex flex-col md:flex-row group transition-all duration-300 hover:shadow-md">
            <div class="md:w-1/3 bg-red-50 p-6 flex items-center justify-center">
              <div class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center group-hover:scale-110 transition-transform">
                <i class="fa fa-graduation-cap text-red-500 text-2xl"></i>
              </div>
            </div>
            <div class="md:w-2/3 p-6">
              <div class="flex justify-between items-start mb-3">
                <h3 class="text-xl font-semibold text-gray-800">中国院校</h3>
                <span class="bg-red-50 text-red-500 text-xs px-2 py-1 rounded-full">{{ getPersonalizedStats.jobs }}所院校</span>
              </div>
              <p class="text-gray-600 text-sm mb-4">汇集中国优质职业院校资源，展示特色专业与国际化办学经验，促进职教资源共享。</p>
              <router-link to="/china-universities" class="text-red-500 hover:text-red-600 text-sm font-medium flex items-center w-fit">
                查看详情 <i class="fa fa-arrow-right ml-1 text-xs"></i>
              </router-link>
            </div>
          </div>

          <!-- 功能卡片4 -->
          <div class="bg-white rounded-xl shadow-sm overflow-hidden flex flex-col md:flex-row group transition-all duration-300 hover:shadow-md">
            <div class="md:w-1/3 bg-purple-50 p-6 flex items-center justify-center">
              <div class="w-16 h-16 bg-purple-100 rounded-full flex items-center justify-center group-hover:scale-110 transition-transform">
                <i class="fa fa-users text-purple-500 text-2xl"></i>
              </div>
            </div>
            <div class="md:w-2/3 p-6">
              <div class="flex justify-between items-start mb-3">
                <h3 class="text-xl font-semibold text-gray-800">印尼留学生</h3>
                <span class="bg-purple-50 text-purple-500 text-xs px-2 py-1 rounded-full">{{ getPersonalizedStats.students }}学生</span>
              </div>
              <p class="text-gray-600 text-sm mb-4">为印尼留学生提供来华留学资讯、奖学金信息及就业指导，助力留学生职业发展。</p>
              <router-link to="/students" class="text-purple-500 hover:text-purple-600 text-sm font-medium flex items-center w-fit">
                查看详情 <i class="fa fa-arrow-right ml-1 text-xs"></i>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 平台特色优势 -->
    <section class="py-12 md:py-16 bg-white">
      <div class="container mx-auto px-4">
        <div class="text-center mb-12">
          <h2 class="text-2xl md:text-3xl lg:text-4xl font-bold text-gray-800 mb-4">平台特色优势</h2>
          <p class="text-gray-600 max-w-2xl mx-auto">为中印尼职业教育合作提供全方位的创新服务</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 md:gap-8">
          <!-- 特色优势1 -->
          <div class="bg-gray-50 rounded-xl p-6 md:p-8 transition-transform hover:-translate-y-1 duration-300">
            <div class="w-14 h-14 bg-blue-100 rounded-lg flex items-center justify-center mb-5">
              <i class="fa fa-check-circle text-blue-500 text-2xl"></i>
            </div>
            <h3 class="text-xl font-semibold text-gray-800 mb-3">权威认证</h3>
            <p class="text-gray-600">所有合作院校及企业均经过严格审核认证，确保信息真实可靠，为合作双方提供信任保障。</p>
          </div>

          <!-- 特色优势2 -->
          <div class="bg-gray-50 rounded-xl p-6 md:p-8 transition-transform hover:-translate-y-1 duration-300">
            <div class="w-14 h-14 bg-green-100 rounded-lg flex items-center justify-center mb-5">
              <i class="fa fa-handshake-o text-green-500 text-2xl"></i>
            </div>
            <h3 class="text-xl font-semibold text-gray-800 mb-3">资源对接</h3>
            <p class="text-gray-600">提供精准的院校与企业资源对接服务，通过大数据匹配技术，高效连接供需双方需求。</p>
          </div>

          <!-- 特色优势3 -->
          <div class="bg-gray-50 rounded-xl p-6 md:p-8 transition-transform hover:-translate-y-1 duration-300">
            <div class="w-14 h-14 bg-purple-100 rounded-lg flex items-center justify-center mb-5">
              <i class="fa fa-globe text-purple-500 text-2xl"></i>
            </div>
            <h3 class="text-xl font-semibold text-gray-800 mb-3">国际化服务</h3>
            <p class="text-gray-600">提供双语服务支持，协助解决文化差异、政策解读、法律合规等国际化合作中的关键问题。</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 合作伙伴 -->
    <section class="py-12 md:py-16 bg-white">
      <div class="container mx-auto px-4">
        <div class="text-center mb-10">
          <h2 class="text-2xl md:text-3xl lg:text-4xl font-bold text-gray-800 mb-4">合作伙伴</h2>
          <p class="text-gray-600 max-w-2xl mx-auto">感谢以下机构对平台的大力支持</p>
        </div>

        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-6 md:gap-8">
          <!-- 合作伙伴Logo 1-6 -->
          <div v-for="i in 6" :key="i" class="bg-gray-50 rounded-lg p-4 flex items-center justify-center grayscale hover:grayscale-0 transition-all duration-300">
            <div class="w-16 h-8 bg-gray-200 rounded flex items-center justify-center">
              <span class="text-gray-400 text-xs">Logo {{ i }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { systemApi } from '../api/modules/system'
import { useAuthStore } from '@/stores/auth'
import publicApi from '@/api/modules/public'
import newsApi from '@/api/modules/news'

// 认证状态管理
const authStore = useAuthStore()

// 系统配置信息（动态获取）
const systemConfig = ref({
  siteName: '中印尼国际产教融合信息平台',
  siteDescription: '连接中国与印尼的职业教育资源，促进两国教育合作与人才交流'
})

// 统计数据（所有用户可见）
const statsData = ref({
  universities: '加载中...',
  companies: '加载中...',
  students: '加载中...',
  jobs: '加载中...'
})

const getPersonalizedStats = computed(() => {
  return statsData.value
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    console.log('开始加载统计数据...')
    const response = await publicApi.getAllianceStats()
    console.log('API响应:', response)
    console.log('API响应类型:', typeof response)
    console.log('API响应结构:', response ? Object.keys(response) : 'null')
    
    if (response && response.data) {
      console.log('响应数据:', response.data)
      console.log('响应数据类型:', typeof response.data)
      console.log('响应数据结构:', Object.keys(response.data))
      console.log('chinaUniversities值:', response.data.chinaUniversities)
      
      // 强制清除旧数据
      statsData.value = {
        universities: '0+',
        companies: '0+', 
        students: '0+',
        jobs: '0+'
      }
      
      // 延迟更新以确保DOM更新
      await nextTick()
      
      statsData.value = {
        universities: `${response.data.indoUniversities}+`,
        companies: `${response.data.chinaCompanies}+`,
        students: `${response.data.students}+`,
        jobs: `${response.data.chinaUniversities}+`
      }
      console.log('更新后的statsData:', statsData.value)
      console.log('jobs字段值:', statsData.value.jobs)
    } else {
      console.log('API响应无数据，使用默认值')
      // 设置默认值
      statsData.value = {
        universities: '8+',
        companies: '8+',
        students: '13+',
        jobs: '8+'
      }
    }
  } catch (error: any) {
    console.error('获取统计数据失败:', error)
    console.error('错误详情:', error.message || error)
    console.error('错误堆栈:', error.stack || 'no stack')
    // 如果API调用失败，设置默认值
    statsData.value = {
      universities: '8+',
      companies: '8+',
      students: '13+',
      jobs: '8+'
    }
  }
}

// 新闻轮播相关
const newsCarousel = ref<HTMLElement>()
const currentNewsIndex = ref(0)
const newsItems = ref<any[]>([])

let autoPlayInterval: number | null = null

// 切换到指定新闻
const goToNews = (index: number) => {
  currentNewsIndex.value = index
  updateCarouselPosition()
}

// 下一条新闻
const nextNews = () => {
  currentNewsIndex.value = (currentNewsIndex.value + 1) % newsItems.value.length
  updateCarouselPosition()
}

// 上一条新闻
const prevNews = () => {
  currentNewsIndex.value = currentNewsIndex.value === 0 ? newsItems.value.length - 1 : currentNewsIndex.value - 1
  updateCarouselPosition()
}

// 更新轮播位置
const updateCarouselPosition = () => {
  // transform 现在直接在模板中处理，这里只需要触发组件更新
  // Vue 3 的响应式系统会自动更新 DOM
}

// 开始自动播放
const startAutoPlay = () => {
  autoPlayInterval = window.setInterval(() => {
    nextNews()
  }, 5000) // 每5秒切换一次
}

// 停止自动播放
const stopAutoPlay = () => {
  if (autoPlayInterval) {
    window.clearInterval(autoPlayInterval)
    autoPlayInterval = null
  }
}

// 获取系统配置信息
const loadSystemConfig = async () => {
  try {
    const response = await systemApi.getPublicConfigs()
    if (response) {
      if (response.systemName) {
        systemConfig.value.siteName = response.systemName
      }
      if (response.siteDescription) {
        systemConfig.value.siteDescription = response.siteDescription
      }
    }
  } catch (error) {
    console.error('获取系统配置失败:', error)
    // 保持默认值
  }
}

// 加载滚动新闻数据
const loadCarouselNews = async () => {
  try {
    console.log('开始加载滚动新闻数据...')
    const response = await newsApi.getCarouselNews(4)
    console.log('新闻API响应:', response)
    
    if (response && Array.isArray(response)) {
      console.log('响应数据长度:', response.length)
      newsItems.value = response.map((item: any) => ({
        id: item.id,
        title: item.title,
        summary: item.summary || '',
        category: item.category || '联盟动态',
        publishTime: item.publishTime || item.createTime,
        coverImage: item.coverImage
      }))
      console.log('处理后的newsItems:', newsItems.value)
      console.log('轮播指示器数量:', newsItems.value.length)
      
      // 确保当前索引在有效范围内
      if (currentNewsIndex.value >= newsItems.value.length) {
        currentNewsIndex.value = 0
      }
    } else {
      console.log('响应数据不是数组，使用默认数据')
      // 如果获取失败，使用默认数据
      newsItems.value = [
        { id: 1, title: '中印尼职业教育合作论坛成功举办', summary: '深化两国职业教育合作，共建“一带一路”教育共同体', category: '重要新闻', publishTime: '2024-01-15' },
        { id: 2, title: '深圳职业技术学院印尼分校正式启动', summary: '首批开设5个专业，预计招收300名印尼学生', category: '合作项目', publishTime: '2024-01-10' },
        { id: 3, title: '华为印尼技术培训项目启动', summary: '为印尼培养500名5G通信技术人才', category: '技术培训', publishTime: '2024-01-08' },
        { id: 4, title: '2024年中印尼留学生奖学金项目开放申请', summary: '提供1000个奖学金名额，涵盖本科、硕士、博士', category: '奖学金', publishTime: '2024-01-05' }
      ]
      console.log('使用默认数据，数量:', newsItems.value.length)
    }
  } catch (error) {
    console.error('获取滚动新闻失败:', error)
    // 如果获取失败，使用默认数据
    newsItems.value = [
      { id: 1, title: '中印尼职业教育合作论坛成功举办', summary: '深化两国职业教育合作，共建“一带一路”教育共同体', category: '重要新闻', publishTime: '2024-01-15' },
      { id: 2, title: '深圳职业技术学院印尼分校正式启动', summary: '首批开设5个专业，预计招收300名印尼学生', category: '合作项目', publishTime: '2024-01-10' },
      { id: 3, title: '华为印尼技术培训项目启动', summary: '为印尼培养500名5G通信技术人才', category: '技术培训', publishTime: '2024-01-08' },
      { id: 4, title: '2024年中印尼留学生奖学金项目开放申请', summary: '提供1000个奖学金名额，涵盖本科、硕士、博士', category: '奖学金', publishTime: '2024-01-05' }
    ]
    console.log('出现错误，使用默认数据，数量:', newsItems.value.length)
  }
}

// 获取分类颜色
const getCategoryColor = (category: string) => {
  const colors: { [key: string]: string } = {
    '重要新闻': 'bg-yellow-500',
    '合作项目': 'bg-green-500',
    '技术培训': 'bg-purple-500',
    '奖学金': 'bg-orange-500',
    '联盟动态': 'bg-blue-500'
  }
  return colors[category] || 'bg-gray-500'
}

// 获取分类图标
const getCategoryIcon = (category: string) => {
  const icons: { [key: string]: string } = {
    '重要新闻': 'fa fa-handshake-o',
    '合作项目': 'fa fa-university',
    '技术培训': 'fa fa-cogs',
    '奖学金': 'fa fa-graduation-cap',
    '联盟动态': 'fa fa-newspaper-o'
  }
  return icons[category] || 'fa fa-newspaper-o'
}

// 格式化日期
const formatDate = (dateString: string) => {
  if (!dateString) return '最新'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 组件挂载时开始自动播放
onMounted(() => {
  loadSystemConfig()
  loadStatistics()
  loadCarouselNews()
  startAutoPlay()
})

// 组件卸载时清理定时器
onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  position: relative;
  z-index: 1;
}

.carousel-slide {
  flex-shrink: 0;
}

/* 轮播动画 */
.scroll-notice:hover .carousel-slide {
  animation-play-state: paused;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .hero-section {
    padding: 3rem 0;
  }
  
  .scroll-notice {
    margin: 1rem;
  }
}
</style>