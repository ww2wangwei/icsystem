<template>
  <div class="graphic-captcha-container">
    <!-- 验证码图片显示区域 -->
    <div class="captcha-image-container">
      <div v-if="isLoading" class="loading-overlay">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>生成验证码中...</span>
      </div>
      <img 
        v-else-if="captchaImage" 
        :src="captchaImage" 
        alt="验证码" 
        class="captcha-image"
        @click="refreshCaptcha"
      />
      <div v-else class="empty-captcha">
        <el-icon><Picture /></el-icon>
        <span>点击生成验证码</span>
      </div>
    </div>
    
    <!-- 验证码输入框 -->
    <div class="captcha-input-container">
      <el-input
        v-model="inputCode"
        placeholder="请输入验证码"
        :disabled="isLoading || isVerified"
        :class="{ 
          'success': isVerified, 
          'error': hasError 
        }"
        @keyup.enter="verifyCaptcha"
        @input="handleInput"
        maxlength="4"
        show-word-limit
      >
        <template #suffix>
          <el-icon v-if="isVerified" class="success-icon"><Check /></el-icon>
          <el-icon v-else-if="hasError" class="error-icon"><Close /></el-icon>
        </template>
      </el-input>
      
      <!-- 刷新按钮 -->
      <el-button 
        type="text" 
        @click="refreshCaptcha"
        :loading="isRefreshing"
        class="refresh-btn"
        title="点击刷新验证码"
      >
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>
    
    <!-- 错误信息 -->
    <div v-if="errorMessage" class="error-message">
      <el-icon><Warning /></el-icon>
      <span>{{ errorMessage }}</span>
      <span v-if="remainingRetries !== undefined" class="retry-info">
        (剩余 {{ remainingRetries }} 次机会)
      </span>
    </div>
    
    <!-- 自动验证提示 -->
    <div v-if="isVerifying" class="auto-verify-hint">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <span>正在验证...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Check, Close, Warning, Refresh, Picture } from '@element-plus/icons-vue'
import captchaApi from '@/api/modules/captcha'

// 日志记录函数
const logInfo = (message: string, data: Record<string, unknown> = {}) => {
  console.log(`[GraphicCaptcha] ${message}`, data)
}

const logWarn = (message: string, data: Record<string, unknown> = {}) => {
  console.warn(`[GraphicCaptcha] ${message}`, data)
}

const logError = (message: string, error: unknown = null, data: Record<string, unknown> = {}) => {
  console.error(`[GraphicCaptcha] ${message}`, { error, ...data })
}

// Props
interface Props {
  disabled?: boolean
}

// eslint-disable-next-line @typescript-eslint/no-unused-vars
const props = withDefaults(defineProps<Props>(), {
  disabled: false
})

// Emits
interface Emits {
  (e: 'success', verifyToken: string): void
  (e: 'error', message: string): void
  (e: 'reset'): void
}

const emit = defineEmits<Emits>()

// 响应式数据
const isLoading = ref(false)
const isRefreshing = ref(false)
const isVerifying = ref(false)
const isVerified = ref(false)
const hasError = ref(false)
const errorMessage = ref('')
const remainingRetries = ref<number | undefined>(undefined)
const inputCode = ref('')
const captchaImage = ref('')

// 验证码数据
const captchaData = reactive({
  token: '',
  expiresAt: 0
})

// 清除错误状态
const clearError = () => {
  hasError.value = false
  errorMessage.value = ''
}

// 处理输入事件
const handleInput = (value: string) => {
  clearError()
  
  // 当输入满4位时自动验证
  if (value && value.length === 4) {
    // 延迟一点时间再验证，给用户一个反应时间
    setTimeout(() => {
      if (inputCode.value === value && value.length === 4) {
        verifyCaptcha()
      }
    }, 300)
  }
}

// 重置组件状态
const resetState = () => {
  isVerified.value = false
  hasError.value = false
  errorMessage.value = ''
  inputCode.value = ''
  captchaImage.value = ''
  captchaData.token = ''
  captchaData.expiresAt = 0
  remainingRetries.value = undefined
  
  // 重置加载和验证状态
  isLoading.value = false
  isVerifying.value = false
  isRefreshing.value = false
  
  emit('reset')
  logInfo('组件状态已重置')
}

