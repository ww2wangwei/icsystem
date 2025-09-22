import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'
import type { UserInfo } from '@/types/auth'

/**
 * 用户类型定义
 */
type UserType = 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin'

/**
 * 用户信息接口定义
 */
export interface User {
  id: string
  username: string
  userType: 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin'
  email: string
  phone?: string
  avatar?: string
  realName?: string
  status?: number  // 添加用户状态字段：0-未审核，1-已审核
}

/**
 * 认证状态管理Store
 * 管理用户登录状态、用户信息和相关操作
 */
export const useAuthStore = defineStore('auth', () => {
  /**
   * 当前登录用户信息
   */
  const user = ref<User | null>(null)
  
  /**
   * 登录状态token
   */
  const token = ref<string | null>(null)
  
  /**
   * 计算属性：是否已登录
   */
  const isLoggedIn = computed(() => {
    return user.value !== null && token.value !== null
  })
  
  /**
   * 计算属性：用户类型显示名称
   */
  const userTypeLabel = computed(() => {
    if (!user.value) return ''
    
    const typeMap = {
      student: '留学生',
      china_university: '中方院校',
      indonesia_university: '印尼院校',
      china_company: '印尼中资企业',
      admin: '管理员',
      super_admin: '超级管理员'
    }
    
    return typeMap[user.value.userType] || '未知类型'
  })
  
  /**
   * 计算属性：用户是否已通过审核
   */
  const isUserApproved = computed(() => {
    return user.value?.status === 1
  })
  
  /**
   * 计算属性：用户头像URL
   */
  const userAvatar = computed(() => {
    if (user.value?.avatar) {
      return user.value.avatar
    }
    
    // 默认头像，根据用户类型返回不同颜色
    const colorMap = {
      student: 'bg-blue-500',
      china_university: 'bg-red-500',
      indonesia_university: 'bg-green-500',
      china_company: 'bg-purple-500',
      admin: 'bg-orange-500',
      super_admin: 'bg-gray-800'
    }
    
    const bgColor = user.value ? colorMap[user.value.userType] : 'bg-gray-500'
    const initial = user.value?.username.charAt(0).toUpperCase() || 'U'
    
    return `data:image/svg+xml,${encodeURIComponent(`
      <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
        <circle cx="20" cy="20" r="20" class="${bgColor}" fill="currentColor"/>
        <text x="20" y="26" text-anchor="middle" fill="white" font-size="16" font-weight="bold">${initial}</text>
      </svg>
    `)}`
  })
  
  /**
   * 用户登录
   * @param username 用户名
   * @param password 密码
   * @param userType 用户类型
   * @param remember 是否记住登录状态
   * @returns 登录结果Promise
   */
  const login = async (username: string, password: string, userType: string, remember: boolean = false): Promise<boolean> => {
    try {
      const response = await api.auth.login({ username, password, userType, remember });
      
      // 保存用户信息和token（根据后端实际返回的数据结构）
      // 添加null检查确保数据安全
      if (response.userId == null || !response.username) {
        throw new Error('登录响应数据不完整');
      }
      
      // 根据后端返回的userType映射到前端类型
      let mappedUserType: UserType = 'student'; // 默认值
      switch (response.userType) {
        case 0:
          mappedUserType = response.isAdmin === 1 ? 'super_admin' : 'admin';
          break;
        case 1:
          mappedUserType = 'china_university';
          break;
        case 2:
          mappedUserType = 'indonesia_university';
          break;
        case 3:
          mappedUserType = 'china_company';
          break;
        case 4:
          mappedUserType = 'student';
          break;
        default:
          mappedUserType = 'student';
      }
      
      user.value = {
        id: response.userId.toString(),
        username: response.username,
        userType: mappedUserType,
        email: '', // 后端登录响应中没有email，需要单独获取
        phone: '', // 后端登录响应中没有phone，需要单独获取
        avatar: response.avatar || '',
        status: response.status // 添加status字段
      };
      
      token.value = response.token;
      
      // 如果选择记住登录状态，保存到本地存储
      if (remember) {
        localStorage.setItem('auth_user', JSON.stringify(user.value));
        localStorage.setItem('auth_token', token.value);
      }
      
      return true;
    } catch (error) {
      console.error('登录失败:', error);
      return false;
    }
  }
  
  /**
   * 用户登出
   * @returns 登出结果Promise
   */
  const logout = async (): Promise<boolean> => {
    try {
      // 调用登出API
      if (token.value) {
        await api.auth.logout();
      }
      
      // 清除状态
      user.value = null;
      token.value = null;
      
      // 清除本地存储
      localStorage.removeItem('auth_user');
      localStorage.removeItem('auth_token');
      
      return true;
    } catch (error) {
      console.error('登出失败:', error);
      
      // 即使API调用失败，也清除本地状态
      user.value = null;
      token.value = null;
      localStorage.removeItem('auth_user');
      localStorage.removeItem('auth_token');
      
      return false;
    }
  }
  
  /**
   * 更新用户信息
   * @param updates 要更新的用户信息
   * @returns 更新结果Promise
   */
  const updateUser = async (updates: Partial<User>): Promise<boolean> => {
    try {
      if (user.value) {
        // 调用API更新用户信息
        await api.auth.updateUserInfo(updates);
        
        // 更新本地状态
        user.value = { ...user.value, ...updates };
        
        // 更新本地存储
        localStorage.setItem('auth_user', JSON.stringify(user.value));
        
        return true;
      }
      return false;
    } catch (error) {
      console.error('更新用户信息失败:', error);
      return false;
    }
  }
  
  /**
   * 从本地存储恢复登录状态并验证token
   * @returns 恢复结果Promise
   */
  const restoreAuth = async (): Promise<boolean> => {
    try {
      const savedUser = localStorage.getItem('auth_user');
      const savedToken = localStorage.getItem('auth_token');
      
      if (savedUser && savedToken) {
        // 先恢复本地状态
        user.value = JSON.parse(savedUser);
        token.value = savedToken;
        
        // 验证token是否有效
        if (await isTokenValid()) {
          try {
            // 从服务器获取最新用户信息
            const userInfo = await api.auth.getUserInfo();
            
            // 更新用户信息
            user.value = {
              id: userInfo.id,
              username: userInfo.username,
              userType: userInfo.roles.includes('ROLE_STUDENT') ? 'student' : 
                       userInfo.roles.includes('ROLE_CHINA_UNIVERSITY') ? 'china_university' :
                       userInfo.roles.includes('ROLE_INDONESIA_UNIVERSITY') ? 'indonesia_university' :
                       userInfo.roles.includes('ROLE_CHINA_COMPANY') ? 'china_company' : 'student',
              email: userInfo.email,
              phone: userInfo.phone,
              avatar: userInfo.avatar,
              status: userInfo.status
            };
            
            // 更新本地存储
            localStorage.setItem('auth_user', JSON.stringify(user.value));
            
            return true;
          } catch (error) {
            // API调用失败，可能是token已过期
            console.error('获取用户信息失败:', error);
            logout();
            return false;
          }
        } else {
          // token无效，清除登录状态
          logout();
          return false;
        }
      }
    } catch (error) {
      console.error('恢复登录状态失败:', error);
      // 清除可能损坏的数据
      localStorage.removeItem('auth_user');
      localStorage.removeItem('auth_token');
    }
    
    return false;
  }
  
  /**
   * 检查用户是否有指定权限
   * @param permission 需要的权限
   * @returns 是否有权限
   */
  const hasPermission = (permission: string): boolean => {
    if (!isLoggedIn.value || !user.value) {
      return false;
    }
    
    // 根据用户类型映射到权限
    const typePermissionMap = {
      'student': ['view_courses', 'apply_program'],
      'china_university': ['manage_courses', 'view_students'],
      'indonesia_university': ['manage_courses', 'view_students'],
      'china_company': ['post_jobs', 'view_students'],
      'admin': ['manage_all', 'view_all', 'edit_all'],
      'super_admin': ['manage_all', 'view_all', 'edit_all', 'delete_all', 'system_manage']
    };
    
    // 获取用户类型对应的权限列表
    const userPermissions = typePermissionMap[user.value.userType] || [];
    
    return userPermissions.includes(permission);
  }
  
  /**
   * 检查用户是否有指定权限中的任意一个
   * @param permissions 权限列表
   * @returns 是否有权限
   */
  const hasAnyPermission = (permissions: string[]): boolean => {
    return permissions.some(permission => hasPermission(permission));
  }
  
  /**
   * 验证token是否有效
   * @returns 是否有效
   */
  const isTokenValid = async (): Promise<boolean> => {
    if (!token.value) return false;
    
    try {
      // 调用API验证token
      await api.auth.validateToken();
      return true;
    } catch (error) {
      console.error('Token验证失败:', error);
      return false;
    }
  }
  
  /**
   * 刷新token
   * @returns 是否成功刷新
   */
  const refreshToken = async (): Promise<boolean> => {
    try {
      const response = await api.auth.refreshToken();
      token.value = response.token;
      
      // 更新本地存储
      if (localStorage.getItem('auth_token')) {
        localStorage.setItem('auth_token', token.value);
      }
      
      return true;
    } catch (error) {
      console.error('刷新token失败:', error);
      return false;
    }
  }
  
  /**
   * 获取API请求头
   * @returns 包含认证信息的请求头
   */
  const getAuthHeaders = () => {
    return {
      'Authorization': token.value ? `Bearer ${token.value}` : '',
      'Content-Type': 'application/json'
    };
  }
  
  return {
    // 状态
    user,
    token,
    
    // 计算属性
    isLoggedIn,
    userTypeLabel,
    userAvatar,
    isUserApproved,
    
    // 方法
    login,
    logout,
    updateUser,
    restoreAuth,
    hasPermission,
    hasAnyPermission,
    isTokenValid,
    refreshToken,
    getAuthHeaders
  }
})