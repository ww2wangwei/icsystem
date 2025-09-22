import request from '../request';

/**
 * 系统管理API
 */
const systemApi = {
  /**
   * 获取系统配置列表
   * @param params 查询参数
   * @returns 配置列表
   */
  getConfigs(params?: any): Promise<{ list: any[], total: number }> {
    return request.get('/system/config/page', params);
  },

  /**
   * 获取系统配置详情
   * @param key 配置键
   * @returns 配置详情
   */
  getConfigByKey(key: string): Promise<any> {
    return request.get(`/system/config/detail/${key}`);
  },

  /**
   * 更新系统配置
   * @param key 配置键
   * @param value 配置值
   * @returns 更新结果
   */
  updateConfig(key: string, value: any): Promise<any> {
    return request.put(`/system/config`, { configKey: key, configValue: value });
  },

  /**
   * 批量更新系统配置
   * @param configs 配置列表
   * @returns 更新结果
   */
  batchUpdateConfigs(configs: Array<any>): Promise<any> {
    return request.put('/system/config/batch', configs);
  },

  /**
   * 获取公开的系统配置信息（用于前端页面显示）
   * @returns 公开配置信息
   */
  getPublicConfigs(): Promise<{ systemName: string, systemLogo: string, siteDescription: string, contactEmail: string, contactPhone: string, contactAddress: string, systemCopyright: string }> {
    return request.get('/system/config/public');
  },

  /**
   * 获取系统日志列表
   * @param params 查询参数
   * @returns 日志列表
   */
  getLogs(params?: any): Promise<{ list: any[], total: number }> {
    return request.get('/system/log/page', params);
  },

  /**
   * 获取日志详情
   * @param id 日志ID
   * @returns 日志详情
   */
  getLogById(id: string): Promise<any> {
    return request.get(`/system/log/${id}`);
  },

  /**
   * 清空日志
   * @returns 清空结果
   */
  clearLogs(): Promise<any> {
    return request.delete('/system/log/clear');
  },

  /**
   * 导出日志
   * @param params 查询参数
   * @returns 导出结果
   */
  exportLogs(params?: any): Promise<Blob> {
    return request.get('/system/log/export', params, { responseType: 'blob' });
  },

  /**
   * 获取系统监控数据
   * @returns 监控数据
   */
  getMonitorData(): Promise<any> {
    return request.get('/system/monitor/overview');
  },

  /**
   * 获取服务器状态
   * @returns 服务器状态
   */
  getServerStatus(): Promise<any> {
    return request.get('/system/monitor/server');
  },

  /**
   * 获取数据库状态
   * @returns 数据库状态
   */
  getDatabaseStatus(): Promise<any> {
    return request.get('/system/monitor/database');
  },

  /**
   * 备份数据库
   * @returns 备份结果
   */
  backupDatabase(): Promise<any> {
    return request.post('/system/backup/create');
  },

  /**
   * 恢复数据库
   * @param fileId 备份文件ID
   * @returns 恢复结果
   */
  restoreDatabase(fileId: string): Promise<any> {
    return request.post('/system/backup/restore', { fileId });
  },

  /**
   * 获取数据库备份列表
   * @returns 备份列表
   */
  getDatabaseBackups(): Promise<any[]> {
    return request.get('/system/backup/list');
  }
};

export { systemApi };
export default systemApi;