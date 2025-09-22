<template>
  <!-- 管理员登录模态框 -->
  <div v-if="isVisible" class="fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
    <div class="bg-white rounded-lg shadow-xl w-full max-w-md relative">
      <!-- 关闭按钮 -->
      <button @click="closeModal" class="absolute top-4 right-4 text-gray-500 hover:text-gray-700 text-2xl" title="关闭">
        <i class="fas fa-times"></i>
      </button>

      <!-- 模态框内容 -->
      <div class="p-6">
        <!-- 标题 -->
        <div class="text-center mb-6">
          <div class="mx-auto w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mb-4">
            <i class="fas fa-user-shield text-blue-600 text-2xl"></i>
          </div>
          <h2 class="text-2xl font-bold text-gray-900">管理员登录</h2>
          <p class="text-gray-600 mt-2">请使用管理员账号登录后台管理系统</p>
        </div>

        <!-- 登录表单 -->
        <form @submit.prevent="handleLogin" class="space-y-4">
          <!-- 管理员账号 -->
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="admin-username">
              管理员账号 <span class="text-red-500">*</span>
            </label>
            <input 
              v-model="loginForm.username" 
              id="admin-username" 
              type="text" 
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500" 
              placeholder="请输入管理员账号" 
              required 
            />
          </div>

          <!-- 密码 -->
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="admin-password">
              密码 <span class="text-red-500">*</span>
            </label>
            <div class="relative">
              <input 
                v-model="loginForm.password" 
                id="admin-password" 
                :type="showPassword ? 'text' : 'password'" 
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 pr-12" 
                placeholder="请输入密码" 
                required 
              />
              <button 
                type="button" 
                @click="showPassword = !showPassword"
                class="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-500 hover:text-gray-700"
              >
                <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
              </button>
            </div>
          </div>

          <!-- 验证码 -->
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="admin-captcha">
              验证码 <span class="text-red-500">*</span>
            </label>
            <div class="flex space-x-3">
              <input 
                v-model="loginForm.captcha" 
                id="admin-captcha" 
                type="text" 
                class="flex-1 px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500" 
                placeholder="请输入验证码" 
                required 
              />
              <div 
                @click="refreshCaptcha"
                class="w-24 h-12 bg-gray-100 border border-gray-300 rounded-lg flex items-center justify-center cursor-pointer hover:bg-gray-200 transition-colors"
                title="点击刷新验证码"
              >
                <span class="text-lg font-mono text-gray-700 select-none">{{ captchaCode }}</span>
              </div>
            </div>
          </div>

          <!-- 记住我 -->
          <div class="flex items-center justify-between">
            <div class="flex items-center">
              <input v-model="loginForm.rememberMe" type="checkbox" id="admin-remember" class="mr-2">
              <label for="admin-remember" class="text-sm text-gray-600">记住登录状态</label>
            </div>
            <a href="#" class="text-sm text-blue-600 hover:text-blue-700">忘记密码？</a>
          </div>

          <!-- 登录按钮 -->
          <button 
            type="submit" 
            :disabled="isLoading"
            class="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors" 
            title="登录"
          >
            <i v-if="isLoading" class="fas fa-spinner fa-spin mr-2"></i>
            {{ isLoading ? '登录中...' : '登录' }}
          </button>
        </form>

        <!-- 消息提示 -->
        <div v-if="message.text" :class="['mt-4 p-3 rounded-lg text-sm', 
                                            message.type === 'success' ? 'bg-green-100 text-green-700 border border-green-300' : 
                                            message.type === 'error' ? 'bg-red-100 text-red-700 border border-red-300' : 
                                            'bg-blue-100 text-blue-700 border border-blue-300']">
          <i :class="['mr-2', 
                      message.type === 'success' ? 'fas fa-check-circle' : 
                      message.type === 'error' ? 'fas fa-exclamation-circle' : 
                      'fas fa-info-circle']"></i>
          {{ message.text }}
        </div>

        <!-- 安全提示 -->
        <div class="mt-6 p-3 bg-yellow-50 border border-yellow-200 rounded-lg">
          <div class="flex items-start">
            <i class="fas fa-shield-alt text-yellow-600 mt-0.5 mr-2"></i>
            <div class="text-sm text-yellow-800">
              <p class="font-medium mb-1">安全提示</p>
              <p>请确保在安全的网络环境下登录管理系统，登录后请及时退出。</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useAdminAuthStore } from '../stores/adminAuth'
