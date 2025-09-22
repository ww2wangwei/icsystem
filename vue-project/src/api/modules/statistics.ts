import request from '../request';

/**
 * 统计数据API接口
 */
export default {
  /**
   * 获取管理员仪表盘统计数据
   * @returns 仪表盘统计数据
   */
  getDashboardStats(): Promise<any> {
    return request.get('/statistics/dashboard');
  },

  /**
   * 获取概览统计数据
   * @returns 概览统计数据
   */
  getOverviewStats(): Promise<any> {
    return request.get('/statistics/overview');
  },


 };