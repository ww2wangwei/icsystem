import { ref } from 'vue'
import { defineStore } from 'pinia'
import { systemApi } from '../api/modules/system'

/**
 * 系统配置状态管理
 */
export const useSystemStore = defineStore('system', () => {
  /**
   * 系统名称
   */
  const systemName = ref('中印尼国际产教融合信息平台')
  
  /**
   * 系统Logo
   */
  const systemLogo = ref('')
  
  /**
   * 公共配置信息
   */
  const publicConfigs = ref({
    systemName: '中印尼国际产教融合信息平台',
    contactEmail: '',
    contactPhone: '',
    contactAddress: '',
    systemCopyright: ''
  })
  
  /**
   * 配置加载状态
   */
  const isConfigLoaded = ref(false)
  
  /**
   * 配置加载中状态
   */
  const isLoading = ref(false)
  
  /**
   * 加载系统配置
   */
  const loadSystemConfig = async () => {
    // 如果已经加载过配置或正在加载中，直接返回
    if (isConfigLoaded.value || isLoading.value) {
      return
    }
    
    isLoading.value = true
    
    try {
      // 开始加载系统配置
      const response = await systemApi.getPublicConfigs()
      
      if (response) {
        // 更新系统名称（兼容 camelCase 与 snake_case）
        const nameField = (response as any).systemName || (response as any).system_name
        if (nameField && typeof nameField === 'string') {
          systemName.value = nameField
          publicConfigs.value.systemName = nameField
          // 系统名称加载成功
        }
        
        // 更新系统Logo（兼容 camelCase 与 snake_case，并标准化路径）
        const logoFieldRaw = (response as any).systemLogo || (response as any).system_logo
        if (logoFieldRaw && typeof logoFieldRaw === 'string') {
          const logo = logoFieldRaw.trim()
          if (logo.startsWith('http://') || logo.startsWith('https://') || logo.startsWith('blob:')) {
            systemLogo.value = logo
          } else if (logo.startsWith('/api/files/')) {
            systemLogo.value = logo
          } else if (logo.startsWith('/')) {
            systemLogo.value = `/api/files${logo}`
          } else {
            systemLogo.value = `/api/files/${logo}`
          }
          // 系统Logo加载成功
        }
        
        // 更新公共配置信息
        if ((response as any).contactEmail) {
          publicConfigs.value.contactEmail = (response as any).contactEmail
        }
        if ((response as any).contactPhone) {
          publicConfigs.value.contactPhone = (response as any).contactPhone
        }
        if ((response as any).contactAddress) {
          publicConfigs.value.contactAddress = (response as any).contactAddress
        }
        if ((response as any).systemCopyright) {
          publicConfigs.value.systemCopyright = (response as any).systemCopyright
        }
        
        isConfigLoaded.value = true
        // 系统配置加载完成
      }
    } catch (error) {
      console.error('❌ 获取系统配置失败:', error)
      // 保持默认值
    } finally {
      isLoading.value = false
    }
  }
  
  /**
   * 重置配置（用于重新加载）
   */
  const resetConfig = () => {
    isConfigLoaded.value = false
    isLoading.value = false
    systemName.value = '中印尼国际产教融合信息平台'
    systemLogo.value = ''
    publicConfigs.value = {
      systemName: '中印尼国际产教融合信息平台',
      contactEmail: '',
      contactPhone: '',
      contactAddress: '',
      systemCopyright: ''
    }
  }
  
  return {
    systemName,
    systemLogo,
    publicConfigs,
    isConfigLoaded,
    isLoading,
    loadSystemConfig,
    resetConfig
  }
})