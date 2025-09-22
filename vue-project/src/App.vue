<script setup lang="ts">
import { RouterView, useRoute } from 'vue-router'
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import Header from './components/Header.vue'
import Footer from './components/Footer.vue'
import OnlineConsultation from './components/OnlineConsultation.vue'

/**
 * 当前路由信息
 */
const route = useRoute()

/**
 * 显示Header和Footer的状态
 */
const showHeaderFooter = ref(true)

/**
 * 判断是否为管理员相关页面（包括登录页和后台管理页面）
 * @returns {boolean} 如果是管理员相关页面返回true，否则返回false
 */
const isAdminPage = computed(() => {
  return route.path.startsWith('/admin')
})

/**
 * 监听路由变化，更新Header/Footer显示状态
 */
watch(() => route.path, (newPath) => {
  const shouldShow = !newPath.startsWith('/admin')
  // 只有当状态真正需要改变时才更新，避免不必要的重新挂载
  if (showHeaderFooter.value !== shouldShow) {
    showHeaderFooter.value = shouldShow
    // 路由变化处理
  }
}, { immediate: true })

/**
 * 组件挂载时初始化状态
 */
onMounted(() => {
  // 初始化状态
  showHeaderFooter.value = !route.path.startsWith('/admin')
})

/**
 * 组件卸载时清理
 */
onUnmounted(() => {
  // 清理工作（如果需要）
})
</script>

<template>
  <div id="app">
    <Header v-if="showHeaderFooter" />
    <RouterView />
    <Footer v-if="showHeaderFooter" />
    <!-- 在线咨询组件 - 仅在非管理员页面显示 -->
    <OnlineConsultation v-if="showHeaderFooter" />
  </div>
</template>

<style>
/* 全局样式变量 */
:root {
  --primary-color: #2563eb;
  --secondary-color: #64748b;
  --accent-color: #f59e0b;
  --text-primary: #1f2937;
  --text-secondary: #6b7280;
  --bg-primary: #ffffff;
  --bg-secondary: #f8fafc;
  --border-color: #e5e7eb;
}

/* Tailwind CSS */
@tailwind base;
@tailwind components;
@tailwind utilities;

/* 基础样式 */
body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  line-height: 1.6;
  color: var(--text-primary);
  background-color: var(--bg-primary);
}

/* 按钮样式 */
.btn-primary {
  @apply bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg transition-colors duration-200;
}

.btn-secondary {
  @apply bg-gray-200 hover:bg-gray-300 text-gray-800 font-medium py-2 px-4 rounded-lg transition-colors duration-200;
}

/* 卡片样式 */
.card {
  @apply bg-white rounded-lg shadow-md p-6 border border-gray-200;
}

/* 动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in-up {
  animation: fadeInUp 0.6s ease-out;
}


</style>
