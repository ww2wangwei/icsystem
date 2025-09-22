<template>
  <!-- Element Plus 管理后台布局 -->
  <el-container class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside :width="sidebarWidth" class="admin-aside" style="margin-right: 0; padding-right: 0; border-right: none;">
      <AdminSidebar />
    </el-aside>

    <!-- 主内容区域 -->
    <el-container class="admin-main" style="margin-left: 0; padding-left: 0;">
      <!-- 顶部导航栏 -->
      <el-header height="60px" class="admin-header">
        <div class="header-content">
          <!-- 左侧：面包屑导航 -->
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">
                <el-icon><House /></el-icon>
                <span>首页</span>
              </el-breadcrumb-item>
              <el-breadcrumb-item
                v-for="item in breadcrumbItems"
                :key="item.path"
                :to="item.path ? { path: item.path } : undefined"
              >
                {{ item.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <!-- 右侧：操作按钮 -->
          <div class="header-right">
            <!-- 全屏切换 -->
            <el-tooltip :content="isFullscreen ? '退出全屏' : '全屏显示'" placement="bottom">
              <el-button
                type="text"
                @click="toggleFullscreen"
                class="header-action-btn"
              >
                <el-icon :size="18">
                  <FullScreen v-if="!isFullscreen" />
                  <Aim v-else />
                </el-icon>
              </el-button>
            </el-tooltip>

            <!-- 刷新页面 -->
            <el-tooltip content="刷新页面" placement="bottom">
              <el-button
                type="text"
                @click="refreshPage"
                :loading="isRefreshing"
                class="header-action-btn"
              >
                <el-icon :size="18">
                  <Refresh />
                </el-icon>
              </el-button>
            </el-tooltip>

            <!-- 消息通知 -->
            <el-tooltip content="消息通知" placement="bottom">
              <el-badge :value="notificationCount" :hidden="notificationCount === 0">
                <el-button
                  type="text"
                  @click="showNotifications"
                  class="header-action-btn"
                >
                  <el-icon :size="18">
                    <Bell />
                  </el-icon>
                </el-button>
              </el-badge>
            </el-tooltip>

            <!-- 用户菜单 -->
            <el-dropdown @command="handleUserCommand" class="user-dropdown">
              <div class="user-info">
                <el-avatar :size="32" :src="adminAuthStore.adminUser?.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="username">{{ adminAuthStore.adminUser?.username }}</span>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人资料
                  </el-dropdown-item>
                  <el-dropdown-item command="settings">
                    <el-icon><Setting /></el-icon>
                    账户设置
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <!-- 主要内容区域 -->
      <el-main class="admin-content">
        <!-- 页面内容 -->
        <div class="content-wrapper" style="margin: 0; padding: 16px;">
          <router-view v-slot="{ Component, route }">
            <transition name="fade-slide" mode="out-in">
              <component :is="Component" :key="route.path" />
            </transition>
          </router-view>
        </div>
      </el-main>

      <!-- 底部信息 -->
      <el-footer height="50px" class="admin-footer">
        <div class="footer-content">
          <div class="footer-left">
            <el-text type="info" size="small">
              &copy; 2024 中印尼职业教育产教联盟管理系统
            </el-text>
          </div>
          <div class="footer-right">
            <el-text type="info" size="small">
              当前版本：v1.0.0 | 最后登录：{{ lastLoginTime }}
            </el-text>
          </div>
        </div>
      </el-footer>
    </el-container>

    <!-- 通知抽屉 -->
    <el-drawer
      v-model="notificationDrawer"
      title="消息通知"
      direction="rtl"
      size="400px"
    >
      <div class="notification-content">
        <el-empty v-if="notifications.length === 0" description="暂无新消息" />
        <div v-else class="notification-list">
          <div
            v-for="notification in notifications"
            :key="notification.id"
            class="notification-item"
          >
            <el-card shadow="hover" class="notification-card">
              <div class="notification-header">
                <el-tag :type="getNotificationTagType(notification.type)" size="small">
                  {{ getNotificationTypeLabel(notification.type) }}
                </el-tag>
                <el-text type="info" size="small">{{ formatTime(notification.time) }}</el-text>
              </div>
              <div class="notification-body">
                <h4>{{ notification.title }}</h4>
                <p>{{ notification.content }}</p>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </el-drawer>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  FullScreen,
  Aim,
  Refresh,
  Bell,
  User,
  ArrowDown,
  Setting,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAdminAuthStore } from '../../stores/adminAuth'
import AdminSidebar from './AdminSidebar.vue'

/**
 * 路由实例
 */
const route = useRoute()
const router = useRouter()

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 响应式状态
 */
const isFullscreen = ref(false)
const isRefreshing = ref(false)
const notificationDrawer = ref(false)
const notificationCount = ref(3) // 模拟通知数量

/**
 * 侧边栏宽度
 */
const sidebarWidth = ref('240px')

/**
 * 面包屑导航项
 */
const breadcrumbItems = computed(() => {
  const pathMap: Record<string, string> = {
    '/admin/dashboard': '仪表板',
    '/admin/alliance': '产教联盟',
    '/admin/news': '联盟新闻',
    '/admin/companies': '中资企业',
    '/admin/students': '留学生管理',
    '/admin/schools': '学校管理',
    '/admin/indonesia-schools': '印尼高校',
    '/admin/china-schools': '中国高校',
    '/admin/users': '用户管理',
    '/admin/roles': '角色权限',
    '/admin/settings': '系统设置',
    '/admin/logs': '操作日志',
    '/admin/system': '系统监控'
  }

  const currentPath = route.path
  const title = pathMap[currentPath]
  
  return title ? [{ title, path: currentPath }] : []
})

/**
 * 最后登录时间
 */
const lastLoginTime = computed(() => {
  const time = adminAuthStore.adminUser?.lastLoginTime
  if (!time) return '未知'
  
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
})

/**
 * 模拟通知数据
 */
const notifications = ref([
  {
    id: 1,
    type: 'info',
    title: '系统更新通知',
    content: '系统将于今晚23:00进行例行维护，预计耗时30分钟。',
    time: new Date(Date.now() - 1000 * 60 * 30) // 30分钟前
  },
  {
    id: 2,
    type: 'warning',
    title: '数据备份提醒',
    content: '建议定期备份重要数据，确保数据安全。',
    time: new Date(Date.now() - 1000 * 60 * 60 * 2) // 2小时前
  },
  {
    id: 3,
    type: 'success',
    title: '新用户注册',
    content: '今日新增用户注册5人，请及时审核。',
    time: new Date(Date.now() - 1000 * 60 * 60 * 4) // 4小时前
  }
])

/**
 * 切换全屏
 */
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

/**
 * 刷新页面
 */
const refreshPage = async () => {
  isRefreshing.value = true
  
  try {
    // 模拟刷新延迟
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 重新加载当前路由
    const currentPath = route.path
    const currentQuery = route.query
    
    // 先跳转到一个不存在的路由，然后立即跳转回来，实现刷新效果
    await router.replace({ path: '/admin/refresh-temp' })
    await router.replace({ path: currentPath, query: currentQuery })
    
    ElMessage.success('页面刷新成功')
  } catch (error) {
    console.error('页面刷新失败:', error)
    ElMessage.error('页面刷新失败')
  } finally {
    isRefreshing.value = false
  }
}

/**
 * 显示通知
 */
const showNotifications = () => {
  notificationDrawer.value = true
}

/**
 * 处理用户下拉菜单命令
 */
const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/admin/profile')
      break
    case 'settings':
      router.push('/admin/account-settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

/**
   * 处理退出登录
   */
  const handleLogout = async () => {
    try {
      await ElMessageBox.confirm(
        '确定要退出登录吗？退出后需要重新登录才能访问管理后台。',
        '退出确认',
        {
          confirmButtonText: '确定退出',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }
      )

      await adminAuthStore.logout()
      ElMessage.success('已安全退出登录')
      // 强制页面重定向到登录页
      window.location.href = '/admin/login'
    } catch {
      // 用户取消操作
    }
  }

/**
 * 获取通知类型标签类型
 */
const getNotificationTagType = (type: string) => {
  const typeMap: Record<string, string> = {
    info: 'info',
    warning: 'warning',
    success: 'success',
    error: 'danger'
  }
  return typeMap[type] || 'info'
}

/**
 * 获取通知类型标签文本
 */
const getNotificationTypeLabel = (type: string) => {
  const labelMap: Record<string, string> = {
    info: '通知',
    warning: '警告',
    success: '成功',
    error: '错误'
  }
  return labelMap[type] || '通知'
}

/**
 * 格式化时间
 */
const formatTime = (time: Date) => {
  const now = new Date()
  const diff = now.getTime() - time.getTime()
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (minutes < 60) {
    return `${minutes}分钟前`
  } else if (hours < 24) {
    return `${hours}小时前`
  } else {
    return `${days}天前`
  }
}

/**
 * 监听全屏状态变化
 */
const handleFullscreenChange = () => {
  isFullscreen.value = !!document.fullscreenElement
}

/**
 * 组件挂载时添加事件监听
 */
onMounted(() => {
  document.addEventListener('fullscreenchange', handleFullscreenChange)
})

/**
 * 组件卸载时移除事件监听
 */
onUnmounted(() => {
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
})
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
  display: flex;
}

/* 覆盖Element Plus的默认样式 */
:deep(.el-container) {
  margin: 0;
  padding: 0;
}

:deep(.el-aside) {
  padding: 0;
  margin: 0;
  overflow: hidden;
}

.admin-aside {
  background: #001529;
  overflow: hidden;
  transition: width 0.3s ease;
}

.admin-main {
  background: #f0f2f5;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
}

/* 顶部导航栏 */
.admin-header {
  background: white;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 24px;
  display: flex;
  align-items: center;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-action-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  transition: all 0.3s ease;
}

.header-action-btn:hover {
  background-color: #f5f5f5;
  color: #1890ff;
}

.user-dropdown {
  margin-left: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.dropdown-icon {
  font-size: 12px;
  color: #999;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* 主内容区域 */
.admin-content {
  padding: 0 !important;
  overflow-y: auto;
  background: #f0f2f5;
}

.content-wrapper {
  min-height: calc(100vh - 184px); /* 减去header和footer的高度 */
  margin: 0;
  padding: 0;
  width: 100%;
}

/* 底部信息 */
.admin-footer {
  background: white;
  border-top: 1px solid #e8e8e8;
  padding: 0 24px;
  display: flex;
  align-items: center;
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

/* 通知相关样式 */
.notification-content {
  padding: 16px 0;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  margin-bottom: 12px;
}

.notification-card {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.notification-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-body h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.notification-body p {
  margin: 0;
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 面包屑样式 */
:deep(.el-breadcrumb) {
  font-size: 14px;
}

:deep(.el-breadcrumb__item) {
  display: flex;
  align-items: center;
}

:deep(.el-breadcrumb__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-weight: 400;
}

:deep(.el-breadcrumb__inner:hover) {
  color: #1890ff;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #333;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-header {
    padding: 0 16px;
  }
  
  .admin-content {
    padding: 0;
  }
  
  .admin-footer {
    padding: 0 16px;
  }
  
  .header-content {
    flex-direction: column;
    gap: 12px;
  }
  
  .header-left,
  .header-right {
    width: 100%;
  }
  
  .header-right {
    justify-content: flex-end;
  }
  
  .username {
    display: none;
  }
}

@media (max-width: 480px) {
  .footer-content {
    flex-direction: column;
    gap: 8px;
    text-align: center;
  }
}
</style>