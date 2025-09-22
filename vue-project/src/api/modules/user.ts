import request from '../request';
import type { User } from '@/types/auth';

/**
 * 用户管理API
 */
export default {
  /**
   * 获取用户分页列表
   * @param params 查询参数
   * @returns 用户分页数据
   */
  getUserPage(params?: {
    current?: number;
    size?: number;
    username?: string;
    userType?: number | null;
    status?: number | null;
  }): Promise<{
    records: User[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }> {
    return request.get('/user/page', params);
  },

  /**
   * 获取所有用户列表
   * @returns 用户列表
   */
  getUserList(): Promise<User[]> {
    return request.get('/user/list');
  },

  /**
   * 获取用户详情
   * @param id 用户ID
   * @returns 用户详情
   */
  getUserById(id: number): Promise<User> {
    return request.get(`/user/${id}`);
  },

  /**
   * 创建用户
   * @param data 用户数据
   * @returns 创建结果
   */
  createUser(data: {
    username: string;
    password: string;
    realName: string;
    email?: string;
    phone?: string;
    avatarUrl?: string;
    userType: string;
    status?: number;
  }): Promise<User> {
    return request.post('/user', data);
  },

  /**
   * 更新用户
   * @param id 用户ID
   * @param data 用户数据
   * @returns 更新结果
   */
  updateUser(id: number, data: {
    username?: string;
    realName?: string;
    email?: string;
    phone?: string;
    avatarUrl?: string;
    userType?: string;  // 修改为string类型以匹配后端
    status?: number;
  }): Promise<User> {
    return request.put(`/user/${id}`, data);
  },

  /**
   * 删除用户（软删除）
   * @param id 用户ID
   * @returns 删除结果
   */
  deleteUser(id: number): Promise<any> {
    return request.delete(`/user/${id}`);
  },

  /**
   * 更新用户状态
   * @param id 用户ID
   * @param status 状态（0-禁用，1-启用）
   * @returns 更新结果
   */
  updateUserStatus(id: number, status: number): Promise<any> {
    return request.put(`/user/${id}/status`, { status });
  },

  /**
   * 重置用户密码
   * @param id 用户ID
   * @param newPassword 新密码
   * @returns 重置结果
   */
  resetUserPassword(id: number, newPassword: string): Promise<any> {
    return request.put(`/user/${id}/password`, { newPassword });
  },

  /**
   * 锁定用户
   * @param id 用户ID
   * @returns 锁定结果
   */
  lockUser(id: number): Promise<any> {
    return request.put(`/user/${id}/lock`);
  },

  /**
   * 解锁用户
   * @param id 用户ID
   * @returns 解锁结果
   */
  unlockUser(id: number): Promise<any> {
    return request.put(`/user/${id}/unlock`);
  },

  /**
   * 批量更新用户状态
   * @param userIds 用户ID数组
   * @param status 状态
   * @returns 更新结果
   */
  batchUpdateStatus(userIds: number[], status: number): Promise<any> {
    return request.put('/user/batch/status', { userIds, status });
  },

  /**
   * 批量删除用户
   * @param userIds 用户ID数组
   * @returns 删除结果
   */
  batchDeleteUsers(userIds: number[]): Promise<any> {
    return request.delete('/user/batch', { userIds });
  },

  /**
   * 批量锁定用户
   * @param userIds 用户ID数组
   * @returns 锁定结果
   */
  batchLockUsers(userIds: number[]): Promise<any> {
    return request.put('/user/batch/lock', { userIds });
  },

  /**
   * 批量解锁用户
   * @param userIds 用户ID数组
   * @returns 解锁结果
   */
  batchUnlockUsers(userIds: number[]): Promise<any> {
    return request.put('/user/batch/unlock', { userIds });
  },

  /**
   * 搜索用户
   * @param params 搜索参数
   * @returns 用户分页数据
   */
  searchUsers(params: {
    username?: string;
    realName?: string;
    email?: string;
    userType?: string;
    status?: number;
    current?: number;
    size?: number;
  }): Promise<{
    records: User[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }> {
    return request.get('/user/search', params);
  }
};