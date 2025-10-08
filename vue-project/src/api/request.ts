import axios from 'axios';
import type { AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios';
import { useAuthStore } from '@/stores/auth';
import { useAdminAuthStore } from '@/stores/adminAuth';
import { ElMessage, ElLoading } from 'element-plus';

// 创建axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
});

// 请求计数器（用于控制loading）
// 全局变量
let requestCount = 0;
let loadingInstance: ReturnType<typeof ElLoading.service> | null = null;

// Token刷新相关的全局状态
let isRefreshingToken = false;
let failedQueue: Array<{
  resolve: (value?: any) => void;
  reject: (reason?: any) => void;
  config: AxiosRequestConfig;
}> = [];

// 处理队列中的请求
const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach(({ resolve, reject, config }) => {
    if (error) {
      reject(error);
    } else {
      if (token && config.headers) {
        config.headers['Authorization'] = `Bearer ${token}`;
      }
      resolve(service.request(config));
    }
  });
  
  failedQueue = [];
};

// 显示全局loading
const showLoading = () => {
  if (requestCount === 0 && !loadingInstance) {
    loadingInstance = ElLoading.service({
      fullscreen: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.3)'
    });
  }
  requestCount++;
};

// 隐藏全局loading
const hideLoading = () => {
  requestCount--;
  if (requestCount === 0 && loadingInstance) {
    loadingInstance.close();
    loadingInstance = null;
  }
};

