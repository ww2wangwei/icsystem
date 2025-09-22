import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { useAdminAuthStore } from '../stores/adminAuth'
import { useAuthStore } from '../stores/auth'
import { useUIStore } from '../stores/ui'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
      meta: { 
        title: '首页'
      }
    },
    {
      path: '/alliance',
      name: 'alliance',
      component: () => import('../views/AllianceView.vue')
    },
    {
      path: '/news',
      name: 'news',
      component: () => import('../views/NewsView.vue')
    },
    {
      path: '/indonesia-universities',
      name: 'indonesia-universities',
      component: () => import('../views/IndonesiaUniversitiesView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/china-companies',
      name: 'china-companies',
      component: () => import('../views/ChinaCompaniesView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/china-universities',
      name: 'china-universities',
      component: () => import('../views/ChinaUniversitiesView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/students',
      name: 'Students',
      component: () => import('../views/StudentsView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/user-center',
      name: 'user-center',
      component: () => import('../views/user/UserCenter.vue'),
      meta: { 
        requiresAuth: true,
        title: '用户中心'
      },
      children: [
        {
          path: '',
          redirect: '/user-center/profile'
        },
        {
          path: 'profile',
          name: 'user-profile',
          component: () => import('../views/user/UserProfile.vue'),
          meta: { 
            requiresAuth: true,
            title: '个人资料' 
          }
        },
        {
          path: 'my-schools',
          name: 'user-my-schools',
          component: () => import('../views/user/MySchools.vue'),
          meta: { 
            requiresAuth: true,
            title: '我的学校' 
          }
        },
        {
          path: 'account-settings',
          name: 'user-account-settings',
          component: () => import('../views/user/UserAccountSettings.vue'),
          meta: { 
            requiresAuth: true,
            title: '账号设置' 
          }
        }
      ]
    },
    {

      path: '/admin/login',
      name: 'admin-login-layout',
      component: () => import('../components/admin/AdminLoginLayout.vue'),
      children: [
        {
          path: '',
          name: 'admin-login',
          component: () => import('../views/admin/AdminLogin.vue')
        }
      ]
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('../components/admin/AdminLayout.vue'),
      redirect: '/admin/dashboard',
      meta: { requiresAdminAuth: true },
      children: [
        {
          path: 'dashboard',
          name: 'admin-dashboard',
          component: () => import('../views/admin/AdminDashboard.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'alliance',
          name: 'admin-alliance',
          component: () => import('../views/admin/AllianceManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'news',
          name: 'admin-news',
          component: () => import('../views/admin/NewsManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'companies',
          name: 'admin-companies',
          component: () => import('../views/admin/CompanyManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'students',
          name: 'admin-students',
          component: () => import('../views/admin/StudentManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'schools',
          name: 'admin-schools',
          component: () => import('../views/admin/SchoolManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'indonesia-schools',
          name: 'admin-indonesia-schools',
          component: () => import('../views/admin/IndonesiaSchoolManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'china-schools',
          name: 'admin-china-schools',
          component: () => import('../views/admin/ChinaSchoolManagement.vue'),
          meta: { requiresAdminAuth: true }
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('../views/admin/UserManagement.vue'),
          meta: { 
            requiresAdminAuth: true,
            permission: 'USER_MANAGE',
            title: '用户管理'
          }
        },
        {
          path: 'roles',
          name: 'admin-roles',
          component: () => import('../views/admin/RoleManagement.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true,
            title: '角色管理'
          }
        },
        {
          path: 'permissions',
          name: 'admin-permissions',
          component: () => import('../views/admin/PermissionManagement.vue'),
          meta: { 
            requiresAdminAuth: true,
            permission: 'PERMISSION_MANAGE',
            title: '权限管理'
          }
        },
        {
          path: 'user-roles',
          name: 'admin-user-roles',
          component: () => import('../views/admin/UserRoleAssignment.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true,
            title: '用户角色分配'
          }
        },
        {
          path: 'settings',
          name: 'admin-settings',
          component: () => import('../views/admin/SystemSettings.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true,
            title: '系统设置' 
          }
        },
        {
          path: 'logs',
          name: 'admin-logs',
          component: () => import('../views/admin/LogManagement.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true
          }
        },
        {
          path: 'system',
          name: 'admin-system',
          component: () => import('../views/admin/SystemManagement.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true
          }
        },
        {
          path: 'monitor',
          name: 'admin-monitor',
          component: () => import('../views/admin/SystemMonitor.vue'),
          meta: { 
            requiresAdminAuth: true,
            requiresSuperAdmin: true
          }
        },
        {
          path: 'profile',
          name: 'admin-profile',
          component: () => import('../views/admin/AdminProfile.vue'),
          meta: { 
            requiresAdminAuth: true,
            title: '个人资料'
          }
        },
        {
          path: 'account-settings',
          name: 'admin-account-settings',
          component: () => import('../views/admin/AdminAccountSettings.vue'),
          meta: { 
            requiresAdminAuth: true,
            title: '账户设置'
          }
        },
        {
          path: 'change-password',
          name: 'admin-change-password',
          component: () => import('../views/admin/AdminChangePassword.vue'),
          meta: { 
            requiresAdminAuth: true,
            title: '修改密码'
          }
        },

      ]
    }
  ],
})

/**
 * 路由守卫：检查用户权限
 */
router.beforeEach(async (to, from, next) => {
  try {
    // 检查是否需要前台用户登录
    if (to.meta.requiresAuth) {
      const authStore = useAuthStore()
      const uiStore = useUIStore()
      
      // 恢复用户登录状态
      await authStore.restoreAuth()
      
      // 检查用户是否已登录
      if (!authStore.isLoggedIn) {
        // 未登录，触发登录模态框显示
        const pageNames: Record<string, string> = {
          'indonesia-universities': '印尼高校',
          'china-companies': '印尼中资企业',
          'china-universities': '中国高校',
          'Students': '在华留学生'
        }
        const pageName = pageNames[to.name as string] || '此页面'
        uiStore.openLoginModal(`访问${pageName}需要先登录，请登录后继续。`)
        
        // 阻止路由跳转
        next(false)
        return
      }
    }
    
    // 检查是否需要管理员权限
    if (to.meta.requiresAdminAuth) {
      const adminAuthStore = useAdminAuthStore()
      
      // 恢复管理员状态（如果有保存的登录信息）
      await adminAuthStore.restoreFromStorage()
      
      // 检查管理员是否已登录
      if (!adminAuthStore.isAdminLoggedIn) {
        // 未登录，重定向到管理登录页面
        next('/admin/login')
        return
      }
      
      // 检查是否需要超级管理员权限
      if (to.meta.requiresSuperAdmin) {
        if (!adminAuthStore.isSuperAdmin) {
          // 不是超级管理员，重定向到仪表板
          console.warn(`用户没有访问 ${to.meta.title || to.path} 的权限，需要超级管理员权限`)
          next('/admin/dashboard')
          return
        }
      }
      
      // 检查特定页面权限
      if (to.meta.permission) {
        const hasPermission = adminAuthStore.hasPermission(to.meta.permission as string)
        if (!hasPermission) {
          // 没有权限，重定向到仪表板
          console.warn(`用户没有访问 ${to.meta.title || to.path} 的权限`)
          next('/admin/dashboard')
          return
        }
      }
      
      // 检查会话是否即将过期
      const isExpiring = await adminAuthStore.isSessionExpiringSoon()
      if (isExpiring) {
        // 自动刷新令牌
        await adminAuthStore.refreshAdminToken()
      }
    }
    
    // 如果已登录管理员访问登录页，重定向到仪表板
    if (to.path === '/admin/login') {
      const adminAuthStore = useAdminAuthStore()
      await adminAuthStore.restoreFromStorage()
      
      if (adminAuthStore.isAdminLoggedIn) {
        next('/admin/dashboard')
        return
      }
    }
    
    next()
  } catch (error) {
    console.error('路由守卫错误:', error)
    // 发生错误时，如果是管理页面则重定向到登录页
    if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
      next('/admin/login')
    } else {
      next('/')
    }
  }
})

export default router