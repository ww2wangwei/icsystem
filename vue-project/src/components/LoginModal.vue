<template>
  <!-- Element Plus 登录/注册模态框 -->
  <el-dialog
    :model-value="isVisible"
    :title="activeTab === 'login' ? '用户登录' : '用户注册'"
    width="500px"
    :before-close="handleClose"
    @update:model-value="handleClose"
    center
  >
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" class="login-tabs">
      <el-tab-pane label="登录" name="login">
        <!-- 登录表单 -->
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          label-width="100px"
          @submit.prevent="handleLogin"
        >
          <el-form-item label="用户类型" prop="userType">
            <el-select
              v-model="loginForm.userType"
              placeholder="请选择用户类型"
              style="width: 100%"
            >
              <el-option label="留学生" value="student" />
              <el-option label="中方院校" value="china_university" />
              <el-option label="印尼院校" value="indonesia_university" />
              <el-option label="印尼中资企业" value="china_company" />
            </el-select>
          </el-form-item>

          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
          </el-form-item>

          <!-- 图形验证码 -->
          <el-form-item label="安全验证" prop="captcha">
            <GraphicCaptcha
              ref="graphicCaptchaRef"
              :disabled="isLoading"
              @success="handleCaptchaSuccess"
              @error="handleCaptchaError"
              @reset="handleCaptchaReset"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="isLoading"
              :disabled="!captchaVerified"
              @click="handleLogin"
              style="width: 100%"
            >
              {{ isLoading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="注册" name="register">
        <!-- 注册表单 -->
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          label-width="100px"
          @submit.prevent="handleRegister"
        >
          <el-form-item label="用户类型" prop="userType">
            <el-select
              v-model="registerForm.userType"
              placeholder="请选择用户类型"
              style="width: 100%"
            >
              <el-option label="留学生" value="student" />
              <el-option label="中方院校" value="china_university" />
              <el-option label="印尼院校" value="indonesia_university" />
              <el-option label="印尼中资企业" value="china_company" />
            </el-select>
          </el-form-item>

          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号"
              :prefix-icon="Phone"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱"
              :prefix-icon="Message"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="isLoading"
              @click="handleRegister"
              style="width: 100%"
            >
              {{ isLoading ? '注册中...' : '注册' }}
            </el-button>
          </el-form-item>

          <el-form-item>
            <el-text type="info" size="small">
              已有账号？
              <el-link type="primary" @click="activeTab = 'login'">去登录</el-link>
            </el-text>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch, nextTick } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Phone, Message } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import api from '@/api'
import GraphicCaptcha from './GraphicCaptcha.vue'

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
 * 认证状态管理
 */
const authStore = useAuthStore()

/**
 * 当前激活的标签页
 */
const activeTab = ref<'login' | 'register'>('login')

/**
 * 加载状态
 */
const isLoading = ref(false)

/**
 * 图形验证码相关
 */
const graphicCaptchaRef = ref()
const captchaVerified = ref(false)
const verifyToken = ref('')

/**
 * 表单引用
 */
const loginFormRef = ref<FormInstance>()
const registerFormRef = ref<FormInstance>()

/**
 * 登录表单数据
 */
const loginForm = reactive({
  userType: '' as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | '',
  username: '',
  password: '',
  rememberMe: false
})

/**
 * 注册表单数据
 */
