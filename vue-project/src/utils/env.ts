/**
 * 环境变量工具
 */

/**
 * 获取当前环境
 * @returns 当前环境
 */
export const getEnv = (): 'development' | 'production' | 'test' => {
  return import.meta.env.MODE as 'development' | 'production' | 'test';
};

/**
 * 是否为开发环境
 */
export const isDev = (): boolean => {
  return getEnv() === 'development';
};

/**
 * 是否为生产环境
 */
export const isProd = (): boolean => {
  return getEnv() === 'production';
};

/**
 * 是否为测试环境
 */
export const isTest = (): boolean => {
  return getEnv() === 'test';
};

/**
 * 获取API基础URL
 */
export const getApiBaseUrl = (): string => {
  return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
};

/**
 * 获取上传文件URL
 */
export const getUploadUrl = (): string => {
  return `${getApiBaseUrl()}/file/upload`;
};

/**
 * 获取文件预览URL
 * @param fileId 文件ID
 */
export const getFilePreviewUrl = (fileId: string): string => {
  return `${getApiBaseUrl()}/file/preview/${fileId}`;
};

/**
 * 获取文件下载URL
 * @param fileId 文件ID
 */
export const getFileDownloadUrl = (fileId: string): string => {
  return `${getApiBaseUrl()}/file/download/${fileId}`;
};