/**
 * 行业类型映射配置
 * 用于统一管理行业类型的中英文对照和显示样式
 */

/**
 * 行业类型中英文映射表
 */
export const industryTypeMap: Record<string, string> = {
  'CONSTRUCTION': '建筑施工',
  'TECHNOLOGY': '通信技术', 
  'MANUFACTURING': '制造业',
  'FINANCE': '金融服务',
  'EDUCATION': '教育培训',
  'HEALTHCARE': '医疗健康',
  'ENERGY': '矿业能源',
  'TRANSPORTATION': '贸易物流',
  'AGRICULTURE': '农业',
  'OTHER': '其他'
}

/**
 * 行业类型标签样式映射
 */
export const industryTagTypeMap: Record<string, string> = {
  'CONSTRUCTION': 'warning',
  'TECHNOLOGY': 'primary',
  'MANUFACTURING': 'warning',
  'FINANCE': 'success',
  'EDUCATION': 'info',
  'HEALTHCARE': 'danger',
  'ENERGY': 'success',
  'TRANSPORTATION': 'primary',
  'AGRICULTURE': 'info',
  'OTHER': ''
}

/**
 * 获取行业类型的中文显示名称
 * @param industryType 行业类型英文代码
 * @returns 中文显示名称
 */
export const getIndustryText = (industryType: string): string => {
  return industryTypeMap[industryType] || industryType
}

/**
 * 获取行业类型标签的样式类型
 * @param industryType 行业类型英文代码
 * @returns Element Plus 标签样式类型
 */
export const getIndustryTagType = (industryType: string): string => {
  return industryTagTypeMap[industryType] || ''
}

/**
 * 企业性质映射表
 */
export const companyNatureMap: Record<string, string> = {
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

/**
 * 获取企业性质的中文显示名称
 * @param companyNature 企业性质代码
 * @returns 中文显示名称
 */
export const getCompanyNatureText = (companyNature: string): string => {
  return companyNatureMap[companyNature] || companyNature
}

/**
 * 入盟状态映射表
 */
export const allianceStatusMap: Record<string, string> = {
  'PENDING': '待审核',
  'APPROVED': '已入盟', 
  'REJECTED': '已拒绝',
  'not_joined': '未入盟',
  'joined': '已入盟',
  'pending': '申请中'
}

/**
 * 入盟状态标签样式映射
 */
export const allianceStatusTagTypeMap: Record<string, string> = {
  'PENDING': 'warning',
  'APPROVED': 'success',
  'REJECTED': 'danger',
  'not_joined': 'info',
  'joined': 'success',
  'pending': 'warning'
}

/**
 * 获取入盟状态的中文显示名称
 * @param status 入盟状态代码
 * @returns 中文显示名称
 */
export const getAllianceStatusText = (status: string): string => {
  return allianceStatusMap[status] || status
}

/**
 * 获取入盟状态标签的样式类型
 * @param status 入盟状态代码
 * @returns Element Plus 标签样式类型
 */
export const getAllianceStatusType = (status: string): string => {
  return allianceStatusTagTypeMap[status] || 'info'
}