<template>
  <div class="admin-account-settings">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">账户设置</h2>
      <p class="page-description">管理您的账户安全和偏好设置</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧设置菜单 -->
      <el-col :span="6">
        <el-card class="settings-menu" shadow="hover">
          <el-menu
            :default-active="activeTab"
            @select="handleMenuSelect"
            class="settings-menu-list"
          >
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </el-menu-item>
            <el-menu-item index="notifications">
              <el-icon><Bell /></el-icon>
              <span>通知设置</span>
            </el-menu-item>
            <el-menu-item index="preferences">
              <el-icon><Setting /></el-icon>
              <span>偏好设置</span>
            </el-menu-item>
            <el-menu-item index="privacy">
              <el-icon><View /></el-icon>
              <span>隐私设置</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <!-- 右侧设置内容 -->
      <el-col :span="18">
        <!-- 安全设置 -->
        <el-card v-show="activeTab === 'security'" class="settings-content" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>安全设置</span>
            </div>
          </template>

          <div class="security-settings">
            <!-- 密码设置 -->
            <div class="setting-item">
              <div class="setting-info">
                <h4>登录密码</h4>
                <p>定期更换密码可以提高账户安全性</p>
              </div>
              <div class="setting-action">
                <el-button type="primary" @click="goToChangePassword">
                  修改密码
                </el-button>
              </div>
            </div>

            <el-divider />

            <!-- 两步验证 -->
            <div class="setting-item">
              <div class="setting-info">
                <h4>两步验证</h4>
                <p>启用两步验证可以大大提高账户安全性</p>
              </div>
              <div class="setting-action">
                <el-switch
                  v-model="securitySettings.twoFactorAuth"
                  @change="handleTwoFactorChange"
                  :loading="loading.twoFactor"
                />
              </div>
            </div>

            <el-divider />

            <!-- 登录设备管理 -->
            <div class="setting-item">
              <div class="setting-info">
                <h4>登录设备</h4>
                <p>管理已登录的设备，可以远程注销可疑设备</p>
              </div>
              <div class="setting-action">
                <el-button @click="showLoginDevices">
                  管理设备
                </el-button>
              </div>
            </div>

            <el-divider />

            <!-- 登录日志 -->
            <div class="setting-item">
              <div class="setting-info">
                <h4>登录日志</h4>
                <p>查看最近的登录记录和异常登录提醒</p>
              </div>
              <div class="setting-action">
                <el-button @click="showLoginLogs">
                  查看日志
                </el-button>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 通知设置 -->
        <el-card v-show="activeTab === 'notifications'" class="settings-content" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>通知设置</span>
            </div>
          </template>

          <div class="notification-settings">
            <el-form :model="notificationSettings" label-width="150px">
              <el-form-item label="邮件通知">
                <el-switch v-model="notificationSettings.emailNotification" />
                <p class="setting-desc">接收系统重要通知邮件</p>
              </el-form-item>

              <el-form-item label="短信通知">
                <el-switch v-model="notificationSettings.smsNotification" />
                <p class="setting-desc">接收短信通知</p>
              </el-form-item>

              <el-form-item label="系统消息">
                <el-switch v-model="notificationSettings.systemAlert" />
                <p class="setting-desc">接收系统内消息通知</p>
              </el-form-item>

              <el-form-item label="安全提醒">
                <el-switch v-model="notificationSettings.securityAlert" />
                <p class="setting-desc">接收账户安全相关提醒</p>
              </el-form-item>

              <el-form-item label="营销邮件">
                <el-switch v-model="notificationSettings.marketingEmail" />
                <p class="setting-desc">接收营销推广邮件</p>
              </el-form-item>

              <el-form-item label="周报">
                <el-switch v-model="notificationSettings.weeklyReport" />
                <p class="setting-desc">接收每周数据报告</p>
              </el-form-item>

              <el-form-item>
                <el-button 
                  type="primary" 
                  @click="saveNotificationSettings"
                  :loading="loading.notification"
                >
                  保存设置
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>

        <!-- 偏好设置 -->
        <el-card v-show="activeTab === 'preferences'" class="settings-content" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>偏好设置</span>
            </div>
          </template>

          <div class="preference-settings">
            <el-form :model="preferenceSettings" label-width="150px">
              <el-form-item label="界面语言">
                <el-select v-model="preferenceSettings.language" style="width: 200px">
                  <el-option label="简体中文" value="zh-CN" />
                  <el-option label="English" value="en-US" />
                </el-select>
              </el-form-item>

              <el-form-item label="时区设置">
                <el-select v-model="preferenceSettings.timezone" style="width: 200px">
                  <el-option label="北京时间 (UTC+8)" value="Asia/Shanghai" />
                  <el-option label="东京时间 (UTC+9)" value="Asia/Tokyo" />
                  <el-option label="雅加达时间 (UTC+7)" value="Asia/Jakarta" />
                </el-select>
              </el-form-item>

              <el-form-item label="日期格式">
                <el-radio-group v-model="preferenceSettings.dateFormat">
                  <el-radio label="YYYY-MM-DD">2024-01-01</el-radio>
                  <el-radio label="MM/DD/YYYY">01/01/2024</el-radio>
                  <el-radio label="DD/MM/YYYY">01/01/2024</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="每页显示">
                <el-select v-model="preferenceSettings.pageSize" style="width: 120px">
                  <el-option label="10" :value="10" />
                  <el-option label="20" :value="20" />
                  <el-option label="50" :value="50" />
                  <el-option label="100" :value="100" />
                </el-select>
                <span class="setting-desc">条记录</span>
              </el-form-item>

              <el-form-item>
                <el-button 
                  type="primary" 
                  @click="savePreferenceSettings"
                  :loading="loading.preference"
                >
                  保存设置
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>

        <!-- 隐私设置 -->
        <el-card v-show="activeTab === 'privacy'" class="settings-content" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>隐私设置</span>
            </div>
          </template>

          <div class="privacy-settings">
            <el-form :model="privacySettings" label-width="150px">
              <el-form-item label="个人资料可见性">
                <el-radio-group v-model="privacySettings.profileVisibility">
                  <el-radio label="public">公开</el-radio>
                  <el-radio label="internal">内部可见</el-radio>
                  <el-radio label="private">仅自己可见</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="活动跟踪">
                <el-switch v-model="privacySettings.activityTracking" />
                <p class="setting-desc">允许跟踪用户活动</p>
              </el-form-item>

              <el-form-item label="数据共享">
                <el-switch v-model="privacySettings.dataSharing" />
                <p class="setting-desc">允许与第三方共享数据</p>
              </el-form-item>

              <el-form-item label="分析退出">
                <el-switch v-model="privacySettings.analyticsOptOut" />
                <p class="setting-desc">退出数据分析收集</p>
              </el-form-item>

              <el-form-item label="联系信息可见">
                <el-switch v-model="privacySettings.contactInfoVisible" />
                <p class="setting-desc">显示联系信息给其他用户</p>
              </el-form-item>

              <el-form-item>
                <el-button 
                  type="primary" 
                  @click="savePrivacySettings"
                  :loading="loading.privacy"
                >
                  保存设置
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 登录设备对话框 -->
    <el-dialog
      v-model="deviceDialogVisible"
      title="登录设备管理"
      width="800px"
    >
      <el-table :data="loginDevices" style="width: 100%">
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceType" label="设备类型" />
        <el-table-column prop="location" label="登录地点" />
        <el-table-column prop="lastActive" label="最后活跃" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'online' ? 'success' : 'info'">
              {{ scope.row.status === 'online' ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button
              v-if="!scope.row.current"
              size="small"
              type="danger"
              @click="logoutDevice(scope.row.id)"
            >
              注销
            </el-button>
            <el-tag v-else type="success" size="small">当前设备</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 登录日志对话框 -->
    <el-dialog
      v-model="logDialogVisible"
      title="登录日志"
      width="800px"
    >
      <el-table :data="loginLogs" style="width: 100%">
        <el-table-column prop="loginTime" label="登录时间" />
        <el-table-column prop="ip" label="IP地址" />
        <el-table-column prop="location" label="登录地点" />
        <el-table-column prop="device" label="设备信息" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
              {{ scope.row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Lock, Bell, Setting, View } from '@element-plus/icons-vue'
import { adminProfileApi } from '@/api/admin/profile'

/**
 * 组件状态
 */
const router = useRouter()
const activeTab = ref('security')
const deviceDialogVisible = ref(false)
const logDialogVisible = ref(false)

/**
 * 加载状态
 */
const loading = reactive({
  twoFactor: false,
  notification: false,
  preference: false,
  privacy: false
})

/**
 * 安全设置
 */
const securitySettings = reactive({
  twoFactorAuth: false,
  loginNotification: true,
  sessionTimeout: 30,
  allowMultipleLogin: false,
  ipWhitelist: [] as string[]
})

/**
 * 通知设置
 */
const notificationSettings = reactive({
  emailNotification: true,
  smsNotification: false,
  systemAlert: true,
  securityAlert: true,
  marketingEmail: false,
  weeklyReport: true
})

/**
 * 偏好设置
 */
const preferenceSettings = reactive({
  language: 'zh-CN',
  timezone: 'Asia/Shanghai',
  dateFormat: 'YYYY-MM-DD',
  theme: 'light',
  pageSize: 20,
  autoSave: true
})

/**
 * 隐私设置
 */
const privacySettings = reactive({
  profileVisibility: 'internal',
  activityTracking: true,
  dataSharing: false,
  analyticsOptOut: false,
  contactInfoVisible: true
})

/**
 * 登录设备数据
 */
const loginDevices = ref([
  {
    id: '1',
    deviceName: 'Windows PC',
    deviceType: '桌面端',
    location: '北京市',
    lastActive: '2024-01-15 14:30',
    status: 'online',
    current: true
  },
  {
    id: '2',
    deviceName: 'iPhone 15',
    deviceType: '移动端',
    location: '上海市',
    lastActive: '2024-01-14 09:15',
    status: 'offline',
    current: false
  }
])

/**
 * 登录日志数据
 */
const loginLogs = ref([
  {
    loginTime: '2024-01-15 14:30:25',
    ip: '192.168.1.100',
    location: '北京市',
    device: 'Windows 11 / Chrome 120',
    status: 'success'
  },
  {
    loginTime: '2024-01-14 09:15:42',
    ip: '192.168.1.101',
    location: '上海市',
    device: 'iOS 17 / Safari',
    status: 'success'
  },
  {
    loginTime: '2024-01-13 22:45:18',
    ip: '192.168.1.102',
    location: '广州市',
    device: 'Android 14 / Chrome 119',
    status: 'failed'
  }
])

/**
 * 处理菜单选择
 */
const handleMenuSelect = (index: string) => {
  activeTab.value = index
}

/**
 * 跳转到修改密码页面
 */
const goToChangePassword = () => {
  router.push('/admin/change-password')
}

/**
 * 处理两步验证开关
 */
const handleTwoFactorChange = async (value: boolean) => {
  try {
    loading.twoFactor = true
    
    if (value) {
      await ElMessageBox.confirm(
        '启用两步验证后，每次登录都需要输入验证码。确定要启用吗？',
        '启用两步验证',
        {
          confirmButtonText: '确定启用',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
    }

    const response = await adminProfileApi.updateSecuritySettings({
      twoFactorAuth: value,
      loginNotification: securitySettings.loginNotification,
      sessionTimeout: securitySettings.sessionTimeout,
      allowMultipleLogin: securitySettings.allowMultipleLogin,
      ipWhitelist: securitySettings.ipWhitelist
    })

    if (response.success) {
      ElMessage.success(value ? '两步验证已启用' : '两步验证已关闭')
    } else {
      securitySettings.twoFactorAuth = !value
      ElMessage.error(response.message || '设置失败')
    }
  } catch {
    securitySettings.twoFactorAuth = !value
  } finally {
    loading.twoFactor = false
  }
}

/**
 * 显示登录设备
 */
const showLoginDevices = () => {
  deviceDialogVisible.value = true
}

/**
 * 显示登录日志
 */
const showLoginLogs = () => {
  logDialogVisible.value = true
}

/**
 * 注销设备
 */
const logoutDevice = async (deviceId: string) => {
  try {
    await ElMessageBox.confirm(
      '确定要注销该设备吗？该设备将被强制下线。',
      '注销设备',
      {
        confirmButtonText: '确定注销',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 从列表中移除设备
    const index = loginDevices.value.findIndex(device => device.id === deviceId)
    if (index > -1) {
      loginDevices.value.splice(index, 1)
    }
    
    ElMessage.success('设备已注销')
  } catch {
    // 用户取消操作
  }
}

/**
 * 保存通知设置
 */
const saveNotificationSettings = async () => {
  try {
    loading.notification = true
    
    const response = await adminProfileApi.updateNotificationSettings(notificationSettings)
    
    if (response.success) {
      ElMessage.success('通知设置已保存')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存通知设置失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.notification = false
  }
}

/**
 * 保存偏好设置
 */
const savePreferenceSettings = async () => {
  try {
    loading.preference = true
    
    const response = await adminProfileApi.updatePreferenceSettings(preferenceSettings)
    
    if (response.success) {
      ElMessage.success('偏好设置已保存')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存偏好设置失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.preference = false
  }
}

/**
 * 保存隐私设置
 */
const savePrivacySettings = async () => {
  try {
    loading.privacy = true
    
    const response = await adminProfileApi.updatePrivacySettings(privacySettings)
    
    if (response.success) {
      ElMessage.success('隐私设置已保存')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存隐私设置失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.privacy = false
  }
}

/**
 * 加载设置数据
 */
const loadSettings = async () => {
  try {
    const response = await adminProfileApi.getAccountSettings()
    
    if (response.success) {
      const { security, notification, preference, privacy } = response.data
      
      Object.assign(securitySettings, security)
      Object.assign(notificationSettings, notification)
      Object.assign(preferenceSettings, preference)
      Object.assign(privacySettings, privacy)
    }
  } catch (error) {
    console.error('加载设置失败:', error)
  }
}

/**
 * 组件挂载时加载数据
 */
onMounted(() => {
  loadSettings()
})
</script>

<style scoped>
.admin-account-settings {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.page-description {
  color: #909399;
  margin: 0;
}

.settings-menu {
  height: fit-content;
}

.settings-menu-list {
  border: none;
}

.settings-content {
  min-height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.security-settings,
.notification-settings,
.preference-settings,
.privacy-settings {
  padding: 10px 0;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
}

.setting-info h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.setting-info p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.setting-action {
  flex-shrink: 0;
}

.setting-desc {
  margin: 5px 0 0 0 !important;
  font-size: 12px;
  color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-account-settings :deep(.el-col-6) {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .admin-account-settings :deep(.el-col-18) {
    width: 100%;
  }
  
  .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>