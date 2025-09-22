import request from '../request';

/**
 * 留学生管理API
 */
export default {
  /**
   * 获取留学生列表（管理员接口）
   * @param params 查询参数
   * @returns 留学生列表
   */
  getStudents(params?: any): Promise<{ records: any[], total: number }> {
    return request.get('/students/page', params);
  },

  /**
   * 分页查询留学生（公开接口）
   * @param params 查询参数
   * @returns 分页结果
   */
  getStudentPage(params?: {
    current?: number;
    size?: number;
    name?: string;
    nationality?: string;
    chineseLevel?: string;
    educationLevel?: string;
    status?: string;
    school?: string;
    major?: string;
    ownerOnly?: boolean;
    maskSensitive?: boolean;
  }): Promise<{
    records: any[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }> {
    return request.get('/students/page', params);
  },

  /**
   * 获取留学生详情
   * @param id 留学生ID
   * @returns 留学生详情
   */
  getStudentById(id: string): Promise<any> {
    return request.get(`/students/${id}`);
  },

  /**
   * 创建留学生
   * @param data 留学生数据
   * @returns 创建结果
   */
  createStudent(data: any): Promise<any> {
    return request.post('/students', data);
  },

  /**
   * 更新留学生
   * @param id 留学生ID
   * @param data 留学生数据
   * @returns 更新结果
   */
  updateStudent(id: string, data: any): Promise<any> {
    return request.put(`/students/${id}`, data);
  },

  /**
   * 删除留学生
   * @param id 留学生ID
   * @returns 删除结果
   */
  deleteStudent(id: string): Promise<any> {
    return request.delete(`/students/${id}`);
  },

  /**
   * 批量删除留学生
   * @param ids 留学生ID数组
   * @returns 删除结果
   */
  batchDeleteStudents(ids: string[]): Promise<any> {
    return request.delete('/students/batch', { data: ids });
  },

  /**
   * 获取留学生简历列表
   * @param params 查询参数
   * @returns 简历列表
   */
  getResumes(params?: any): Promise<{ records: any[], total: number }> {
    return request.get('/students/resumes', params);
  },

  /**
   * 获取简历详情
   * @param id 简历ID
   * @returns 简历详情
   */
  getResumeById(id: string): Promise<any> {
    return request.get(`/students/resumes/${id}`);
  },

  /**
   * 审核简历
   * @param id 简历ID
   * @param status 审核状态
   * @param comment 审核意见
   * @returns 审核结果
   */
  reviewResume(id: string, status: 'approved' | 'rejected', comment?: string): Promise<any> {
    return request.put(`/students/${id}/review?status=${status}`, { reviewNotes: comment });
  },

  /**
   * 批量审核简历
   * @param ids 简历ID数组
   * @param status 审核状态
   * @param comment 审核意见
   * @returns 审核结果
   */
  batchReviewResumes(ids: string[], status: 'approved' | 'rejected', comment?: string): Promise<any> {
    return request.put(`/students/batch/review?status=${status}`, ids, { params: { reviewNotes: comment } });
  },

  /**
   * 获取留学生统计数据（管理员接口）
   * @param params 查询参数
   * @returns 统计数据
   */
  getStudentStats(params?: any): Promise<any> {
    return request.get('/students/statistics', params);
  },

  /**
   * 获取留学生统计数据（公开接口）
   * @param params 查询参数
   * @returns 统计数据
   */
  getStatistics(params?: {
    ownerOnly?: boolean;
  }): Promise<{
    total: number;
    approved: number;
    pending: number;
    rejected: number;
    [key: string]: any;
  }> {
    return request.get('/students/statistics', params);
  },

  /**
   * 获取留学生详情（公开接口）
   * @param id 留学生ID
   * @param maskSensitive 是否脱敏敏感信息
   * @returns 留学生详情
   */
  getStudentDetail(id: number | string, maskSensitive: boolean = true): Promise<any> {
    return request.get(`/students/${id}`, { maskSensitive });
  },

  /**
   * 获取当前用户的个人简历
   * @returns 个人简历信息
   */
  getMyProfile(): Promise<any> {
    return request.get('/students/my-profile');
  },

  /**
   * 更新当前用户的个人简历
   * @param data 简历数据
   * @returns 更新结果
   */
  updateMyProfile(data: any): Promise<any> {
    return request.put('/students/my-profile', data);
  },

  /**
   * 上传简历文件
   * @param file 简历文件
   * @returns 上传结果
   */
  uploadResumeFile(file: File): Promise<any> {
    return request.upload('/files/upload', file, { directory: 'resumes' });
  }
};

/**
 * 公开的留学生API（不需要管理员权限）
 */
export const publicStudentApi = {
  /**
   * 分页查询留学生
   */
  getStudentPage: (params?: {
    current?: number;
    size?: number;
    name?: string;
    nationality?: string;
    chineseLevel?: string;
    educationLevel?: string;
    status?: string;
    school?: string;
    major?: string;
    ownerOnly?: boolean;
    maskSensitive?: boolean;
  }) => request.get('/students/page', params),

  /**
   * 获取留学生详情
   */
  getStudentDetail: (id: number | string, maskSensitive: boolean = true) => 
    request.get(`/students/${id}`, { maskSensitive }),

  /**
   * 获取统计数据
   */
  getStatistics: (params?: { ownerOnly?: boolean }) => 
    request.get('/students/statistics', params)
};

// 默认导出管理员API