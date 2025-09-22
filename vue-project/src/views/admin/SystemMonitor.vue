<template>
  <div class="system-monitor">
    <div class="page-header">
      <h1><i class="fas fa-chart-line"></i> 系统监控</h1>
      <p>实时监控系统运行状态和性能指标</p>
    </div>

    <div class="monitor-container" v-if="!monitorLoading">
      <!-- 系统概览 -->
      <div class="overview-section">
        <h2><i class="fas fa-tachometer-alt"></i> 系统概览</h2>
        <div class="overview-grid">
          <div class="overview-card">
            <div class="card-icon cpu">
              <i class="fas fa-microchip"></i>
            </div>
            <div class="card-content">
              <h3>CPU使用率</h3>
              <div class="metric-value">{{ monitorData?.cpu?.usage || 0 }}%</div>
              <div class="metric-status" :class="getCpuStatus(monitorData?.cpu?.usage)">{{ getCpuStatusText(monitorData?.cpu?.usage) }}</div>
            </div>
          </div>

          <div class="overview-card">
            <div class="card-icon memory">
              <i class="fas fa-memory"></i>
            </div>
            <div class="card-content">
              <h3>内存使用</h3>
              <div class="metric-value">{{ formatBytes(monitorData?.memory?.used) }} / {{ formatBytes(monitorData?.memory?.total) }}</div>
              <div class="metric-status" :class="getMemoryStatus(monitorData?.memory?.usagePercent)">{{ getMemoryStatusText(monitorData?.memory?.usagePercent) }}</div>
            </div>
          </div>

          <div class="overview-card">
            <div class="card-icon disk">
              <i class="fas fa-hdd"></i>
            </div>
            <div class="card-content">
              <h3>磁盘使用</h3>
              <div class="metric-value">{{ formatBytes(monitorData?.disk?.used) }} / {{ formatBytes(monitorData?.disk?.total) }}</div>
              <div class="metric-status" :class="getDiskStatus(monitorData?.disk?.usagePercent)">{{ getDiskStatusText(monitorData?.disk?.usagePercent) }}</div>
            </div>
          </div>

          <div class="overview-card">
            <div class="card-icon network">
              <i class="fas fa-network-wired"></i>
            </div>
            <div class="card-content">
              <h3>网络流量</h3>
              <div class="metric-value">↑{{ formatBytes(monitorData?.network?.sent) }} ↓{{ formatBytes(monitorData?.network?.received) }}</div>
              <div class="metric-status normal">正常</div>
            </div>
          </div>
        </div>
      </div>

      <!-- JVM信息 -->
      <div class="jvm-section">
        <h2><i class="fab fa-java"></i> JVM信息</h2>
        <div class="jvm-grid">
          <div class="jvm-card">
            <h3>堆内存</h3>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: getJvmHeapPercent() + '%' }"></div>
            </div>
            <div class="jvm-details">
              <span>已使用: {{ formatBytes(monitorData?.jvm?.heapUsed) }}</span>
              <span>总计: {{ formatBytes(monitorData?.jvm?.heapMax) }}</span>
            </div>
          </div>

          <div class="jvm-card">
            <h3>非堆内存</h3>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: getJvmNonHeapPercent() + '%' }"></div>
            </div>
            <div class="jvm-details">
              <span>已使用: {{ formatBytes(monitorData?.jvm?.nonHeapUsed) }}</span>
              <span>总计: {{ formatBytes(monitorData?.jvm?.nonHeapMax) }}</span>
            </div>
          </div>

          <div class="jvm-card">
            <h3>线程信息</h3>
            <div class="thread-info">
              <div class="thread-item">
                <span>活跃线程:</span>
                <span class="thread-count">{{ monitorData?.jvm?.threadCount || 0 }}</span>
              </div>
              <div class="thread-item">
                <span>峰值线程:</span>
                <span class="thread-count">{{ monitorData?.jvm?.peakThreadCount || 0 }}</span>
              </div>
            </div>
          </div>

          <div class="jvm-card">
            <h3>垃圾回收</h3>
            <div class="gc-info">
              <div class="gc-item" v-for="gc in monitorData?.jvm?.garbageCollectors" :key="gc.name">
                <span>{{ gc.name }}:</span>
                <span>{{ gc.collectionCount }}次 ({{ gc.collectionTime }}ms)</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据库连接池 -->
      <div class="database-section">
        <h2><i class="fas fa-database"></i> 数据库连接池</h2>
        <div class="database-grid">
          <div class="db-card">
            <h3>连接状态</h3>
            <div class="db-stats">
              <div class="db-stat">
                <span>活跃连接:</span>
                <span class="stat-value active">{{ monitorData?.database?.activeConnections || 0 }}</span>
              </div>
              <div class="db-stat">
                <span>空闲连接:</span>
                <span class="stat-value idle">{{ monitorData?.database?.idleConnections || 0 }}</span>
              </div>
              <div class="db-stat">
                <span>最大连接:</span>
                <span class="stat-value max">{{ monitorData?.database?.maxConnections || 0 }}</span>
              </div>
            </div>
          </div>

          <div class="db-card">
            <h3>连接池使用率</h3>
            <div class="progress-bar large">
              <div class="progress-fill" :style="{ width: getDatabaseUsagePercent() + '%' }"></div>
            </div>
            <div class="usage-text">{{ getDatabaseUsagePercent() }}%</div>
          </div>
        </div>
      </div>

      <!-- 系统告警 -->
      <div class="alerts-section" v-if="monitorData?.alerts && monitorData.alerts.length > 0">
        <h2><i class="fas fa-exclamation-triangle"></i> 系统告警</h2>
        <div class="alerts-list">
          <div class="alert-item" v-for="alert in monitorData.alerts" :key="alert.id" :class="alert.level">
            <div class="alert-icon">
              <i class="fas fa-exclamation-circle" v-if="alert.level === 'error'"></i>
              <i class="fas fa-exclamation-triangle" v-else-if="alert.level === 'warning'"></i>
              <i class="fas fa-info-circle" v-else></i>
            </div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-message">{{ alert.message }}</div>
              <div class="alert-time">{{ formatTime(alert.timestamp) }}</div>
            </div>
            <button class="alert-dismiss" @click="dismissAlert(alert.id)">
              <i class="fas fa-times"></i>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-container" v-if="monitorLoading">
      <div class="loading-spinner"></div>
      <p>正在加载监控数据...</p>
    </div>

    <!-- 刷新按钮 -->
    <div class="refresh-controls">
      <button class="btn btn-primary" @click="refreshMonitorData" :disabled="monitorLoading">
        <i class="fas fa-sync-alt" :class="{ 'fa-spin': monitorLoading }"></i>
        刷新数据
      </button>
      <div class="auto-refresh">
        <label>
          <input type="checkbox" v-model="autoRefresh" @change="toggleAutoRefresh">
          自动刷新 (30秒)
        </label>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'
