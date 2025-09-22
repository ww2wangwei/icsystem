<template>
  <!-- Element Plus 管理后台侧边栏 -->
  <div class="admin-sidebar">
    <!-- 系统Logo和标题 -->
    <div class="sidebar-header">
      <div class="logo-container">
        <el-icon :size="32" color="#ffffff">
          <Management />
        </el-icon>
        <div class="logo-text">
          <h3>管理后台</h3>
          <p>产教联盟平台</p>
        </div>
      </div>
    </div>

    <!-- 用户信息卡片 -->
    <div class="user-info-card">
      <el-card shadow="never" class="user-card">
        <div class="user-profile">
          <el-avatar :size="50" :src="adminAuthStore.adminUser?.avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="user-details">
            <h4>{{ adminAuthStore.adminUser?.username || '管理员' }}</h4>
            <el-tag :type="getRoleTagType(adminAuthStore.adminRole)" size="small">
              {{ getRoleLabel(adminAuthStore.adminRole) }}
            </el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 导航菜单 -->
    <div class="sidebar-menu">
        <el-menu
          :default-active="$route.path"
          router
          background-color="transparent"
          text-color="#2d3748"
          active-text-color="#ffffff"
          class="admin-menu"
        >
        <!-- 仪表板 -->
        <el-menu-item index="/admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表板</template>
        </el-menu-item>

        <!-- 内容管理 -->
        <el-sub-menu index="content">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>内容管理</span>
          </template>
          <el-menu-item index="/admin/alliance">
            <el-icon><Connection /></el-icon>
            <template #title>产教联盟</template>
          </el-menu-item>
          <el-menu-item index="/admin/news">
            <el-icon><Notification /></el-icon>
            <template #title>联盟新闻</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 机构管理 -->
        <el-sub-menu index="institutions">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>机构管理</span>
          </template>
          <el-menu-item index="/admin/indonesia-schools">
            <el-icon><School /></el-icon>
            <template #title>印尼高校</template>
          </el-menu-item>
          <el-menu-item index="/admin/china-schools">
            <el-icon><School /></el-icon>
            <template #title>中国高校</template>
          </el-menu-item>
          <el-menu-item index="/admin/companies">
            <el-icon><Shop /></el-icon>
            <template #title>中资企业</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 用户管理 -->
        <el-sub-menu index="users">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/admin/students">
            <el-icon><User /></el-icon>
            <template #title>留学生管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/users" v-if="adminAuthStore.hasPermission('USER_MANAGE')">
            <el-icon><Avatar /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 权限管理 - 只有超级管理员可见 -->
        <el-sub-menu index="permissions" v-if="adminAuthStore.isSuperAdmin">
          <template #title>
            <el-icon><Key /></el-icon>
            <span>权限管理</span>
          </template>
          <el-menu-item index="/admin/roles">
            <el-icon><UserFilled /></el-icon>
            <template #title>角色管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/permissions">
            <el-icon><Lock /></el-icon>
            <template #title>权限管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/user-roles">
            <el-icon><Connection /></el-icon>
            <template #title>用户角色分配</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 系统管理 - 只有超级管理员可见 -->
        <el-sub-menu index="system" v-if="adminAuthStore.isSuperAdmin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/admin/system">
            <el-icon><Setting /></el-icon>
            <template #title>系统设置</template>
          </el-menu-item>
          <el-menu-item index="/admin/logs">
            <el-icon><DocumentCopy /></el-icon>
            <template #title>操作日志</template>
          </el-menu-item>
          <el-menu-item index="/admin/monitor">
            <el-icon><Monitor /></el-icon>
            <template #title>系统监控</template>
          </el-menu-item>
          <el-menu-item index="/admin/captcha-stats">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>验证码统计</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  Management,
  User,
  Odometer,
  Document,
  Connection,
  Notification,
  OfficeBuilding,
  School,
  Shop,
  UserFilled,
  Avatar,
  Key,
  Lock,
  Setting,
  Tools,
  DocumentCopy,
  Monitor,
  DataAnalysis
} from '@element-plus/icons-vue'
import { useAdminAuthStore } from '../../stores/adminAuth'

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 获取角色标签类型
 */
