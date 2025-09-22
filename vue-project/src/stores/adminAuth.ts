import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api, { request } from '@/api'
import type { AdminInfo } from '@/types/admin'

/**
 * 管理员用户信息接口
 */
export interface AdminUser {
  id: string
  username: string
  realName?: string
  role: 'super_admin' | 'admin' | 'moderator'
  permissions: string[]
  lastLoginTime: string
  avatar?: string
  email?: string
  phone?: string
}

/**
 * 管理员认证状态管理
 */
export const useAdminAuthStore = defineStore('adminAuth', () => {
  // 管理员用户信息
  const adminUser = ref<AdminUser | null>(null)
  
  // 管理员访问令牌
  const adminToken = ref<string>('')
  
  // 记住登录状态
  const rememberLogin = ref<boolean>(false)
  
  // 登录状态计算属性
  const isAdminLoggedIn = computed(() => {
    return adminUser.value !== null && adminToken.value !== ''
  })
  
  // 管理员角色计算属性
  const adminRole = computed(() => {
    return adminUser.value?.role || null
  })
  
  // 管理员权限计算属性
  const adminPermissions = computed(() => {
    return adminUser.value?.permissions || []
  })
  
  // 是否为超级管理员
  const isSuperAdmin = computed(() => {
    return adminUser.value?.role === 'super_admin'
  })
  
  // 是否为管理员
  const isAdmin = computed(() => {
    return adminUser.value?.role === 'admin' || adminUser.value?.role === 'super_admin'
  })
  
  // 是否为版主
  const isModerator = computed(() => {
    return adminUser.value?.role === 'moderator'
  })
  
  /**
   * 管理员登录
   * @param username 用户名
   * @param password 密码
   * @param remember 是否记住登录状态
   * @param userType 用户类型 ('super_admin' | 'admin')
   * @returns 登录结果Promise
   */
  const login = async (username: string, password: string, remember: boolean = false, userType: string = 'admin'): Promise<boolean> => {
    try {
      try {
        // 尝试调用真实的后端API登录
        const axios = (await import('axios')).default;
        const response = await axios.post('http://localhost:8080/api/admin/auth/login', {
          username,
          password,
          userType // 传递用户类型到后端
        });
        
        if (response.data.code === 200) {
          const loginData = response.data.data;
          
          // 检查是否是管理员用户（isAdmin = 1）
          if (loginData.isAdmin === 1) {
            // 验证用户类型是否匹配
            const expectedRole = userType === 'super_admin' ? 'super_admin' : 'admin';
            const actualRole = loginData.username === 'admin' || loginData.userType === 'super_admin' || loginData.userType === 5 ? 'super_admin' : 'admin';
            
            // 如果选择的用户类型与实际角色不匹配，返回登录失败
            if (expectedRole === 'super_admin' && actualRole !== 'super_admin') {
              console.warn('用户不是系统管理员，无法以系统管理员身份登录');
              return false;
            }
            
            // 创建管理员用户数据
            const adminUserData: AdminUser = {
              id: loginData.userId.toString(),
              username: loginData.username,
              role: actualRole,
              permissions: actualRole === 'super_admin' ? ['all'] : ['admin'],
              lastLoginTime: new Date().toISOString(),
              avatar: loginData.avatar,
              email: `${loginData.username}@indochina.edu`
            };
            
            console.log('用户角色设置:', {
              selectedUserType: userType,
              userType: loginData.userType,
              role: adminUserData.role,
              isSuperAdmin: adminUserData.role === 'super_admin',
              isAdmin: adminUserData.role === 'admin'
            });
            
            // 保存管理员信息和token
            adminUser.value = adminUserData;
            adminToken.value = loginData.token;
            rememberLogin.value = remember;
            
            // 总是保存到本地存储（用于页面刷新后恢复状态）
            saveToStorage();
            
            console.log('后端管理员登录成功:', adminUserData);
            return true;
          } else {
            console.warn('用户不是管理员，无法访问管理后台');
            return false;
          }
        } else {
          throw new Error(response.data.message || '登录失败');
        }
      } catch (apiError) {
        console.error('管理员登录失败:', apiError);
        throw apiError;
      }
    } catch (error) {
      console.error('管理员登录失败:', error);
      throw error; // 抛出错误而不是返回false，让前端能捕获到具体错误信息
    }
  }
  
  /**
   * 管理员登出
   * @returns 登出结果Promise
   */
  const logout = async (): Promise<boolean> => {
    try {
      // 调用登出API
      if (adminToken.value) {
        await api.adminAuth.logout();
      }
      
      // 清除状态
      adminUser.value = null;
      adminToken.value = '';
      rememberLogin.value = false;
      
      // 清除本地存储
      clearStorage();
      
      return true;
    } catch (error) {
      console.error('管理员登出失败:', error);
      
      // 即使API调用失败，也清除本地状态
      adminUser.value = null;
      adminToken.value = '';
      rememberLogin.value = false;
      clearStorage();
      
      return false;
    }
  }
  
  /**
   * 更新管理员信息
   * @param updates 要更新的管理员信息
   * @returns 更新结果Promise
   */
  const updateAdminInfo = async (updates: Partial<AdminUser>): Promise<boolean> => {
    try {
      if (adminUser.value) {
        // 更新本地状态
        adminUser.value = { ...adminUser.value, ...updates };
        
        // 更新本地存储
        saveToStorage();
        
        return true;
      }
      return false;
    } catch (error) {
      console.error('更新管理员信息失败:', error);
      return false;
    }
  }

  /**
   * 修改管理员密码
   * @param oldPassword 旧密码
   * @param newPassword 新密码
   * @returns 修改结果Promise
   */
  const changeAdminPassword = async (oldPassword: string, newPassword: string): Promise<boolean> => {
    try {
      await api.adminAuth.changePassword({ oldPassword, newPassword });
      return true;
    } catch (error) {
      console.error('修改管理员密码失败:', error);
      return false;
    }
  }
  
  /**
   * 从本地存储恢复管理员状态并验证token
   * @returns 恢复结果Promise
   */
  const restoreFromStorage = async (): Promise<boolean> => {
    try {
      const storedAdminUser = localStorage.getItem('admin_user');
      const storedAdminToken = localStorage.getItem('admin_token');
      const storedRememberLogin = localStorage.getItem('admin_remember_login');
      
      // 只要本地存在token和用户信息就恢复
      if (storedAdminUser && storedAdminToken) {
        try {
          // 先恢复本地状态
          adminUser.value = JSON.parse(storedAdminUser);
          adminToken.value = storedAdminToken;
          rememberLogin.value = storedRememberLogin === 'true';
          
          console.log('恢复管理员状态成功:', {
            username: adminUser.value?.username,
            role: adminUser.value?.role,
            permissions: adminUser.value?.permissions,
            token: adminToken.value ? '已设置' : '未设置'
          });
          
          // 验证token是否仍然有效（静默验证，不影响登录状态）
          if (adminToken.value && adminToken.value.length > 10) {
            // 尝试验证token有效性，但不抛出错误
            try {
              const response = await request.get('/admin/auth/validate-token') as { code: number };
              if (response.code === 200) {
                console.log('Token验证成功');
              } else {
                console.warn('Token验证失败，但保持登录状态，让API调用时处理');
              }
            } catch (validateError) {
              console.warn('Token验证请求失败，可能是网络问题或后端未启动，保持登录状态:', validateError);
            }
            
            // 无论验证结果如何，都返回true保持登录状态
            return true;
          } else {
            console.warn('Token格式无效，清除登录状态');
            clearStorage();
            adminUser.value = null;
            adminToken.value = '';
            return false;
          }
        } catch (parseError) {
          console.error('解析存储数据失败:', parseError);
          clearStorage();
          return false;
        }
      }
    } catch (error) {
      console.error('恢复管理员状态失败:', error);
      // 发生错误时清除可能损坏的数据
      try {
        clearStorage();
      } catch (clearError) {
        console.error('清除存储失败:', clearError);
      }
    }
    
    return false;
  }
  
  /**
   * 检查管理员权限
   * @param permission 权限名称
   * @returns 是否拥有该权限
   */
  const hasPermission = (permission: string): boolean => {
    console.log('检查权限:', {
      permission,
      isLoggedIn: isAdminLoggedIn.value,
      role: adminRole.value,
      isSuperAdmin: isSuperAdmin.value,
      isAdmin: isAdmin.value,
      permissions: adminPermissions.value
    });
    
    if (!isAdminLoggedIn.value) {
      console.log('用户未登录，权限检查失败');
      return false;
    }
    
    // 超级管理员拥有所有权限
    if (isSuperAdmin.value) {
      console.log('超级管理员，拥有所有权限');
      return true;
    }
    
    // 管理员拥有基础权限，包括权限管理
    if (isAdmin.value) {
      const adminPermissions = [
        'USER_CREATE', 'USER_EDIT', 'USER_DELETE', 'USER_STATUS_CHANGE',
        'USER_BATCH_LOCK', 'USER_BATCH_UNLOCK', 'USER_BATCH_DELETE',
        'SYSTEM_CONFIG', 'PERMISSION_MANAGE', 'USER_MANAGE', 'ROLE_MANAGE', 'USER_ROLE_ASSIGN'
      ];
      
      if (adminPermissions.includes(permission)) {
        console.log('管理员拥有权限:', permission);
        return true;
      }
    }
    
    // 检查用户自定义权限
    const hasCustomPermission = adminPermissions.value.includes(permission) || adminPermissions.value.includes('all');
    console.log('自定义权限检查结果:', hasCustomPermission);
    return hasCustomPermission;
  }
  
  /**
   * 检查多个权限（需要全部拥有）
   * @param permissions 权限名称数组
   * @returns 是否拥有所有权限
   */
  const hasAllPermissions = (permissions: string[]): boolean => {
    return permissions.every(permission => hasPermission(permission));
  }
  
  /**
   * 检查多个权限（拥有其中任一即可）
   * @param permissions 权限名称数组
   * @returns 是否拥有任一权限
   */
  const hasAnyPermission = (permissions: string[]): boolean => {
    return permissions.some(permission => hasPermission(permission));
  }
  
  /**
   * 验证管理员访问令牌
   * @returns 是否有效Promise
   */
  const validateAdminToken = async (): Promise<boolean> => {
    if (!adminToken.value) {
      return false;
    }
    
    try {
      // 调用API验证token
      await api.adminAuth.validateToken();
      return true;
    } catch (error) {
      console.error('Token验证失败:', error);
      return false;
    }
  }
  
  /**
   * 刷新管理员令牌
   * @returns 是否成功刷新Promise
   */
  const refreshAdminToken = async (): Promise<boolean> => {
    try {
      const response = await api.adminAuth.refreshToken();
      adminToken.value = response.token;
      
      // 更新本地存储
      if (rememberLogin.value) {
        saveToStorage();
      }
      
      return true;
    } catch (error) {
      console.error('刷新管理员令牌失败:', error);
      return false;
    }
  }
  
  /**
   * 获取管理员API请求头
   * @returns 包含认证信息的请求头
   */
  const getAdminApiHeaders = () => {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json'
    };
    
    if (adminToken.value) {
      headers['Authorization'] = `Bearer ${adminToken.value}`;
      headers['X-Admin-Role'] = adminRole.value || '';
    }
    
    return headers;
  }
  
  /**
   * 保存管理员状态到本地存储
   */
  const saveToStorage = () => {
    if (adminUser.value && adminToken.value) {
      localStorage.setItem('admin_user', JSON.stringify(adminUser.value));
      localStorage.setItem('admin_token', adminToken.value);
      localStorage.setItem('admin_remember_login', rememberLogin.value ? 'true' : 'false');
    }
  }
  
  /**
   * 清除本地存储的管理员状态
   */
  const clearStorage = () => {
    localStorage.removeItem('admin_user');
    localStorage.removeItem('admin_token');
    localStorage.removeItem('admin_remember_login');
  }
  
  /**
   * 检查管理员会话是否即将过期
   * @returns 是否即将过期（剩余时间少于1天）
   */
  const isSessionExpiringSoon = async (): Promise<boolean> => {
    if (!adminToken.value) {
      return false;
    }
    
    try {
      // 调用API验证token
      await api.adminAuth.validateToken();
      return false;
    } catch (error: unknown) {
      // 如果返回的是token即将过期的错误码
      if (error && typeof error === 'object' && 'response' in error && 
          error.response && typeof error.response === 'object' && 'data' in error.response &&
          error.response.data && typeof error.response.data === 'object' && 'code' in error.response.data &&
          error.response.data.code === 401001) {
        return true;
      }
      return false;
    }
  }
  
  return {
    // 状态
    adminUser,
    adminToken,
    rememberLogin,
    
    // 计算属性
    isAdminLoggedIn,
    adminRole,
    adminPermissions,
    isSuperAdmin,
    isAdmin,
    isModerator,
    
    // 方法
    login,
    logout,
    updateAdminInfo,
    changeAdminPassword,
    restoreFromStorage,
    hasPermission,
    hasAllPermissions,
    hasAnyPermission,
    getAdminApiHeaders,
    refreshAdminToken,
    isSessionExpiringSoon
  }
})