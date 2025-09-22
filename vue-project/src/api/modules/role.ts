import request from '../request'
import type { Role, CreateRoleRequest, UpdateRoleRequest, PageQuery, PageResponse, User } from '@/types/auth'

/**
 * 角色管理API
 */
class RoleApi {
  /**
   * 获取所有角色列表
   */
  async getAllRoles(): Promise<Role[]> {
    const response = await request.get<Role[]>('/admin/roles/list')
    return response
  }

  /**
   * 分页查询角色列表
   */
  async getRolePage(params: PageQuery): Promise<PageResponse<Role>> {
    const response = await request.get<PageResponse<Role>>('/admin/roles/page', params)
    return response
  }

  /**
   * 根据ID获取角色详情
   */
  async getRoleById(id: number): Promise<Role> {
    const response = await request.get<Role>(`/admin/roles/${id}`)
    return response
  }

  /**
   * 创建角色
   */
  async createRole(data: CreateRoleRequest): Promise<Role> {
    const response = await request.post<Role>('/admin/roles', data)
    return response
  }

  /**
   * 更新角色
   */
  async updateRole(data: UpdateRoleRequest): Promise<Role> {
    const response = await request.put<Role>(`/admin/roles/${data.id}`, data)
    return response
  }

  /**
   * 删除角色
   */
  async deleteRole(id: number): Promise<void> {
    await request.delete(`/admin/roles/${id}`)
  }

  /**
   * 批量删除角色
   */
  async batchDeleteRoles(ids: number[]): Promise<void> {
    await request.delete('/admin/roles/batch', { ids })
  }

  /**
   * 启用/禁用角色
   */
  async toggleRoleStatus(id: number, status: number): Promise<void> {
    await request.put(`/admin/roles/${id}/status`, { status })
  }

  /**
   * 获取角色的权限列表
   */
  async getRolePermissions(roleId: number): Promise<number[]> {
    const response = await request.get<{data: number[]}>(`/admin/roles/${roleId}/permissions`)
    return response.data
  }

  /**
   * 为角色分配权限
   */
  async assignPermissionsToRole(roleId: number, permissionIds: number[]): Promise<void> {
    await request.post(`/admin/roles/${roleId}/permissions`, { permissionIds })
  }

  /**
   * 移除角色的权限
   */
  async removePermissionsFromRole(roleId: number, permissionIds: number[]): Promise<void> {
    await request.delete(`/admin/roles/${roleId}/permissions`, { permissionIds })
  }

  /**
   * 获取角色下的用户列表
   */
  async getRoleUsers(roleId: number, params?: PageQuery): Promise<PageResponse<User>> {
    const response = await request.get<{data: PageResponse<User>}>(`/admin/roles/${roleId}/users`, params)
    return response.data
  }
}

export default new RoleApi()