import request from '../request';

/**
 * 中国高校接口类型定义
 */
export interface ChinaSchoolParams {
  current?: number;
  size?: number;
  name?: string;
  level?: string;
  type?: string;
  province?: string;
  city?: string;
  allianceStatus?: string;
  ownerOnly?: boolean;
  maskSensitive?: boolean;
}

export interface ChinaSchoolData {
  id?: number;
  name: string;
  englishName?: string;
  level?: string;
  type?: string;
  description?: string;
  logoUrl?: string;
  website?: string;
  overseasNeeds?: string;
  cooperationProjects?: string;
  jointTrainingNeeds?: string;
  cooperation_projects?: string;
  joint_training_needs?: string;
  cooperation_needs?: string;
  province?: string;
  city?: string;
  address?: string;
  contactName?: string;
  contactPosition?: string;
  contactPhone?: string;
  contactEmail?: string;
  contactAddress?: string;
  allianceStatus?: string;
  ownerUserId?: number;
}

/**
 * 印尼高校接口类型定义
 */
export interface IndonesiaSchoolParams {
  current?: number;
  size?: number;
  name?: string;
  schoolNature?: string;
  cooperationNeeds?: string;
  location?: string;
  allianceStatus?: string;
  ownerOnly?: boolean;
  maskSensitive?: boolean;
}

export interface IndonesiaSchoolData {
  id?: number;
  name: string;
  englishName?: string;
  description?: string;
  logoUrl?: string;
  /** 学校照片URL数组 */
  photos?: string[];
  website?: string;
  schoolNature?: string;
  cooperationNeeds?: string;
  cooperationNeedsDetail?: string;
  departmentIntroduction?: string;
  majorPrograms?: string;
  cooperationPrograms?: string;
  cooperationProjects?: string;
  jointTrainingNeeds?: string;
  cooperation_projects?: string;
  joint_training_needs?: string;
  cooperation_needs?: string;
  overseas_needs?: string;
  location?: string;
  address?: string;
  contactName?: string;
  contactPosition?: string;
  contactPhone?: string;
  contactEmail?: string;
  contactAddress?: string;
  allianceStatus?: string;
  ownerUserId?: number;
}

/**
 * 中国高校管理API
 */
