<template>
  <div class="news-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>新闻管理</h1>
        <div class="actions">
          <el-button type="primary" @click="showAddModal = true" :icon="Plus">
            添加新闻
          </el-button>
          <div class="search-filters">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索新闻标题..."
              :prefix-icon="Search"
              @input="searchNews"
              style="width: 250px;"
              clearable
            />
            <el-select
              v-model="categoryFilter"
              placeholder="选择分类"
              @change="searchNews"
              style="width: 150px;"
              clearable
            >
              <el-option label="联盟动态" value="alliance" />
              <el-option label="合作交流" value="cooperation" />
              <el-option label="学术活动" value="academic" />
              <el-option label="学生活动" value="student" />
            </el-select>
            <el-select
              v-model="timeFilter"
              placeholder="选择时间"
              @change="searchNews"
              style="width: 120px;"
              clearable
            >
              <el-option label="今天" value="today" />
              <el-option label="最近一周" value="week" />
              <el-option label="最近一月" value="month" />
              <el-option label="最近三月" value="quarter" />
              <el-option label="最近一年" value="year" />
            </el-select>
            <el-button @click="clearFilters" :icon="Refresh">清除筛选</el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 新闻列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="paginatedArticles" style="width: 100%" stripe>
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)">
              {{ getCategoryText(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="warning" @click="editArticle(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteArticle(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑新闻对话框 -->
    <el-dialog
      v-model="showAddModal"
      :title="editingArticle ? '编辑新闻' : '添加新闻'"
      width="800px"
      :before-close="closeModal"
    >
      <el-form
        ref="newsFormRef"
        :model="newArticle"
        :rules="newsRules"
        label-width="120px"
      >
        <el-form-item label="新闻标题" prop="title">
          <el-input v-model="newArticle.title" placeholder="请输入新闻标题" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="newArticle.category" placeholder="请选择分类" style="width: 100%">
                <el-option label="联盟动态" value="alliance" />
                <el-option label="合作交流" value="cooperation" />
                <el-option label="学术活动" value="academic" />
                <el-option label="学生活动" value="student" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发布日期" prop="publishDate">
              <el-date-picker
                v-model="newArticle.publishDate"
                type="date"
                placeholder="选择发布日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="摘要" prop="summary">
          <el-input
            v-model="newArticle.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入新闻摘要"
          />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <RichTextEditor
            v-model="newArticle.content"
            placeholder="请输入新闻内容"
            height="400px"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="newArticle.status" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="已发布" value="published" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="newArticle.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeModal">取消</el-button>
          <el-button type="primary" @click="saveNews">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { api } from '@/api'
import RichTextEditor from '@/components/RichTextEditor.vue'
const { news: newsApi } = api

/**
 * 文章接口定义
 */
interface Article {
  id: number
  title: string
  category: string
  summary: string
  content: string
  publishTime: string
  status: 'draft' | 'published'
  sort: number
}

/**
 * 新文章表单接口定义
 */
interface NewArticle {
  title: string
  category: string
  publishDate: string
  summary: string
  content: string
  status: 'draft' | 'published'
  sort: number
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

/**
 * 响应式数据
 */
const articles = ref<Article[]>([])
const searchKeyword = ref<string>('')
const categoryFilter = ref<string>('')
const timeFilter = ref<string>('')
const currentPage = ref<number>(1)
const pageSize = ref<number>(5)
const total = ref<number>(0)
const showAddModal = ref<boolean>(false)
const editingArticle = ref<Article | null>(null)
const newsFormRef = ref<FormInstance>()

/**
 * 新文章表单数据
 */
const newArticle = ref<NewArticle>({
  title: '',
  category: '',
  publishDate: '',
  summary: '',
  content: '',
  status: 'draft',
  sort: 0
})

/**
 * 表单验证规则
 */
const newsRules: FormRules = {
  title: [
    { required: true, message: '请输入新闻标题', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入新闻内容', trigger: 'blur' }
  ]
}

/**
 * 计算属性
 */
// 由于现在使用后端分页和搜索，直接返回articles数据，确保不为null
const paginatedArticles = computed(() => {
  return articles.value || []
})

/**
 * 方法
 */
const loadArticles = async () => {
  try {
    // 构建查询参数
    const params: any = {
      current: currentPage.value,
      size: pageSize.value
    }
    
    // 添加搜索关键词
    if (searchKeyword.value) {
      params.title = searchKeyword.value
    }
    
    // 添加分类筛选
    if (categoryFilter.value) {
      params.category = categoryFilter.value
    }
    
    // 添加时间筛选
    if (timeFilter.value) {
      params.timeRange = timeFilter.value
    }
    
    const response = await newsApi.getNews(params)
    
    if (response && response.records && Array.isArray(response.records)) {
      // 映射后端数据字段到前端显示字段
      articles.value = response.records.map((item: any) => ({
        id: item.id || 0,
        title: item.title || '',
        category: item.category || '', // 保持原始英文值用于API调用
        summary: item.summary || '',
        content: item.content || '',
        publishTime: item.publishTime || item.createTime || new Date().toISOString(),
        status: getStatusFromCode(item.status),
        sort: item.sortOrder || 0,
        viewCount: item.viewCount || 0,
        author: item.author || '',
        source: item.source || '',
        coverImage: item.coverImage || '',
        isHighlight: item.isHighlight || 0
      }))
      
      // 更新总数用于分页
      total.value = response.total || 0
    } else {
      articles.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载新闻数据失败:', error)
    ElMessage.error('加载新闻数据失败')
    articles.value = []
    total.value = 0
  }
}

/**
 * 将后端状态码转换为前端状态字符串
 */
const getStatusFromCode = (statusCode: number): 'draft' | 'published' => {
  switch (statusCode) {
      case 0: return 'draft'
      case 1: return 'published'
      case 2: return 'draft' // 归档状态也视为草稿
      default: return 'draft'
    }
}

/**
 * 将前端状态字符串转换为后端状态码
 */
const getStatusCode = (status: string): number => {
  switch (status) {
    case 'draft': return 0
    case 'published': return 1
    case 'archived': return 2
    default: return 0
  }
}

const getCategoryText = (category: string) => {
  const categoryMap: Record<string, string> = {
    // 英文分类映射
    alliance: '联盟动态',
    cooperation: '合作交流',
    academic: '学术活动',
    student: '学生活动',
    // 后端返回的英文分类映射
    'Alliance News': '联盟动态',
    'Education Exchange': '教育交流',
    'Enterprise News': '企业新闻',
    'Cooperation': '合作交流',
    'Event Notice': '活动通知',
    'Policy Interpretation': '政策解读',
    // 中文分类保持不变
    '联盟动态': '联盟动态',
    '教育交流': '教育交流',
    '企业新闻': '企业新闻',
    '合作交流': '合作交流',
    '活动通知': '活动通知',
    '政策解读': '政策解读',
    '学术活动': '学术活动',
    '学生活动': '学生活动'
  }
  return categoryMap[category] || category
}

const getCategoryTagType = (category: string) => {
  const typeMap: Record<string, string> = {
    // 英文分类标签类型
    alliance: 'success',
    cooperation: 'primary',
    academic: 'warning',
    student: 'info',
    // 后端返回的英文分类标签类型
    'Alliance News': 'success',
    'Education Exchange': 'info',
    'Enterprise News': 'warning',
    'Cooperation': 'primary',
    'Event Notice': 'danger',
    'Policy Interpretation': 'success',
    // 中文分类标签类型
    '联盟动态': 'success',
    '教育交流': 'info',
    '企业新闻': 'warning',
    '合作交流': 'primary',
    '活动通知': 'danger',
    '政策解读': 'success',
    '学术活动': 'warning',
    '学生活动': 'info'
  }
  return typeMap[category] || ''
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    published: '已发布',
    draft: '草稿',
    archived: '已归档'
  }
  return statusMap[status] || status
}

const getStatusTagType = (status: string) => {
  const typeMap: Record<string, string> = {
    published: 'success',
    draft: 'warning',
    archived: 'info'
  }
  return typeMap[status] || ''
}

const formatDate = (dateString: string) => {
  if (!dateString) {
    return '-'
  }
  try {
    const date = new Date(dateString)
    if (isNaN(date.getTime())) {
      return '-'
    }
    return date.toLocaleDateString('zh-CN')
  } catch (error) {
    console.error('日期格式化错误:', error)
    return '-'
  }
}

const searchNews = async () => {
  currentPage.value = 1
  await loadArticles()
}

const clearFilters = async () => {
  searchKeyword.value = ''
  categoryFilter.value = ''
  timeFilter.value = ''
  currentPage.value = 1
  await loadArticles()
}

const handlePageChange = async (page: number) => {
  currentPage.value = page
  await loadArticles()
}

const editArticle = (article: Article) => {
  if (!article) {
    ElMessage.error('文章数据无效')
    return
  }
  
  editingArticle.value = article
  newArticle.value = {
    title: article.title || '',
    category: article.category || '',
    publishDate: article.publishTime ? article.publishTime.split('T')[0] : '',
    summary: article.summary || '',
    content: article.content || '',
    status: article.status || 'draft',
    sort: article.sort || 0
  }
  showAddModal.value = true
}

const saveNews = async () => {
  if (!newsFormRef.value) return
  
  await newsFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 准备提交的数据，映射前端字段到后端字段
        const newsData = {
          title: newArticle.value.title,
          category: newArticle.value.category,
          summary: newArticle.value.summary,
          content: newArticle.value.content,
          status: getStatusCode(newArticle.value.status),
          sortOrder: newArticle.value.sort || 0,
          publishTime: newArticle.value.publishDate ? new Date(newArticle.value.publishDate).toISOString() : null
        }
        
        if (editingArticle.value) {
          // 编辑现有文章
          await newsApi.updateNews(editingArticle.value.id.toString(), newsData)
          ElMessage.success('新闻更新成功')
        } else {
          // 添加新文章
          await newsApi.createNews(newsData)
          ElMessage.success('新闻添加成功')
        }
        
        // 重新加载数据
        await loadArticles()
        
        // 重置表单
        resetForm()
        showAddModal.value = false
      } catch (error) {
        console.error('保存新闻失败:', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

const resetForm = () => {
  newArticle.value = {
    title: '',
    category: '',
    publishDate: '',
    summary: '',
    content: '',
    status: 'draft',
    sort: 0
  }
  editingArticle.value = null
  if (newsFormRef.value) {
    newsFormRef.value.resetFields()
  }
}

const closeModal = () => {
  showAddModal.value = false
  resetForm()
}

const deleteArticle = async (articleId: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 调用API删除新闻
    await newsApi.deleteNews(articleId.toString())
    ElMessage.success('文章已删除')
    
    // 重新加载数据
    await loadArticles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除新闻失败:', error)
      ElMessage.error('删除失败')
    }
    // 用户取消删除时不显示错误
  }
}

/**
 * 检查管理员权限
 */
const checkAdminAccess = async () => {
  await adminAuthStore.restoreFromStorage()
  
  if (!adminAuthStore.isAdminLoggedIn) {
    router.push('/admin/login')
    return
  }
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  await checkAdminAccess()
  await loadArticles()
})
</script>

<style scoped>
.news-management {
  padding: 20px;
}

.page-header-card {
  margin-bottom: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.actions {
  display: flex;
  gap: 16px;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-footer {
  text-align: right;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .actions {
    flex-direction: column;
    gap: 10px;
    width: 100%;
  }
}
</style>