import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * UI状态管理Store
 * 管理全局UI状态，如模态框显示、通知等
 */
export const useUIStore = defineStore('ui', () => {
  /**
   * 登录模态框显示状态
   */
  const showLoginModal = ref(false)
  
  /**
   * 登录提示信息
   */
  const loginPromptMessage = ref('')
  
  /**
   * 显示登录模态框
   * @param message 提示信息
   */
  const openLoginModal = (message: string = '请先登录后再访问此页面') => {
    loginPromptMessage.value = message
    showLoginModal.value = true
  }
  
  /**
   * 关闭登录模态框
   */
  const closeLoginModal = () => {
    showLoginModal.value = false
    loginPromptMessage.value = ''
  }
  
  return {
    // 状态
    showLoginModal,
    loginPromptMessage,
    
    // 方法
    openLoginModal,
    closeLoginModal
  }
})