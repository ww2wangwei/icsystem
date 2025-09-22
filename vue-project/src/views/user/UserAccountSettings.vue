<template>
  <div class="account-settings">
    <div class="page-header">
      <h1 class="page-title">账号设置</h1>
      <p class="page-description">管理您的账号密码和联系方式</p>
    </div>

    <div class="settings-content">
      <el-tabs v-model="activeTab" class="settings-tabs">
        <!-- 密码修改 -->
        <el-tab-pane label="密码修改" name="password">
          <div class="tab-content">
            <el-card class="settings-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Lock /></el-icon>
                  <h3>修改密码</h3>
                </div>
              </template>

              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
                class="password-form"
              >
                <el-form-item label="当前密码" prop="currentPassword">
                  <el-input
                    v-model="passwordForm.currentPassword"
                    type="password"
                    placeholder="请输入当前密码"
                    show-password
                    autocomplete="current-password"
                  />
                </el-form-item>

                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                    autocomplete="new-password"
                  />
                  <div class="password-strength">
                    <div class="strength-bar">
                      <div 
                        class="strength-fill"
                        :class="passwordStrengthClass"
                        :style="{ width: passwordStrengthWidth }"
                      ></div>
                    </div>
                    <span class="strength-text">{{ passwordStrengthText }}</span>
                  </div>
                </el-form-item>

                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                    autocomplete="new-password"
                  />
                </el-form-item>

                <el-form-item>
                  <el-button 
                    type="primary" 
                    @click="handlePasswordSubmit"
                    :loading="passwordSubmitting"
                  >
                    <el-icon><Check /></el-icon>
                    {{ passwordSubmitting ? '修改中...' : '修改密码' }}
                  </el-button>
                  <el-button @click="resetPasswordForm">
                    <el-icon><Refresh /></el-icon>
                    重置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 联系方式 -->
        <el-tab-pane label="联系方式" name="contact">
          <div class="tab-content">
            <el-card class="settings-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Message /></el-icon>
                  <h3>联系方式管理</h3>
                </div>
              </template>

              <div class="contact-list">
                <!-- 邮箱设置 -->
                <div class="contact-item">
                  <div class="contact-info">
                    <div class="contact-icon">
                      <el-icon><Message /></el-icon>
                    </div>
                    <div class="contact-details">
                      <h4>邮箱地址</h4>
                      <p>{{ userStore.user?.email || '未设置' }}</p>
                    </div>
                  </div>
                  <div class="contact-actions">
                    <el-button 
                      type="primary" 
                      plain 
                      @click="showEmailDialog = true"
                    >
                      {{ userStore.user?.email ? '修改' : '绑定' }}
                    </el-button>
                  </div>
                </div>

                <!-- 手机号设置 -->
                <div class="contact-item">
                  <div class="contact-info">
                    <div class="contact-icon">
                      <el-icon><Phone /></el-icon>
                    </div>
                    <div class="contact-details">
                      <h4>手机号码</h4>
                      <p>{{ userStore.user?.phone || '未设置' }}</p>
                    </div>
                  </div>
                  <div class="contact-actions">
                    <el-button 
                      type="primary" 
                      plain 
                      @click="showPhoneDialog = true"
                    >
                      {{ userStore.user?.phone ? '修改' : '绑定' }}
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>


      </el-tabs>
    </div>

    <!-- 邮箱修改对话框 -->
    <el-dialog
      v-model="showEmailDialog"
      title="修改邮箱地址"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="emailFormRef"
        :model="emailForm"
        :rules="emailRules"
        label-width="80px"
      >
         <el-form-item label="新邮箱" prop="newEmail">
           <el-input
             v-model="emailForm.newEmail"
             placeholder="请输入新的邮箱地址"
             type="email"
           />
         </el-form-item>
         <el-form-item label="当前密码" prop="password">
           <el-input
             v-model="emailForm.password"
             type="password"
             placeholder="请输入当前密码进行验证"
             show-password
           />
         </el-form-item>
       </el-form>
      <template #footer>
        <el-button @click="showEmailDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleEmailSubmit"
          :loading="emailSubmitting"
        >
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 手机号修改对话框 -->
    <el-dialog
      v-model="showPhoneDialog"
      title="修改手机号码"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="phoneFormRef"
        :model="phoneForm"
        :rules="phoneRules"
        label-width="80px"
      >
         <el-form-item label="新手机号" prop="newPhone">
           <el-input
             v-model="phoneForm.newPhone"
             placeholder="请输入新的手机号码"
           />
         </el-form-item>
         <el-form-item label="当前密码" prop="password">
           <el-input
             v-model="phoneForm.password"
             type="password"
             placeholder="请输入当前密码进行验证"
             show-password
           />
         </el-form-item>
       </el-form>
      <template #footer>
        <el-button @click="showPhoneDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handlePhoneSubmit"
          :loading="phoneSubmitting"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { 
  Lock, Check, Refresh, Message, Phone
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useUserProfileStore } from '@/stores/userProfile'

/**
 * 用户状态管理
 */
const userStore = useAuthStore()

/**
 * 用户资料状态管理
 */
const userProfileStore = useUserProfileStore()

/**
 * 当前激活的标签页
 */
const activeTab = ref('password')

/**
 * 表单引用
 */
const passwordFormRef = ref<FormInstance>()
const emailFormRef = ref<FormInstance>()
const phoneFormRef = ref<FormInstance>()

/**
 * 提交状态
 */
