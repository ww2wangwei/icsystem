import request from '../request';

/**
 * 管理员个人资料API接口
 */
export const adminProfileApi = {
  /**
   * 获取管理员个人资料
   * @returns 个人资料数据
   */
  getProfile(): Promise<any> {
    return request.get('/admin/profile');
  },

  /**
   * 更新管理员个人资料
   * @param data 个人资料更新数据
   * @returns 更新结果
   */
  updateProfile(data: {
    realName: string;
    email: string;
    phone?: string;
    department?: string;
    position?: string;
    bio?: string;
  }): Promise<any> {
    return request.put('/admin/profile', data);
  },

  /**
   * 上传管理员头像
   * @param formData 包含头像文件的FormData
   * @returns 上传结果，包含新头像URL
   */
  uploadAvatar(formData: FormData): Promise<any> {
    return request.post('/admin/profile/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  /**
   * 获取管理员统计信息
   * @returns 统计数据
   */
  getStatistics(): Promise<any> {
    return request.get('/admin/profile/statistics');
  },

  /**
   * 获取账号设置
   * @returns 账号设置数据，包含安全、通知、偏好、隐私设置
   */
  getAccountSettings(): Promise<any> {
    return request.get('/admin/profile/account-settings');
  },

  /**
   * 更新安全设置
   * @param data 安全设置数据
   * @returns 更新结果
   */
  updateSecuritySettings(data: {
    twoFactorAuth: boolean;
    loginNotification: boolean;
    sessionTimeout: number;
    allowMultipleLogin: boolean;
    ipWhitelist: string[];
  }): Promise<any> {
    return request.put('/admin/profile/security-settings', data);
  },

  /**
   * 更新通知设置
   * @param data 通知设置数据
   * @returns 更新结果
   */
  updateNotificationSettings(data: {
    emailNotification: boolean;
    smsNotification: boolean;
    systemAlert: boolean;
    securityAlert: boolean;
    marketingEmail: boolean;
    weeklyReport: boolean;
  }): Promise<any> {
    return request.put('/admin/profile/notification-settings', data);
  },

  /**
   * 更新偏好设置
   * @param data 偏好设置数据
   * @returns 更新结果
   */
  updatePreferenceSettings(data: {
    language: string;
    timezone: string;
    dateFormat: string;
    theme: string;
    pageSize: number;
    autoSave: boolean;
  }): Promise<any> {
    return request.put('/admin/profile/preference-settings', data);
  },

  /**
   * 更新隐私设置
   * @param data 隐私设置数据
   * @returns 更新结果
   */
  updatePrivacySettings(data: {
    profileVisibility: string;
    activityTracking: boolean;
    dataSharing: boolean;
    analyticsOptOut: boolean;
    contactInfoVisible: boolean;
  }): Promise<any> {
    return request.put('/admin/profile/privacy-settings', data);
  },

  /**
   * 修改密码
   * @param data 密码修改数据
   * @returns 修改结果
   */
  changePassword(data: {
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
  }): Promise<any> {
    return request.post('/admin/profile/change-password', data);
  }
};

export default adminProfileApi;