<template>
  <div class="system-settings">
    <div class="page-header">
      <h1><i class="fas fa-cog"></i> 系统设置</h1>
      <p>配置系统基本参数和网站信息</p>
    </div>

    <div class="settings-container">
      <div class="settings-section">
        <h3><i class="fas fa-globe"></i> 网站基本设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <label for="siteName">网站名称</label>
            <input type="text" id="siteName" v-model="settings.siteName" placeholder="请输入网站名称">
          </div>
          <div class="setting-item">
            <label for="siteDescription">网站描述</label>
            <textarea id="siteDescription" v-model="settings.siteDescription" rows="3" placeholder="请输入网站描述"></textarea>
          </div>
          <div class="setting-item">
            <label for="contactEmail">联系邮箱</label>
            <input type="email" id="contactEmail" v-model="settings.contactEmail" placeholder="请输入联系邮箱">
          </div>
          <div class="setting-item">
            <label for="contactPhone">联系电话</label>
            <input type="text" id="contactPhone" v-model="settings.contactPhone" placeholder="请输入联系电话">
          </div>
          <div class="setting-item">
            <label for="siteKeywords">网站关键词</label>
            <input type="text" id="siteKeywords" v-model="settings.siteKeywords" placeholder="请输入网站关键词，用逗号分隔">
          </div>
          <div class="setting-item">
            <label for="siteUrl">网站地址</label>
            <input type="url" id="siteUrl" v-model="settings.siteUrl" placeholder="请输入网站地址">
          </div>
        </div>
      </div>

      <div class="settings-section">
        <h3><i class="fas fa-envelope"></i> 邮件设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <label for="smtpHost">SMTP服务器</label>
            <input type="text" id="smtpHost" v-model="settings.smtpHost" placeholder="请输入SMTP服务器地址">
          </div>
          <div class="setting-item">
            <label for="smtpPort">SMTP端口</label>
            <input type="number" id="smtpPort" v-model="settings.smtpPort" placeholder="请输入SMTP端口">
          </div>
          <div class="setting-item">
            <label for="smtpUser">SMTP用户名</label>
            <input type="text" id="smtpUser" v-model="settings.smtpUser" placeholder="请输入SMTP用户名">
          </div>
          <div class="setting-item">
            <label for="smtpPassword">SMTP密码</label>
            <input type="password" id="smtpPassword" v-model="settings.smtpPassword" placeholder="请输入SMTP密码">
          </div>
        </div>
      </div>

      <div class="settings-section">
        <h3><i class="fas fa-shield-alt"></i> 安全设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <label for="sessionTimeout">会话超时时间（分钟）</label>
            <input type="number" id="sessionTimeout" v-model="settings.sessionTimeout" placeholder="请输入会话超时时间">
          </div>
          <div class="setting-item">
            <label for="maxLoginAttempts">最大登录尝试次数</label>
            <input type="number" id="maxLoginAttempts" v-model="settings.maxLoginAttempts" placeholder="请输入最大登录尝试次数">
          </div>
          <div class="setting-item">
            <label class="checkbox-label">
              <input type="checkbox" v-model="settings.enableTwoFactor">
              <span>启用双因素认证</span>
            </label>
          </div>
          <div class="setting-item">
            <label class="checkbox-label">
              <input type="checkbox" v-model="settings.enableCaptcha">
              <span>启用验证码</span>
            </label>
          </div>
        </div>
      </div>

      <div class="settings-actions">
        <button class="btn btn-secondary" @click="resetSettings">
          <i class="fas fa-undo"></i> 重置
        </button>
        <button class="btn btn-primary" @click="saveSettings">
          <i class="fas fa-save"></i> 保存设置
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { systemApi } from '@/api/modules/system'

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 系统设置数据
const settings = ref({
  siteName: '中印尼国际产教融合信息平台',
  siteDescription: '促进中印尼教育合作与人才交流的桥梁',
  contactEmail: 'contact@example.com',
  contactPhone: '+86 10 12345678',
  siteKeywords: '产教融合,中印尼合作,职业教育,国际交流',
  siteUrl: 'https://www.example.com',
  smtpHost: 'smtp.example.com',
  smtpPort: 587,
  smtpUser: 'noreply@example.com',
  smtpPassword: '',
  sessionTimeout: 30,
  maxLoginAttempts: 5,
  enableTwoFactor: false,
  enableCaptcha: true
})