const passwordSubmitting = ref(false)
const emailSubmitting = ref(false)
const phoneSubmitting = ref(false)

/**
 * 对话框显示状态
 */
const showEmailDialog = ref(false)
const showPhoneDialog = ref(false)

/**
 * 密码修改表单
 */
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 邮箱修改表单
 */
const emailForm = reactive({
  newEmail: '',
  password: ''
})

/**
 * 手机号修改表单
 */
const phoneForm = reactive({
  newPhone: '',
  password: ''
})

/**
 * 安全信息（已移除，使用userProfile store）
 */

/**
 * 密码强度计算
 */
const passwordStrength = computed(() => {
  const password = passwordForm.newPassword
  if (!password) return 0
  
  let strength = 0
  if (password.length >= 8) strength += 25
  if (/[a-z]/.test(password)) strength += 25
  if (/[A-Z]/.test(password)) strength += 25
  if (/[0-9]/.test(password)) strength += 25
  
  return strength
})

const passwordStrengthClass = computed(() => {
  const strength = passwordStrength.value
  if (strength < 25) return 'weak'
  if (strength < 50) return 'fair'
  if (strength < 75) return 'good'
  return 'strong'
})

const passwordStrengthWidth = computed(() => {
  return `${passwordStrength.value}%`
})

const passwordStrengthText = computed(() => {
  const strength = passwordStrength.value
  if (strength < 25) return '弱'
  if (strength < 50) return '一般'
  if (strength < 75) return '良好'
  return '强'
})

/**
 * 表单验证规则
 */
const passwordRules: FormRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const emailRules: FormRules = {
  newEmail: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ]
}

const phoneRules: FormRules = {
  newPhone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ]
}

/**
 * 修改密码
 */
const handlePasswordSubmit = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    await ElMessageBox.confirm(
      '确定要修改密码吗？修改后需要重新登录。',
      '确认修改',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const success = await userProfileStore.changePassword(
      passwordForm.currentPassword,
      passwordForm.newPassword
    )
    
    if (success) {
      ElMessage.success('密码修改成功，请重新登录')
      resetPasswordForm()
    } else {
      ElMessage.error('密码修改失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修改密码失败:', error)
      ElMessage.error('修改失败，请重试')
    }
  }
}

/**
 * 重置密码表单
 */
const resetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
  Object.assign(passwordForm, {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
}

/**
 * 修改邮箱
 */
const handleEmailSubmit = async () => {
  if (!emailFormRef.value) return
  
  try {
    await emailFormRef.value.validate()
    
    const success = await userProfileStore.updateEmail(
      emailForm.newEmail
    )
    
    if (success) {
      ElMessage.success('邮箱修改成功')
      showEmailDialog.value = false
      resetEmailForm()
      await userProfileStore.fetchProfile()
    } else {
      ElMessage.error('邮箱修改失败')
    }
  } catch (error) {
    console.error('修改邮箱失败:', error)
    ElMessage.error('修改失败，请重试')
  }
}

/**
 * 修改手机号
 */
const handlePhoneSubmit = async () => {
  if (!phoneFormRef.value) return
  
  try {
    await phoneFormRef.value.validate()
    
    const success = await userProfileStore.updatePhone(
      phoneForm.newPhone
    )
    
    if (success) {
      ElMessage.success('手机号修改成功')
      showPhoneDialog.value = false
      resetPhoneForm()
      await userProfileStore.fetchProfile()
    } else {
      ElMessage.error('手机号修改失败')
    }
  } catch (error) {
    console.error('修改手机号失败:', error)
    ElMessage.error('修改失败，请重试')
  }
}

/**
 * 重置邮箱表单
 */
const resetEmailForm = () => {
  emailFormRef.value?.resetFields()
  Object.assign(emailForm, {
    newEmail: '',
    password: ''
  })
}

/**
 * 重置手机号表单
 */
const resetPhoneForm = () => {
  phoneFormRef.value?.resetFields()
  Object.assign(phoneForm, {
    newPhone: '',
    password: ''
  })
}

/**
 * 格式化日期
 */
const formatDate = (dateString: string) => {
  if (!dateString) return '未知'
  
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/**
 * 组件挂载时初始化数据
 */
onMounted(async () => {
  // 获取用户资料
  if (!userProfileStore.profile) {
    await userProfileStore.fetchProfile()
  }
})
</script>

<style scoped>
.account-settings {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.page-description {
  color: #6b7280;
  margin: 0;
  font-size: 14px;
}

.settings-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.settings-tabs {
  padding: 0;
}

.settings-tabs :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 24px;
  border-bottom: 1px solid #e5e7eb;
}

.settings-tabs :deep(.el-tabs__content) {
  padding: 0;
}

.tab-content {
  padding: 24px;
}

.settings-card {
  box-shadow: none;
  border: none;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

/* 密码表单样式 */
.password-form .el-form-item {
  margin-bottom: 24px;
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: #e5e7eb;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak {
  background: #ef4444;
}

.strength-fill.fair {
  background: #f59e0b;
}

.strength-fill.good {
  background: #10b981;
}

.strength-fill.strong {
  background: #059669;
}

.strength-text {
  font-size: 12px;
  color: #6b7280;
  min-width: 24px;
}

/* 联系方式样式 */
.contact-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.contact-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #eff6ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2563eb;
}

.contact-details h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.contact-details p {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .tab-content {
    padding: 16px;
  }
  
  .contact-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .contact-actions {
    width: 100%;
  }
  
  .contact-actions .el-button {
    width: 100%;
  }
}
</style>