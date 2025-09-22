<template>
  <div class="log-management">
    <div class="page-header">
      <h1><i class="fas fa-clipboard-list"></i> 日志管理</h1>
      <p>查看和管理系统操作日志</p>
    </div>

    <div class="content-container">
      <div class="actions">
        <div class="search-box">
          <input type="text" v-model="searchQuery" placeholder="搜索日志..." @keyup.enter="searchLogs">
          <button class="btn-search" @click="searchLogs" title="搜索">
            <i class="fas fa-search"></i>
          </button>
        </div>
        <div class="filter-box">
          <select v-model="statusFilter" @change="filterLogs">
            <option value="">全部状态</option>
            <option value="success">成功</option>
            <option value="failed">失败</option>
          </select>
          <select v-model="actionFilter" @change="filterLogs">
            <option value="">全部操作</option>
            <option value="login">登录</option>
            <option value="logout">退出</option>
            <option value="create">创建</option>
            <option value="update">更新</option>
            <option value="delete">删除</option>
          </select>
        </div>
        <button class="btn btn-primary" @click="exportLogs" title="导出日志">
          <i class="fas fa-download"></i> 导出日志
        </button>
      </div>

      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>时间</th>
              <th>用户</th>
              <th>操作</th>
              <th>详情</th>
              <th>IP地址</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="log in filteredLogs" :key="log.id">
              <td>{{ formatDateTime(log.timestamp) }}</td>
              <td>{{ log.user }}</td>
              <td>
                <span class="action-badge" :class="getActionClass(log.action)">
                  {{ getActionText(log.action) }}
                </span>
              </td>
              <td class="log-details">{{ log.details }}</td>
              <td>{{ log.ip }}</td>
              <td>
                <span :class="log.status === 'success' ? 'status-success' : 'status-failed'">
                  {{ log.status === 'success' ? '成功' : '失败' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <div class="pagination-info">
          显示 {{ (currentPage - 1) * pageSize + 1 }} - {{ Math.min(currentPage * pageSize, totalLogs) }} 条，共 {{ totalLogs }} 条记录
        </div>
        <div class="pagination">
          <button 
            class="page-btn" 
            :disabled="currentPage === 1"
            @click="goToPage(currentPage - 1)"
          >
            <i class="fas fa-chevron-left"></i>
          </button>
          <button 
            v-for="page in visiblePages" 
            :key="page"
            class="page-btn"
            :class="{ active: page === currentPage }"
            @click="goToPage(page)"
          >
            {{ page }}
          </button>
          <button 
            class="page-btn" 
            :disabled="currentPage === totalPages"
            @click="goToPage(currentPage + 1)"
          >
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 搜索和过滤
const searchQuery = ref('')
const statusFilter = ref('')
const actionFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(5)

// 日志数据
const logs = ref([
  {
    id: 1,
    timestamp: '2024-01-15 10:30:15',
    user: 'admin',
    action: 'login',
    details: '管理员登录系统',
    ip: '192.168.1.100',
    status: 'success'
  },
  {
    id: 2,
    timestamp: '2024-01-15 09:15:22',
    user: 'editor',
    action: 'update',
    details: '编辑学校信息：深圳职业技术学院',
    ip: '192.168.1.101',
    status: 'success'
  },
  {
    id: 3,
    timestamp: '2024-01-15 08:45:33',
    user: 'unknown',
    action: 'login',
    details: '登录尝试失败：密码错误',
    ip: '192.168.1.102',
    status: 'failed'
  },
  {
    id: 4,
    timestamp: '2024-01-14 16:20:10',
    user: 'admin',
    action: 'create',
    details: '添加新闻：中印尼职业教育合作论坛成功举办',
    ip: '192.168.1.100',
    status: 'success'
  },
  {
    id: 5,
    timestamp: '2024-01-14 15:10:45',
    user: 'editor',
    action: 'delete',
    details: '删除过期新闻记录',
    ip: '192.168.1.101',
    status: 'success'
  },
  {
    id: 6,
    timestamp: '2024-01-14 14:30:20',
    user: 'admin',
    action: 'update',
    details: '修改系统设置：网站名称',
    ip: '192.168.1.100',
    status: 'success'
  },
  {
    id: 7,
    timestamp: '2024-01-14 11:45:15',
    user: 'viewer',
    action: 'login',
    details: '查看者登录系统',
    ip: '192.168.1.103',
    status: 'success'
  },
  {
    id: 8,
    timestamp: '2024-01-14 10:20:30',
    user: 'admin',
    action: 'logout',
    details: '管理员退出系统',
    ip: '192.168.1.100',
    status: 'success'
  }
])

// 过滤后的日志
const filteredLogs = computed(() => {
  let result = logs.value

  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(log => 
      log.user.toLowerCase().includes(query) ||
      log.details.toLowerCase().includes(query) ||
      log.ip.includes(query)
    )
  }

  // 状态过滤
  if (statusFilter.value) {
    result = result.filter(log => log.status === statusFilter.value)
  }

  // 操作过滤
  if (actionFilter.value) {
    result = result.filter(log => log.action === actionFilter.value)
  }

  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

// 总日志数
const totalLogs = computed(() => {
  let result = logs.value

  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(log => 
      log.user.toLowerCase().includes(query) ||
      log.details.toLowerCase().includes(query) ||
      log.ip.includes(query)
    )
  }

  if (statusFilter.value) {
    result = result.filter(log => log.status === statusFilter.value)
  }

  if (actionFilter.value) {
    result = result.filter(log => log.action === actionFilter.value)
  }

  return result.length
})

// 总页数
const totalPages = computed(() => Math.ceil(totalLogs.value / pageSize.value))

// 可见页码
const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

/**
 * 格式化日期时间
 */
const formatDateTime = (timestamp: string) => {
  return new Date(timestamp).toLocaleString('zh-CN')
}

/**
 * 获取操作类型样式类
 */
const getActionClass = (action: string) => {
  const classMap: Record<string, string> = {
    'login': 'action-login',
    'logout': 'action-logout',
    'create': 'action-create',
    'update': 'action-update',
    'delete': 'action-delete'
  }
  return classMap[action] || 'action-default'
}

/**
 * 获取操作类型文本
 */
const getActionText = (action: string) => {
  const textMap: Record<string, string> = {
    'login': '登录',
    'logout': '退出',
    'create': '创建',
    'update': '更新',
    'delete': '删除'
  }
  return textMap[action] || action
}

/**
 * 搜索日志
 */
const searchLogs = () => {
  currentPage.value = 1
}

/**
 * 过滤日志
 */
const filterLogs = () => {
  currentPage.value = 1
}

/**
 * 跳转到指定页面
 */
const goToPage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
  }
}