import systemApi from '@/api/modules/system'

// 路由相关
const route = useRoute()
const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 监控数据
const monitorData = ref(null)
const monitorLoading = ref(false)
const autoRefresh = ref(false)
let refreshInterval = null

// 加载监控数据
const loadMonitorData = async () => {
  try {
    monitorLoading.value = true
    monitorData.value = await systemApi.getMonitorData()
  } catch (error) {
    console.error('加载监控数据失败:', error)
    // 加载监控数据失败处理
  } finally {
    monitorLoading.value = false
  }
}

// 刷新监控数据
const refreshMonitorData = () => {
  loadMonitorData()
}

// 切换自动刷新
const toggleAutoRefresh = () => {
  if (autoRefresh.value) {
    refreshInterval = setInterval(() => {
      loadMonitorData()
    }, 30000) // 30秒刷新一次
  } else {
    if (refreshInterval) {
      clearInterval(refreshInterval)
      refreshInterval = null
    }
  }
}

// 格式化字节数
const formatBytes = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 格式化时间
const formatTime = (timestamp) => {
  return new Date(timestamp).toLocaleString()
}

// 获取CPU状态
const getCpuStatus = (usage) => {
  if (usage > 80) return 'critical'
  if (usage > 60) return 'warning'
  return 'normal'
}

const getCpuStatusText = (usage) => {
  if (usage > 80) return '高负载'
  if (usage > 60) return '中等负载'
  return '正常'
}

// 获取内存状态
const getMemoryStatus = (usage) => {
  if (usage > 85) return 'critical'
  if (usage > 70) return 'warning'
  return 'normal'
}

const getMemoryStatusText = (usage) => {
  if (usage > 85) return '内存不足'
  if (usage > 70) return '内存紧张'
  return '正常'
}

// 获取磁盘状态
const getDiskStatus = (usage) => {
  if (usage > 90) return 'critical'
  if (usage > 80) return 'warning'
  return 'normal'
}

const getDiskStatusText = (usage) => {
  if (usage > 90) return '磁盘空间不足'
  if (usage > 80) return '磁盘空间紧张'
  return '正常'
}

