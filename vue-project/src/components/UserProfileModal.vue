<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="800px"
    :before-close="handleClose"
    class="user-profile-dialog"
  >
    <!-- 详情模式 -->
    <div v-if="mode === 'view'" class="detail-view">
      <div class="profile-detail">
        <!-- 基本信息展示 -->
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">{{ data?.username || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ data?.realName || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱地址">{{ data?.email || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="手机号码">{{ data?.phone || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">
          <el-tag :type="getUserTypeTagType(data?.userType)">
            {{ getUserTypeText(data?.userType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag :type="data?.status === 1 ? 'success' : 'danger'">
            {{ data?.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatDate(data?.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="最后登录">{{ formatDate(data?.lastLoginTime) }}</el-descriptions-item>
        </el-descriptions>

        <!-- 头像展示 -->
        <el-divider content-position="left">头像信息</el-divider>
        <div class="avatar-display">
          <el-avatar :size="120" :src="data?.avatarUrl || ''">
            <el-icon><User /></el-icon>
          </el-avatar>
        </div>
      </div>

      <!-- 详情模式操作按钮 -->
      <div class="detail-actions">
        <el-button type="primary" @click="switchToEdit">编辑资料</el-button>
        <el-button @click="handleClose">关闭</el-button>
      </div>
    </div>

    <!-- 编辑模式 -->
    <div v-else class="edit-view">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="profile-form"
      >
        <!-- 基本信息编辑 -->
        <div class="dialog-section">
          <h3 class="section-title">基本信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户名">
                <el-input v-model="formData.username" disabled />
                <div class="form-tip">用户名不可修改</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="邮箱地址" prop="email">
                <el-input v-model="formData.email" type="email" placeholder="请输入邮箱地址" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号码" prop="phone">
                <el-input v-model="formData.phone" placeholder="请输入手机号码" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户类型">
                <el-input :value="getUserTypeText(formData.userType)" disabled />
                <div class="form-tip">用户类型不可修改</div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 头像上传 -->
        <div class="dialog-section">
          <h3 class="section-title">头像设置</h3>
          <el-form-item label="头像">
            <div class="avatar-upload-area">
              <div v-if="formData.avatarUrl" class="avatar-preview">
                <el-image
                  :src="formData.avatarUrl"
                  class="avatar-image"
                  fit="cover"
                />
                <div class="avatar-overlay">
                  <el-button type="text" @click="removeAvatar" class="remove-btn">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div v-else class="upload-placeholder" @click="triggerAvatarUpload">
                <el-icon><Plus /></el-icon>
                <div class="upload-text">上传头像</div>
              </div>
              <input
                ref="avatarInput"
                type="file"
                accept="image/*"
                style="display: none"
                @change="handleAvatarUpload"
              />
              <div class="upload-tips">
                <p>支持 JPG、PNG 格式，文件大小不超过 2MB</p>
                <p>建议尺寸：200x200 像素</p>
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 表单操作按钮 -->
        <div class="form-actions">
          <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </div>
      </el-form>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { User, Plus, Delete } from '@element-plus/icons-vue'
import { userProfileApi, type UserProfile } from '../api/modules/userProfile'

// Props 定义
interface Props {
  modelValue: boolean
  mode?: 'view' | 'edit'
  data: UserProfile | null
}

const props = withDefaults(defineProps<Props>(), {
  mode: 'view'
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'update:mode': [mode: 'view' | 'edit']
  saved: [data: UserProfile]
  close: []
}>()

// 响应式数据
const formRef = ref<FormInstance>()
const avatarInput = ref<HTMLInputElement>()
const saving = ref(false)

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const dialogTitle = computed(() => {
  return props.mode === 'view' ? '个人资料' : '编辑个人资料'
})

// 表单数据
const formData = ref({
  id: '',
  username: '',
  realName: '',
  email: '',
  phone: '',
  userType: '' as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | '',
  avatarUrl: '',
  status: 1 as number, // 修改为数字类型，1为启用，0为禁用
  createTime: '',
  lastLoginTime: ''
})

// 表单验证规则
const formRules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '真实姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 监听数据变化
watch(() => props.data, (newData) => {
  console.log('🔍 UserProfileModal: 接收到新数据', newData)
  if (newData) {
    console.log('✅ UserProfileModal: 更新表单数据')
    formData.value = { 
      id: newData.id || '',
      username: newData.username || '',
      realName: newData.realName || '',
      email: newData.email || '',
      phone: newData.phone || '',
      userType: (newData.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin') || '',
      avatarUrl: newData.avatarUrl || '',
      status: newData.status || 1,
      createTime: newData.createTime || '',
      lastLoginTime: newData.lastLoginTime || ''
    }
    console.log('📋 UserProfileModal: 表单数据已更新', formData.value)
  } else {
    console.log('⚠️ UserProfileModal: 没有数据，初始化空表单')
    // 如果没有数据，初始化为空对象
    formData.value = {
      id: '',
      username: '',
      realName: '',
      email: '',
      phone: '',
      userType: '' as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | '',
      avatarUrl: '',
      status: 1 as number, // 修改为数字类型，1为启用，0为禁用
      createTime: '',
      lastLoginTime: ''
    }
  }
}, { immediate: true, deep: true })

// 方法定义
const getUserTypeText = (userType: 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | string | undefined) => {
  if (!userType) return '未知'
  const typeMap: Record<string, string> = {
    'china_university': '中国高校',
    'indonesia_university': '印尼高校',
    'china_company': '中资企业',
    'student': '留学生'
  }
  return typeMap[userType] || userType
}

const getUserTypeTagType = (userType: 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | string | undefined) => {
  if (!userType) return 'info'
  const typeMap: Record<string, string> = {
    'china_university': 'success',
    'indonesia_university': 'warning',
    'china_company': 'info',
    'student': 'primary'
  }
  return typeMap[userType] || 'info'
}

const formatDate = (dateString: string | undefined) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleString('zh-CN')
}

const switchToEdit = () => {
  emit('update:mode', 'edit')
}

const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('请选择图片文件')
      return
    }
    
    // 验证文件大小（限制为2MB）
    if (file.size > 2 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过2MB')
      return
    }
    
    // 创建预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      formData.value.avatarUrl = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

const removeAvatar = () => {
  formData.value.avatarUrl = ''
}

const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    // 调用API保存数据
    const result = await userProfileApi.updateProfile(formData.value)
    
    console.log('API返回结果:', result) // 调试日志
    console.log('result.data:', result.data) // 调试日志
    
    ElMessage.success('个人资料保存成功')
    
    // 确保传递有效数据，如果API返回的data为空，则传递formData
    const dataToEmit = result.data || formData.value
    console.log('准备emit的数据:', dataToEmit) // 调试日志
    
    emit('saved', dataToEmit)
    emit('update:mode', 'view')
  } catch (error) {
    console.error('保存个人资料失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

const handleCancel = () => {
  ElMessageBox.confirm('确定要取消编辑吗？未保存的更改将丢失。', '确认取消', {
    confirmButtonText: '确定',
    cancelButtonText: '继续编辑',
    type: 'warning'
  }).then(() => {
    // 重置表单数据，确保数据安全
    if (props.data) {
      formData.value = { 
        ...props.data,
        avatarUrl: props.data.avatarUrl || '',
        username: props.data.username || '',
        realName: props.data.realName || '',
        email: props.data.email || '',
        phone: props.data.phone || '',
        userType: (props.data.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin') || '',
        status: props.data.status || 1,
        lastLoginTime: props.data.lastLoginTime || ''
      }
    }
    emit('update:mode', 'view')
  }).catch(() => {
    // 用户选择继续编辑，不做任何操作
  })
}

const handleClose = () => {
  if (props.mode === 'edit') {
    handleCancel()
  } else {
    emit('close')
  }
}
</script>

<style scoped>
.user-profile-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 24px;
  }
}

.detail-view,
.edit-view {
  max-height: 70vh;
  overflow-y: auto;
}

.dialog-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.avatar-display {
  text-align: center;
  padding: 20px 0;
}

.avatar-upload-area {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.avatar-preview {
  position: relative;
  display: inline-block;
  margin-bottom: 12px;
}

.avatar-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 8px;
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.remove-btn {
  color: white;
  font-size: 20px;
}

.upload-placeholder {
  width: 120px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
  margin-bottom: 12px;
}

.upload-placeholder:hover {
  border-color: #409eff;
}

.upload-placeholder .el-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #8c939d;
}

.upload-tips {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.upload-tips p {
  margin: 0;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.detail-actions,
.form-actions {
  margin-top: 24px;
  text-align: right;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.detail-actions .el-button,
.form-actions .el-button {
  margin-left: 10px;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
}

:deep(.el-divider__text) {
  font-weight: 600;
  color: #303133;
}
</style>