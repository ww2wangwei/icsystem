import type { DirectiveBinding } from 'vue';
import { useAuthStore } from '@/stores/auth';
import { useAdminAuthStore } from '@/stores/adminAuth';

/**
 * 权限指令
 * 用法：v-permission="'ADMIN'"
 * 或者：v-permission="['ADMIN', 'SUPER_ADMIN']"
 */
export default {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    // 获取指令的值（所需权限）
    const { value } = binding;
    
    // 判断是否是管理后台
    const isAdmin = window.location.pathname.startsWith('/admin');
    
    // 获取用户权限
    let hasPermission = false;
    
    if (isAdmin) {
      const adminAuthStore = useAdminAuthStore();
      
      // 如果是超级管理员，拥有所有权限
      if (adminAuthStore.isSuperAdmin) {
        hasPermission = true;
      } else if (typeof value === 'string') {
        // 单个权限
        hasPermission = adminAuthStore.hasPermission(value);
      } else if (Array.isArray(value)) {
        // 多个权限（任一满足）
        hasPermission = adminAuthStore.hasAnyPermission(value);
      }
    } else {
      const authStore = useAuthStore();
      
      // 检查普通用户权限
      if (typeof value === 'string') {
        // 单个权限
        hasPermission = authStore.hasPermission ? authStore.hasPermission(value) : false;
      } else if (Array.isArray(value)) {
        // 多个权限（任一满足）
        hasPermission = authStore.hasAnyPermission ? authStore.hasAnyPermission(value) : false;
      }
    }
    
    // 如果没有权限，则隐藏元素
    if (!hasPermission) {
      el.style.display = 'none';
    }
  }
};