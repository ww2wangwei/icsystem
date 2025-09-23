/**
 * 行业映射工具函数
 * 提供行业类型、企业性质、入盟状态等的文本映射和样式映射
 */

// 行业映射工具函数
export const getIndustryText = (industry: string) => {
  const map: Record<string, string> = {
    'construction': '建筑工程',
    'manufacturing': '制造业',
    'mining': '矿业能源',
    'technology': '科技信息',
    'finance': '金融服务',
    'trade': '贸易物流',
    'education': '教育培训',
    'CONSTRUCTION': '建筑工程',
    'MANUFACTURING': '制造业',
    'ENERGY': '矿业能源',
    'TECHNOLOGY': '科技信息',
    'FINANCE': '金融服务',
    'TRANSPORTATION': '贸易物流',
    'EDUCATION': '教育培训'
  }
  return map[industry] || industry
}

// 企业性质映射工具函数
export const getCompanyNatureText = (nature: string) => {
  const map: Record<string, string> = {
    'central-soe': '央企',
    'state-owned': '国企',
    'private-listed': '民营上市企业',
    'other': '其他',
    // 兼容旧的格式
    'central_enterprise': '央企',
    'state_owned': '国企',
    'private_listed': '民营上市企业',
    'CENTRAL_SOE': '央企',
    'STATE_OWNED': '国企',
    'PRIVATE_LISTED': '民营上市企业',
    'OTHER': '其他'
  }
  return map[nature] || nature
}

// 获取行业标签类型（用于样式）
export const getIndustryTagType = (industry: string) => {
  const typeMap: Record<string, string> = {
    'construction': 'warning',
    'manufacturing': 'success',
    'mining': 'danger',
    'technology': 'primary',
    'finance': 'info',
    'trade': 'secondary',
    'education': 'light',
    'CONSTRUCTION': 'warning',
    'MANUFACTURING': 'success',
    'ENERGY': 'danger',
    'TECHNOLOGY': 'primary',
    'FINANCE': 'info',
    'TRANSPORTATION': 'secondary',
    'EDUCATION': 'light'
  }
  return typeMap[industry] || 'secondary'
}

// 获取企业性质标签类型（用于样式）
export const getCompanyNatureTagType = (nature: string) => {
  const typeMap: Record<string, string> = {
    'central-soe': 'danger',
    'state-owned': 'warning',
    'private-listed': 'success',
    'other': 'secondary',
    'central_enterprise': 'danger',
    'state_owned': 'warning',
    'private_listed': 'success',
    'CENTRAL_SOE': 'danger',
    'STATE_OWNED': 'warning',
    'PRIVATE_LISTED': 'success',
    'OTHER': 'secondary'
  }
  return typeMap[nature] || 'secondary'
}

/**
 * 获取联盟状态文本
 * @param status 联盟状态代码
 * @returns 联盟状态中文名称
 */
export const getAllianceStatusText = (status: string): string => {
  const map: Record<string, string> = {
    'pending': '待审核',
    'approved': '已入盟',
    'rejected': '已拒绝',
    'joined': '已入盟',
    'not_joined': '未入盟'
  }
  return map[status] || status
}

/**
 * 获取联盟状态标签样式
 * @param status 联盟状态代码
 * @returns CSS类名
 */
export const getAllianceStatusType = (status: string): string => {
  const map: Record<string, string> = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'joined': 'success',
    'not_joined': 'info'
  }
  return map[status] || 'default'
}