// 获取JVM堆内存使用百分比
const getJvmHeapPercent = () => {
  const used = monitorData.value?.jvm?.heapUsed || 0
  const max = monitorData.value?.jvm?.heapMax || 1
  return Math.round((used / max) * 100)
}

// 获取JVM非堆内存使用百分比
const getJvmNonHeapPercent = () => {
  const used = monitorData.value?.jvm?.nonHeapUsed || 0
  const max = monitorData.value?.jvm?.nonHeapMax || 1
  return Math.round((used / max) * 100)
}

// 获取数据库连接池使用百分比
const getDatabaseUsagePercent = () => {
  const active = monitorData.value?.database?.activeConnections || 0
  const max = monitorData.value?.database?.maxConnections || 1
  return Math.round((active / max) * 100)
}

// 关闭告警
const dismissAlert = (alertId) => {
  if (monitorData.value?.alerts) {
    monitorData.value.alerts = monitorData.value.alerts.filter(alert => alert.id !== alertId)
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

// 组件挂载时加载数据
onMounted(async () => {
  await checkAdminAccess()
  await loadMonitorData()
  // 系统监控页面已加载
})

// 组件卸载时清理定时器
onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})
</script>

<style scoped>
.system-monitor {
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

.monitor-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

/* 系统概览样式 */
.overview-section h2 {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.5rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.overview-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 20px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.overview-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.card-icon.cpu {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-icon.memory {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.card-icon.disk {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.card-icon.network {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.card-content h3 {
  margin: 0 0 8px 0;
  color: #2c3e50;
  font-size: 14px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.metric-value {
  font-size: 24px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 4px;
}

.metric-status {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.metric-status.normal {
  background: #d4edda;
  color: #155724;
}

.metric-status.warning {
  background: #fff3cd;
  color: #856404;
}

.metric-status.critical {
  background: #f8d7da;
  color: #721c24;
}

/* JVM信息样式 */
.jvm-section h2 {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.5rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.jvm-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.jvm-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.jvm-card h3 {
  margin: 0 0 16px 0;
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 12px;
}

.progress-bar.large {
  height: 12px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s ease;
}

.jvm-details {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #6c757d;
}

.thread-info,
.gc-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.thread-item,
.gc-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.thread-count {
  font-weight: 600;
  color: #2c3e50;
}

/* 数据库样式 */
.database-section h2 {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.5rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.database-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.db-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.db-card h3 {
  margin: 0 0 16px 0;
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
}

.db-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.db-stat {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.stat-value {
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
}

.stat-value.active {
  background: #d4edda;
  color: #155724;
}

.stat-value.idle {
  background: #cce7ff;
  color: #004085;
}

.stat-value.max {
  background: #e2e3e5;
  color: #383d41;
}

.usage-text {
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-top: 8px;
}

/* 告警样式 */
.alerts-section h2 {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.5rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.alerts-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  background: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: flex-start;
  gap: 12px;
  border-left: 4px solid;
}

.alert-item.error {
  border-left-color: #dc3545;
}

.alert-item.warning {
  border-left-color: #ffc107;
}

.alert-item.info {
  border-left-color: #17a2b8;
}

.alert-icon {
  font-size: 18px;
  margin-top: 2px;
}

.alert-item.error .alert-icon {
  color: #dc3545;
}

.alert-item.warning .alert-icon {
  color: #ffc107;
}

.alert-item.info .alert-icon {
  color: #17a2b8;
}

.alert-content {
  flex: 1;
}

.alert-title {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.alert-message {
  color: #6c757d;
  font-size: 14px;
  margin-bottom: 4px;
}

.alert-time {
  color: #adb5bd;
  font-size: 12px;
}

.alert-dismiss {
  background: none;
  border: none;
  color: #6c757d;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.alert-dismiss:hover {
  background: #f8f9fa;
  color: #2c3e50;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #6c757d;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e9ecef;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 刷新控制 */
.refresh-controls {
  position: fixed;
  bottom: 30px;
  right: 30px;
  display: flex;
  align-items: center;
  gap: 16px;
  background: white;
  padding: 12px 20px;
  border-radius: 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn {
  padding: 10px 20px;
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

.btn-primary:hover:not(:disabled) {
  background: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.auto-refresh {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #6c757d;
}

.auto-refresh input[type="checkbox"] {
  margin-right: 6px;
}

@media (max-width: 768px) {
  .system-monitor {
    padding: 15px;
  }
  
  .overview-grid,
  .jvm-grid,
  .database-grid {
    grid-template-columns: 1fr;
  }
  
  .refresh-controls {
    position: static;
    margin-top: 30px;
    justify-content: center;
  }
}
</style>