// 生成验证码
const generateCaptcha = async () => {
  try {
    isLoading.value = true
    clearError()
    
    logInfo('开始生成图形验证码')
    
    const response = await captchaApi.generateGraphicCaptcha()
    
    if (response.token) {
      captchaData.token = response.token
      captchaData.expiresAt = response.expireTime
      captchaImage.value = response.imageData
      
      logInfo('图形验证码生成成功', {
        token: captchaData.token,
        expiresAt: new Date(captchaData.expiresAt).toLocaleString()
      })
    } else {
      throw new Error('生成验证码失败')
    }
  } catch (error) {
    logError('生成验证码失败', error)
    hasError.value = true
    errorMessage.value = '生成验证码失败，请重试'
    ElMessage.error('生成验证码失败')
  } finally {
    isLoading.value = false
  }
}

// 刷新验证码
const refreshCaptcha = async () => {
  try {
    isRefreshing.value = true
    inputCode.value = ''
    clearError()
    
    logInfo('刷新验证码')
    await generateCaptcha()
  } catch (error) {
    logError('刷新验证码失败', error)
  } finally {
    isRefreshing.value = false
  }
}

// 验证验证码
const verifyCaptcha = async () => {
  if (!inputCode.value || inputCode.value.length < 4) {
    // 自动验证时不显示警告消息
    return
  }
  
  if (!captchaData.token) {
    ElMessage.warning('请先生成验证码')
    await generateCaptcha()
    return
  }
  
  // 防止重复验证
  if (isVerifying.value || isVerified.value) {
    return
  }
  
  try {
    isVerifying.value = true
    clearError()
    
    logInfo('开始验证图形验证码', {
      token: captchaData.token,
      code: inputCode.value
    })
    
    const response = await captchaApi.verifyGraphicCaptcha({
      token: captchaData.token,
      code: inputCode.value
    })
    
    if (response.success) {
      // 验证成功
      isVerified.value = true
      logInfo('图形验证码验证成功', {
        verifyToken: response.verifyToken
      })
      
      // 自动验证成功时显示更简洁的提示
      ElMessage.success('验证码验证成功')
      emit('success', response.verifyToken || '')
    } else {
      // 验证失败
      hasError.value = true
      errorMessage.value = response.message || '验证码错误，请重新输入'
      remainingRetries.value = response.remainingRetries
      
      logWarn('图形验证码验证失败', {
        message: response.message,
        remainingRetries: response.remainingRetries
      })
      
      emit('error', errorMessage.value)
      
      // 验证失败时清空输入框并聚焦
      inputCode.value = ''
      
      // 如果没有剩余重试次数，自动刷新验证码
      if (response.remainingRetries === 0) {
        setTimeout(() => {
          refreshCaptcha()
        }, 1500)
      }
    }
  } catch (error) {
    logError('验证验证码失败', error)
    hasError.value = true
    errorMessage.value = '网络错误，请重试'
    inputCode.value = ''
    emit('error', errorMessage.value)
  } finally {
    isVerifying.value = false
  }
}

// 暴露方法给父组件
defineExpose({
  generateCaptcha,
  refreshCaptcha,
  resetState,
  isVerified: computed(() => isVerified.value),
  hasError: computed(() => hasError.value)
})

// 组件挂载时生成验证码
onMounted(() => {
  logInfo('图形验证码组件已挂载')
  generateCaptcha()
})
</script>

<style scoped>
.graphic-captcha-container {
  width: 100%;
  max-width: 320px;
  margin: 0 auto;
}

.captcha-image-container {
  position: relative;
  width: 100%;
  height: 120px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s ease;
}

.captcha-image-container:hover {
  border-color: #409eff;
}

.loading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.loading-icon {
  font-size: 24px;
  margin-bottom: 8px;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.captcha-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

.empty-captcha {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 14px;
}

.empty-captcha .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.captcha-input-container {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.captcha-input-container .el-input {
  flex: 1;
}

.captcha-input-container .el-input.success :deep(.el-input__inner) {
  border-color: #67c23a;
  background-color: #f0f9ff;
}

.captcha-input-container .el-input.error :deep(.el-input__inner) {
  border-color: #f56c6c;
  background-color: #fef0f0;
}

.success-icon {
  color: #67c23a;
}

.error-icon {
  color: #f56c6c;
}

.refresh-btn {
  padding: 8px;
  min-width: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.refresh-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.error-message {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #f56c6c;
  font-size: 12px;
  margin-bottom: 12px;
  padding: 8px 12px;
  background-color: #fef0f0;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
}

.retry-info {
  margin-left: auto;
  font-weight: 500;
}

.auto-verify-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #409eff;
  font-size: 14px;
  padding: 12px;
  background-color: #ecf5ff;
  border: 1px solid #b3d8ff;
  border-radius: 4px;
  margin-top: 8px;
}

.auto-verify-hint .loading-icon {
  font-size: 16px;
  animation: rotate 1s linear infinite;
}
</style>