const getRoleTagType = (role: string | null) => {
  switch (role) {
    case 'super_admin':
      return 'danger'
    case 'admin':
      return 'warning'
    case 'moderator':
      return 'info'
    default:
      return 'info'
  }
}

/**
 * 获取角色标签文本
 */
const getRoleLabel = (role: string | null) => {
  switch (role) {
    case 'super_admin':
      return '超级管理员'
    case 'admin':
      return '管理员'
    case 'moderator':
      return '版主'
    default:
      return '用户'
  }
}
</script>

<style scoped>
.admin-sidebar {
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: none;
  position: relative;
}

.admin-sidebar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%);
  pointer-events: none;
}

/* 侧边栏头部 */
.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 1;
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-text h3 {
  margin: 0;
  color: #ffffff;
  font-size: 20px;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.logo-text p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
  font-size: 13px;
  font-weight: 500;
}

/* 用户信息卡片 */
.user-info-card {
  padding: 20px;
  position: relative;
  z-index: 1;
}

.user-card {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(15px);
  border-radius: 16px;
  overflow: hidden;
}

.user-card :deep(.el-card__body) {
  padding: 20px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-details h4 {
  margin: 0 0 6px 0;
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

/* 导航菜单 */
.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 10px 0 20px 0;
  position: relative;
  z-index: 1;
}

.sidebar-menu :deep(.el-menu) {
  border-right: none;
  background: transparent;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 52px;
  line-height: 52px;
  margin: 3px 16px;
  border-radius: 14px;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  color: #2d3748;
  font-weight: 600;
  font-size: 15px;
  position: relative;
  overflow: hidden;
}

.sidebar-menu :deep(.el-menu-item::before) {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.4), transparent);
  transition: left 0.6s;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.25) !important;
  color: #1a202c !important;
  transform: translateX(8px) scale(1.02);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.sidebar-menu :deep(.el-menu-item:hover::before) {
  left: 100%;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #4299e1 0%, #3182ce 100%) !important;
  color: #ffffff !important;
  transform: translateX(8px);
  box-shadow: 0 10px 30px rgba(66, 153, 225, 0.4);
}

.sidebar-menu :deep(.el-menu-item.is-active::after) {
  content: '';
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 60%;
  background: #ffffff;
  border-radius: 2px 0 0 2px;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  height: 52px;
  line-height: 52px;
  margin: 3px 16px;
  border-radius: 14px;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  color: #2d3748;
  font-weight: 700;
  font-size: 15px;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.2) !important;
  color: #1a202c !important;
  transform: translateX(6px);
}

.sidebar-menu :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: #4299e1 !important;
  background: rgba(255, 255, 255, 0.2) !important;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  margin: 2px 24px 2px 32px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
  font-weight: 500;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item:hover) {
  transform: translateX(6px) scale(1.01);
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background: linear-gradient(135deg, #38b2ac 0%, #319795 100%) !important;
  transform: translateX(6px);
  box-shadow: 0 6px 20px rgba(56, 178, 172, 0.3);
}

/* 图标样式 */
.sidebar-menu :deep(.el-icon) {
  margin-right: 12px;
  font-size: 18px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.el-menu-item:hover .el-icon) {
  transform: scale(1.1);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  transform: scale(1.15);
}

/* 滚动条样式 */
.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
  transition: background 0.3s ease;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-sidebar {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
  }

  .admin-sidebar.mobile-open {
    transform: translateX(0);
  }
}

/* 动画效果 */
@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  animation: slideInLeft 0.6s ease-out;
}

.sidebar-menu :deep(.el-menu-item:nth-child(1)) { animation-delay: 0.1s; }
.sidebar-menu :deep(.el-menu-item:nth-child(2)) { animation-delay: 0.2s; }
.sidebar-menu :deep(.el-sub-menu:nth-child(3)) { animation-delay: 0.3s; }
.sidebar-menu :deep(.el-sub-menu:nth-child(4)) { animation-delay: 0.4s; }
.sidebar-menu :deep(.el-sub-menu:nth-child(5)) { animation-delay: 0.5s; }
.sidebar-menu :deep(.el-sub-menu:nth-child(6)) { animation-delay: 0.6s; }
</style>