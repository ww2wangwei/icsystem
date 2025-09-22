import request from '../request';

/**
 * 企业管理API
 */
const companyApi = {
  /**
   * 分页获取企业列表
   * @param params 查询参数
   * @returns 企业列表
   */
  getCompanies(params?: {
    current?: number;
    size?: number;
    name?: string;
    companyNature?: string;
    industryType?: string;
    city?: string;
    allianceStatus?: string;
    ownerOnly?: boolean;
    maskSensitive?: boolean;
  }): Promise<any> {
    return request.get('/companies/page', params);
  },

  /**
   * 获取企业详情
   * @param id 企业ID
   * @param maskSensitive 是否脱敏
   * @returns 企业详情
   */
  getCompanyById(id: string | number, maskSensitive: boolean = true): Promise<any> {
    return request.get(`/companies/${id}`, { maskSensitive });
  },

  /**
   * 创建企业
   * @param data 企业数据
   * @returns 创建结果
   */
  createCompany(data: any): Promise<any> {
    return request.post('/companies', data);
  },

  /**
   * 前台用户创建企业（专用接口）
   * 中资企业用户在前台创建企业时使用此接口，自动关联当前用户ID
   * @param data 企业数据
   * @returns 创建结果
   */
  createCompanyForFrontend(data: any): Promise<any> {
    return request.post('/companies/frontend', data);
  },

  /**
   * 更新企业
   * @param id 企业ID
   * @param data 企业数据
   * @returns 更新结果
   */
  updateCompany(id: string | number, data: any): Promise<any> {
    return request.put(`/companies/${id}`, data);
  },

  /**
   * 删除企业
   * @param id 企业ID
   * @returns 删除结果
   */
  deleteCompany(id: string | number): Promise<any> {
    return request.delete(`/companies/${id}`);
  },

  /**
   * 批量删除企业
   * @param ids 企业ID数组
   * @returns 删除结果
   */
  batchDeleteCompanies(ids: (string | number)[]): Promise<any> {
    return request.delete('/companies/batch', ids);
  },

  /**
   * 转移企业所有权
   * @param id 企业ID
   * @param newOwnerId 新拥有者ID
   * @returns 转移结果
   */
  transferOwnership(id: string | number, newOwnerId: string | number): Promise<any> {
    return request.put(`/companies/${id}/transfer`, { newOwnerId });
  },

  /**
   * 更新企业入盟状态
   * @param id 企业ID
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  updateAllianceStatus(id: string | number, allianceStatus: string): Promise<any> {
    return request.put(`/companies/${id}/alliance-status`, { allianceStatus });
  },

  /**
   * 批量更新企业入盟状态
   * @param ids 企业ID数组
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  batchUpdateAllianceStatus(ids: (string | number)[], allianceStatus: string): Promise<any> {
    return request.put('/companies/batch/alliance-status', { ids, allianceStatus });
  },

  /**
   * 获取当前用户拥有的企业列表
   * 根据owner_user_id查询企业，返回完整的企业信息用于表单回填
   * @param maskSensitive 是否脱敏敏感信息
   * @returns 企业列表
   */
  getCompaniesOwnedByUser(maskSensitive: boolean = false): Promise<any> {
    return request.get('/companies/owned-by-user', { maskSensitive });
  },

  /**
   * 获取企业统计信息
   * @param ownerOnly 是否只查看自己的数据
   * @returns 统计信息
   */
  getStatistics(ownerOnly: boolean = false): Promise<any> {
    return request.get('/companies/statistics', { ownerOnly });
  },

  /**
   * 检查企业权限
   * @param id 企业ID
   * @returns 权限检查结果
   */
  checkPermission(id: string | number): Promise<any> {
    return request.get(`/companies/${id}/permission`);
  },

  /**
   * 导出企业数据
   * @param params 导出参数
   * @returns 导出文件
   */
  exportCompanies(params?: {
    name?: string;
    companyNature?: string;
    industryType?: string;
    city?: string;
    allianceStatus?: string;
    ownerOnly?: boolean;
    maskSensitive?: boolean;
  }): Promise<Blob> {
    return request.get('/companies/export', params, { responseType: 'blob' });
  },

  /**
   * 导入企业数据
   * @param file 导入文件
   * @returns 导入结果
   */
  importCompanies(file: File): Promise<any> {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/companies/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  },

  /**
   * 下载导入模板
   * @returns 模板文件
   */
  downloadTemplate(): Promise<Blob> {
    return request.get('/companies/template', {}, { responseType: 'blob' });
  },

};

export { companyApi };
export default companyApi;