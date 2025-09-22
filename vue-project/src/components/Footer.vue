<template>
  <!-- 页脚 -->
  <footer class="bg-gray-900 text-white pt-16 pb-8">
    <div class="container mx-auto px-4">
      <div class="grid grid-cols-1 md:grid-cols-5 gap-8 mb-12">
        <div>
          <div class="text-xl font-bold mb-4 flex items-center">
            <i class="fa fa-graduation-cap mr-2"></i>
            <span>{{ systemStore.publicConfigs.systemName }}</span>
          </div>
          <p class="text-gray-400 mb-4">连接中国与印尼的职业教育资源，促进两国教育合作与人才交流。</p>
          <div class="flex space-x-4">
            <a href="#" class="text-gray-400 hover:text-white transition-colors"><i class="fab fa-weixin text-xl"></i></a>
            <a href="#" class="text-gray-400 hover:text-white transition-colors"><i class="fab fa-weibo text-xl"></i></a>
            <a href="#" class="text-gray-400 hover:text-white transition-colors"><i class="fab fa-linkedin text-xl"></i></a>
          </div>
        </div>

        <div>
          <h3 class="text-lg font-semibold mb-4">快速链接</h3>
          <ul class="space-y-2">
            <li><router-link to="/" class="text-gray-400 hover:text-white transition-colors">首页</router-link></li>
            <li><router-link to="/alliance" class="text-gray-400 hover:text-white transition-colors">产教联盟</router-link></li>
            <li><router-link to="/news" class="text-gray-400 hover:text-white transition-colors">联盟新闻</router-link></li>
            <li><router-link to="/indonesia-universities" class="text-gray-400 hover:text-white transition-colors">印尼高校</router-link></li>
            <li><router-link to="/china-companies" class="text-gray-400 hover:text-white transition-colors">印尼中资企业</router-link></li>
            <li><router-link to="/china-universities" class="text-gray-400 hover:text-white transition-colors">中国高校</router-link></li>
            <li><router-link to="/students" class="text-gray-400 hover:text-white transition-colors">在华留学生</router-link></li>
          </ul>
        </div>

        <div>
          <h3 class="text-lg font-semibold mb-4">资源中心</h3>
          <ul class="space-y-2">
            <li><a href="#cooperation-projects" class="text-gray-400 hover:text-white transition-colors" id="cooperation-projects-link" @click.prevent="navigateToCooperationProjects">合作项目</a></li>
            <li><a href="#" class="text-gray-400 hover:text-white transition-colors" @click.prevent="openConsultation">咨询服务</a></li>
            <li><a href="#" class="text-gray-400 hover:text-white transition-colors">政策法规</a></li>
            <li><a href="#" class="text-gray-400 hover:text-white transition-colors">常见问题</a></li>
          </ul>
        </div>

        <div>
          <h3 class="text-lg font-semibold mb-4">联系我们</h3>
          <ul class="space-y-2 text-gray-400">
            <li class="flex items-start">
              <i class="fas fa-map-marker-alt mt-1 mr-3"></i>
              <span>{{ systemStore.publicConfigs.contactAddress }}</span>
            </li>
            <li class="flex items-center">
              <i class="fas fa-phone mr-3"></i>
              <span>{{ systemStore.publicConfigs.contactPhone }}</span>
            </li>
            <li class="flex items-center">
              <i class="fas fa-envelope mr-3"></i>
              <span>{{ systemStore.publicConfigs.contactEmail }}</span>
            </li>
          </ul>
          <!-- 二维码区域 -->
          <div class="mt-6">
            <h4 class="text-sm font-medium text-gray-300 mb-3">扫码关注</h4>
            <div class="bg-white p-2 rounded-lg inline-block">
              <div class="w-24 h-24 bg-gray-200 rounded flex items-center justify-center">
                <i class="fas fa-qrcode text-gray-400 text-2xl"></i>
              </div>
            </div>
          </div>
        </div>

        <div>
          <h3 class="text-lg font-semibold mb-4">管理入口</h3>
          <!-- 管理员未登录状态 -->
          <div v-if="!adminAuthStore.isAdminLoggedIn" class="space-y-3">
            <button @click="handleManageLogin" class="inline-block bg-primary text-white px-6 py-3 rounded-lg hover:bg-primary/90 transition-colors font-medium">
              <i class="fas fa-user-shield mr-2"></i>管理登录
            </button>
            <p class="text-gray-400 text-sm">管理员可通过此入口进入后台管理系统</p>
          </div>
          <!-- 管理员已登录状态 -->
          <div v-else class="space-y-3">
            <div class="text-sm text-gray-300">
              <i class="fas fa-user-check mr-1"></i>
              {{ adminAuthStore.adminUser?.username }}
              <span class="ml-1 px-2 py-1 bg-blue-600 text-white text-xs rounded-full">
                {{ adminAuthStore.adminRole === 'super_admin' ? '超级管理员' : 
                    adminAuthStore.adminRole === 'admin' ? '管理员' : '版主' }}
              </span>
            </div>
            <div class="flex space-x-2">
              <button @click="handleManageLogin" class="bg-blue-600 text-white px-4 py-2 text-sm rounded-lg hover:bg-blue-700 transition-colors">
                <i class="fas fa-tachometer-alt mr-1"></i>
                管理后台
              </button>
              <button @click="handleAdminLogout" class="bg-red-600 text-white px-4 py-2 text-sm rounded-lg hover:bg-red-700 transition-colors">
                <i class="fas fa-sign-out-alt mr-1"></i>
                退出
              </button>
            </div>
            <p class="text-gray-400 text-sm">管理员可通过此入口进入后台管理系统</p>
          </div>
        </div>
      </div>

      <div class="border-t border-gray-800 pt-8 text-center text-gray-500 text-sm">
        <p>{{ systemStore.publicConfigs.systemCopyright }}</p>
      </div>
    </div>
  </footer>
  
  <!-- 管理员登录模态框 -->
  <AdminLoginModal 
    :is-visible="showAdminLoginModal" 
    @close="closeAdminLoginModal" 
  />
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import AdminLoginModal from './AdminLoginModal.vue'
import { useAdminAuthStore } from '../stores/adminAuth'
import { useSystemStore } from '../stores/system'
import { useRouter } from 'vue-router'

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 管理员登录模态框显示状态
 */
