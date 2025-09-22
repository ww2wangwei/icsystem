<template>
  <div class="dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">仪表盘</h1>
      <p class="page-subtitle">欢迎回来，{{ adminAuthStore.adminUser?.username || '管理员' }}！今天是 {{ currentDate }}</p>
    </div>

    <!-- 主要内容区域 -->
    <main class="dashboard-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-item china">
          <div class="stat-icon">
            <i class="fas fa-flag"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.chinaUniversities }}</div>
            <div class="stat-label">中国高校</div>
          </div>
        </div>
        
        <div class="stat-item indonesia">
          <div class="stat-icon">
            <i class="fas fa-university"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.indonesiaUniversities }}</div>
            <div class="stat-label">印尼高校</div>
          </div>
        </div>
        
        <div class="stat-item international">
          <div class="stat-icon">
            <i class="fas fa-globe"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.internationalStudents }}</div>
            <div class="stat-label">国际学生</div>
          </div>
        </div>
        
        <div class="stat-item companies">
          <div class="stat-icon">
            <i class="fas fa-building"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.companies }}</div>
            <div class="stat-label">合作企业</div>
          </div>
        </div>
      </div>

      <!-- 成就展示 -->
      <div class="achievements-section">
        <h2 class="section-title">联盟成就</h2>
        <div class="achievements-grid">
          <div class="achievement-item projects">
            <div class="achievement-icon">
              <i class="fas fa-project-diagram"></i>
            </div>
            <div class="achievement-content">
              <div class="achievement-number">{{ achievements.projects }}</div>
              <div class="achievement-label">合作项目</div>
            </div>
          </div>
          
          <div class="achievement-item students">
            <div class="achievement-icon">
              <i class="fas fa-user-graduate"></i>
            </div>
            <div class="achievement-content">
              <div class="achievement-number">{{ achievements.students }}</div>
              <div class="achievement-label">培养学生</div>
            </div>
          </div>
          
          <div class="achievement-item teachers">
            <div class="achievement-icon">
              <i class="fas fa-chalkboard-teacher"></i>
            </div>
            <div class="achievement-content">
              <div class="achievement-number">{{ achievements.teachers }}</div>
              <div class="achievement-label">交流教师</div>
            </div>
          </div>
          
          <div class="achievement-item standards">
            <div class="achievement-icon">
              <i class="fas fa-award"></i>
            </div>
            <div class="achievement-content">
              <div class="achievement-number">{{ achievements.standards }}</div>
              <div class="achievement-label">标准制定</div>
            </div>
          </div>
        </div>
      </div>


    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminAuthStore } from '../../stores/adminAuth'
import { useRouter } from 'vue-router'
import statisticsApi from '../../api/modules/statistics'
import { ElMessage } from 'element-plus'


/**
 * 路由实例
 */
const router = useRouter()

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 统计数据
 */
const stats = ref({
  chinaUniversities: 156,
  indonesiaUniversities: 89,
  internationalStudents: 2847,
  companies: 234
})

/**
 * 成就数据
 */
const achievements = ref({
  projects: 45,
  students: 1250,
  teachers: 89,
  standards: 12
})

/**
 * 当前日期
 */
const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

/**
 * 加载统计数据
 */
const loadStats = async () => {
  try {
    // 开始加载仪表盘统计数据
    const response = await statisticsApi.getDashboardStats()
    // API响应处理
    
    if (response) {
      const data = response
      
      // 更新统计数据
      stats.value = {
        chinaUniversities: data.schoolCount?.chinaSchool || 0,
        indonesiaUniversities: data.schoolCount?.indonesiaSchool || 0,
        internationalStudents: data.studentCount?.total || 0,
        companies: data.companyCount?.total || 0
      }
      
      // 更新成就数据
      achievements.value = {
        projects: data.companyCount?.total || 45,
        students: data.studentCount?.total || 1250,
        teachers: (data.schoolCount?.chinaSchool || 0) + (data.schoolCount?.indonesiaSchool || 0),
        standards: 15 // 这个可以后续从API获取
      }
      
      // 统计数据更新完成
    } else {
      console.warn('API返回数据格式异常:', response)
      // 响应结构检查
      console.log('响应结构检查:', {
        hasResponse: !!response,
        dataStructure: response ? Object.keys(response) : 'no data',
        hasRequiredFields: response && response.schoolCount && response.studentCount && response.companyCount
      });
      ElMessage.warning('获取统计数据格式异常，请检查控制台日志')
    }
  } catch (error: any) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败: ' + (error?.message || '网络错误'))
  }
}

/**
 * 检查管理员权限
 */
const checkAdminAccess = () => {
  if (!adminAuthStore.isAdminLoggedIn) {
    router.push('/')
    return
  }
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(() => {
  checkAdminAccess()
  loadStats()
})
</script>

<style scoped>
/* 仪表盘整体样式 */
.dashboard {
  background-color: #f5f5f5;
  margin: 0;
  padding: 0;
  min-height: calc(100vh - 0px);
}

/* 页面标题 */
.page-header {
  margin: 0;
  padding: 15px 20px 10px 20px;
  background: white;
  border-bottom: 1px solid #e9ecef;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0 0 5px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 15px;
  margin: 0;
  padding: 15px 20px;
}

.stat-item {
  background: white;
  border-radius: 6px;
  padding: 18px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
  font-size: 24px;
  color: white;
}

.stat-item.china .stat-icon {
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
}

.stat-item.indonesia .stat-icon {
  background: linear-gradient(135deg, #4834d4, #686de0);
}

.stat-item.international .stat-icon {
  background: linear-gradient(135deg, #00d2d3, #54a0ff);
}

.stat-item.companies .stat-icon {
  background: linear-gradient(135deg, #ff9ff3, #f368e0);
}

.stat-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 成就展示区域 */
.achievements-section {
  margin: 0;
  padding: 15px 20px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 2px solid #007bff;
  display: inline-block;
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 15px;
}

.achievement-item {
  background: white;
  border-radius: 6px;
  padding: 15px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.achievement-item:hover {
  transform: translateY(-3px);
}

.achievement-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  font-size: 20px;
  color: white;
}

.achievement-item.projects .achievement-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.achievement-item.students .achievement-icon {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.achievement-item.teachers .achievement-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.achievement-item.standards .achievement-icon {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.achievement-number {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.achievement-label {
  font-size: 14px;
  color: #666;
}

/* 图表区域 */
.charts-section {
  margin: 0;
  padding: 15px 20px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}

.chart-container {
  width: 100%;
}

@media (min-width: 1200px) {
  .charts-section {
    grid-template-columns: 1fr 1fr;
  }
}

.card {
  background: white;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  padding: 15px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.card-body {
  padding: 25px 20px;
}



/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard {
    padding: 15px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .achievements-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .charts-section {
    gap: 20px;
  }
}

@media (max-width: 480px) {
  .achievements-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    padding: 20px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}
</style>