<template>
  <div class="user-profile">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">个人资料</h2>
      <p class="page-description">管理您的个人信息</p>
    </div>

    <!-- 用户基本信息展示 -->
    <div class="user-info-section">
      <div class="user-info-card" v-if="authStore.isLoggedIn">
        <div class="user-avatar">
          <img 
            v-if="formData.avatarUrl" 
            :src="formData.avatarUrl" 
            alt="用户头像"
            class="avatar-img"
          />
          <div v-else class="avatar-placeholder">
            <i class="el-icon-user"></i>
          </div>
        </div>
        <div class="user-details">
          <h3>{{ formData.realName || formData.username || '用户' }}</h3>
          <p class="user-type">{{ userTypeLabel }}</p>
          <p class="user-status" :class="statusClass">{{ statusLabel }}</p>
          <p class="join-date">
            注册时间：{{ formatDate(userProfileStore.profile?.createTime) }}
          </p>
          <p class="last-login" v-if="userProfileStore.profile?.lastLoginTime">
            最后登录：{{ formatDate(userProfileStore.profile?.lastLoginTime) }}
          </p>
        </div>
      </div>
      <div class="user-info-card" v-else>
        <h3>未登录</h3>
        <p class="user-type">请先登录以查看个人资料</p>
        <el-button type="primary" @click="goToLogin">前往登录</el-button>
      </div>
    </div>

    <!-- 个人信息表单 -->
    <div class="profile-form-section" v-if="authStore.isLoggedIn">
      <el-form 
        ref="profileFormRef"
        :model="formData" 
        :rules="profileRules"
        label-width="120px"
        class="profile-form"
      >
        <div class="form-row">
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="formData.username" 
              placeholder="请输入用户名"
              :disabled="true"
            />
            <div class="form-tip">用户名不可修改</div>
          </el-form-item>
          
          <el-form-item label="真实姓名" prop="realName">
            <el-input 
              v-model="formData.realName" 
              placeholder="请输入真实姓名"
            />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="邮箱地址" prop="email">
            <el-input 
              v-model="formData.email" 
              placeholder="请输入邮箱地址"
              type="email"
            />
          </el-form-item>
          
          <el-form-item label="手机号码" prop="phone">
            <el-input 
              v-model="formData.phone" 
              placeholder="请输入手机号码"
            />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="用户类型" prop="userType">
            <el-input 
              v-model="formData.userType" 
              placeholder="用户类型"
              :disabled="true"
            />
            <div class="form-tip">用户类型不可修改</div>
          </el-form-item>
          
          <el-form-item label="头像" prop="avatarUrl">
            <div class="avatar-upload">
              <div class="current-avatar" v-if="formData.avatarUrl">
                <img :src="formData.avatarUrl" alt="当前头像" class="preview-avatar" />
              </div>
              <el-upload
                class="avatar-uploader"
                action="#"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
              >
                <el-button size="small" type="primary">
                  <el-icon><Upload /></el-icon>
                  上传头像
                </el-button>
              </el-upload>
            </div>
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button 
            type="primary" 
            @click="handleSubmit"
            :loading="submitting"
            size="large"
          >
            保存修改
          </el-button>
          <el-button 
            @click="handleReset"
            size="large"
          >
            重置
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useUserProfileStore } from '@/stores/userProfile'
import api from '@/api'
import { userProfileApi } from '@/api/modules/userProfile'

/**
 * 用户状态管理
 */
const authStore = useAuthStore()
const userProfileStore = useUserProfileStore()

/**
 * 表单引用
 */
const profileFormRef = ref<FormInstance>()

/**
 * 加载和提交状态
 */
const loading = ref(false)
const submitting = ref(false)

/**
 * 个人资料表单数据
 */
const formData = ref({
  id: '',
  username: '',
  email: '',
  phone: '',
  realName: '',
  userType: '' as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | '',
  avatarUrl: ''
})

/**
 * 用户类型显示标签
 */
/**
 * 计算属性：用户类型标签
 */
const userTypeLabel = computed(() => {
  const userType = formData.value.userType || userProfileStore.profile?.userType
  switch (userType) {
    case 'china_university':
      return '中方院校'
    case 'indonesia_university':
      return '印尼院校'
    case 'china_company':
      return '中资企业'
    case 'student':
      return '留学生'
    case 'admin':
      return '管理员'
    case 'super_admin':
      return '超级管理员'
    default:
      return '未知'
  }
})

