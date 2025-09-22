import request from '../request'
import type { Permission, CreatePermissionRequest, UpdatePermissionRequest, PageQuery, PageResponse } from '@/types/auth'

/**
 * 权限管理API
 */
class PermissionApi {
  /**
   * 获取所有权限列表
   */
  async getAllPermissions(): Promise<Permission[]> {
    const response = await request.get<Permission[]>('/permission-management/enabled')
    return response
  }

  /**
   * 分页查询权限列表
   */
  async getPermissionPage(params: PageQuery): Promise<PageResponse<Permission>> {
    const response = await request.get<PageResponse<Permission>>('/permission-management/page', params)
    return response
  }

  /**
   * 根据ID获取权限详情
   */
  async getPermissionById(id: number): Promise<Permission> {
    const response = await request.get<Permission>(`/permission-management/${id}`)
    return response
  }

  /**
   * 创建权限
   */
  async createPermission(data: CreatePermissionRequest): Promise<Permission> {
    const response = await request.post<Permission>('/permission-management', data)
    return response
  }

  /**
   * 更新权限
   */
  async updatePermission(data: UpdatePermissionRequest): Promise<Permission> {
    const response = await request.put<Permission>(`/permission-management/${data.id}`, data)
    return response
  }

  /**
   * 删除权限
   */
  async deletePermission(id: number): Promise<void> {
    await request.delete(`/permission-management/${id}`)
  }

  /**
   * 批量删除权限
   */
  async batchDeletePermissions(ids: number[]): Promise<void> {
    await request.delete('/permission-management/batch', { ids })
  }

  /**
   * 启用/禁用权限
   */
  async togglePermissionStatus(id: number, status: number): Promise<void> {
    await request.put(`/permission-management/${id}/status`, { status })
  }

  /**
   * 更新权限状态
   */
  async updatePermissionStatus(id: number, status: number): Promise<void> {
    await request.put(`/permission-management/${id}/status`, { status })
  }

  /**
   * 批量更新权限状态
   */
  async batchUpdatePermissionStatus(ids: number[], status: number): Promise<void> {
    await request.put('/permission-management/batch/status', { ids, status })
  }

  /**
   * 获取权限树结构
   */
  async getPermissionTree(): Promise<Permission[]> {
    const response = await request.get<{data: Permission[]}>('/permission-management/tree')
    return response.data
  }

  /**
   * 根据类型获取权限列表
   */
  async getPermissionsByType(type: 'menu' | 'button' | 'api'): Promise<Permission[]> {
    const response = await request.get<{data: Permission[]}>(`/permission-management/type/${type}`)
    return response.data
  }

  /**
   * 根据父级ID获取子权限列表
   */
  async getPermissionsByParentId(parentId: number): Promise<Permission[]> {
    const response = await request.get<{data: Permission[]}>(`/permission-management/children/${parentId}`)
    return response.data
  }

  /**
   * 检查权限代码是否存在
   */
  async checkPermissionCodeExists(code: string, excludeId?: number): Promise<boolean> {
    const response = await request.get<{data: boolean}>('/permission-management/check-code', { code, excludeId })
    return response.data
  }

  /**
   * 获取用户权限列表
   */
  async getUserPermissions(userId: number): Promise<Permission[]> {
    const response = await request.get<{data: Permission[]}>(`/permission-management/user/${userId}`)
    return response.data
  }

  /**
   * 获取当前用户权限列表
   */
  async getCurrentUserPermissions(): Promise<Permission[]> {
    const response = await request.get<{data: Permission[]}>('/permission-management/current')
    return response.data
  }
}

export default new PermissionApi()