const registerForm = reactive({
  userType: '' as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | '',
  username: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

/**
 * 登录表单验证规则
 */
const loginRules: FormRules = {
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名、手机号或邮箱', trigger: 'blur' },
    { min: 3, message: '用户名至少需要3个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少需要6个字符', trigger: 'blur' }
  ]
}

/**
 * 注册表单验证规则
 */
const registerRules: FormRules = {
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名至少需要3个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/, message: '用户名只能包含字母、数字、下划线和中文', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value || !/^1[3-9]\d{9}$/.test(value)) {
          callback()
          return
        }
        api.auth.checkPhoneExists(value)
          .then(response => {
            if (response.exists) {
              callback(new Error('手机号已被注册'))
            } else {
              callback()
            }
          })
          .catch(error => {
            console.error('检查手机号失败:', error)
            callback()
          })
      },
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
          callback()
          return
        }
        api.auth.checkEmailExists(value)
          .then(response => {
            if (response.exists) {
              callback(new Error('邮箱已被注册'))
            } else {
              callback()
            }
          })
          .catch(error => {
            console.error('检查邮箱失败:', error)
            callback()
          })
      },
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少需要8位', trigger: 'blur' },
    { 
      pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d!@#$%^&*]*$/, 
      message: '密码必须包含大小写字母和数字，可包含特殊字符!@#$%^&*', 
      trigger: 'blur' 
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

/**
 * 关闭模态框
 */
const handleClose = () => {
  emit('close')
  resetForms()
  activeTab.value = 'login'
}

/**
 * 重置表单数据
 */
const resetForms = () => {
  Object.assign(loginForm, {
    userType: '',
    username: '',
    password: '',
    rememberMe: false
  })
  
  // 重置图形验证码状态
  captchaVerified.value = false
  verifyToken.value = ''
  if (graphicCaptchaRef.value) {
    graphicCaptchaRef.value.resetState()
  }
  
  Object.assign(registerForm, {
    userType: '',
    username: '',
    phone: '',
    email: '',
    password: '',
    confirmPassword: ''
  })

  // 清除表单验证状态
  nextTick(() => {
    loginFormRef.value?.clearValidate()
    registerFormRef.value?.clearValidate()
  })
}

/**
 * 监听模态框显示状态变化
 */
watch(() => props.isVisible, (newValue) => {
  if (newValue) {
    nextTick(() => {
      activeTab.value = 'login'
    })
  }
}, { immediate: true })

/**
 * 处理登录提交
 */
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  // 检查图形验证码（如果启用）
  if (captchaVerified.value === false && verifyToken.value === '') {
    ElMessage.warning('请输入验证码完成安全验证')
    return
  }

  try {
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    isLoading.value = true

    // 使用auth store的login方法进行登录
    const loginSuccess = await authStore.login(
      loginForm.username.trim(),
      loginForm.password,
      loginForm.userType,
      loginForm.rememberMe
    )
    
    if (loginSuccess) {
      ElMessage.success('登录成功！')

      // 延迟关闭模态框
      setTimeout(() => {
        handleClose()
      }, 1500)
    } else {
      // 登录失败，重置验证码（错误提示由catch块统一处理）
      resetCaptcha()
    }

  } catch (error: unknown) {
    console.error('登录失败:', error)
    
    // 根据错误类型显示不同的错误信息
    let errorMessage = '登录失败，请稍后重试'
    
    if (error && typeof error === 'object' && 'response' in error && error.response && typeof error.response === 'object') {
      const response = error.response as { status: number; data?: { message?: string } }
      const status = response.status
      const message = response.data?.message || '未知错误'
      
      switch (status) {
        case 400:
          errorMessage = message || '请求参数错误，请检查输入信息'
          break
        case 401:
          errorMessage = message || '用户名、密码或用户类型不正确'
          break
        case 403:
          errorMessage = message || '账户已被禁用，请联系管理员'
          break
        case 423:
          errorMessage = message || '账户已被锁定，请联系管理员'
          break
        case 429:
          errorMessage = message || '登录尝试过于频繁，请稍后重试'
          break
        case 500:
          errorMessage = message || '服务器内部错误，请稍后重试'
          break
        default:
          errorMessage = message || '登录失败，请稍后重试'
      }
    } else if (error && typeof error === 'object' && 'code' in error && error.code === 'NETWORK_ERROR') {
      errorMessage = '网络连接失败，请检查网络设置'
    } else if (error && typeof error === 'object' && 'message' in error && typeof error.message === 'string') {
      errorMessage = error.message
    }
    
    // 只显示一次错误提示
    ElMessage.error(errorMessage)
    
    // 刷新验证码
    resetCaptcha()
  } finally {
    isLoading.value = false
  }
}

