<template>
  <div class="bg-gray-50 text-gray-800">
    <!-- 页面标题区域 -->
    <section class="bg-gradient-to-r from-blue-600 to-purple-600 text-white py-8 mb-10">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
          <div>
            <div class="flex items-center mb-2">
              <i class="fa fa-newspaper text-2xl mr-3"></i>
              <h1 class="text-2xl md:text-3xl font-bold">联盟新闻</h1>
            </div>
            <p class="text-white/90">了解中印尼职业教育产教联盟的最新动态、政策变化和重要活动</p>
          </div>
          <div class="mt-4 md:mt-0 w-full md:w-auto">
            <!-- 搜索和筛选区域 -->
            <div class="flex flex-col md:flex-row gap-3">
              <!-- 分类筛选 -->
              <select 
                v-model="categoryFilter" 
                @change="applyFilters" 
                class="py-2 px-3 rounded-lg text-gray-800 bg-white border border-gray-300 focus:outline-none focus:ring-2 focus:ring-green-300"
              >
                <option value="">全部分类</option>
                <option value="政策解读">政策解读</option>
                <option value="联盟动态">联盟动态</option>
                <option value="合作交流">合作交流</option>
                <option value="教育资讯">教育资讯</option>
                <option value="活动通知">活动通知</option>
              </select>
              
              <!-- 时间筛选 -->
              <select 
                v-model="timeFilter" 
                @change="applyFilters" 
                class="py-2 px-3 rounded-lg text-gray-800 bg-white border border-gray-300 focus:outline-none focus:ring-2 focus:ring-green-300"
              >
                <option value="">全部时间</option>
                <option value="today">今天</option>
                <option value="week">本周</option>
                <option value="month">本月</option>
                <option value="quarter">本季度</option>
                <option value="year">本年</option>
              </select>
              
              <!-- 关键词搜索 -->
              <div class="relative">
                <input 
                  type="text" 
                  v-model="searchTerm" 
                  @input="applyFilters" 
                  placeholder="搜索新闻..." 
                  class="py-2 px-4 pr-10 rounded-lg text-gray-800 bg-white border border-gray-300 focus:outline-none focus:ring-2 focus:ring-green-300"
                >
                <button class="absolute right-0 top-0 h-full px-3 flex items-center justify-center text-gray-500 hover:text-gray-700 focus:outline-none" title="搜索">
                  <i class="fa fa-search"></i>
                </button>
              </div>
              
              <!-- 清除筛选按钮 -->
              <button 
                @click="clearAllFilters" 
                class="py-2 px-4 bg-gray-500 text-white rounded-lg hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-gray-300 transition-colors"
                title="清除筛选"
              >
                <i class="fa fa-refresh mr-1"></i>
                清除
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 新闻内容区域 -->
    <main class="py-8">
      <section class="container mx-auto px-4">
        <!-- 新闻列表 -->
         <div class="bg-white rounded-xl shadow-sm divide-y divide-gray-200">
           <div 
             v-for="news in paginatedNews" 
             :key="news.id" 
             class="flex items-start justify-between p-4 hover:bg-gray-50 transition-colors"
           >
            <div class="flex-1 pr-4">
              <div class="flex items-center gap-3 mb-2">
                <span :class="getCategoryColor(news.category)" class="text-white text-xs px-2 py-0.5 rounded-full">{{ news.category }}</span>
                <span class="text-gray-500 text-xs">{{ news.date }}</span>
              </div>
              <h3 class="text-base md:text-lg font-semibold text-gray-800 mb-1 line-clamp-2" v-html="news.title"></h3>
              <div class="text-gray-600 text-sm line-clamp-2" v-html="news.summary"></div>
            </div>
            <div class="ml-4">
              <button 
                @click="showNewsDetail(news.id)" 
                class="bg-primary text-white px-3 py-2 rounded-lg text-sm font-medium hover:bg-primary/90 transition-colors" 
                title="查看详情"
              >
                查看详情
              </button>
            </div>
          </div>
          
          <!-- 空状态 -->
           <div v-if="paginatedNews.length === 0" class="text-center py-12">
            <i class="fas fa-newspaper text-gray-400 text-6xl mb-4"></i>
            <h3 class="text-xl font-semibold text-gray-600 mb-2">暂无相关新闻</h3>
            <p class="text-gray-500">请尝试调整搜索关键词</p>
          </div>
        </div>

        <!-- 分页控件 -->
        <div class="mt-10 flex justify-center">
          <nav class="flex items-center space-x-1">
            <button 
              @click="prevPage" 
              :disabled="currentPage <= 1" 
              class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed" 
              title="上一页"
            >
              <i class="fa fa-chevron-left"></i>
            </button>
            <button 
              v-for="page in visiblePages" 
              :key="page" 
              @click="goToPage(page)" 
              :class="[
                'px-4 py-2 rounded-lg font-medium',
                page === currentPage 
                  ? 'bg-primary text-white' 
                  : 'border border-gray-300 text-gray-600 hover:bg-gray-50'
              ]"
            >
              {{ page }}
            </button>
            <span v-if="totalPages > 5 && currentPage < totalPages - 2" class="px-2 text-gray-400">...</span>
            <button 
              v-if="totalPages > 5 && currentPage < totalPages - 2" 
              @click="goToPage(totalPages)" 
              class="px-4 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50"
            >
              {{ totalPages }}
            </button>
            <button 
              @click="nextPage" 
              :disabled="currentPage >= totalPages" 
              class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed" 
              title="下一页"
            >
              <i class="fa fa-chevron-right"></i>
            </button>
          </nav>
        </div>
      </section>
    </main>

    <!-- 新闻详情模态框 -->
    <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 z-50">
      <div class="flex items-center justify-center min-h-screen p-4">
        <div class="bg-white rounded-xl max-w-4xl w-full max-h-screen overflow-y-auto">
          <div class="p-6">
            <div class="flex justify-between items-start mb-6">
              <h2 class="text-2xl font-bold text-gray-800">{{ selectedNews?.title || '' }}</h2>
              <button @click="hideModal" class="text-gray-500 hover:text-gray-700 text-2xl" title="关闭">
                <i class="fa fa-times"></i>
              </button>
            </div>
            <div v-if="selectedNews" class="prose max-w-none">
              <div class="mb-6">
                <div class="flex items-center gap-4 mb-4">
                  <span :class="getCategoryColor(selectedNews.category)" class="text-white text-sm px-3 py-1 rounded-full font-medium">{{ selectedNews.category }}</span>
                  <span class="text-gray-500 text-sm">{{ selectedNews.date }}</span>
                </div>
                
                <h3 class="text-2xl font-bold text-gray-800 mb-4" v-html="selectedNews.title"></h3>
                
                <p class="text-lg text-gray-600 mb-6" v-html="selectedNews.summary"></p>
              </div>
              
              <div class="prose prose-lg max-w-none">
                <div 
                  class="rich-content text-gray-700 leading-relaxed"
                  v-html="selectedNews.content"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Header from '@/components/Header.vue'
