import request from '../request';

/**
 * 产教联盟管理API
 */
export default {
  /**
   * 获取联盟列表
   * @param params 查询参数
   * @returns 联盟列表
   */
  getAlliances(params?: any): Promise<{ list: any[], total: number }> {
    return request.get('/alliances/page', params);
  },

  /**
   * 获取联盟详情
   * @param id 联盟ID
   * @returns 联盟详情
   */
  getAllianceById(id: string): Promise<any> {
    return request.get(`/alliances/${id}`);
  },

  /**
   * 创建联盟
   * @param data 联盟数据
   * @returns 创建结果
   */
  createAlliance(data: any): Promise<any> {
    return request.post('/alliances', data);
  },

  /**
   * 更新联盟
   * @param id 联盟ID
   * @param data 联盟数据
   * @returns 更新结果
   */
  updateAlliance(id: string, data: any): Promise<any> {
    return request.put(`/alliances/${id}`, data);
  },

  /**
   * 删除联盟
   * @param id 联盟ID
   * @returns 删除结果
   */
  deleteAlliance(id: string): Promise<any> {
    return request.delete(`/alliances/${id}`);
  },

  /**
   * 获取联盟成员列表
   * @param allianceId 联盟ID
   * @param params 查询参数
   * @returns 成员列表
   */
  getAllianceMembers(allianceId: string, params?: any): Promise<{ list: any[], total: number }> {
    const queryParams = { ...params, allianceId };
    return request.get(`/alliance-members/page`, queryParams);
  },

  /**
   * 添加联盟成员
   * @param allianceId 联盟ID
   * @param data 成员数据
   * @returns 添加结果
   */
  addAllianceMember(allianceId: string, data: any): Promise<any> {
    return request.post('/alliance-members', { ...data, allianceId });
  },

  /**
   * 更新联盟成员
   * @param memberId 成员ID
   * @param data 成员数据
   * @returns 更新结果
   */
  updateAllianceMember(memberId: string, data: any): Promise<any> {
    return request.put(`/alliance-members/${memberId}`, data);
  },

  /**
   * 更新联盟成员状态
   * @param memberId 成员ID
   * @param status 成员状态
   * @returns 更新结果
   */
  updateAllianceMemberStatus(memberId: string, status: string): Promise<any> {
    return request.put(`/alliance-members/${memberId}/status`, null, {
      params: { status }
    });
  },

  /**
   * 移除联盟成员
   * @param allianceId 联盟ID
   * @param memberId 成员ID
   * @returns 移除结果
   */
  removeAllianceMember(allianceId: string, memberId: string): Promise<any> {
    return request.delete(`/alliance-members/${memberId}`);
  },

  /**
   * 获取联盟项目列表
   * @param allianceId 联盟ID
   * @param params 查询参数
   * @returns 项目列表
   */
  getAllianceProjects(allianceId: string, params?: any): Promise<{ list: any[], total: number }> {
    const queryParams = { ...params, allianceId };
    return request.get(`/alliance-projects/page`, queryParams);
  },

  /**
   * 创建联盟项目
   * @param allianceId 联盟ID
   * @param data 项目数据
   * @returns 创建结果
   */
  createAllianceProject(allianceId: string, data: any): Promise<any> {
    return request.post('/alliance-projects', { ...data, allianceId });
  },

  /**
   * 更新联盟项目
   * @param allianceId 联盟ID
   * @param projectId 项目ID
   * @param data 项目数据
   * @returns 更新结果
   */
  updateAllianceProject(allianceId: string, projectId: string, data: any): Promise<any> {
    return request.put(`/alliance-projects/${projectId}`, { ...data, allianceId });
  },

  /**
   * 删除联盟项目
   * @param allianceId 联盟ID
   * @param projectId 项目ID
   * @returns 删除结果
   */
  deleteAllianceProject(allianceId: string, projectId: string): Promise<any> {
    return request.delete(`/alliance-projects/${projectId}`);
  },

  /**
   * 导出联盟成员数据到Excel
   * @param params 查询参数
   * @returns Excel文件流
   */
  exportMembers(params?: any): Promise<any> {
    return request.get('/alliance-members/export', params || {}, {
      responseType: 'blob'
    });
  },

  /**
   * 下载联盟成员导入模板
   * @returns Excel模板文件流
   */
  downloadMemberTemplate(): Promise<any> {
    return request.get('/alliance-members/template', {}, {
      responseType: 'blob'
    });
  },

  /**
   * 导入联盟成员数据
   * @param formData 包含Excel文件的FormData
   * @returns 导入结果
   */
  importMembers(formData: FormData): Promise<any> {
    return request.post('/alliance-members/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  /**
   * 获取联盟成员统计信息
   * @param allianceId 联盟ID
   * @param ownerOnly 是否只查看自己的数据
   * @returns 统计信息
   */
  getAllianceMemberStatistics(allianceId?: string, ownerOnly?: boolean): Promise<any> {
    const params: any = {};
    if (allianceId) params.allianceId = allianceId;
    if (ownerOnly !== undefined) params.ownerOnly = ownerOnly;
    return request.get('/alliance-members/statistics', params);
  }
};