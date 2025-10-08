import request from '../request';

/**
 * 前台公开API接口
 * 用于前台页面获取公开数据，不需要管理员权限
 */
export default {
  /**
   * 获取产教联盟基本信息
   * @returns 联盟基本信息
   */
  getAllianceInfo(): Promise<any> {
    return request.get('/alliances/1');
  },

  /**
   * 获取产教联盟统计信息
   * @returns 统计信息（成员数量、项目数量等）
   */
  getAllianceStatistics(): Promise<any> {
    return request.get('/alliances/statistics');
  },

  /**
   * 获取首页统计信息
   * @returns 首页统计数据
   */
  getAllianceStats(): Promise<any> {
    return request.get('/statistics/overview')
  },

  /**
   * 获取产教联盟成员统计信息（公开接口，无需认证）
   * @returns 联盟成员统计数据
   */
  getAllianceMemberStats(): Promise<any> {
    return request.get('/alliance-members/public/statistics')
  },

  /**
   * 获取产教联盟项目列表
   * @param params 查询参数
   * @returns 项目列表
   */
  getAllianceProjects(params?: any): Promise<{ records: any[], total: number }> {
    return request.get('/alliance-projects/page', {
      allianceId: 1, // 默认获取第一个联盟的项目
      current: 1,
      size: 10,
      ...params
    });
  },

  /**
   * 获取产教联盟成员列表
   * @param params 查询参数
   * @returns 成员列表
   */
  getAllianceMembers(params?: any): Promise<{ content: any[], totalElements: number }> {
    return request.get('/alliance-members/page', {
      allianceId: 1, // 默认获取第一个联盟的成员
      current: 1,
      size: 50,
      ...params
    });
  }
};