import newsApi from '@/api/modules/news'

// 定义新闻数据类型
interface NewsItem {
  id: number
  title: string
  summary: string
  content: string
  category: string
  date: string
}

// 响应式数据
const newsData = ref<NewsItem[]>([])
const filteredNewsData = ref<NewsItem[]>([])
const searchTerm = ref('')
const categoryFilter = ref('')
const timeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const showModal = ref(false)
const selectedNews = ref<NewsItem | null>(null)

// 计算属性
const totalPages = computed(() => {
  return Math.ceil(filteredNewsData.value.length / pageSize.value)
})

const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

const paginatedNews = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredNewsData.value.slice(start, end)
})

// 获取分类颜色
const getCategoryColor = (category: string) => {
  const colors: { [key: string]: string } = {
    '联盟动态': 'bg-blue-500',
    '政策解读': 'bg-green-500',
    '合作交流': 'bg-purple-500',
    '教育资讯': 'bg-orange-500',
    '活动通知': 'bg-red-500'
  }
  return colors[category] || 'bg-gray-500'
}

// 综合筛选功能
const applyFilters = async () => {
  try {
    // 构建查询参数
    const params: any = {
      current: 1,
      size: 1000 // 获取所有匹配的新闻
    }
    
    // 添加搜索关键词
    if (searchTerm.value.trim()) {
      params.title = searchTerm.value
    }
    
    // 添加分类筛选
    if (categoryFilter.value) {
      params.category = categoryFilter.value
    }
    
    // 添加时间筛选
    if (timeFilter.value) {
      params.timeRange = timeFilter.value
    }
    
    // 调用后端搜索API
    const response = await newsApi.getNews(params)
    
    if (response && response.records) {
      // 映射后端数据到前端格式
      const searchResults = response.records.map((item: any) => ({
        id: item.id,
        title: item.title,
        summary: item.summary,
        content: item.content,
        category: item.category,
        date: item.publishTime || item.createTime
      }))
      
      // 如果没有任何筛选条件，显示所有新闻
      if (!searchTerm.value.trim() && !categoryFilter.value && !timeFilter.value) {
        filteredNewsData.value = newsData.value
      } else {
        filteredNewsData.value = searchResults
      }
    } else {
      filteredNewsData.value = []
    }
  } catch (error) {
    console.error('筛选新闻失败:', error)
    // 如果API调用失败，回退到本地筛选
    let results = newsData.value
    
    // 关键词筛选
    if (searchTerm.value.trim()) {
      const term = searchTerm.value.toLowerCase()
      results = results.filter(news => 
        news.title.toLowerCase().includes(term) ||
        news.summary.toLowerCase().includes(term) ||
        news.content.toLowerCase().includes(term)
      )
    }
    
    // 分类筛选
    if (categoryFilter.value) {
      results = results.filter(news => news.category === categoryFilter.value)
    }
    
    // 时间筛选
    if (timeFilter.value) {
      results = results.filter(news => isWithinTimeRange(news.date, timeFilter.value))
    }
    
    filteredNewsData.value = results
  }
  
  currentPage.value = 1
}

