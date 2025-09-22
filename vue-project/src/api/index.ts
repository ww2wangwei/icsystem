import request from './request';
import authApi from './modules/auth';
import adminAuthApi from './modules/admin-auth';
import userApi from './modules/user';
import schoolApi from './modules/school';
import companyApi from './modules/company';
import allianceApi from './modules/alliance';
import newsApi from './modules/news';
import studentApi from './modules/student';
import systemApi from './modules/system';
import roleApi from './modules/role';
import userRoleApi from './modules/userRole';
import permissionApi from './modules/permission';

// 导出请求实例
export { request };

// 导出API模块
export const api = {
  auth: authApi,
  adminAuth: adminAuthApi,
  user: userApi,
  school: schoolApi,
  company: companyApi,
  alliance: allianceApi,
  news: newsApi,
  student: studentApi,
  system: systemApi,
  role: roleApi,
  userRole: userRoleApi,
  permission: permissionApi
};

// 单独导出各个API模块
export { authApi, adminAuthApi, userApi, schoolApi, companyApi, allianceApi, newsApi, studentApi, systemApi, roleApi, userRoleApi, permissionApi };

// 默认导出
export default api;
