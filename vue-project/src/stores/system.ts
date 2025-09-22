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
        // 更新系统名称和Logo
        if (response.systemName) {
          systemName.value = response.systemName
          publicConfigs.value.systemName = response.systemName
          // 系统名称加载成功
        }
        
        if (response.systemLogo) {
          systemLogo.value = response.systemLogo
          // 系统Logo加载成功
        }
        
        // 更新公共配置信息
        if (response.contactEmail) {
          publicConfigs.value.contactEmail = response.contactEmail
        }
        if (response.contactPhone) {
          publicConfigs.value.contactPhone = response.contactPhone
        }
        if (response.contactAddress) {
          publicConfigs.value.contactAddress = response.contactAddress
        }
        if (response.systemCopyright) {
          publicConfigs.value.systemCopyright = response.systemCopyright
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