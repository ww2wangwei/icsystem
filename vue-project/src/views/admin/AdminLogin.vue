<template>
  <div class="admin-login-page">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>
    
    <!-- 登录容器 -->
    <div class="login-container">
      <el-card class="login-card" shadow="always">
        <!-- 系统标题 -->
        <div class="login-header">
          <div class="system-logo">
            <el-icon :size="32" color="white">
              <Management />
            </el-icon>
          </div>
          <h1 class="system-title">后台管理系统</h1>
          <p class="system-subtitle">中印尼职业教育产教联盟管理平台</p>
        </div>
        
        <!-- 登录表单 -->
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          label-width="0"
          @submit.prevent="handleLogin"
          class="login-form"
        >
          <!-- 用户类型选择 -->
          <el-form-item prop="userType">
            <el-select
              v-model="loginForm.userType"
              placeholder="请选择用户类型"
              style="width: 100%"
              :prefix-icon="Management"
              size="large"
            >
              <el-option 
                label="系统管理员" 
                value="super_admin"
                :icon="Right"
              />
              <el-option 
                label="管理员" 
                value="admin"
                :icon="User"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              :prefix-icon="User"
              placeholder="请输入用户名"
              size="large"
              :disabled="isLoading"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              :prefix-icon="Lock"
              placeholder="请输入密码"
              size="large"
              :disabled="isLoading"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <!-- 记住我选项 -->
          <el-form-item>
            <div class="login-options">
              <el-checkbox 
                v-model="loginForm.remember" 
                :disabled="isLoading"
                size="large"
              >
                记住我
              </el-checkbox>
              <el-link type="primary" :underline="false" class="forgot-password">
                忘记密码？
              </el-link>
            </div>
          </el-form-item>
          
          <!-- 登录按钮 -->
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="isLoading"
              @click="handleLogin"
              style="width: 100%"
            >
              <template #icon>
                <el-icon v-if="!isLoading">
                  <Right />
                </el-icon>
              </template>
              {{ isLoading ? '登录中...' : '立即登录' }}
            </el-button>
          </el-form-item>
        </el-form>
        
        <!-- 页脚信息 -->
        <div class="login-footer">
          <el-text type="info" size="small">
            &copy; 2024 中印尼职业教育产教联盟. 保留所有权利.
          </el-text>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Management, Right } from '@element-plus/icons-vue'
import { useAdminAuthStore } from '../../stores/adminAuth'

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 管理员认证状态管理
 */
const adminAuthStore = useAdminAuthStore()

/**
 * 表单引用
 */
const loginFormRef = ref<FormInstance>()

/**
 * 登录表单数据
 */
const loginForm = ref({
  userType: '', // 默认为空，显示占位文本
  username: '',
  password: '',
  remember: false
})

/**
 * 加载状态
 */
const isLoading = ref(false)

/**
 * 表单验证规则
 */
const loginRules: FormRules = {
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名至少需要3个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少需要6个字符', trigger: 'blur' }
  ]
}

/**
 * 处理登录
 */
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    isLoading.value = true

    // 调用登录API，传入用户类型
    await adminAuthStore.login(
      loginForm.value.username.trim(),
      loginForm.value.password,
      loginForm.value.remember,
      loginForm.value.userType // 传入用户类型
    )

    // 登录成功
    ElMessage.success('登录成功！正在跳转...')

    // 延迟跳转到仪表板
    setTimeout(() => {
      router.push('/admin/dashboard')
    }, 1500)
  } catch (error: unknown) {
    console.error('管理员登录错误:', error)
    
    // 统一显示错误提示信息
    ElMessage.error('用户名、密码或用户类型不正确')
  } finally {
    isLoading.value = false
  }
}

/**
 * 检查是否已登录
 */
const checkLoginStatus = () => {
  if (adminAuthStore.isAdminLoggedIn) {
    router.push('/admin/dashboard')
  }
}

/**
 * 组件挂载时检查登录状态
 */
onMounted(async () => {
  await adminAuthStore.restoreFromStorage()
  checkLoginStatus()
})
</script>

<style scoped>
/* 重置和基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 登录页面主容器 */
.admin-login-page {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 背景装饰 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 200px;
  height: 200px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.circle-2 {
  width: 150px;
  height: 150px;
  top: 60%;
  right: 15%;
  animation-delay: 2s;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 20%;
  left: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.7;
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
    opacity: 0.3;
  }
}

/* 登录容器 */
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  padding: 20px;
  z-index: 1;
}

/* 登录卡片 */
.login-card {
  width: 100%;
  max-width: 420px;
  border-radius: 20px;
  animation: slideUp 0.6s ease-out;
}

.login-card :deep(.el-card__body) {
  padding: 40px;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 登录头部 */
.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.system-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  margin-bottom: 20px;
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.3);
}

.system-title {
  font-size: 28px;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.system-subtitle {
  font-size: 14px;
  color: #718096;
  font-weight: 400;
}

/* 登录选项 */
.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.forgot-password {
  font-size: 14px;
  font-weight: 500;
}

.forgot-password:hover {
  color: var(--el-color-primary-light-3);
}

/* 登录表单 */
.login-form {
  margin-bottom: 30px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.login-form :deep(.el-form-item__label) {
  color: #4a5568;
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 8px;
}

.login-form :deep(.el-select .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px var(--el-border-color) inset;
  transition: all 0.3s ease;
}

.login-form :deep(.el-select .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--el-color-primary) inset;
}

.login-form :deep(.el-select.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 2px var(--el-color-primary) inset;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px var(--el-border-color) inset;
  transition: all 0.3s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--el-color-primary) inset;
}

.login-form :deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 2px var(--el-color-primary) inset;
}

.login-form :deep(.el-button) {
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.login-form :deep(.el-button:hover) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

.login-form :deep(.el-button:active) {
  transform: translateY(0);
}

/* 登录页脚 */
.login-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    margin: 10px;
  }
  
  .login-card :deep(.el-card__body) {
    padding: 30px 20px;
  }
  
  .system-title {
    font-size: 24px;
  }
  
  .system-logo {
    width: 60px;
    height: 60px;
  }
}

@media (max-height: 700px) {
  .login-card :deep(.el-card__body) {
    padding: 30px;
  }
  
  .login-header {
    margin-bottom: 30px;
  }
  
  .system-logo {
    width: 60px;
    height: 60px;
    margin-bottom: 15px;
  }
}
</style>