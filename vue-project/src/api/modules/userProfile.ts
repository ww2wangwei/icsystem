import request from '../request'

export interface UserProfile {
  id: string
  username: string
  realName?: string
  email?: string
  phone?: string
  userType: 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin'
  avatarUrl?: string
  status: number // 修改为number类型，匹配后端返回的0/1
  createTime: string
  lastLoginTime?: string
  // 添加后端返回的字段
  userId?: number
  userTypeLabel?: string
  lastLoginIp?: string
}

export interface UpdateProfileRequest {
  realName?: string
  email?: string
  phone?: string
  avatarUrl?: string
}

export const userProfileApi = {
  // 获取当前用户资料 - 使用后端UserProfileController的接口
  getCurrentProfile(): Promise<{ data: UserProfile }> {
    return request.get('/user/profile')
  },

  // 更新用户资料
  updateProfile(data: UpdateProfileRequest): Promise<{ data: UserProfile }> {
    return request.put('/user/profile', data)
  },

  // 上传头像
  uploadAvatar(file: File): Promise<{ data: { url: string } }> {
    const formData = new FormData()
    formData.append('avatar', file)
    return request.post('/user/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 删除头像
  deleteAvatar(): Promise<{ message: string }> {
    return request.delete('/user/profile/avatar')
  }
}