// 请求拦截器
service.interceptors.request.use(
  (config: any) => {
    // 判断是否需要显示loading
    const showLoadingFlag = config.headers?.loading !== false;
    if (showLoadingFlag) {
      showLoading();
    }
    
    // 判断是否是管理后台请求
    // 前台页面的高校/企业公开数据请求使用前台token或无token，管理后台的请求使用管理员token
    const isFrontendPublicCompaniesGet = (() => {
      const url = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      if (method !== 'get') return false
      const isCompaniesPage = url.startsWith('/companies/page')
      const isCompanyDetail = /^\/companies\/\d+(\/.*)?$/.test(url)
      const mask = config.params?.maskSensitive
      return (isCompaniesPage || isCompanyDetail) && mask !== false
    })()

    // 判断是否是前台公开的新闻请求（GET方法且不是管理操作）
    const isFrontendPublicNewsRequest = (() => {
      const url = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      if (method !== 'get') return false
      // 前台公开的新闻接口：获取新闻列表、新闻详情、搜索等
      return url.startsWith('/news/page') || 
             url.startsWith('/news/search') ||
             url.startsWith('/news/hot') ||
             url.startsWith('/news/latest') ||
             url.startsWith('/news/featured') ||
             url.startsWith('/news/carousel') ||
             url.startsWith('/news/category/') ||
             /^\/news\/\d+$/.test(url) || // 新闻详情 /news/123
             url.startsWith('/news-category/enabled') ||
             url.startsWith('/news-category/tree')
    })()
    
    // 判断是否是前台公开的学生请求（GET方法且maskSensitive=true）
    const isFrontendPublicStudentsRequest = (() => {
      const url = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      if (method !== 'get') return false
      const isStudentsPage = url.startsWith('/students/page')
      const isStudentDetail = /^\/students\/\d+(\/.*)?\$/.test(url)
      const isStudentStats = url.startsWith('/students/statistics')
      const mask = config.params?.maskSensitive
      return (isStudentsPage || isStudentDetail || isStudentStats) && mask !== false
    })()
    
    // 判断是否是前台学生用户的个人资料请求
    const isStudentProfileRequest = (() => {
      const url = config.url || ''
      return url.startsWith('/students/my-profile') || url.startsWith('/students/upload-resume')
    })()
    
    // 判断是否是普通用户的个人资料请求
    const isUserProfileRequest = (() => {
      const url = config.url || ''
      return url.startsWith('/user/profile') || url.startsWith('/user/avatar')
    })()
    
    // 判断是否是在线咨询相关请求（不需要权限验证）
    const isConsultationRequest = (() => {
      const url = config.url || ''
      const result = url.startsWith('/consultation') || url.startsWith('/api/consultation')
      return result
    })()
    
    // 判断是否是前台学校创建请求（POST方法且是/schools/china/frontend）
    const isFrontendSchoolCreateRequest = (() => {
      const url = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      return method === 'post' && url === '/schools/china/frontend'
    })()
    
    // 判断是否是前台企业创建请求（POST方法且是/companies/frontend）
    const isFrontendCompanyCreateRequest = (() => {
      const url = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      return method === 'post' && url === '/companies/frontend'
    })()
    
    // 前台公开请求：企业数据、学生数据的GET请求且maskSensitive=true时才是公开的，以及前台学校创建请求
    const isFrontendPublicRequest = isFrontendPublicCompaniesGet || isFrontendPublicStudentsRequest || isFrontendSchoolCreateRequest;
    
    // 判断是否是前台用户的学校相关请求（需要用户token）
    const isFrontendSchoolRequest = (() => {
      const url = config.url || ''
      return url.startsWith('/schools/china/my-school-id') || 
             url.startsWith('/schools/china/frontend') ||
             (url.startsWith('/schools/') && url.includes('/my-'))
    })()
    
    // 判断是否是前台用户的企业相关请求（需要用户token）
    const isFrontendCompanyRequest = (() => {
      const url = config.url || ''
      return isFrontendCompanyCreateRequest || 
             url.startsWith('/companies/my-') ||
             url.startsWith('/companies/owned-by-user') ||
             (url.startsWith('/companies/') && url.includes('/my-'))
    })()

    // 判断是否是管理员的用户管理请求（区分于普通用户的个人资料请求）
    const isAdminUserManagementRequest = (() => {
      const url = config.url || ''
      return url === '/user/page' || url.startsWith('/user/page?') || 
             url.match(/^\/user\/\d+$/) || // /user/{id} 格式
             url.match(/^\/user\/\d+\//) || // /user/{id}/... 格式
             url.startsWith('/user/batch') || // 批量操作
             url.startsWith('/user/reset-password') // 重置密码
    })()

    const currentPath = window.location.pathname;
    const isAdminRequest = !isFrontendPublicRequest && !isFrontendPublicNewsRequest && !isStudentProfileRequest && !isUserProfileRequest && !isConsultationRequest && !isFrontendSchoolRequest && !isFrontendCompanyRequest && (
                          config.url?.startsWith('/admin') || 
                          config.url?.startsWith('/role') ||
                          config.url?.startsWith('/permission-management') ||
                          (config.url?.startsWith('/schools') && currentPath.startsWith('/admin')) ||
                          (config.url?.startsWith('/companies') && currentPath.startsWith('/admin')) ||
                          config.url?.startsWith('/students') ||
                          config.url?.startsWith('/news') ||
                          config.url?.startsWith('/alliances') ||
                          config.url?.startsWith('/alliance-') ||
                          config.url?.startsWith('/system') ||
                          isAdminUserManagementRequest ||  // 只有管理员的用户管理请求使用管理员token
                          (config.url?.startsWith('/statistics') && config.url !== '/statistics/overview')
                          );
    
    // 获取对应的token
    let token: string = '';
    if (isAdminRequest) {
      const adminAuthStore = useAdminAuthStore();
      // 尝试恢复一次（同步读取本地存储，避免首次进入后台页时没有token）
      try {
        const t = localStorage.getItem('admin_token');
        if (t && !adminAuthStore.adminToken) {
          // 直接注入本次请求使用
          token = t;
        } else {
          token = adminAuthStore.adminToken || '';
        }
      } catch {
        token = adminAuthStore.adminToken || '';
      }
    } else if (isFrontendSchoolRequest || isFrontendCompanyRequest) {
      // 对于前台学校和企业相关请求，使用用户token
      const authStore = useAuthStore();
      token = authStore.token || '';
    } else {
      // 对于其他前台用户请求，包括用户个人资料接口
      const authStore = useAuthStore();
      token = authStore.token || '';
    }
    
    // 如果有token且不是在线咨询请求，添加到请求头
    if (token && config.headers && !isConsultationRequest) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    
    // 添加时间戳，防止缓存
    if (config.method?.toLowerCase() === 'get') {
      config.params = {
        ...config.params,
        _t: new Date().getTime()
      };
    }
    
    return config;
  },
  (error: AxiosError) => {
    hideLoading();
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    // 判断是否需要隐藏loading
    const showLoadingFlag = response.config.headers?.loading !== false;
    if (showLoadingFlag) {
      hideLoading();
    }
    
    // 如果是blob类型的响应（文件下载），直接返回
    if (response.config.responseType === 'blob') {
      return response;
    }
    
    const res = response.data;
    
    // 对于验证码相关的请求，直接返回响应数据（后端不使用标准的code格式）
    const isCaptchaRequest = response.config.url?.includes('/captcha/');
    if (isCaptchaRequest) {
      return res; // 直接返回验证码数据
    }
    
    // 如果返回的不是成功状态码
    if (res.code !== 200) {
      // 判断是否是学生个人资料请求的特定错误，不显示错误提示
      const isStudentProfileError = (() => {
        const url = response.config.url || ''
        const isProfileRequest = url.startsWith('/students/my-profile')
        const isNoResumeError = res.message && res.message.includes('您还没有提交简历')
        return isProfileRequest && isNoResumeError
      })()
      
      // 对于学生个人资料的"还没有提交简历"错误，不显示错误提示
      if (!isStudentProfileError) {
        ElMessage.error(res.message || '请求失败');
      }
      
      // 处理特定错误码
      if (res.code === 401) {
        // 未登录或token过期
        const isFrontendPublicCompaniesGet = (() => {
          const url = response.config.url || ''
          const method = (response.config.method || 'get').toLowerCase()
          if (method !== 'get') return false
          const isCompaniesPage = url.startsWith('/companies/page')
          const isCompanyDetail = /^\/companies\/\d+(\/.*)?$/.test(url)
          const mask = response.config.params?.maskSensitive
          return (isCompaniesPage || isCompanyDetail) && mask !== false
        })()

        // 判断是否是前台公开的新闻请求（GET方法且不是管理操作）
        const isFrontendPublicNewsRequest = (() => {
          const url = response.config.url || ''
          const method = (response.config.method || 'get').toLowerCase()
          if (method !== 'get') return false
          // 前台公开的新闻接口：获取新闻列表、新闻详情、搜索等
          return url.startsWith('/news/page') || 
                 url.startsWith('/news/search') ||
                 url.startsWith('/news/hot') ||
                 url.startsWith('/news/latest') ||
                 url.startsWith('/news/featured') ||
                 url.startsWith('/news/carousel') ||
                 url.startsWith('/news/category/') ||
                 /^\/news\/\d+$/.test(url) || // 新闻详情 /news/123
                 url.startsWith('/news-category/enabled') ||
                 url.startsWith('/news-category/tree')
        })()

        // 判断是否是前台学生用户的个人资料请求
        const isStudentProfileRequest = (() => {
          const url = response.config.url || ''
          return url.startsWith('/students/my-profile') || url.startsWith('/students/upload-resume')
        })()
        
        // 判断是否是普通用户的个人资料请求
        const isUserProfileRequest = (() => {
          const url = response.config.url || ''
          return url.startsWith('/user/profile') || url.startsWith('/user/avatar')
        })()
        
        // 判断是否是前台学校创建请求（POST方法且是/schools/china/frontend）
        const isFrontendSchoolCreateRequest = (() => {
          const url = response.config.url || ''
          const method = (response.config.method || 'get').toLowerCase()
          return method === 'post' && url === '/schools/china/frontend'
        })()
        
        // 前台公开请求：只有企业数据的GET请求且maskSensitive=true时才是公开的，以及前台学校创建请求
        const isFrontendPublicRequest = isFrontendPublicCompaniesGet || isFrontendSchoolCreateRequest;
        
        // 判断是否是管理员的用户管理请求（区分于普通用户的个人资料请求）
        const isAdminUserManagementRequest = (() => {
          const url = response.config.url || ''
          return url === '/user/page' || url.startsWith('/user/page?') || 
                 url.match(/^\/user\/\d+$/) || // /user/{id} 格式
                 url.match(/^\/user\/\d+\//) || // /user/{id}/... 格式
                 url.startsWith('/user/batch') || // 批量操作
                 url.startsWith('/user/reset-password') // 重置密码
        })()

        const currentPath = window.location.pathname;
        const isAdminRequest = !isFrontendPublicRequest && !isFrontendPublicNewsRequest && !isStudentProfileRequest && !isUserProfileRequest && (response.config.url?.startsWith('/admin') ||
                              response.config.url?.startsWith('/role') ||
                              (response.config.url?.startsWith('/schools') && currentPath.startsWith('/admin')) ||
                              (response.config.url?.startsWith('/companies') && currentPath.startsWith('/admin')) ||
                              response.config.url?.startsWith('/students') ||
                              response.config.url?.startsWith('/news') ||
                              response.config.url?.startsWith('/alliances') ||
                              response.config.url?.startsWith('/alliance-') ||
                              isAdminUserManagementRequest ||
                              (response.config.url?.startsWith('/statistics') && response.config.url !== '/statistics/overview')
                              );
        if (isAdminRequest) {
          const adminAuthStore = useAdminAuthStore();
          adminAuthStore.logout();
          window.location.href = '/admin/login';
        } else {
          const authStore = useAuthStore();
          authStore.logout();
          // 可以在这里触发登录弹窗
        }
      }
      
      return Promise.reject(new Error(res.message || '请求失败'));
    }
    
    // 对于需要返回完整响应对象的请求（包含code字段）
    const needFullResponse = response.config.url?.includes('/students/my-profile') || 
                             response.config.url?.includes('/students/upload-resume') ||
                             response.config.url?.includes('/auth/info') ||
                             response.config.url?.includes('/statistics/overview') ||
                             (response.config.url?.includes('/admin/profile') && response.config.method?.toLowerCase() === 'put') ||
                             response.config.url?.includes('/admin/profile/change-password');
    
    if (needFullResponse) {
      return response.data; // 返回完整的后端响应对象（包含code、message、data）
    }
    
    return res.data; // 其他请求返回数据部分
  },
  (error: AxiosError) => {
    hideLoading();
    console.error('响应错误:', error);
    
    // 获取错误信息
    let message = '网络错误';
    
    // 检查是否是管理员登录请求
    const isAdminLoginRequest = error.config?.url?.includes('/admin/auth/login');
    
    // 如果是管理员登录请求，不显示错误消息，让登录组件处理模拟登录
    if (isAdminLoginRequest) {
      console.warn('管理员登录API请求失败，将使用模拟登录');
      return Promise.reject(error);
    }
    
    if (error.response) {
      const status = error.response.status;
      switch (status) {
        case 400:
          message = '请求错误';
          break;
        case 401:
          message = '未授权，请重新登录';
          
          // 检查是否是refresh-token接口本身返回401，避免无限循环
          const isRefreshTokenRequest = error.config?.url?.includes('/refresh-token');
          
          if (isRefreshTokenRequest) {
            console.error('refresh-token接口返回401，token已完全失效，执行登出');
            // 如果是refresh-token接口返回401，说明refresh token也过期了，直接登出
            const authStore = useAuthStore();
            const adminAuthStore = useAdminAuthStore();
            
            // 判断是管理员还是普通用户的refresh-token请求
            if (error.config?.url?.includes('/admin/auth/refresh-token')) {
              adminAuthStore.logout();
              if (window.location.pathname.startsWith('/admin')) {
                window.location.href = '/admin/login';
              }
            } else {
              authStore.logout();
            }
            
            return Promise.reject(error);
          }
          
          // 处理未授权情况
          const isFrontendPublicCompaniesGet = (() => {
            const url = error.config?.url || ''
            const method = (error.config?.method || 'get').toLowerCase()
            if (method !== 'get') return false
            const isCompaniesPage = url.startsWith('/companies/page')
            const isCompanyDetail = /^\/companies\/\d+(\/.*)?$/.test(url)
            const mask = error.config?.params?.maskSensitive
            return (isCompaniesPage || isCompanyDetail) && mask !== false
          })()

          // 判断是否是前台学生用户的个人资料请求
          const isStudentProfileRequest = (() => {
            const url = error.config?.url || ''
            return url.startsWith('/students/my-profile') || url.startsWith('/students/upload-resume')
          })()
          
          // 判断是否是普通用户的个人资料请求
          const isUserProfileRequest = (() => {
            const url = error.config?.url || ''
            return url.startsWith('/user/profile') || url.startsWith('/user/avatar')
          })()
          
          // 判断是否是前台学校创建请求（POST方法且是/schools/china/frontend）
          const isFrontendSchoolCreateRequest = (() => {
            const url = error.config?.url || ''
            const method = (error.config?.method || 'get').toLowerCase()
            return method === 'post' && url === '/schools/china/frontend'
          })()
          
          // 前台公开请求：只有企业数据的GET请求且maskSensitive=true时才是公开的，以及前台学校创建请求
          const isFrontendPublicRequest = isFrontendPublicCompaniesGet || isFrontendSchoolCreateRequest;
          
          // 判断是否是管理员的用户管理请求（区分于普通用户的个人资料请求）
          const isAdminUserManagementRequest = (() => {
            const url = error.config?.url || ''
            return url === '/user/page' || url.startsWith('/user/page?') || 
                   url.match(/^\/user\/\d+$/) || // /user/{id} 格式
                   url.match(/^\/user\/\d+\//) || // /user/{id}/... 格式
                   url.startsWith('/user/batch') || // 批量操作
                   url.startsWith('/user/reset-password') // 重置密码
          })()

          const currentPath = window.location.pathname;
          const isAdminRequest = !isFrontendPublicRequest && !isStudentProfileRequest && !isUserProfileRequest && (
                            error.config?.url?.startsWith('/admin') || 
                            error.config?.url?.startsWith('/role') ||
                            (error.config?.url?.startsWith('/schools') && currentPath.startsWith('/admin')) ||
                            (error.config?.url?.startsWith('/companies') && currentPath.startsWith('/admin')) ||
                            error.config?.url?.startsWith('/students') ||
                            error.config?.url?.startsWith('/news') ||
                            error.config?.url?.startsWith('/alliances') ||
                            error.config?.url?.startsWith('/alliance-') ||
                            isAdminUserManagementRequest ||
                            error.config?.url?.startsWith('/system')
                            );
          
          // 尝试自动刷新token
          if (isAdminRequest) {
            const adminAuthStore = useAdminAuthStore();
            console.warn('管理员API请求返回401，尝试刷新token:', {
              url: error.config?.url,
              currentPath: window.location.pathname
            });
            
            // 如果正在刷新token，将请求加入队列
            if (isRefreshingToken) {
              return new Promise((resolve, reject) => {
                failedQueue.push({ resolve, reject, config: error.config! });
              });
            }
            
            isRefreshingToken = true;
            
            // 尝试刷新管理员token
            return adminAuthStore.refreshAdminToken().then(refreshSuccess => {
              if (refreshSuccess && error.config) {
                // 刷新成功，重新发送原请求
                console.log('管理员token刷新成功，重新发送请求');
                console.log('新token:', adminAuthStore.adminToken);
                const newToken = adminAuthStore.adminToken;
                
                // 确保headers存在
                if (!error.config.headers) {
                  error.config.headers = {} as any;
                }
                error.config.headers['Authorization'] = `Bearer ${newToken}`;
                console.log('更新后的请求头:', error.config.headers);
                
                // 处理队列中的请求
                processQueue(null, newToken);
                
                return service.request(error.config);
              } else {
                throw new Error('Token刷新失败');
              }
            }).catch(refreshError => {
              console.error('管理员token刷新失败:', refreshError);
              
              // 处理队列中的请求（全部失败）
              processQueue(refreshError, null);
              
              // 刷新失败，创建认证错误并处理登出
              const authError = new Error('401 Unauthorized - 登录已过期');
              authError.name = 'AuthenticationError';
              
              // 延迟处理，避免在页面加载时立即重定向
              setTimeout(() => {
                adminAuthStore.logout();
                // 如果当前在管理页面，重定向到登录页
                if (window.location.pathname.startsWith('/admin')) {
                  window.location.href = '/admin/login';
                }
              }, 100);
              
              return Promise.reject(authError);
            }).finally(() => {
              isRefreshingToken = false;
            });
          } else {
            const authStore = useAuthStore();
            
            // 如果正在刷新token，将请求加入队列
            if (isRefreshingToken) {
              return new Promise((resolve, reject) => {
                failedQueue.push({ resolve, reject, config: error.config! });
              });
            }
            
            isRefreshingToken = true;
            
            // 尝试刷新普通用户token
            return authStore.refreshToken().then(refreshSuccess => {
              if (refreshSuccess && error.config) {
                // 刷新成功，重新发送原请求
                console.log('用户token刷新成功，重新发送请求');
                console.log('新token:', authStore.token);
                const newToken = authStore.token;
                
                // 确保headers存在
                if (!error.config.headers) {
                  error.config.headers = {} as any;
                }
                error.config.headers['Authorization'] = `Bearer ${newToken}`;
                console.log('更新后的请求头:', error.config.headers);
                
                // 处理队列中的请求
                processQueue(null, newToken);
                
                return service.request(error.config);
              } else {
                throw new Error('Token刷新失败');
              }
            }).catch(refreshError => {
              console.error('用户token刷新失败:', refreshError);
              
              // 处理队列中的请求（全部失败）
              processQueue(refreshError, null);
              
              // 刷新失败，执行登出
              authStore.logout();
              // 可以在这里触发登录弹窗
              return Promise.reject(error);
            }).finally(() => {
              isRefreshingToken = false;
            });
          }
          break;
        case 403:
          message = '拒绝访问';
          break;
        case 404:
          message = '请求地址出错';
          break;
        case 408:
          message = '请求超时';
          break;
        case 500:
          message = '服务器内部错误';
          break;
        case 501:
          message = '服务未实现';
          break;
        case 502:
          message = '网关错误';
          break;
        case 503:
          message = '服务不可用';
          break;
        case 504:
          message = '网关超时';
          break;
        case 505:
          message = 'HTTP版本不受支持';
          break;
        default:
          message = `未知错误(${status})`;
      }
    } else if (error.message && error.message.includes('timeout')) {
      message = '请求超时';
    } else if (error.message && error.message.includes('Network Error')) {
      message = '网络连接错误，请检查您的网络';
    }
    
    // 显示错误消息（除了管理员登录请求）
    if (!isAdminLoginRequest) {
      ElMessage.error(message);
    }
    
    return Promise.reject(error);
  }
);

// 封装请求方法
export default {
  // GET请求
  get<T>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    const requestConfig = {
      ...config,
      params
    };
    return service.get(url, requestConfig);
  },
  
  // POST请求
  post<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.post(url, data, config);
  },
  
  // PUT请求
  put<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.put(url, data, config);
  },
  
  // DELETE请求
  delete<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    const requestConfig = {
      ...config,
      data
    };
    return service.delete(url, requestConfig);
  },
  
  // 上传文件
  upload<T>(url: string, file: File, data?: any, config?: AxiosRequestConfig): Promise<T> {
    const formData = new FormData();
    formData.append('file', file);
    
    if (data) {
      Object.keys(data).forEach(key => {
        formData.append(key, data[key]);
      });
    }
    
    return service.post(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      ...config
    });
  },
  
  // 下载文件
  download(url: string, params?: any, filename?: string): Promise<void> {
    return service.get(url, { 
      params, 
      responseType: 'blob',
      headers: { loading: false } // 不显示loading
    }).then(res => {
      // 创建blob链接
      const blob = new Blob([res.data]);
      const downloadUrl = window.URL.createObjectURL(blob);
      
      // 创建a标签并点击下载
      const link = document.createElement('a');
      link.href = downloadUrl;
      link.download = filename || getFilenameFromResponse(res);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      
      // 释放blob链接
      window.URL.revokeObjectURL(downloadUrl);
    });
  }
};

// 从响应头中获取文件名
function getFilenameFromResponse(response: AxiosResponse): string {
  const contentDisposition = response.headers['content-disposition'];
  if (contentDisposition) {
    const filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
    const matches = filenameRegex.exec(contentDisposition);
    if (matches != null && matches[1]) {
      return matches[1].replace(/['"]/g, '');
    }
  }
  return `download_${new Date().getTime()}`;
}