/**
 * 处理图形验证码验证成功
 */
const handleCaptchaSuccess = (token: string) => {
  captchaVerified.value = true
  verifyToken.value = token
}

/**
 * 处理图形验证码验证失败
 */
const handleCaptchaError = (message: string) => {
  captchaVerified.value = false
  verifyToken.value = ''
  console.warn('验证码验证失败:', message)
}

/**
 * 处理图形验证码重置
 */
const handleCaptchaReset = () => {
  captchaVerified.value = false
  verifyToken.value = ''
}

/**
 * 重置图形验证码
 */
const resetCaptcha = () => {
  captchaVerified.value = false
  verifyToken.value = ''
  if (graphicCaptchaRef.value) {
    // 先重置状态，再刷新验证码
    graphicCaptchaRef.value.resetState()
    graphicCaptchaRef.value.refreshCaptcha()
  }
}

/**
 * 监听模态框显示状态变化
 * 当模态框显示时，重新生成验证码
 */
watch(
  () => props.isVisible,
  (newValue) => {
    if (newValue) {
      // 模态框显示时，重新生成验证码
      nextTick(() => {
        if (graphicCaptchaRef.value) {
          graphicCaptchaRef.value.generateCaptcha()
        }
      })
    }
  }
)

/**
 * 处理注册提交
 */
const handleRegister = async () => {
  if (!registerFormRef.value) return

  try {
    const valid = await registerFormRef.value.validate()
    if (!valid) return

    isLoading.value = true

    // 调用注册API
    const userTypeMap: Record<'student' | 'china_university' | 'indonesia_university' | 'china_company', number> = {
      'china_university': 1,
      'indonesia_university': 2,
      'china_company': 3,
      'student': 4
    }

    const registerData = {
      username: registerForm.username.trim(),
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      nickname: registerForm.username.trim(),
      email: registerForm.email.trim(),
      phone: registerForm.phone.trim(),
      userType: registerForm.userType ? userTypeMap[registerForm.userType] : 4
    }

    try {
      // 调用注册API
      await api.auth.register(registerData)
      
      ElMessage.success('注册成功，即将自动登录...')

      // 注册成功后自动登录
      setTimeout(async () => {
        const loginSuccess = await authStore.login(
          registerForm.username.trim(),
          registerForm.password,
          registerForm.userType,
          false
        )

        if (loginSuccess) {
          handleClose()
        } else {
          ElMessage.warning('自动登录失败，请手动登录')
          activeTab.value = 'login'
        }
      }, 1500)
    } catch (error: unknown) {
      console.error('注册API调用失败:', error)
      
      // 根据后端返回的错误信息显示具体提示
      let errorMessage = '注册失败，请稍后重试'
      if (error && typeof error === 'object' && 'response' in error && 
          error.response && typeof error.response === 'object' && 'data' in error.response &&
          error.response.data && typeof error.response.data === 'object' && 'message' in error.response.data) {
        const backendMessage = (error.response.data as { message: string }).message
        if (backendMessage.includes('用户名已存在')) {
          errorMessage = '用户名已存在，请更换用户名'
        } else if (backendMessage.includes('邮箱已被注册')) {
          errorMessage = '邮箱已被注册，请更换邮箱或直接登录'
        } else if (backendMessage.includes('手机号已被注册')) {
          errorMessage = '手机号已被注册，请更换手机号或直接登录'
        } else if (backendMessage.includes('两次输入的密码不一致')) {
          errorMessage = '两次输入的密码不一致'
        } else {
          errorMessage = backendMessage
        }
      }
      
      ElMessage.error(errorMessage)
    }

  } catch (error) {
    console.error('注册错误:', error)
    ElMessage.error('注册失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.login-tabs {
  margin-top: 20px;
}

.login-tabs :deep(.el-tabs__header) {
  margin-bottom: 30px;
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
}

.login-tabs :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-tabs :deep(.el-form-item__label) {
  font-weight: 500;
}
</style>