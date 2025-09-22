/**
 * 登录请求参数
 */
export interface LoginRequest {
  username: string;
  password: string;
  remember?: boolean;
}

/**
 * 登录响应数据
 */
export interface LoginResponse {
  token: string;
  userId: number;
  username: string;
  nickname: string;
  avatar: string;
  userType: number;
  isAdmin: number;
  status: number;
}

/**
 * 注册请求参数
 */
export interface RegisterRequest {
  username: string;
  password: string;
  confirmPassword: string;
  nickname: string;
  email: string;
  phone?: string;
  userType: number;
}

/**
 * 用户信息接口（兼容旧版本）
 */
export interface UserInfo {
  id: string;
  username: string;
  email: string;
  name?: string;
  phone?: string;
  avatar?: string;
  roles: string[];
  permissions: string[];
  lastLoginTime: string;
  status: 'active' | 'inactive' | 'locked';
}

/**
 * 用户实体接口（与后端实体匹配）
 */
export interface User {
  id: number;
  createTime: string;
  updateTime: string;
  createBy: number | null;
  updateBy: number | null;
  isDeleted: number;
  username: string;
  password?: string; // 密码在前端通常不显示
  realName: string;
  avatarUrl: string | null;
  userType: 'admin' | 'china_university' | 'indonesia_university' | 'china_company' | 'student' | 'super_admin';
  email: string;
  phone: string;
  status: number; // 0-禁用，1-启用
  lastLoginTime: string | null;
  lastLoginIp: string | null;
}

/**
 * 用户类型枚举
 */
export enum UserType {
  ADMIN = 0,
  CHINA_UNIVERSITY = 1,
  INDONESIA_UNIVERSITY = 2,
  CHINA_COMPANY = 3,
  STUDENT = 4
}

/**
 * 用户状态枚举
 */
export enum UserStatus {
  PENDING = 0,  // 待审核
  APPROVED = 1  // 已审核
}

/**
 * 权限实体接口
 */
export interface Permission {
  id: number;
  createTime: string;
  updateTime: string;
  createBy: number | null;
  updateBy: number | null;
  isDeleted: number;
  name: string;
  code: string;
  description: string | null;
  type: 'menu' | 'button' | 'api';
  parentId: number | null;
  path: string | null;
  method: string | null;
  status: number; // 0-禁用，1-启用
}

/**
 * 角色实体接口
 */
export interface Role {
  id: number;
  createTime: string;
  updateTime: string;
  createBy: number | null;
  updateBy: number | null;
  isDeleted: number;
  name: string;
  code: string;
  description: string | null;
  status: number; // 0-禁用，1-启用
  permissions?: Permission[];
  userCount?: number;
}

/**
 * 用户角色关联实体接口
 */
export interface UserRole {
  id: number;
  createTime: string;
  updateTime: string;
  createBy: number | null;
  updateBy: number | null;
  isDeleted: number;
  userId: number;
  roleId: number;
  user?: User;
  role?: Role;
}

/**
 * 角色权限关联实体接口
 */
export interface RolePermission {
  id: number;
  createTime: string;
  updateTime: string;
  createBy: number | null;
  updateBy: number | null;
  isDeleted: number;
  roleId: number;
  permissionId: number;
  role?: Role;
  permission?: Permission;
}

/**
 * 创建角色请求参数
 */
export interface CreateRoleRequest {
  name: string;
  code?: string;
  description?: string;
  permissionIds?: number[];
}

/**
 * 更新角色请求参数
 */
export interface UpdateRoleRequest {
  id: number;
  name: string;
  code?: string;
  description?: string;
  permissionIds?: number[];
}

/**
 * 创建权限请求参数
 */
export interface CreatePermissionRequest {
  name: string;
  code: string;
  description?: string;
  type: 'menu' | 'button' | 'api';
  parentId?: number;
  path?: string;
  method?: string;
}

/**
 * 更新权限请求参数
 */
export interface UpdatePermissionRequest {
  id: number;
  name: string;
  code: string;
  description?: string;
  type: 'menu' | 'button' | 'api';
  parentId?: number;
  path?: string;
  method?: string;
}

/**
 * 分页查询参数
 */
export interface PageQuery {
  current: number;
  size: number;
  [key: string]: any;
}

/**
 * 分页响应数据
 */
export interface PageResponse<T> {
  records: T[];
  total: number;
  size: number;
  current: number;
  pages: number;
}