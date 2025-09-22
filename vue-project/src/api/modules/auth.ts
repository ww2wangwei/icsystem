import request from '../request';
import type { LoginResponse as LoginResponseType } from '@/types/auth';

// 登录请求参数
interface LoginRequest {
  username: string;
  password: string;
  userType: string;
  remember?: boolean;
}

// 带图形验证码的登录请求参数
interface LoginWithCaptchaRequest extends LoginRequest {
  captchaToken?: string;
  captchaCode?: string;
  verifyToken?: string;
}

// 注册请求参数
interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  phone?: string;
  name?: string;
}

/**
 * 用户认证API
 */
export default {
  /**
   * 用户登录
   * @param data 登录请求数据
   * @returns 登录响应
   */
  login(data: LoginRequest): Promise<LoginResponseType> {
    return request.post('/auth/login', data);
  },

  /**
   * 带图形验证码的用户登录
   * @param data 登录请求数据（包含验证码信息）
   * @returns 登录响应
   */
  loginWithCaptcha(data: LoginWithCaptchaRequest): Promise<LoginResponseType> {
    return request.post('/auth/login', data);
  },

  /**
   * 用户注册
   * @param data 注册请求数据
   * @returns 注册响应
   */
  register(data: RegisterRequest): Promise<any> {
    return request.post('/auth/register', data);
  },

  /**
   * 检查邮箱是否已存在
   * @param email 邮箱地址
   * @returns 检查结果
   */
  checkEmailExists(email: string): Promise<{ exists: boolean }> {
    return request.get(`/auth/check-email?email=${encodeURIComponent(email)}`);
  },

  /**
   * 检查手机号是否已存在
   * @param phone 手机号
   * @returns 检查结果
   */
  checkPhoneExists(phone: string): Promise<{ exists: boolean }> {
    return request.get(`/auth/check-phone?phone=${encodeURIComponent(phone)}`);
  },

  /**
   * 刷新Token
   * @returns 新的Token
   */
  refreshToken(): Promise<{ token: string }> {
    return request.post('/auth/refresh-token');
  },

  /**
   * 获取用户信息
   * @returns 用户信息
   */
  getUserInfo(): Promise<any> {
    return request.get('/auth/info');
  },

  /**
   * 修改密码
   * @param data 密码修改数据
   * @returns 修改结果
   */
  changePassword(data: { oldPassword: string; newPassword: string }): Promise<any> {
    return request.post('/auth/change-password', data);
  },

  /**
   * 退出登录
   * @returns 退出结果
   */
  logout(): Promise<any> {
    return request.post('/auth/logout');
  },

  /**
   * 验证Token
   * @returns 验证结果
   */
  validateToken(): Promise<any> {
    return request.get('/auth/validate-token');
  },

  /**
   * 更新用户信息
   * @param data 用户信息更新数据
   * @returns 更新结果
   */
  updateUserInfo(data: any): Promise<any> {
    return request.put('/auth/info', data);
  }
};