// 时间范围判断函数
const isWithinTimeRange = (dateString: string, range: string): boolean => {
  const newsDate = new Date(dateString)
  const now = new Date()
  
  switch (range) {
    case 'today':
      return isSameDay(newsDate, now)
    case 'week':
      const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000)
      return newsDate >= weekAgo
    case 'month':
      const monthAgo = new Date(now.getFullYear(), now.getMonth() - 1, now.getDate())
      return newsDate >= monthAgo
    case 'quarter':
      const quarterAgo = new Date(now.getFullYear(), now.getMonth() - 3, now.getDate())
      return newsDate >= quarterAgo
    case 'year':
      const yearAgo = new Date(now.getFullYear() - 1, now.getMonth(), now.getDate())
      return newsDate >= yearAgo
    default:
      return true
  }
}

// 判断是否为同一天
const isSameDay = (date1: Date, date2: Date): boolean => {
  return date1.getFullYear() === date2.getFullYear() &&
         date1.getMonth() === date2.getMonth() &&
         date1.getDate() === date2.getDate()
}

// 清除所有筛选条件
const clearAllFilters = async () => {
  searchTerm.value = ''
  categoryFilter.value = ''
  timeFilter.value = ''
  filteredNewsData.value = newsData.value
  currentPage.value = 1
}

// 分页功能
const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--
  }
}

const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
  }
}

const goToPage = (page: number) => {
  currentPage.value = page
}

// 显示新闻详情
const showNewsDetail = (newsId: number) => {
  const news = newsData.value.find(n => n.id === newsId)
  if (news) {
    selectedNews.value = news
    showModal.value = true
  }
}

// 隐藏模态框
const hideModal = () => {
  showModal.value = false
  selectedNews.value = null
}

// 富文本内容无需特殊处理，直接使用 v-html 渲染

// 加载新闻数据
const loadNews = async () => {
  try {
    // 从API获取新闻数据
    const response = await newsApi.getNews({
      page: 1,
      size: 100, // 获取足够多的数据用于前端分页和搜索
      status: 1 // 只获取已发布的新闻 (1=已发布)
    })
    
    // 后端返回的数据结构是 {records: [...], total, ...}
    if (response && response.records) {
      // 转换数据格式以匹配组件需要的结构
      newsData.value = response.records.map((item: any) => ({
        id: item.id,
        title: item.title,
        summary: item.summary || (item.content ? item.content.substring(0, 100) + '...' : ''),
        content: item.content || '',
        category: item.category || '联盟动态',
        date: item.publishTime || item.createTime
      }))
    } else {
      newsData.value = []
    }
  } catch (error) {
    console.error('加载新闻数据失败:', error)
    // 如果API调用失败，显示空数据
    newsData.value = []
  }
  
  filteredNewsData.value = newsData.value
}

// 组件挂载时加载数据
onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.news {
  padding: 2rem;
  text-align: center;
}

/* 富文本内容样式 */
.rich-content :deep(h1),
.rich-content :deep(h2),
.rich-content :deep(h3),
.rich-content :deep(h4),
.rich-content :deep(h5),
.rich-content :deep(h6) {
  margin: 1.5em 0 0.5em 0;
  font-weight: bold;
  line-height: 1.3;
}

.rich-content :deep(h1) { font-size: 2em; }
.rich-content :deep(h2) { font-size: 1.5em; }
.rich-content :deep(h3) { font-size: 1.3em; }
.rich-content :deep(h4) { font-size: 1.1em; }

.rich-content :deep(p) {
  margin: 1em 0;
  line-height: 1.6;
}

.rich-content :deep(ul),
.rich-content :deep(ol) {
  margin: 1em 0;
  padding-left: 2em;
}

.rich-content :deep(li) {
  margin: 0.5em 0;
  line-height: 1.6;
}

.rich-content :deep(blockquote) {
  margin: 1em 0;
  padding: 1em;
  background-color: #f5f5f5;
  border-left: 4px solid #ddd;
  font-style: italic;
}

.rich-content :deep(code) {
  background-color: #f5f5f5;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
}

.rich-content :deep(pre) {
  background-color: #f5f5f5;
  padding: 1em;
  border-radius: 5px;
  overflow-x: auto;
  margin: 1em 0;
}

.rich-content :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 1em 0;
  border-radius: 5px;
}

.rich-content :deep(a) {
  color: #409eff;
  text-decoration: none;
}

.rich-content :deep(a:hover) {
  text-decoration: underline;
}

.rich-content :deep(strong) {
  font-weight: bold;
}

.rich-content :deep(em) {
  font-style: italic;
}

.rich-content :deep(u) {
  text-decoration: underline;
}

.rich-content :deep(s) {
  text-decoration: line-through;
}
</style>