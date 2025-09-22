import request from '../request';
import type { AdminLoginRequest, AdminLoginResponse } from '@/types/admin';

/**
 * 管理员认证API
 */
export default {
  /**
   * 管理员登录
   * @param data 登录请求数据
   * @returns 登录响应
   */
  login(data: AdminLoginRequest): Promise<AdminLoginResponse> {
    return request.post('/admin/auth/login', data);
  },

  /**
   * 刷新管理员Token
   * @returns 新的Token
   */
  refreshToken(): Promise<{ token: string }> {
    return request.post('/admin/auth/refresh-token');
  },

  /**
   * 获取管理员信息
   * @returns 管理员信息
   */
  getAdminInfo(): Promise<any> {
    return request.get('/admin/auth/admin-info');
  },

  /**
   * 修改管理员密码
   * @param data 密码修改数据
   * @returns 修改结果
   */
  changePassword(data: { oldPassword: string; newPassword: string }): Promise<any> {
    return request.post('/admin/auth/change-password', data);
  },

  /**
   * 管理员退出登录
   * @returns 退出结果
   */
  logout(): Promise<any> {
    return request.post('/admin/auth/logout');
  },

  /**
   * 验证管理员Token
   * @returns 验证结果
   */
  validateToken(): Promise<any> {
    return request.get('/admin/auth/validate-token');
  }
};