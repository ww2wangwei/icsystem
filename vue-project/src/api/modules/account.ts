import request from '../request'

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
}

export interface LoginHistoryItem {
  id: string
  loginTime: string
  ipAddress: string
  location: string
  device: string
  status: 'success' | 'failed'
}

export const accountApi = {
  // 修改密码
  changePassword(data: ChangePasswordRequest): Promise<{ message: string }> {
    return request.put('/user/password', {
      oldPassword: data.currentPassword,
      newPassword: data.newPassword,
      confirmPassword: data.newPassword
    })
  },

  // 获取登录历史 (暂时返回模拟数据)
  getLoginHistory(page = 1, size = 10): Promise<{ data: LoginHistoryItem[] }> {
    // 暂时返回模拟数据，等待后端实现
    return Promise.resolve({
      data: [
        {
          id: '1',
          loginTime: new Date().toISOString(),
          ipAddress: '192.168.1.100',
          location: '北京市',
          device: 'Chrome 浏览器',
          status: 'success' as const
        }
      ]
    })
  },

  // 清空登录历史 (暂未实现)
  clearLoginHistory(): Promise<{ message: string }> {
    return Promise.resolve({ message: '功能暂未实现' })
  },

  // 注销账号 (暂未实现)
  deactivateAccount(): Promise<{ message: string }> {
    return Promise.resolve({ message: '功能暂未实现' })
  },

}