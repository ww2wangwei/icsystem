<template>
  <el-dialog
    v-model="visible"
    title="账号设置"
    width="600px"
    :before-close="handleClose"
    class="account-settings-dialog"
  >
    <div class="settings-content">
      <!-- 密码修改区域 -->
      <div class="dialog-section">
        <h3 class="section-title">
          <el-icon><Lock /></el-icon>
          密码管理
        </h3>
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
            <div class="password-tips">
              <p>密码要求：</p>
              <ul>
                <li>长度至少8位</li>
                <li>包含大小写字母、数字</li>
                <li>可包含特殊字符 !@#$%^&*</li>
              </ul>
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
            <el-button type="primary" @click="handlePasswordChange" :loading="passwordChanging">
              修改密码
            </el-button>
            <el-button @click="resetPasswordForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 登录历史区域 -->
      <div class="dialog-section">
        <h3 class="section-title">
          <el-icon><Clock /></el-icon>
          登录历史
        </h3>
        <div class="login-history">
          <el-table :data="loginHistory" style="width: 100%" max-height="200">
            <el-table-column prop="loginTime" label="登录时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.loginTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="ipAddress" label="IP地址" width="120" />
            <el-table-column prop="location" label="登录地点" />
            <el-table-column prop="device" label="设备信息" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
                  {{ row.status === 'success' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="history-actions">
            <el-button size="small" @click="loadLoginHistory">刷新记录</el-button>
            <el-button size="small" type="danger" @click="clearLoginHistory">清空历史</el-button>
          </div>
        </div>
      </div>

      <!-- 账号操作区域 -->
      <div class="dialog-section danger-section">
        <h3 class="section-title danger-title">
          <el-icon><Warning /></el-icon>
          危险操作
        </h3>
        <div class="danger-actions">
          <div class="danger-item">
            <div class="danger-info">
              <h4>注销账号</h4>
              <p>永久删除账号及所有相关数据，此操作不可恢复</p>
            </div>
            <el-button type="danger" plain @click="handleAccountDeactivation">
              注销账号
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 对话框底部操作 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Lock, Clock, Warning } from '@element-plus/icons-vue'
import { accountApi } from '../api/modules/account'

// Props 定义
interface Props {
  modelValue: boolean
}

const props = defineProps<Props>()

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  close: []
}>()

// 响应式数据
const passwordFormRef = ref<FormInstance>()
const passwordChanging = ref(false)

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 密码表单数据
const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const passwordRules: FormRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少8位', trigger: 'blur' },
    {
      pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d!@#$%^&*]{8,}$/,
      message: '密码必须包含大小写字母和数字',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 登录历史数据
const loginHistory = ref([
  {
    loginTime: '2024-01-15 14:30:25',
    ipAddress: '192.168.1.100',
    location: '北京市',
    device: 'Chrome 120.0 / Windows 10',
    status: 'success'
  },
  {
    loginTime: '2024-01-14 09:15:10',
    ipAddress: '192.168.1.100',
    location: '北京市',
    device: 'Chrome 120.0 / Windows 10',
    status: 'success'
  },
  {
    loginTime: '2024-01-13 16:45:33',
    ipAddress: '10.0.0.50',
    location: '上海市',
    device: 'Safari 17.0 / macOS',
    status: 'failed'
  }
])

// 方法定义
const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

const handlePasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    passwordChanging.value = true
    
    // 调用API修改密码
    await accountApi.changePassword({
      currentPassword: passwordForm.value.currentPassword,
      newPassword: passwordForm.value.newPassword
    })
    
    ElMessage.success('密码修改成功，请重新登录')
    resetPasswordForm()
    
    // 可以选择自动退出登录
    setTimeout(() => {
      // 触发退出登录逻辑
      window.location.reload()
    }, 2000)
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error('密码修改失败，请检查当前密码是否正确')
  } finally {
    passwordChanging.value = false
  }
}

const resetPasswordForm = () => {
  passwordForm.value = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  passwordFormRef.value?.clearValidate()
}

const loadLoginHistory = async () => {
  try {
    const response = await accountApi.getLoginHistory()
    loginHistory.value = response.data
    // 移除成功提示信息，静默刷新
  } catch (error) {
    console.error('获取登录历史失败:', error)
    ElMessage.error('获取登录历史失败')
  }
}

const clearLoginHistory = () => {
  ElMessageBox.confirm('确定要清空登录历史记录吗？', '确认清空', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await accountApi.clearLoginHistory()
      loginHistory.value = []
      ElMessage.success('登录历史已清空')
    } catch (error) {
      console.error('清空登录历史失败:', error)
      ElMessage.error('清空失败，请稍后重试')
    }
  })
}

const handleAccountDeactivation = () => {
  ElMessageBox.prompt('请输入 "确认注销" 来确认此操作', '账号注销确认', {
    confirmButtonText: '确认注销',
    cancelButtonText: '取消',
    type: 'error',
    inputValidator: (value) => {
      return value === '确认注销' ? true : '请输入 "确认注销" 来确认'
    }
  }).then(async () => {
    try {
      await accountApi.deactivateAccount()
      ElMessage.success('账号注销成功')
      // 跳转到首页或登录页
      window.location.href = '/'
    } catch (error) {
      console.error('账号注销失败:', error)
      ElMessage.error('注销失败，请联系客服')
    }
  })
}

const handleClose = () => {
  emit('close')
}

// 组件挂载时加载数据
onMounted(() => {
  loadLoginHistory()
})
</script>

<style scoped>
.account-settings-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 24px;
    max-height: 70vh;
    overflow-y: auto;
  }
}

.settings-content {
  max-height: 60vh;
  overflow-y: auto;
}

.dialog-section {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
}

.dialog-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.danger-title {
  color: #f56c6c;
}

.password-form {
  max-width: 400px;
}

.password-tips {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.5;
}

.password-tips p {
  margin: 0 0 4px 0;
}

.password-tips ul {
  margin: 0;
  padding-left: 16px;
}

.password-tips li {
  margin-bottom: 2px;
}

.security-settings {
  space-y: 16px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-info h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
}

.setting-info p {
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.login-history {
  margin-top: 16px;
}

.history-actions {
  margin-top: 12px;
  text-align: right;
}

.history-actions .el-button {
  margin-left: 8px;
}

.danger-section {
  border: 1px solid #fde2e2;
  border-radius: 8px;
  padding: 20px;
  background-color: #fef2f2;
}

.danger-actions {
  margin-top: 16px;
}

.danger-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.danger-info h4 {
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
  margin: 0 0 4px 0;
}

.danger-info p {
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.dialog-footer {
  text-align: right;
}

:deep(.el-form-item__label) {
  font-weight: 600;
}

:deep(.el-table) {
  font-size: 12px;
}

:deep(.el-table .el-table__cell) {
  padding: 8px 0;
}
</style>