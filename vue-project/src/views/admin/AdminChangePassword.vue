<template>
  <div class="admin-change-password">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">修改密码</h2>
      <p class="page-description">为了账户安全，请定期更换您的登录密码</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧修改密码表单 -->
      <el-col :span="16">
        <el-card class="password-form-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>密码修改</span>
            </div>
          </template>

          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="formRules"
            label-width="120px"
            class="password-form"
          >
            <el-form-item label="当前密码" prop="currentPassword">
              <el-input
                v-model="passwordForm.currentPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
                clearable
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
                clearable
                @input="checkPasswordStrength"
              />
              <!-- 密码强度指示器 -->
              <div class="password-strength" v-if="passwordForm.newPassword">
                <div class="strength-bar">
                  <div 
                    class="strength-fill" 
                    :class="passwordStrength.level"
                    :style="{ width: passwordStrength.percentage + '%' }"
                  ></div>
                </div>
                <span class="strength-text" :class="passwordStrength.level">
                  {{ passwordStrength.text }}
                </span>
              </div>
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
                clearable
              />
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                @click="submitForm"
                :loading="loading"
                size="large"
              >
                修改密码
              </el-button>
              <el-button @click="resetForm" size="large">
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧安全提示 -->
      <el-col :span="8">
        <el-card class="security-tips-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><InfoFilled /></el-icon>
              <span>安全提示</span>
            </div>
          </template>

          <div class="security-tips">
            <div class="tip-item">
              <el-icon class="tip-icon"><Lock /></el-icon>
              <div class="tip-content">
                <h4>密码要求</h4>
                <ul>
                  <li>长度至少8位字符</li>
                  <li>包含大小写字母</li>
                  <li>包含数字</li>
                  <li>包含特殊字符</li>
                </ul>
              </div>
            </div>

            <div class="tip-item">
              <el-icon class="tip-icon"><Key /></el-icon>
              <div class="tip-content">
                <h4>安全建议</h4>
                <ul>
                  <li>定期更换密码</li>
                  <li>不要使用常见密码</li>
                  <li>不要在多个网站使用相同密码</li>
                  <li>启用两步验证</li>
                </ul>
              </div>
            </div>

            <div class="tip-item">
              <el-icon class="tip-icon"><Warning /></el-icon>
              <div class="tip-content">
                <h4>注意事项</h4>
                <ul>
                  <li>修改密码后需要重新登录</li>
                  <li>其他设备会被强制下线</li>
                  <li>请妥善保管新密码</li>
                </ul>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 最近密码修改记录 -->
        <el-card class="password-history-card" shadow="hover" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <el-icon><Clock /></el-icon>
              <span>修改记录</span>
            </div>
          </template>

          <div class="password-history">
            <div 
              v-for="record in passwordHistory" 
              :key="record.id"
              class="history-item"
            >
              <div class="history-info">
                <div class="history-time">{{ formatDate(record.changeTime) }}</div>
                <div class="history-detail">
                  <span class="history-ip">{{ record.ip }}</span>
                  <span class="history-location">{{ record.location }}</span>
                </div>
              </div>
              <el-tag 
                :type="record.status === 'success' ? 'success' : 'danger'"
                size="small"
              >
                {{ record.status === 'success' ? '成功' : '失败' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { InfoFilled, Lock, Key, Warning, Clock } from '@element-plus/icons-vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { adminProfileApi } from '@/api/admin/profile'

/**
 * 组件状态
 */
const router = useRouter()
const adminAuthStore = useAdminAuthStore()
const passwordFormRef = ref<FormInstance>()
const loading = ref(false)

/**
 * 密码表单数据
 */
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 密码强度状态
 */
const passwordStrength = reactive({
  level: 'weak',
  percentage: 0,
  text: '弱'
})

/**
 * 密码修改历史记录
 */
const passwordHistory = ref([
  {
    id: 1,
    changeTime: '2024-01-10 15:30:25',
    ip: '192.168.1.100',
    location: '北京市',
    status: 'success'
  },
  {
    id: 2,
    changeTime: '2023-12-15 09:45:12',
    ip: '192.168.1.101',
    location: '上海市',
    status: 'success'
  },
  {
    id: 3,
    changeTime: '2023-11-20 14:20:33',
    ip: '192.168.1.102',
    location: '广州市',
    status: 'failed'
  }
])

/**
 * 表单验证规则
 */
const formRules: FormRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少8位', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (!value) {
          callback()
          return
        }
        
        const hasUpper = /[A-Z]/.test(value)
        const hasLower = /[a-z]/.test(value)
        const hasNumber = /\d/.test(value)
        const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(value)
        
        if (!hasUpper || !hasLower || !hasNumber || !hasSpecial) {
          callback(new Error('密码必须包含大小写字母、数字和特殊字符'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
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

/**
 * 检查密码强度
 */
const checkPasswordStrength = () => {
  const password = passwordForm.newPassword
  if (!password) {
    passwordStrength.level = 'weak'
    passwordStrength.percentage = 0
    passwordStrength.text = '弱'
    return
  }

  let score = 0
  
  // 长度检查
  if (password.length >= 8) score += 1
  if (password.length >= 12) score += 1
  
  // 字符类型检查
  if (/[a-z]/.test(password)) score += 1
  if (/[A-Z]/.test(password)) score += 1
  if (/\d/.test(password)) score += 1
  if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) score += 1
  
  // 复杂度检查
  if (password.length >= 16) score += 1
  if (/[!@#$%^&*(),.?":{}|<>].*[!@#$%^&*(),.?":{}|<>]/.test(password)) score += 1

  if (score <= 2) {
    passwordStrength.level = 'weak'
    passwordStrength.percentage = 25
    passwordStrength.text = '弱'
  } else if (score <= 4) {
    passwordStrength.level = 'medium'
    passwordStrength.percentage = 50
    passwordStrength.text = '中等'
  } else if (score <= 6) {
    passwordStrength.level = 'strong'
    passwordStrength.percentage = 75
    passwordStrength.text = '强'
  } else {
    passwordStrength.level = 'very-strong'
    passwordStrength.percentage = 100
    passwordStrength.text = '很强'
  }
}

/**
 * 提交表单
 */
const submitForm = async () => {
  if (!passwordFormRef.value) return

  try {
    const valid = await passwordFormRef.value.validate()
    if (!valid) return

    await ElMessageBox.confirm(
      '修改密码后，您需要重新登录，其他设备也会被强制下线。确定要继续吗？',
      '确认修改密码',
      {
        confirmButtonText: '确定修改',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }
    )

    loading.value = true
    
    const response = await adminProfileApi.changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    })

    if (response.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      
      // 清空表单
      resetForm()
      
      // 延迟后退出登录
      setTimeout(async () => {
        await adminAuthStore.logout()
        router.push('/admin/login')
      }, 2000)
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('修改密码失败:', error)
      ElMessage.error('密码修改失败')
    }
  } finally {
    loading.value = false
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
  
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  
  passwordStrength.level = 'weak'
  passwordStrength.percentage = 0
  passwordStrength.text = '弱'
}

/**
 * 格式化日期
 */
const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style scoped>
.admin-change-password {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.page-description {
  color: #909399;
  margin: 0;
}

.password-form-card {
  height: fit-content;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.password-form {
  padding: 20px 0;
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background-color: #f0f0f0;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak {
  background-color: #f56c6c;
}

.strength-fill.medium {
  background-color: #e6a23c;
}

.strength-fill.strong {
  background-color: #67c23a;
}

.strength-fill.very-strong {
  background-color: #409eff;
}

.strength-text {
  font-size: 12px;
  font-weight: 500;
  min-width: 30px;
}

.strength-text.weak {
  color: #f56c6c;
}

.strength-text.medium {
  color: #e6a23c;
}

.strength-text.strong {
  color: #67c23a;
}

.strength-text.very-strong {
  color: #409eff;
}

.security-tips-card,
.password-history-card {
  height: fit-content;
}

.security-tips {
  padding: 10px 0;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;
}

.tip-item:last-child {
  margin-bottom: 0;
}

.tip-icon {
  color: #409eff;
  font-size: 18px;
  margin-top: 2px;
  flex-shrink: 0;
}

.tip-content h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.tip-content ul {
  margin: 0;
  padding-left: 16px;
  color: #606266;
  font-size: 13px;
  line-height: 1.6;
}

.tip-content li {
  margin-bottom: 4px;
}

.password-history {
  padding: 10px 0;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.history-item:last-child {
  border-bottom: none;
}

.history-info {
  flex: 1;
}

.history-time {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.history-detail {
  font-size: 12px;
  color: #909399;
}

.history-ip {
  margin-right: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-change-password :deep(.el-col-16) {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .admin-change-password :deep(.el-col-8) {
    width: 100%;
  }
  
  .password-strength {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .strength-bar {
    width: 100%;
  }
}
</style>