export const chinaSchoolApi = {
  /**
   * 获取当前用户的学校ID
   * @returns 当前用户的学校ID
   */
  getMySchoolId(): Promise<any> {
    return request.get('/schools/china/my-school-id');
  },

  /**
   * 分页查询中国高校
   * @param params 查询参数
   * @returns 分页结果
   */
  getSchoolPage(params?: ChinaSchoolParams): Promise<any> {
    return request.get('/schools/china/page', params);
  },

  /**
   * 获取中国高校详情
   * @param id 高校ID
   * @param maskSensitive 是否脱敏敏感信息
   * @returns 高校详情
   */
  getSchoolById(id: number, maskSensitive: boolean = true): Promise<any> {
    return request.get(`/schools/china/${id}`, { maskSensitive });
  },

  /**
   * 创建中国高校
   * @param data 高校数据
   * @returns 创建结果
   */
  createSchool(data: ChinaSchoolData): Promise<any> {
    return request.post('/schools/china', data);
  },

  /**
   * 前台用户创建中国高校
   * @param data 高校数据
   * @returns 创建结果
   */
  createSchoolForFrontend(data: ChinaSchoolData): Promise<any> {
    return request.post('/schools/china/frontend', data);
  },

  /**
   * 更新中国高校
   * @param id 高校ID
   * @param data 高校数据
   * @returns 更新结果
   */
  updateSchool(id: number, data: ChinaSchoolData): Promise<any> {
    return request.put(`/schools/china/${id}`, data);
  },

  /**
   * 删除中国高校
   * @param id 高校ID
   * @returns 删除结果
   */
  deleteSchool(id: number): Promise<any> {
    return request.delete(`/schools/china/${id}`);
  },

  /**
   * 批量删除中国高校
   * @param ids 高校ID数组
   * @returns 删除结果
   */
  batchDeleteSchools(ids: number[]): Promise<any> {
    return request.delete('/schools/china/batch', ids);
  },

  /**
   * 转移高校所有权
   * @param id 高校ID
   * @param newOwnerId 新拥有者用户ID
   * @returns 转移结果
   */
  transferOwnership(id: number, newOwnerId: number): Promise<any> {
    return request.put(`/schools/china/${id}/transfer`, { newOwnerId });
  },

  /**
   * 更新入盟状态
   * @param id 高校ID
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  updateAllianceStatus(id: number, allianceStatus: string): Promise<any> {
    return request.put(`/schools/china/${id}/alliance-status`, { allianceStatus });
  },

  /**
   * 批量更新入盟状态
   * @param ids 高校ID列表
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  batchUpdateAllianceStatus(ids: number[], allianceStatus: string): Promise<any> {
    return request.put('/schools/china/batch/alliance-status', { ids, allianceStatus });
  },

  /**
   * 获取统计信息
   * @param ownerOnly 是否只统计自己拥有的数据
   * @returns 统计信息
   */
  getStatistics(ownerOnly: boolean = false): Promise<any> {
    return request.get('/schools/china/statistics', { ownerOnly });
  },

  /**
   * 检查数据权限
   * @param id 高校ID
   * @returns 是否有权限
   */
  checkPermission(id: number): Promise<boolean> {
    return request.get(`/schools/china/${id}/permission`);
  },

  /**
   * 导出中国高校数据
   * @param params 导出参数
   * @returns 导出文件
   */
  exportSchools(params?: ChinaSchoolParams): Promise<Blob> {
    return request.get('/schools/china/export', params, {
      responseType: 'blob'
    });
  },

  /**
   * 导入中国高校数据
   * @param file 导入文件
   * @returns 导入结果
   */
  importSchools(file: File): Promise<any> {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/schools/china/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  /**
   * 下载中国高校导入模板
   * @returns 模板文件
   */
  downloadTemplate(): Promise<Blob> {
    return request.get('/schools/china/template', {}, {
      responseType: 'blob'
    });
  }
};

/**
 * 印尼高校管理API
 */
export const indonesiaSchoolApi = {
  /**
   * 分页查询印尼高校
   * @param params 查询参数
   * @returns 分页结果
   */
  getSchoolPage(params?: IndonesiaSchoolParams): Promise<any> {
    return request.get('/schools/indonesia/page', params);
  },

  /**
   * 获取印尼高校详情
   * @param id 高校ID
   * @param maskSensitive 是否脱敏敏感信息
   * @returns 高校详情
   */
  getSchoolById(id: number, maskSensitive: boolean = true): Promise<any> {
    return request.get(`/schools/indonesia/${id}`, { maskSensitive });
  },

  /**
   * 创建印尼高校
   * @param data 高校数据
   * @returns 创建结果
   */
  createSchool(data: IndonesiaSchoolData): Promise<any> {
    // 若 photos 是数组，统一序列化为 JSON 字符串以兼容后端 String 类型
    if (data && Array.isArray((data as any).photos)) {
      (data as any).photos = JSON.stringify((data as any).photos)
    }
    return request.post('/schools/indonesia', data);
  },

  /**
   * 更新印尼高校
   * @param id 高校ID
   * @param data 高校数据
   * @returns 更新结果
   */
  updateSchool(id: number, data: IndonesiaSchoolData): Promise<any> {
    // 若 photos 是数组，统一序列化为 JSON 字符串以兼容后端 String 类型
    if (data && Array.isArray((data as any).photos)) {
      (data as any).photos = JSON.stringify((data as any).photos)
    }
    return request.put(`/schools/indonesia/${id}`, data);
  },

  /**
   * 删除印尼高校
   * @param id 高校ID
   * @returns 删除结果
   */
  deleteSchool(id: number): Promise<any> {
    return request.delete(`/schools/indonesia/${id}`);
  },

  /**
   * 批量删除印尼高校
   * @param ids 高校ID数组
   * @returns 删除结果
   */
  batchDeleteSchools(ids: number[]): Promise<any> {
    return request.delete('/schools/indonesia/batch', ids);
  },

  /**
   * 转移高校所有权
   * @param id 高校ID
   * @param newOwnerId 新拥有者用户ID
   * @returns 转移结果
   */
  transferOwnership(id: number, newOwnerId: number): Promise<any> {
    return request.put(`/schools/indonesia/${id}/transfer`, { newOwnerId });
  },

  /**
   * 更新入盟状态
   * @param id 高校ID
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  updateAllianceStatus(id: number, allianceStatus: string): Promise<any> {
    return request.put(`/schools/indonesia/${id}/alliance-status`, { allianceStatus });
  },

  /**
   * 批量更新入盟状态
   * @param ids 高校ID列表
   * @param allianceStatus 入盟状态
   * @returns 更新结果
   */
  batchUpdateAllianceStatus(ids: number[], allianceStatus: string): Promise<any> {
    return request.put('/schools/indonesia/batch/alliance-status', { ids, allianceStatus });
  },

  /**
   * 获取统计信息
   * @param ownerOnly 是否只统计自己拥有的数据
   * @returns 统计信息
   */
  getStatistics(ownerOnly: boolean = false): Promise<any> {
    return request.get('/schools/indonesia/statistics', { ownerOnly });
  },

  /**
   * 检查数据权限
   * @param id 高校ID
   * @returns 是否有权限
   */
  checkPermission(id: number): Promise<boolean> {
    return request.get(`/schools/indonesia/${id}/permission`);
  },

  /**
   * 获取学校性质枚举
   * @returns 学校性质选项
   */
  getSchoolNatureEnums(): Promise<any[]> {
    return request.get('/schools/indonesia/enums/school-nature');
  },

  /**
   * 获取合作需求枚举
   * @returns 合作需求选项
   */
  getCooperationNeedsEnums(): Promise<any[]> {
    return request.get('/schools/indonesia/enums/cooperation-needs');
  },

  /**
   * 获取地理位置枚举
   * @returns 地理位置选项
   */
  getLocationEnums(): Promise<any[]> {
    return request.get('/schools/indonesia/enums/location');
  },

  /**
   * 导出印尼高校数据
   * @param params 导出参数
   * @returns 导出文件
   */
  exportSchools(params?: IndonesiaSchoolParams): Promise<Blob> {
    return request.get('/schools/indonesia/export', params, {
      responseType: 'blob'
    });
  },

  /**
   * 导入印尼高校数据
   * @param file 导入文件
   * @returns 导入结果
   */
  importSchools(file: File): Promise<any> {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/schools/indonesia/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  /**
   * 下载印尼高校导入模板
   * @returns 模板文件
   */
  downloadTemplate(): Promise<Blob> {
    return request.get('/schools/indonesia/import/template', {}, {
      responseType: 'blob'
    });
  }
};

export default {
  chinaSchool: chinaSchoolApi,
  indonesiaSchool: indonesiaSchoolApi
};