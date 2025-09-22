import request from '../request'
import type { UserRole, User, Role, PageQuery, PageResponse } from '@/types/auth'

/**
 * 用户角色管理API
 */
class UserRoleApi {
  /**
   * 分页查询用户角色关系列表
   */
  async getUserRolePage(params: PageQuery): Promise<PageResponse<UserRole>> {
    // 响应拦截器已经处理了数据提取，直接返回分页数据
    return request.get<PageResponse<UserRole>>('/admin/user-roles/page', params)
  }

  /**
   * 获取用户的角色列表
   */
  async getUserRoles(userId: number): Promise<Role[]> {
    const response = await request.get<{data: Role[]}>(`/admin/users/${userId}/roles`)
    return response.data
  }

  /**
   * 获取角色的用户列表
   */
  async getRoleUsers(roleId: number, params?: PageQuery): Promise<PageResponse<User>> {
    const response = await request.get<{data: PageResponse<User>}>(`/admin/roles/${roleId}/users`, params)
    return response.data
  }

  /**
   * 为用户分配角色
   */
  async assignRolesToUser(userId: number, roleIds: number[]): Promise<void> {
    await request.post(`/admin/users/${userId}/roles`, { roleIds }
    )
  }

  /**
   * 移除用户的角色
   */
  async removeUserRole(userId: number, roleId: number): Promise<void> {
    await request.delete(`/admin/users/${userId}/roles/${roleId}`)
  }

  /**
   * 移除用户的多个角色
   */
  async removeUserRoles(userId: number, roleIds: number[]): Promise<void> {
    await request.delete(`/admin/users/${userId}/roles`, { roleIds })
  }

  /**
   * 批量移除用户角色关系
   */
  async batchRemoveUserRoles(userRoleIds: number[]): Promise<void> {
    await request.delete('/admin/user-roles/batch', { userRoleIds })
  }

  /**
   * 为角色分配用户
   */
  async assignUsersToRole(roleId: number, userIds: number[]): Promise<void> {
    await request.post(`/admin/roles/${roleId}/users`, { userIds })
  }

  /**
   * 移除角色的用户
   */
  async removeRoleUser(roleId: number, userId: number): Promise<void> {
    await request.delete(`/admin/roles/${roleId}/users/${userId}`)
  }

  /**
   * 移除角色的多个用户
   */
  async removeRoleUsers(roleId: number, userIds: number[]): Promise<void> {
    await request.delete(`/admin/roles/${roleId}/users`, { userIds })
  }

  /**
   * 更新用户角色关系
   */
  async updateUserRole(userId: number, oldRoleId: number, newRoleId: number): Promise<void> {
    await request.put(`/admin/users/${userId}/roles/${oldRoleId}`, { newRoleId })
  }

  /**
   * 批量更新用户角色
   */
  async batchUpdateUserRoles(updates: Array<{ userId: number; roleIds: number[] }>): Promise<void> {
    await request.put('/admin/user-roles/batch-update', { updates })
  }

  /**
   * 检查用户是否拥有指定角色
   */
  async checkUserHasRole(userId: number, roleId: number): Promise<boolean> {
    const response = await request.get<{data: boolean}>(`/admin/users/${userId}/roles/${roleId}/check`)
    return response.data
  }

  /**
   * 检查用户是否拥有指定角色代码
   */
  async checkUserHasRoleCode(userId: number, roleCode: string): Promise<boolean> {
    const response = await request.get<{data: boolean}>(`/admin/users/${userId}/roles/check-code`, { roleCode })
    return response.data
  }

  /**
   * 获取用户角色关系统计信息
   */
  async getUserRoleStatistics(): Promise<Record<string, number>> {
    const response = await request.get<{data: Record<string, number>}>('/admin/user-roles/statistics')
    return response.data
  }

  /**
   * 导出用户角色关系数据
   */
  async exportUserRoles(params?: Record<string, unknown>): Promise<Blob> {
    const response = await request.get<Blob>('/admin/user-roles/export', params, { responseType: 'blob' }) as any
    return response.data
  }

  /**
   * 导入用户角色关系数据
   */
  async importUserRoles(file: File): Promise<{ success: boolean; message: string }> {
    const formData = new FormData()
    formData.append('file', file)
    
    const response = await request.post<{data: { success: boolean; message: string }}>('/admin/user-roles/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return response.data
  }
}

export default new UserRoleApi()