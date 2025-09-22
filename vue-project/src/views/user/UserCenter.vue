<template>
  <div class="user-center">
    <!-- 移动端顶部导航 -->
    <div class="mobile-header md:hidden">
      <div class="flex items-center justify-between p-4 bg-white shadow-sm">
        <h1 class="text-lg font-semibold text-gray-800">用户中心</h1>
        <button 
          @click="toggleMobileSidebar"
          class="p-2 rounded-lg hover:bg-gray-100"
        >
          <el-icon><Menu /></el-icon>
        </button>
      </div>
    </div>

    <div class="user-center-container">
      <!-- 侧边栏 -->
      <div 
        class="sidebar"
        :class="{ 'mobile-sidebar-open': mobileSidebarOpen }"
      >
        <div class="sidebar-header">
          <div class="user-info">
            <div class="avatar-container">
              <img 
                v-if="userStore.user?.avatar" 
                :src="userStore.user.avatar" 
                :alt="userStore.user.username"
                class="avatar"
              />
              <div v-else class="avatar-placeholder">
                {{ userStore.user?.username?.charAt(0).toUpperCase() || 'U' }}
              </div>
            </div>
            <div class="user-details">
              <h3 class="username">{{ userStore.user?.username || '未登录' }}</h3>
              <p class="user-type">{{ userStore.userTypeLabel }}</p>
            </div>
          </div>
        </div>

        <nav class="sidebar-nav">
          <ul class="nav-list">
            <li class="nav-item">
              <router-link 
                to="/user-center/profile" 
                class="nav-link"
                active-class="active"
                @click="closeMobileSidebar"
              >
                <el-icon><User /></el-icon>
                <span>个人资料</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/user-center/my-schools" 
                class="nav-link"
                active-class="active"
                @click="closeMobileSidebar"
              >
                <el-icon><School /></el-icon>
                <span>我的学校</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/user-center/account-settings" 
                class="nav-link"
                active-class="active"
                @click="closeMobileSidebar"
              >
                <el-icon><Setting /></el-icon>
                <span>账号设置</span>
              </router-link>
            </li>
          </ul>
        </nav>

        <!-- 退出登录按钮 -->
        <div class="sidebar-footer">
          <el-button 
            type="danger" 
            plain 
            @click="handleLogout"
            class="logout-btn"
          >
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </el-button>
        </div>
      </div>

      <!-- 移动端遮罩层 -->
      <div 
        v-if="mobileSidebarOpen" 
        class="mobile-overlay md:hidden"
        @click="closeMobileSidebar"
      ></div>

      <!-- 主内容区域 -->
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Setting, SwitchButton, Menu, School } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 用户状态管理
 */
const userStore = useAuthStore()

/**
 * 移动端侧边栏显示状态
 */
const mobileSidebarOpen = ref(false)

/**
 * 切换移动端侧边栏
 */
const toggleMobileSidebar = () => {
  mobileSidebarOpen.value = !mobileSidebarOpen.value
}

/**
 * 关闭移动端侧边栏
 */
const closeMobileSidebar = () => {
  mobileSidebarOpen.value = false
}

/**
 * 处理退出登录
 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } catch (error) {
    // 用户取消操作
    if (error !== 'cancel') {
      ElMessage.error('退出登录失败')
    }
  }
}

/**
 * 处理窗口大小变化
 */
const handleResize = () => {
  if (window.innerWidth >= 768) {
    mobileSidebarOpen.value = false
  }
}

/**
 * 组件挂载时添加事件监听
 */
onMounted(() => {
  window.addEventListener('resize', handleResize)
})

/**
 * 组件卸载时移除事件监听
 */
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.user-center {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.user-center-container {
  display: flex;
  min-height: calc(100vh - 60px);
}

@media (max-width: 768px) {
  .user-center-container {
    min-height: calc(100vh - 60px);
  }
}

/* 侧边栏样式 */
.sidebar {
  width: 280px;
  background: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 10;
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    top: 60px;
    left: 0;
    height: calc(100vh - 60px);
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    z-index: 1000;
  }

  .sidebar.mobile-sidebar-open {
    transform: translateX(0);
  }
}

/* 移动端遮罩层 */
.mobile-overlay {
  position: fixed;
  top: 60px;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

/* 侧边栏头部 */
.sidebar-header {
  padding: 24px;
  border-bottom: 1px solid #e5e7eb;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar-container {
  flex-shrink: 0;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 18px;
}

.user-details {
  flex: 1;
  min-width: 0;
}

.username {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-type {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

/* 导航菜单 */
.sidebar-nav {
  flex: 1;
  padding: 16px 0;
}

.nav-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-item {
  margin: 0;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 24px;
  color: #6b7280;
  text-decoration: none;
  transition: all 0.2s ease;
  border-left: 3px solid transparent;
}

.nav-link:hover {
  background-color: #f9fafb;
  color: #374151;
}

.nav-link.active {
  background-color: #eff6ff;
  color: #2563eb;
  border-left-color: #2563eb;
}

.nav-link .el-icon {
  font-size: 18px;
}

.nav-link span {
  font-size: 14px;
  font-weight: 500;
}

/* 侧边栏底部 */
.sidebar-footer {
  padding: 24px;
  border-top: 1px solid #e5e7eb;
}

.logout-btn {
  width: 100%;
  justify-content: center;
  gap: 8px;
}

/* 主内容区域 */
.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .main-content {
    width: 100%;
    padding: 16px;
  }
}

/* 移动端顶部导航 */
.mobile-header {
  background: white;
  border-bottom: 1px solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 100;
}
</style>