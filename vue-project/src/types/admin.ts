/**
 * 管理员登录请求参数
 */
export interface AdminLoginRequest {
  username: string;
  password: string;
  remember?: boolean;
}

/**
 * 管理员登录响应数据
 */
export interface AdminLoginResponse {
  token: string;
  admin: AdminInfo;
}

/**
 * 管理员信息
 */
export interface AdminInfo {
  id: string;
  username: string;
  email?: string;
  phone?: string;
  avatar?: string;
  role: 'super_admin' | 'admin' | 'moderator';
  permissions: string[];
  lastLoginTime: string;
}

/**
 * 角色信息
 */
export interface Role {
  id: string;
  name: string;
  code: string;
  description?: string;
  permissions: string[];
  createdAt: string;
  updatedAt: string;
}

/**
 * 权限信息
 */
export interface Permission {
  id: string;
  name: string;
  code: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}