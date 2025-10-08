<template>
  <div class="system-settings">
    <div class="page-header">
      <h1><i class="fas fa-cog"></i> 系统设置</h1>
      <p>配置系统基本参数和网站信息</p>
    </div>

    <!-- 系统设置内容 -->
    <div class="settings-container">

      <div class="settings-section">
        <h3><i class="fas fa-globe"></i> 网站基本设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <label for="siteName">系统名称</label>
            <input type="text" id="siteName" v-model="settings.siteName" placeholder="请输入系统名称">
          </div>
          <div class="setting-item">
            <label for="systemLogo">系统Logo</label>
            <el-upload
              class="logo-uploader"
              :show-file-list="false"
              :on-success="handleLogoSuccess"
              :before-upload="beforeLogoUpload"
              :on-change="handleLogoChange"
              action="#"
              :auto-upload="false"
            >
              <img v-if="settings.systemLogo" :src="getImageUrl(settings.systemLogo)" class="logo" />
              <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-hint">支持PNG、JPG格式，建议尺寸200x200像素，文件大小不超过2MB</div>
          </div>
          <div class="setting-item">
            <label for="siteDescription">网站描述</label>
            <textarea id="siteDescription" v-model="settings.siteDescription" rows="3" placeholder="请输入网站描述"></textarea>
          </div>
          <div class="setting-item">
            <label for="systemCopyright">版权信息</label>
            <input type="text" id="systemCopyright" v-model="settings.systemCopyright" placeholder="请输入版权信息">
          </div>
        </div>
      </div>

      <div class="settings-section">
        <h3><i class="fas fa-address-book"></i> 联系信息设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <label for="contactEmail">联系邮箱</label>
            <input type="email" id="contactEmail" v-model="settings.contactEmail" placeholder="请输入联系邮箱">
          </div>
          <div class="setting-item">
            <label for="contactPhone">联系电话</label>
            <input type="text" id="contactPhone" v-model="settings.contactPhone" placeholder="请输入联系电话">
          </div>
          <div class="setting-item">
            <label for="contactAddress">联系地址</label>
            <textarea id="contactAddress" v-model="settings.contactAddress" rows="2" placeholder="请输入联系地址"></textarea>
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

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'
import systemApi from '@/api/modules/system'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 路由相关
const router = useRouter()
const adminAuthStore = useAdminAuthStore()



// 系统设置数据
const settings = ref({
  siteName: '产教融合平台',
  systemLogo: '/images/logo.png',
  siteDescription: '促进中印尼教育合作与人才交流的桥梁',
  systemCopyright: '© 2024 中印尼国际产教融合信息平台 版权所有',
  contactEmail: 'contact@example.com',
  contactPhone: '+86 10 12345678',
  contactAddress: '湖北省武汉市洪山区花山街道花城大道软件新城2期b13栋'
})

// 系统配置数据
const configs = ref([])
const configsLoading = ref(false)
const configsPagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// 文件上传处理
const handleLogoSuccess = (response, uploadFile) => {
  // handleLogoSuccess不再需要处理URL，因为handleLogoChange已经处理了
  // 这里只是Element Plus上传组件的成功回调，实际的URL设置在handleLogoChange中完成
}

const handleLogoChange = async (uploadFile) => {
  console.log('=== 系统Logo上传事件触发 ===')
  console.log('uploadFile对象:', uploadFile)
  console.log('uploadFile.raw存在:', !!uploadFile.raw)
  console.log('uploadFile状态:', uploadFile.status)
  console.log('当前systemLogo:', settings.value.systemLogo)
  
  if (uploadFile.raw) {
    try {
      // 创建FormData对象
      const formData = new FormData()
      formData.append('file', uploadFile.raw)
      formData.append('directory', 'system-logos')
      
      console.log('准备上传系统Logo文件:', uploadFile.raw.name)
      console.log('文件大小:', uploadFile.raw.size)
      console.log('文件类型:', uploadFile.raw.type)
      
      // 获取管理员认证头信息
      const headers = {}
      
      if (adminAuthStore.adminToken) {
        headers['Authorization'] = `Bearer ${adminAuthStore.adminToken}`
      }
      
      console.log('发送上传请求...')
      
      // 上传文件到服务器
      const response = await fetch('http://localhost:8080/api/files/upload', {
        method: 'POST',
        headers: headers,
        body: formData
      })
      
      console.log('系统Logo上传响应状态:', response.status)
      
      if (response.ok) {
        const result = await response.json()
        console.log('系统Logo上传响应数据:', result)
        
        if (result.code === 200) {
          // 处理服务器返回的数据格式
          let logoUrl = ''
          if (result.data && result.data.fileUrl) {
            logoUrl = result.data.fileUrl
          } else if (result.data && typeof result.data === 'string') {
            logoUrl = result.data
          } else if (typeof result === 'string') {
            logoUrl = result
          }
          
          console.log('解析得到的Logo URL:', logoUrl)
          
          if (logoUrl) {
            // 如果之前有blob URL，先清理
            if (settings.value.systemLogo && settings.value.systemLogo.startsWith('blob:')) {
              URL.revokeObjectURL(settings.value.systemLogo)
            }
            
            // 设置新的Logo URL
            settings.value.systemLogo = logoUrl
            console.log('系统Logo URL已更新:', settings.value.systemLogo)
            ElMessage.success('系统Logo上传成功')
          } else {
            throw new Error('服务器返回的Logo URL为空')
          }
        } else {
          console.error('上传失败，服务器返回:', result)
          ElMessage.error(result.message || '系统Logo上传失败')
        }
      } else {
        const errorText = await response.text()
        console.error('上传失败响应:', errorText)
        throw new Error('上传失败')
      }
    } catch (error) {
      console.error('系统Logo上传失败:', error)
      ElMessage.error('系统Logo上传失败，请重试')
    }
  } else {
    console.log('uploadFile.raw不存在，跳过上传')
  }
}

const beforeLogoUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('Logo必须是JPG或PNG格式!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('Logo大小不能超过2MB!')
    return false
  }
  return true
}

// 图片路径处理函数
const getImageUrl = (relativePath) => {
  if (!relativePath || typeof relativePath !== 'string') return ''
  if (relativePath.startsWith('http') || relativePath.startsWith('blob:')) {
    return relativePath
  }
  return `/api/files/${relativePath}`
}





// 加载系统配置
const loadConfigs = async () => {
  try {
    configsLoading.value = true
    const params = {
      current: configsPagination.value.current,
      size: configsPagination.value.size
    }
    const response = await systemApi.getConfigs(params)
    configs.value = response.list || []
    configsPagination.value.total = response.total || 0
  } catch (error) {
    console.error('加载系统配置失败:', error)
    // 加载系统配置失败处理
  } finally {
    configsLoading.value = false
  }
}

// 加载现有设置值
const loadCurrentSettings = async () => {
  try {
    const configKeys = ['system_name', 'system_logo', 'site_description', 'system_copyright', 'contact_email', 'contact_phone', 'contact_address']
    const settingsMap = {
      'system_name': 'siteName',
      'system_logo': 'systemLogo',
      'site_description': 'siteDescription',
      'system_copyright': 'systemCopyright',
      'contact_email': 'contactEmail',
      'contact_phone': 'contactPhone',
      'contact_address': 'contactAddress'
    }
    
    for (const key of configKeys) {
      try {
        const config = await systemApi.getConfigByKey(key)
        if (config && config.configValue && settingsMap[key]) {
          settings.value[settingsMap[key]] = config.configValue
        }
      } catch (error) {
        console.warn(`获取配置 ${key} 失败:`, error)
        // 如果获取失败，保持默认值
      }
    }
  } catch (error) {
    console.error('加载当前设置失败:', error)
  }
}

// 保存设置
const saveSettings = async () => {
  try {
    // 获取需要更新的配置键
    const configKeys = ['system_name', 'system_logo', 'site_description', 'system_copyright', 'contact_email', 'contact_phone', 'contact_address']
    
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
    const settingsMap = {
      'system_name': settings.value.siteName,
      'system_logo': settings.value.systemLogo,
      'site_description': settings.value.siteDescription,
      'system_copyright': settings.value.systemCopyright,
      'contact_email': settings.value.contactEmail,
      'contact_phone': settings.value.contactPhone,
      'contact_address': settings.value.contactAddress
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
      ElMessage.success('系统设置保存成功！')
    } else {
      ElMessage.warning('没有找到可更新的配置项')
    }
  } catch (error) {
    console.error('保存设置失败:', error)
    ElMessage.error('保存设置失败，请稍后重试')
  }
}

// 重置设置
const resetSettings = () => {
  if (confirm('确定要重置所有设置吗？')) {
    settings.value = {
      siteName: '产教融合平台',
      systemLogo: '/images/logo.png',
      siteDescription: '促进中印尼教育合作与人才交流的桥梁',
      systemCopyright: '© 2024 中印尼国际产教融合信息平台 版权所有',
      contactEmail: 'contact@example.com',
      contactPhone: '+86 10 12345678',
      contactAddress: '湖北省武汉市洪山区花山街道花城大道软件新城2期b13栋'
    }
  }
}



/**
 * 检查管理员权限
 */
const checkAdminAccess = async () => {
  await adminAuthStore.restoreFromStorage()
  
  if (!adminAuthStore.isAdminLoggedIn) {
    router.push('/admin/login')
  }
}

// 组件挂载时加载数据
onMounted(async () => {
  await checkAdminAccess()
  await loadConfigs()
  await loadCurrentSettings()
  // 系统设置页面已加载
})
</script>

<style scoped>
.system-settings {
  padding: 30px;
  background: #f8f9fa;
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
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
  margin-bottom: 30px;
}

.settings-section h3 {
  color: #2c3e50;
  margin: 0 0 20px 0;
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
}

.setting-item input,
.setting-item textarea {
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
}

/* Logo上传样式 */
.logo-uploader .logo {
  width: 178px;
  height: 178px;
  display: block;
}

.logo-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.logo-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.upload-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  text-align: left;
}

.setting-item input:focus,
.setting-item textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.settings-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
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
  .system-management {
    padding: 15px;
  }
  
  .tabs {
    flex-direction: column;
  }
  
  .tab {
    text-align: center;
  }
  
  .actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    justify-content: center;
  }
  
  .search-box input {
    width: 100%;
  }
  
  .settings-grid {
    grid-template-columns: 1fr;
  }
  
  .settings-actions {
    flex-direction: column;
  }
  
  .modal-content {
    width: 95%;
    margin: 20px;
  }
}
</style>