// 原始设置备份
const originalSettings = ref({
  siteName: '中印尼国际产教融合信息平台',
  siteDescription: '促进中印尼教育合作与人才交流的桥梁',
  contactEmail: 'contact@example.com',
  contactPhone: '+86 10 12345678',
  siteKeywords: '产教融合,中印尼合作,职业教育,国际交流',
  siteUrl: 'https://www.example.com',
  smtpHost: 'smtp.example.com',
  smtpPort: 587,
  smtpUser: 'noreply@example.com',
  smtpPassword: '',
  sessionTimeout: 30,
  maxLoginAttempts: 5,
  enableTwoFactor: false,
  enableCaptcha: true
})

/**
 * 保存设置
 */
const saveSettings = async () => {
  try {
    // 获取需要更新的配置键
    const configKeys = ['site_name', 'site_description', 'contact_email', 'contact_phone', 'site_keywords', 'site_url']
    
    // 获取现有配置数据
    const existingConfigs = []
    for (const key of configKeys) {
      try {
        const config = await systemApi.getConfigByKey(key)
        if (config) {
          existingConfigs.push(config)
        }
      } catch (error) {
        console.warn(`获取配置 ${key} 失败:`, error)
      }
    }
    
    // 构建更新数据，使用完整的SystemConfig对象格式
    const configsToUpdate = []
    const settingsMap: {[key: string]: string} = {
      'site_name': settings.value.siteName,
      'site_description': settings.value.siteDescription,
      'contact_email': settings.value.contactEmail,
      'contact_phone': settings.value.contactPhone,
      'site_keywords': settings.value.siteKeywords,
      'site_url': settings.value.siteUrl
    }
    
    for (const config of existingConfigs) {
      if (settingsMap.hasOwnProperty(config.configKey)) {
        configsToUpdate.push({
          id: config.id,
          configKey: config.configKey,
          configValue: settingsMap[config.configKey],
          configName: config.configName,
          description: config.description,
          configType: config.configType,
          isSystem: config.isSystem,
          sort: config.sort,
          status: config.status,
          remark: config.remark
        })
      }
    }
    
    if (configsToUpdate.length > 0) {
      await systemApi.batchUpdateConfigs(configsToUpdate)
      
      // 更新原始设置备份
      originalSettings.value = { ...settings.value }
      
      // 设置已保存
    } else {
      // 没有找到可更新的配置项
    }
  } catch (error) {
    console.error('保存设置失败:', error)
    // 将error转换为any类型来访问其属性
    const err = error as any
    // 保存设置失败处理
  }
}

/**
 * 重置设置
 */
const resetSettings = () => {
  if (confirm('确定要重置所有设置吗？这将恢复到上次保存的状态。')) {
    settings.value = { ...originalSettings.value }
  }
}

/**
 * 检查管理员权限
 */
const checkAdminAccess = async () => {
  await adminAuthStore.restoreFromStorage()
  
  if (!adminAuthStore.isAdminLoggedIn) {
    router.push('/admin/login')
    return
  }
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  await checkAdminAccess()
  // 备份原始设置
  originalSettings.value = { ...settings.value }
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.system-settings {
  padding: 30px;
  background: #f8f9fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e9ecef;
}

.page-header h1 {
  color: #2c3e50;
  margin: 0 0 10px 0;
  font-size: 2rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-header p {
  color: #6c757d;
  margin: 0;
  font-size: 16px;
}

.settings-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.settings-section {
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #e9ecef;
}

.settings-section:last-of-type {
  border-bottom: none;
  margin-bottom: 30px;
}

.settings-section h3 {
  color: #2c3e50;
  margin: 0 0 25px 0;
  font-size: 1.25rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.setting-item {
  display: flex;
  flex-direction: column;
}

.setting-item label {
  font-weight: 500;
  margin-bottom: 8px;
  color: #2c3e50;
  font-size: 14px;
}

.setting-item input,
.setting-item textarea {
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
}

.setting-item input:focus,
.setting-item textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.checkbox-label {
  display: flex !important;
  flex-direction: row !important;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-size: 14px;
  margin-bottom: 0 !important;
}

.checkbox-label input[type="checkbox"] {
  width: auto;
  margin: 0;
  padding: 0;
}

.settings-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e9ecef;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

@media (max-width: 768px) {
  .system-settings {
    padding: 15px;
  }
  
  .settings-container {
    padding: 20px;
  }
  
  .settings-grid {
    grid-template-columns: 1fr;
  }
  
  .settings-actions {
    flex-direction: column;
  }
}
</style>