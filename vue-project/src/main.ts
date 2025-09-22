import { createApp } from 'vue'
import { createPinia } from 'pinia'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 引入权限指令
import permissionDirective from './directives/permission'

import App from './App.vue'
import router from './router'
import './assets/css/admin.css'
import './assets/css/element-override.css' // 覆盖Element Plus默认样式

// 引入系统配置store
import { useSystemStore } from './stores/system'
// 引入认证状态store
import { useAuthStore } from './stores/auth'

const app = createApp(App)

// 注册Element Plus
app.use(ElementPlus)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册权限指令
app.directive('permission', permissionDirective)

app.use(createPinia())
app.use(router)

// 应用启动后立即预加载系统配置和恢复用户登录状态
app.mount('#app')

// 预加载系统配置，确保Logo在首次访问时就能显示
const systemStore = useSystemStore()
systemStore.loadSystemConfig().then(() => {
  // 应用启动时系统配置预加载完成
}).catch((error) => {
  console.error('❌ 应用启动时系统配置预加载失败:', error)
})

// 恢复用户登录状态
const authStore = useAuthStore()
authStore.restoreAuth().then((restored) => {
  if (restored) {
    console.log('✅ 用户登录状态恢复成功') // 调试日志
  } else {
    console.log('⚠️ 未找到有效的登录状态') // 调试日志
  }
}).catch((error) => {
  console.error('❌ 恢复用户登录状态失败:', error)
})