import { useRouter } from 'vue-router'

/**
 * 组件属性定义
 */
interface Props {
  isVisible: boolean
}

/**
 * 组件事件定义
 */
interface Emits {
  (e: 'close'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 显示密码状态
 */
const showPassword = ref(false)

/**
 * 加载状态
 */
const isLoading = ref(false)

/**
 * 验证码
 */
const captchaCode = ref('')

/**
 * 消息提示
 */
const message = reactive({
  text: '',
  type: 'info' as 'success' | 'error' | 'info'
})

/**
 * 登录表单数据
 */
const loginForm = reactive({
  username: '',
  password: '',
  captcha: '',
  rememberMe: false
})

/**
 * 关闭模态框
 */
const closeModal = () => {
  emit('close')
  // 重置表单和消息
  resetForm()
  message.text = ''
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  Object.assign(loginForm, {
    username: '',
    password: '',
    captcha: '',
    rememberMe: false
  })
  refreshCaptcha()
}

/**
 * 生成随机验证码
 */
const generateCaptcha = (): string => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'
  let result = ''
  for (let i = 0; i < 4; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return result
}

/**
 * 刷新验证码
 */
const refreshCaptcha = () => {
  captchaCode.value = generateCaptcha()
  loginForm.captcha = ''
}

/**
 * 显示消息提示
 */
const showMessage = (text: string, type: 'success' | 'error' | 'info' = 'info') => {
  message.text = text
  message.type = type
  
  // 3秒后自动清除消息
  setTimeout(() => {
    message.text = ''
  }, 3000)
}

/**
 * 验证表单数据
 */
const validateForm = (): boolean => {
  if (!loginForm.username.trim()) {
    showMessage('请输入管理员账号', 'error')
    return false
  }
  
  if (!loginForm.password.trim()) {
    showMessage('请输入密码', 'error')
    return false
  }
  
  if (loginForm.password.length < 6) {
    showMessage('密码长度至少6位', 'error')
    return false
  }
  
  if (!loginForm.captcha.trim()) {
    showMessage('请输入验证码', 'error')
    return false
  }
  
  if (loginForm.captcha.toUpperCase() !== captchaCode.value) {
    showMessage('验证码错误，请重新输入', 'error')
    refreshCaptcha()
    return false
  }
  
  return true
}

/**
 * 处理登录提交
 */
const handleLogin = async () => {
  if (!validateForm()) {
    return
  }

  isLoading.value = true
  
  try {
    // 调用真实的管理员登录API
    const loginSuccess = await adminAuthStore.login(
      loginForm.username, 
      loginForm.password, 
      loginForm.rememberMe
    )
    
    if (loginSuccess) {
      showMessage('登录成功，即将跳转到管理后台...', 'success')
      
      // 延迟跳转到管理后台
      setTimeout(() => {
        closeModal()
        router.push('/admin/dashboard')
      }, 1500)
      
    } else {
      // 登录失败，重置验证码（错误提示由catch块统一处理）
      refreshCaptcha()
    }
    
  } catch (error: any) {
    console.error('管理员登录失败:', error)
    
    // 统一显示错误提示信息
    showMessage('用户名、密码或用户类型不正确', 'error')
    refreshCaptcha()
  } finally {
    isLoading.value = false
  }
}

/**
 * 组件挂载时初始化验证码
 */
onMounted(() => {
  refreshCaptcha()
})
</script>

<style scoped>
/* 模态框动画效果 */
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from, .modal-leave-to {
  opacity: 0;
}

/* 表单样式优化 */
input:focus, select:focus {
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

/* 按钮悬停效果 */
button:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

/* 验证码区域样式 */
.captcha-container {
  user-select: none;
}
</style>