/**
 * 表单验证规则
 */
const profileRules: FormRules = {
  username: [
    { required: true, message: '用户名不能为空', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  realName: [
    { min: 2, max: 20, message: '真实姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ]
}

/**
 * 获取用户资料
 */
const fetchUserProfile = async () => {
  console.log('fetchUserProfile 函数被调用') // 调试日志
  console.log('当前认证状态:', authStore.isLoggedIn) // 调试日志
  console.log('当前用户信息:', authStore.user) // 调试日志
  
  // 如果用户未登录，直接返回
  if (!authStore.isLoggedIn) {
    console.log('用户未登录，无法获取个人资料')
    return
  }
  
  console.log('用户已登录，开始获取个人资料') // 调试日志
  
  try {
    loading.value = true
    // 使用专门的用户资料接口
     const response = await userProfileApi.getCurrentProfile()
    
    console.log('API响应数据:', response) // 调试日志
    
    // 处理响应数据
    if (response && response.data) {
      const userData = response.data
      
      // 更新表单数据，映射所有字段
      formData.value = {
        id: userData.userId?.toString() || userData.id?.toString() || '',
        username: userData.username || '',
        realName: userData.realName || '',
        email: userData.email || '',
        phone: userData.phone || '',
        userType: (userData.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin') || '',
        avatarUrl: userData.avatarUrl || ''
      }
      
      console.log('表单数据已更新:', formData.value) // 调试日志
      
      // 更新用户资料store
      const userTypeValue = userData.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' | undefined
      if (userTypeValue && ['student', 'china_university', 'indonesia_university', 'china_company', 'admin', 'super_admin'].includes(userTypeValue)) {
        userProfileStore.setProfile({
          id: userData.id || userData.userId?.toString() || '',
          username: userData.username || '',
          realName: userData.realName || '',
          email: userData.email || '',
          phone: userData.phone || '',
          userType: userTypeValue,
          avatarUrl: userData.avatarUrl || '',
          status: userData.status || 1,
          createTime: userData.createTime || '',
          lastLoginTime: userData.lastLoginTime || ''
        })
      }
      
      // 同步更新authStore中的用户信息
      if (userData.userType && ['student', 'china_university', 'indonesia_university', 'china_company', 'admin', 'super_admin'].includes(userData.userType)) {
        authStore.updateUser({
          username: userData.username,
          realName: userData.realName,
          email: userData.email,
          phone: userData.phone,
          userType: userData.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin',
          avatar: userData.avatarUrl
        })
      }
      
      console.log('用户资料已更新:', formData.value)
    } else {
       console.error('获取用户资料失败：响应数据为空')
       ElMessage.error('获取用户资料失败')
     }
  } catch (error) {
    console.error('获取用户资料失败:', error)
    ElMessage.error('获取用户资料失败')
  } finally {
    loading.value = false
  }
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!profileFormRef.value) return
  
  try {
    // 表单验证
    await profileFormRef.value.validate()
    
    submitting.value = true
    
    // 准备更新数据 - 只提交可修改的字段
    const updateData = {
      realName: formData.value.realName,
      email: formData.value.email,
      phone: formData.value.phone,
      avatarUrl: formData.value.avatarUrl
    }
    
    console.log('提交数据:', updateData)
    
    // 调用更新接口
    const response = await userProfileApi.updateProfile(updateData)
    
    console.log('更新响应:', response)
    
    if (response && response.data) {
      const updatedData = response.data
      
      // 更新本地表单数据
      Object.assign(formData.value, {
        realName: updatedData.realName || '',
        email: updatedData.email || '',
        phone: updatedData.phone || '',
        avatarUrl: updatedData.avatarUrl || ''
      })
      
      // 更新用户资料store
      const userTypeForProfile = (updatedData.userType || formData.value.userType) as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin'
      if (userTypeForProfile && ['student', 'china_university', 'indonesia_university', 'china_company', 'admin', 'super_admin'].includes(userTypeForProfile)) {
        userProfileStore.setProfile({
          id: updatedData.id || updatedData.userId?.toString() || formData.value.id,
          username: updatedData.username || formData.value.username,
          realName: updatedData.realName || '',
          email: updatedData.email || '',
          phone: updatedData.phone || '',
          userType: userTypeForProfile,
          avatarUrl: updatedData.avatarUrl || '',
          status: updatedData.status || 1,
          createTime: updatedData.createTime || userProfileStore.profile?.createTime || '',
          lastLoginTime: updatedData.lastLoginTime || userProfileStore.profile?.lastLoginTime || ''
        })
      }
      
      // 同步更新authStore中的用户信息
      const userTypeValue = updatedData.userType || formData.value.userType
      if (userTypeValue && ['student', 'china_university', 'indonesia_university', 'china_company', 'admin', 'super_admin'].includes(userTypeValue)) {
        authStore.updateUser({
          username: updatedData.username || formData.value.username,
          realName: updatedData.realName,
          email: updatedData.email,
          phone: updatedData.phone,
          userType: userTypeValue as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin',
          avatar: updatedData.avatarUrl
        })
      }
      
      ElMessage.success('个人资料更新成功')
    } else {
      console.error('更新响应数据为空:', response)
      ElMessage.error('更新失败：响应数据异常')
    }
  } catch (error: any) {
    console.error('更新个人资料失败:', error)
    
    // 处理验证错误
    if (error.name === 'ValidationError') {
      ElMessage.error('请检查表单填写是否正确')
      return
    }
    
    // 处理API错误
    const errorMessage = error.response?.data?.message || error.message || '更新失败'
    ElMessage.error(errorMessage)
  } finally {
    submitting.value = false
  }
}

/**
 * 头像上传前的验证
 */
const beforeAvatarUpload = (file: File) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

/**
 * 处理头像上传
 */
const handleAvatarUpload = async (options: any) => {
  try {
    const response = await userProfileApi.uploadAvatar(options.file)
    if (response && response.data) {
      formData.value.avatarUrl = response.data.url
      ElMessage.success('头像上传成功')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

/**
 * 计算属性：用户状态标签
 */
const statusLabel = computed(() => {
  const status = userProfileStore.profile?.status
  return status === 1 ? '启用' : '禁用'
})

/**
 * 计算属性：状态样式类
 */
const statusClass = computed(() => {
  const status = userProfileStore.profile?.status
  return status === 1 ? 'status-active' : 'status-inactive'
})

/**
 * 重置表单
 */
const handleReset = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要重置表单吗？这将丢失所有未保存的修改。',
      '重置确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    // 重置表单验证状态
    profileFormRef.value?.clearValidate()
    
    // 重新获取用户资料数据
    await fetchUserProfile()
    
    ElMessage.success('表单已重置')
  } catch (error) {
    // 用户取消操作，不需要处理
  }
}

/**
 * 组件挂载时获取用户资料
 */
onMounted(() => {
  console.log('组件已挂载，准备获取用户资料') // 调试日志
  fetchUserProfile()
})

/**
 * 格式化日期
 */
const formatDate = (dateString?: string) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

/**
 * 跳转到登录页面
 */
const goToLogin = () => {
  // 这里可以根据实际路由配置进行跳转
  window.location.href = '/login'
}
</script>

<style scoped>
.user-profile {
  max-width: 1200px;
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

.profile-content {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 24px;
}

@media (max-width: 768px) {
  .profile-content {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}

/* 用户信息卡片 */
.user-info-section {
  margin-bottom: 24px;
}

.user-info-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  flex-shrink: 0;
}

.avatar-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #e5e7eb;
}

.avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #9ca3af;
  border: 3px solid #e5e7eb;
}

.user-details h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.user-type {
  margin: 0 0 4px 0;
  color: #3b82f6;
  font-weight: 500;
  font-size: 14px;
}

.user-status {
  margin: 0 0 8px 0;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  display: inline-block;
}

.status-active {
  background: #dcfce7;
  color: #166534;
}

.status-inactive {
  background: #fee2e2;
  color: #dc2626;
}

.join-date, .last-login {
  margin: 4px 0;
  color: #6b7280;
  font-size: 13px;
}

/* 表单区域 */
.profile-form-section {
  display: flex;
  flex-direction: column;
}

.profile-form-card {
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.profile-form {
  padding-top: 8px;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-avatar {
  flex-shrink: 0;
}

.preview-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}

.avatar-uploader .el-button {
  font-size: 12px;
}

.form-tip {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}

.form-actions {
  margin-top: 32px;
  display: flex;
  gap: 16px;
  justify-content: flex-start;
}

.form-actions .el-button {
  min-width: 120px;
}

.profile-form .el-form-item {
  margin-bottom: 20px;
}

.profile-form .el-form-item:last-child {
  margin-bottom: 0;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e5e7eb;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .profile-form {
    padding-top: 0;
  }
}
</style>