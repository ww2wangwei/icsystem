<template>
  <div class="admin-profile">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">个人资料</h2>
      <p class="page-description">查看和编辑您的个人信息</p>
    </div>

    <!-- 个人资料卡片 -->
    <el-card class="profile-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <el-button 
            type="primary" 
            :icon="Edit" 
            @click="toggleEditMode"
            :loading="loading"
          >
            {{ isEditing ? '保存' : '编辑' }}
          </el-button>
        </div>
      </template>

      <div class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <el-avatar :size="120" :src="profileData.avatar" class="profile-avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="avatar-actions" v-if="isEditing">
            <el-upload
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="uploadAvatar"
              accept="image/*"
            >
              <el-button size="small" type="primary" :icon="Upload">
                更换头像
              </el-button>
            </el-upload>
          </div>
        </div>

        <!-- 信息表单 -->
        <div class="info-section">
          <el-form
            ref="profileFormRef"
            :model="profileData"
            :rules="formRules"
            label-width="100px"
            :disabled="!isEditing"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="profileData.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="profileData.realName" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileData.email" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileData.phone" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
      </div>
    </el-card>

    <!-- 账户信息卡片 -->
    <el-card class="account-info-card" shadow="hover">
      <template #header>
        <span>账户信息</span>
      </template>

      <div class="account-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">
            {{ profileData.id }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag type="primary">{{ profileData.role }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(profileData.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="最后登录">
            {{ formatDate(profileData.lastLoginTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="登录次数">
            {{ profileData.loginCount }} 次
          </el-descriptions-item>
          <el-descriptions-item label="账户状态">
            <el-tag :type="profileData.status === 'active' ? 'success' : 'danger'">
              {{ profileData.status === 'active' ? '正常' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Edit, User, Upload } from '@element-plus/icons-vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { adminProfileApi } from '@/api/admin/profile'

/**
 * 组件状态
 */
const adminAuthStore = useAdminAuthStore()
const profileFormRef = ref<FormInstance>()
const isEditing = ref(false)
const loading = ref(false)

/**
 * 个人资料数据
 */
const profileData = reactive({
  id: '',
  username: '',
  realName: '',
  email: '',
  phone: '',
  avatar: '',
  role: '',
  status: 'active',
  createdAt: '',
  lastLoginTime: '',
  loginCount: 0
})

/**
 * 表单验证规则
 */
const formRules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

/**
 * 加载个人资料数据
 */
const loadProfileData = async () => {
  console.log('开始加载个人资料数据...')
  
  // 检查token状态
  const localToken = localStorage.getItem('admin_token')
  console.log('当前adminAuthStore.adminToken:', adminAuthStore.adminToken)
  console.log('localStorage中的admin_token:', localToken)
  console.log('adminAuthStore.isAdminLoggedIn:', adminAuthStore.isAdminLoggedIn)
  
  if (!adminAuthStore.adminToken && !localToken) {
    console.error('未找到管理员token')
    ElMessage.error('未登录或登录已过期，请重新登录')
    return
  }
  
  try {
    loading.value = true
    console.log('调用API: /admin/profile')
    
    const response = await adminProfileApi.getProfile()
    console.log('API响应:', response)
    
    // 响应拦截器已经处理了响应格式，直接使用返回的数据
    if (response && typeof response === 'object') {
      // 更新个人资料数据
      Object.assign(profileData, {
        id: response.id || '',
        username: response.username || '',
        realName: response.realName || '',
        email: response.email || '',
        phone: response.phone || '',
        avatar: response.avatar || '',
        role: response.role || '',
        status: response.status || 'active',
        createdAt: response.createdAt || '',
        lastLoginTime: response.lastLoginTime || '',
        loginCount: response.loginCount || 0
      })
      console.log('成功获取个人资料数据:', profileData)
      ElMessage.success('个人资料加载成功')
    } else {
      throw new Error('API返回数据格式错误')
    }
  } catch (error: unknown) {
    console.error('加载个人资料失败:', error)
    
    // 详细错误分析
    if (error && typeof error === 'object' && 'response' in error) {
      const axiosError = error as { response: { status: number; data?: any; statusText?: string }; config?: { headers?: any } }
      console.error('HTTP错误状态:', axiosError.response?.status)
      console.error('错误响应数据:', axiosError.response?.data)
      console.error('请求头信息:', axiosError.config?.headers)
      
      if (axiosError.response?.status === 401) {
        console.error('认证失败 - 可能的原因:')
        console.error('1. Token无效或已过期')
        console.error('2. Token格式错误')
        console.error('3. 后端认证逻辑问题')
        ElMessage.error('认证失败，请重新登录')
        // 清除无效token
        adminAuthStore.logout()
      } else if (axiosError.response?.status === 404) {
        ElMessage.error('个人资料接口不存在')
      } else if (axiosError.response?.status === 500) {
        ElMessage.error('服务器内部错误')
      } else {
        ElMessage.error(`获取个人资料失败: ${axiosError.response?.data?.message || '未知错误'}`)
      }
    } else if (error && typeof error === 'object' && 'request' in error) {
      console.error('网络请求错误:', (error as any).request)
      ElMessage.error('网络连接失败，请检查网络设置')
    } else {
      console.error('其他错误:', (error as any).message)
      ElMessage.error(`获取个人资料失败: ${(error as any).message}`)
    }
  } finally {
    loading.value = false
  }
}

/**
 * 切换编辑模式
 */
const toggleEditMode = async () => {
  if (isEditing.value) {
    // 保存模式
    await saveProfile()
  } else {
    // 编辑模式
    isEditing.value = true
  }
}

/**
 * 保存个人资料
 */
const saveProfile = async () => {
  if (!profileFormRef.value) return

  try {
    const valid = await profileFormRef.value.validate()
    if (!valid) return

    loading.value = true
    const response = await adminProfileApi.updateProfile({
      realName: profileData.realName,
      email: profileData.email,
      phone: profileData.phone
    })

    if (response.code === 200) {
      ElMessage.success('个人资料更新成功')
      isEditing.value = false
      // 更新store中的用户信息
      if (adminAuthStore.adminUser) {
        adminAuthStore.adminUser.realName = profileData.realName
        adminAuthStore.adminUser.email = profileData.email
      }
    } else {
      ElMessage.error(response.message || '更新个人资料失败')
    }
  } catch (error) {
    console.error('更新个人资料失败:', error)
    ElMessage.error('更新个人资料失败')
  } finally {
    loading.value = false
  }
}

/**
 * 头像上传前验证
 */
const beforeAvatarUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

/**
 * 上传头像
 */
const uploadAvatar = async (options: any) => {
  try {
    const formData = new FormData()
    formData.append('avatar', options.file as File)

    const response = await adminProfileApi.uploadAvatar(formData)
    
    if (response.code === 200) {
      profileData.avatar = response.data.avatarUrl
      ElMessage.success('头像更新成功')
      
      // 更新store中的头像
      if (adminAuthStore.adminUser) {
        adminAuthStore.adminUser.avatar = response.data.avatarUrl
      }
    } else {
      ElMessage.error(response.message || '头像上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

/**
 * 格式化日期
 */
const formatDate = (dateString: string) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/**
 * 组件挂载时加载数据
 */
onMounted(async () => {
  console.log('AdminProfile组件挂载，开始初始化...')
  
  // 首先尝试从本地存储恢复管理员状态
  try {
    console.log('尝试从本地存储恢复管理员状态...')
    const restored = await adminAuthStore.restoreFromStorage()
    console.log('恢复结果:', restored)
    
    if (restored) {
      console.log('管理员状态恢复成功，开始加载个人资料')
      loadProfileData()
    } else {
      console.warn('管理员状态恢复失败，可能需要重新登录')
      ElMessage.warning('登录状态已过期，请重新登录')
      // 可以在这里跳转到登录页面
      // router.push('/admin/login')
    }
  } catch (error) {
    console.error('恢复管理员状态时出错:', error)
    ElMessage.error('初始化失败，请刷新页面重试')
  }
})
</script>

<style scoped>
.admin-profile {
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

.profile-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-content {
  display: flex;
  gap: 30px;
}

.avatar-section {
  flex-shrink: 0;
  text-align: center;
}

.profile-avatar {
  margin-bottom: 15px;
  border: 3px solid #f0f0f0;
}

.avatar-actions {
  margin-top: 10px;
}

.info-section {
  flex: 1;
}

.account-info-card {
  margin-top: 20px;
}

.account-info {
  padding: 10px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-content {
    flex-direction: column;
    align-items: center;
  }
  
  .info-section {
    width: 100%;
  }
}
</style>