import request from '../request'
import type { Role, CreateRoleRequest, UpdateRoleRequest, PageQuery, PageResponse, User } from '@/types/auth'

// 统一角色字段映射：后端 roleName/roleCode -> 前端 name/code
/**
 * Normalize backend role fields to frontend Role shape.
 * Maps roleName/roleCode from backend to name/code for the UI.
 * @param b - Backend role object (may contain roleName/roleCode)
 * @returns Role - normalized object with name/code fields populated
 */
const normalizeRole = (b: any): Role => {
  const mapped: any = { ...b }
  mapped.name = b?.roleName ?? b?.name
  mapped.code = b?.roleCode ?? b?.code
  return mapped as Role
}

// 将前端提交的 name/code 转为后端的 roleName/roleCode
/**
 * Convert frontend Role payload to backend expected shape.
 * Translates name/code fields to roleName/roleCode for API calls.
 * @param d - Partial create/update request from UI (with name/code)
 * @returns any - payload object compatible with backend DTOs
 */
const toBackendRolePayload = (d: Partial<CreateRoleRequest | UpdateRoleRequest>): any => {
  const payload: any = { ...d }
  if (payload.name !== undefined) {
    payload.roleName = payload.name
    delete payload.name
  }
  if (payload.code !== undefined) {
    payload.roleCode = payload.code
    delete payload.code
  }
  return payload
}

/**
 * 角色管理API
 */
class RoleApi {
  /**
   * 获取所有角色列表
   */
  async getAllRoles(): Promise<Role[]> {
    const response = await request.get<any[]>('/admin/roles/list')
    return (response || []).map(normalizeRole)
  }

  /**
   * 分页查询角色列表
   */
  async getRolePage(params: PageQuery): Promise<PageResponse<Role>> {
    const response = await request.get<PageResponse<any>>('/admin/roles/page', params)
    return { ...response, records: (response.records || []).map(normalizeRole) } as PageResponse<Role>
  }

  /**
   * 根据ID获取角色详情
   */
  async getRoleById(id: number): Promise<Role> {
    const response = await request.get<any>(`/admin/roles/${id}`)
    return normalizeRole(response)
  }

  /**
   * 创建角色
   */
  async createRole(data: CreateRoleRequest): Promise<Role> {
    const response = await request.post<any>('/admin/roles', toBackendRolePayload(data))
    return normalizeRole(response)
  }

  /**
   * 更新角色
   */
  async updateRole(data: UpdateRoleRequest): Promise<Role> {
    const response = await request.put<any>(`/admin/roles/${data.id}`, toBackendRolePayload(data))
    return normalizeRole(response)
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
   * 兼容后端返回的数据结构：
   * - 直接返回数组（可能是number[]或Permission[]）
   * - R包装对象的data字段（可能是number[]或Permission[]）
   */
  async getRolePermissions(roleId: number): Promise<number[]> {
    const resp = await request.get<any>(`/admin/roles/${roleId}/permissions`)
    // 可能拦截器已解包：直接是数组
    if (Array.isArray(resp)) {
      if (resp.length === 0) return []
      return typeof resp[0] === 'number' ? (resp as number[]) : (resp as any[])
        .map(p => (typeof p === 'number' ? p : p?.id))
        .filter((id: any) => typeof id === 'number')
    }
    // 可能仍是包装对象：从data读取
    const data = resp?.data
    if (Array.isArray(data)) {
      if (data.length === 0) return []
      return typeof data[0] === 'number' ? (data as number[]) : (data as any[])
        .map(p => (typeof p === 'number' ? p : p?.id))
        .filter((id: any) => typeof id === 'number')
    }
    return []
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