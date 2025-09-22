import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { request } from '@/api'

/**
 * 用户资料接口定义
 */
export interface UserProfile {
  id: string
  username: string
  email?: string
  phone?: string
  realName?: string
  gender?: 'male' | 'female' | 'other'
  birthDate?: string
  nationality?: string
  bio?: string
  avatar?: string
  avatarUrl?: string
  userType: 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin'
  status?: number
  createTime?: string
  lastLoginTime?: string
  lastLoginIp?: string
  userId?: number
  userTypeLabel?: string
}

/**
 * 用户资料状态管理Store
 * 管理用户个人资料和相关操作
 */
export const useUserProfileStore = defineStore('userProfile', () => {
  /**
   * 用户资料信息
   */
  const profile = ref<UserProfile | null>(null)
  
  /**
   * 加载状态
   */
  const loading = ref(false)
  
  /**
   * 计算属性：用户类型标签
   */
  const userTypeLabel = computed(() => {
    if (!profile.value) return '未知类型'
    
    const typeMap: Record<'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin', string> = {
      student: '留学生',
      china_university: '中方院校',
      indonesia_university: '印尼院校',
      china_company: '印尼中资企业',
      admin: '管理员',
      super_admin: '超级管理员'
    }
    
    return typeMap[profile.value.userType] || '未知类型'
  })
  
  /**
   * 计算属性：用户头像URL
   */
  const avatarUrl = computed(() => {
    if (profile.value?.avatar) {
      return profile.value.avatar
    }
    
    // 默认头像，根据用户类型返回不同颜色
    const colorMap: Record<'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin', string> = {
      student: '#3b82f6',
      china_university: '#ef4444',
      indonesia_university: '#10b981',
      china_company: '#8b5cf6',
      admin: '#f59e0b',
      super_admin: '#dc2626'
    }
    
    const color = profile.value ? colorMap[profile.value.userType] : '#6b7280'
    const initial = profile.value?.username.charAt(0).toUpperCase() || 'U'
    
    return `data:image/svg+xml,${encodeURIComponent(`
      <svg xmlns="http://www.w3.org/2000/svg" width="120" height="120" viewBox="0 0 120 120">
        <circle cx="60" cy="60" r="60" fill="${color}"/>
        <text x="60" y="75" text-anchor="middle" fill="white" font-size="36" font-weight="bold">${initial}</text>
      </svg>
    `)}`
  })
  
  /**
   * 计算属性：是否已完善资料
   */
  const isProfileComplete = computed(() => {
    if (!profile.value) return false
    
    const requiredFields = ['email', 'realName']
    return requiredFields.every(field => profile.value![field as keyof UserProfile])
  })
  
  /**
   * 获取用户资料
   */
  const fetchProfile = async (): Promise<boolean> => {
    try {
      loading.value = true
      const response = await request.get('/auth/info') as any
      
      if (response.code === 200) {
        profile.value = response.data
        return true
      } else {
        console.error('获取用户资料失败:', response.message)
        return false
      }
    } catch (error) {
      console.error('获取用户资料失败:', error)
      return false
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 更新用户资料
   */
  const updateProfile = async (profileData: Partial<UserProfile>): Promise<boolean> => {
    try {
      loading.value = true
      const response = await request.put('/user/profile', profileData) as any
      
      if (response.code === 200) {
        // 更新本地状态
        if (profile.value) {
          Object.assign(profile.value, profileData)
        }
        return true
      } else {
        console.error('更新用户资料失败:', response.message)
        return false
      }
    } catch (error) {
      console.error('更新用户资料失败:', error)
      return false
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 上传头像
   */
  const uploadAvatar = async (file: File): Promise<string | null> => {
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      const response = await request.post('/user/profile/avatar', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }) as any
      
      if (response.data.success) {
        const avatarUrl = response.data.data.url
        
        // 更新本地状态
        if (profile.value) {
          profile.value.avatar = avatarUrl
        }
        
        return avatarUrl
      } else {
        console.error('头像上传失败:', response.data.message)
        return null
      }
    } catch (error) {
      console.error('头像上传失败:', error)
      return null
    }
  }
  
  /**
   * 修改密码
   */
  const changePassword = async (currentPassword: string, newPassword: string): Promise<boolean> => {
    try {
      const response = await request.put('/user/profile/password', {
        currentPassword,
        newPassword
      }) as any
      
      if (response.data.success) {
        return true
      } else {
        console.error('密码修改失败:', response.data.message)
        return false
      }
    } catch (error) {
      console.error('密码修改失败:', error)
      return false
    }
  }
  
  /**
   * 更新邮箱
   */
  const updateEmail = async (email: string): Promise<boolean> => {
    try {
      const response = await request.put('/user/profile/email', { email }) as any
      
      if (response.data.success) {
        // 更新本地状态
        if (profile.value) {
          profile.value.email = email
        }
        return true
      } else {
        console.error('邮箱更新失败:', response.data.message)
        return false
      }
    } catch (error) {
      console.error('邮箱更新失败:', error)
      return false
    }
  }
  
  /**
   * 更新手机号
   */
  const updatePhone = async (phone: string): Promise<boolean> => {
    try {
      const response = await request.put('/user/profile/phone', { phone }) as any
      
      if (response.data.success) {
        // 更新本地状态
        if (profile.value) {
          profile.value.phone = phone
        }
        return true
      } else {
        console.error('手机号更新失败:', response.data.message)
        return false
      }
    } catch (error) {
      console.error('手机号更新失败:', error)
      return false
    }
  }
  
  /**
   * 设置用户资料
   */
  const setProfile = (profileData: UserProfile) => {
    profile.value = profileData
  }

  /**
   * 清空状态
   */
  const clearProfile = () => {
    profile.value = null
    loading.value = false
  }

  /**
   * 初始化用户资料数据
   */
  const initProfile = async (): Promise<boolean> => {
    return await fetchProfile()
  }
  
  return {
    // 状态
    profile,
    loading,
    
    // 计算属性
    userTypeLabel,
    avatarUrl,
    isProfileComplete,
    
    // 方法
    fetchProfile,
    updateProfile,
    uploadAvatar,
    changePassword,
    updateEmail,
    updatePhone,
    setProfile,
    clearProfile,
    initProfile
  }
})