const showAdminLoginModal = ref(false)

/**
 * 系统配置store
 */
const systemStore = useSystemStore()

/**
 * 处理管理登录
 */
const handleManageLogin = () => {
  if (adminAuthStore.isAdminLoggedIn) {
    // 已登录，直接跳转到管理后台
    router.push('/admin/dashboard')
  } else {
    // 未登录，跳转到管理登录页面
    router.push('/admin/login')
  }
}

/**
 * 关闭管理员登录模态框
 */
const closeAdminLoginModal = () => {
  showAdminLoginModal.value = false
}

/**
 * 处理管理员登出
 */
const handleAdminLogout = () => {
  adminAuthStore.logout()
  router.push('/')
}

/**
 * 监听自定义事件：显示管理员登录
 */
const handleShowAdminLogin = () => {
  showAdminLoginModal.value = true
}



/**
 * 组件挂载时恢复管理员认证状态并添加事件监听
 */
onMounted(() => {
  adminAuthStore.restoreFromStorage()
  systemStore.loadSystemConfig()
  window.addEventListener('showAdminLogin', handleShowAdminLogin)
})

/**
 * 组件卸载时移除事件监听
 */
onUnmounted(() => {
  window.removeEventListener('showAdminLogin', handleShowAdminLogin)
})

/**
 * 打开在线咨询
 */
const openConsultation = () => {
  // 通过自定义事件通知OnlineConsultation组件打开
  window.dispatchEvent(new CustomEvent('openConsultation'))
}

/**
 * 导航到合作项目部分
 */
const navigateToCooperationProjects = () => {
  // 如果当前不在联盟管理页面，先导航到该页面
  if (!router.currentRoute.value.path.includes('/admin/alliance')) {
    router.push('/admin/alliance').then(() => {
      // 导航完成后，滚动到合作项目部分
      setTimeout(() => {
        const element = document.getElementById('cooperation-projects')
        if (element) {
          element.scrollIntoView({ behavior: 'smooth' })
          
          // 如果有导航菜单，设置活动项
          const menuItem = document.querySelector('.alliance-nav .el-menu-item[index="cooperation-projects"]') as HTMLElement
          if (menuItem) {
            menuItem.click()
          }
        }
      }, 500) // 给页面加载一些时间
    })
  } else {
    // 已经在联盟管理页面，直接滚动到合作项目部分
    const element = document.getElementById('cooperation-projects')
    if (element) {
      element.scrollIntoView({ behavior: 'smooth' })
      
      // 如果有导航菜单，设置活动项
      const menuItem = document.querySelector('.alliance-nav .el-menu-item[index="cooperation-projects"]') as HTMLElement
      if (menuItem) {
        menuItem.click()
      }
    }
  }
}
</script>

<style scoped>
/* Footer样式已通过Tailwind CSS类实现 */
</style>