/**
 * 导出日志
 */
const exportLogs = () => {
  // 这里应该实现导出功能
  // 导出日志功能开发中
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
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.log-management {
  padding: 30px;
  background: #f8f9fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e9ecef;
}

.page-header h1 {
  color: #2c3e50;
  margin: 0 0 10px 0;
  font-size: 2rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-header p {
  color: #6c757d;
  margin: 0;
  font-size: 16px;
}

.content-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.actions {
  padding: 20px;
  border-bottom: 1px solid #e9ecef;
  background: #f8f9fa;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.search-box {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-box input {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  width: 250px;
  transition: all 0.3s ease;
}

.search-box input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.btn-search {
  padding: 10px 14px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-search:hover {
  background: #2980b9;
}

.filter-box {
  display: flex;
  gap: 10px;
  align-items: center;
}

.filter-box select {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  background: white;
  cursor: pointer;
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e9ecef;
}

.data-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.data-table tbody tr:hover {
  background: #f8f9fa;
}

.log-details {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-details:hover {
  white-space: normal;
  overflow: visible;
}

.action-badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.action-login {
  background: #e3f2fd;
  color: #1976d2;
}

.action-logout {
  background: #fce4ec;
  color: #c2185b;
}

.action-create {
  background: #e8f5e8;
  color: #388e3c;
}

.action-update {
  background: #fff3e0;
  color: #f57c00;
}

.action-delete {
  background: #ffebee;
  color: #d32f2f;
}

.action-default {
  background: #f5f5f5;
  color: #666;
}

.status-success {
  display: inline-block;
  padding: 4px 12px;
  background: #27ae60;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-failed {
  display: inline-block;
  padding: 4px 12px;
  background: #e74c3c;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-top: 1px solid #e9ecef;
  background: #f8f9fa;
}

.pagination-info {
  color: #6c757d;
  font-size: 14px;
}

.pagination {
  display: flex;
  gap: 5px;
}

.page-btn {
  padding: 8px 12px;
  border: 1px solid #ddd;
  background: white;
  color: #333;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  background: #f8f9fa;
  border-color: #3498db;
}

.page-btn.active {
  background: #3498db;
  color: white;
  border-color: #3498db;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

@media (max-width: 768px) {
  .log-management {
    padding: 15px;
  }
  
  .actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box,
  .filter-box {
    justify-content: center;
  }
  
  .search-box input {
    width: 100%;
  }
  
  .pagination-container {
    flex-direction: column;
    gap: 15px;
  }
  
  .pagination {
    justify-content: center;
  }
}
</style>
