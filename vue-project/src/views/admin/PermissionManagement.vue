<template>
  <div class="permission-management">
    <div class="page-header">
      <h1>
        <el-icon><Lock /></el-icon>
        权限管理
      </h1>
      <p>管理系统权限配置和权限分配</p>
    </div>

    <div class="content-container">
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :model="queryParams" inline>
          <el-form-item label="权限名称">
            <el-input
              v-model="queryParams.permissionName"
              placeholder="请输入权限名称"
              clearable
              style="width: 200px"
              @input="handleSearch"
            />
          </el-form-item>
          <el-form-item label="权限类型">
            <el-select
              v-model="queryParams.permissionType"
              placeholder="请选择权限类型"
              clearable
              style="width: 150px"
              @change="handleSearch"
            >
              <el-option
                v-for="option in permissionTypeOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="queryParams.status"
              placeholder="请选择状态"
              clearable
              style="width: 120px"
              @change="handleSearch"
            >
              <el-option
                v-for="option in statusOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 操作区域 -->
      <div class="actions">
        <div class="left-actions">
          <el-button type="primary" @click="showAddPermissionModal = true" v-permission="'PERMISSION_CREATE'">
            <el-icon><Plus /></el-icon>
            添加权限
          </el-button>
          <el-button 
            type="warning" 
            @click="batchDisablePermissions" 
            :disabled="selectedPermissionIds.length === 0"
            v-permission="'PERMISSION_BATCH_DISABLE'"
          >
            <el-icon><Lock /></el-icon>
            批量禁用
          </el-button>
          <el-button 
            type="success" 
            @click="batchEnablePermissions" 
            :disabled="selectedPermissionIds.length === 0"
            v-permission="'PERMISSION_BATCH_ENABLE'"
          >
            <el-icon><Unlock /></el-icon>
            批量启用
          </el-button>
        </div>
        <div class="right-actions">
          <span class="selected-count" v-if="selectedPermissionIds.length > 0">
            已选择 {{ selectedPermissionIds.length }} 个权限
          </span>
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table 
        :data="permissions" 
        style="width: 100%" 
        border 
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="权限名称" min-width="150" />
        <el-table-column prop="code" label="权限编码" min-width="180" />
        <el-table-column label="权限类型" width="120">
          <template #default="scope">
            <el-tag :type="getPermissionTypeTag(scope.row.type).type">
              {{ getPermissionTypeTag(scope.row.type).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="资源路径" min-width="200" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row.status).type" effect="dark">
              {{ getStatusTag(scope.row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ new Date(scope.row.createTime).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editPermission(scope.row)" v-permission="'PERMISSION_EDIT'">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button 
              :type="scope.row.status === 1 ? 'warning' : 'success'" 
              size="small" 
              @click="togglePermissionStatus(scope.row)"
              v-permission="'PERMISSION_STATUS_CHANGE'"
            >
              <el-icon><Lock v-if="scope.row.status === 1" /><Unlock v-else /></el-icon>
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" @click="deletePermission(scope.row.id)" v-permission="'PERMISSION_DELETE'">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页区域 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 添加/编辑权限对话框 -->
    <el-dialog
      v-model="showAddPermissionModal"
      :title="editingPermissionId ? '编辑权限' : '添加权限'"
      width="600px"
      @close="resetPermissionForm"
    >
      <el-form
        ref="permissionFormRef"
        :model="newPermission"
        :rules="permissionRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="权限名称" prop="permissionName">
              <el-input v-model="newPermission.permissionName" placeholder="请输入权限名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限编码" prop="permissionCode">
              <el-input v-model="newPermission.permissionCode" placeholder="请输入权限编码" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="权限类型" prop="permissionType">
              <el-select v-model="newPermission.permissionType" placeholder="请选择权限类型" style="width: 100%">
                <el-option
                  v-for="option in permissionTypeOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch
                v-model="newPermission.status"
                :active-value="1"
                :inactive-value="0"
                active-text="启用"
                inactive-text="禁用"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="资源路径">
          <el-input v-model="newPermission.resourceUrl" placeholder="请输入资源路径" />
        </el-form-item>
        
        <el-form-item label="权限描述">
          <el-input
            v-model="newPermission.description"
            type="textarea"
            :rows="3"
            placeholder="请输入权限描述"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddPermissionModal = false">取消</el-button>
          <el-button type="primary" @click="submitPermissionForm">
            {{ editingPermissionId ? '保存' : '添加' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Lock, Plus, Edit, Delete, Unlock, Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import permissionApi from '@/api/modules/permission'
import type { Permission } from '@/types/auth'

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 表单引用
const permissionFormRef = ref<FormInstance>()

// 模态框显示状态
const showAddPermissionModal = ref(false)
const editingPermissionId = ref<number | null>(null)

// 分页和查询参数
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 1
})

const queryParams = reactive({
  permissionName: '',
  permissionType: null as number | null,
  status: null as number | null
})

// 权限数据
const permissions = ref<Permission[]>([])
const loading = ref(false)
const selectedPermissionIds = ref<number[]>([])

// 权限类型选项
const permissionTypeOptions = [
  { label: '菜单权限', value: 1 },
  { label: '按钮权限', value: 2 },
  { label: 'API权限', value: 3 }
]

// 状态选项
const statusOptions = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 }
]

// 新权限表单数据
const newPermission = ref({
  permissionName: '',
  permissionCode: '',
  permissionType: 1,
  resourceUrl: '',
  description: '',
  status: 1
})

// 表单验证规则
const permissionRules = computed<FormRules>(() => ({
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 50, message: '权限名称长度必须为2-50位', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限编码', trigger: 'blur' },
    { min: 2, max: 100, message: '权限编码长度必须为2-100位', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '权限编码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  permissionType: [
    { required: true, message: '请选择权限类型', trigger: 'change' }
  ]
}))

// 计算属性
const getPermissionTypeTag = (type: 'menu' | 'button' | 'api') => {
  const typeMap: Record<string, { type: string; text: string }> = {
    'menu': { type: 'primary', text: '菜单权限' },
    'button': { type: 'success', text: '按钮权限' },
    'api': { type: 'warning', text: 'API权限' }
  }
  return typeMap[type] || { type: 'info', text: '未知' }
}

const getStatusTag = (status: number) => {
  return {
    type: status === 1 ? 'success' : 'danger',
    text: status === 1 ? '启用' : '禁用'
  }
}

/**
 * 将后端权限实体映射为前端 Permission 类型
 * @param raw 后端返回的单条权限数据对象
 * @returns 映射后的前端 Permission 类型对象
 */
const mapPermissionFromBackend = (raw: any): Permission => {
  const typeValue = (() => {
    const t = raw.permissionType ?? raw.type
    if (typeof t === 'number') {
      return t === 1 ? 'menu' : t === 2 ? 'button' : 'api'
    }
    if (typeof t === 'string') {
      if (t === 'menu' || t === 'button' || t === 'api') return t
      // 兼容可能的字符串数字
      if (t === '1') return 'menu'
      if (t === '2') return 'button'
      if (t === '3') return 'api'
    }
    return 'menu'
  })()

  const path =
    raw.path ?? raw.apiUrl ?? raw.menuUrl ?? raw.componentPath ?? raw.resourceUrl ?? null

  const method = raw.method ?? raw.httpMethod ?? null

  const name = raw.name ?? raw.permissionName ?? ''
  const code = raw.code ?? raw.permissionCode ?? ''

  return {
    id: raw.id,
    createTime: raw.createTime ?? '',
    updateTime: raw.updateTime ?? '',
    createBy: raw.createBy ?? null,
    updateBy: raw.updateBy ?? null,
    isDeleted: raw.isDeleted ?? 0,
    name,
    code,
    description: raw.description ?? null,
    type: typeValue as 'menu' | 'button' | 'api',
    parentId: raw.parentId ?? null,
    path,
    method,
    status: raw.status ?? 1
  }
}

/**
 * 加载权限列表
 */
const loadPermissions = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...queryParams
    }
    
    // 移除空值
    Object.keys(params).forEach(key => {
      const paramKey = key as keyof typeof params
      if (params[paramKey] === '' || params[paramKey] === null) {
        delete params[paramKey]
      }
    })
    
    console.log('发送API请求参数:', params)
    const response = await permissionApi.getPermissionPage(params)
    console.log('API响应数据:', response)
    
    // 响应拦截器已经提取了data字段，所以response就是分页数据
    if (response && typeof response === 'object') {
      permissions.value = (response.records || []).map(mapPermissionFromBackend)
      pagination.total = response.total || 0
      pagination.pages = response.pages || 1
      console.log('权限列表加载成功:', permissions.value.length, '条记录')
    } else {
      console.warn('API响应数据格式异常:', response)
      permissions.value = []
      pagination.total = 0
      pagination.pages = 1
    }
  } catch (error: unknown) {
    console.error('加载权限列表失败:', error)
    
    // 检查是否是认证错误
    if (error instanceof Error && error.message.includes('401')) {
      ElMessage.error('登录已过期，请重新登录')
      // 清除登录状态并跳转到登录页
      adminAuthStore.logout()
      router.push('/admin/login')
      return
    }
    
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('加载权限列表失败: ' + errorMessage)
    permissions.value = []
    pagination.total = 0
    pagination.pages = 1
  } finally {
    loading.value = false
  }
}

/**
 * 搜索权限
 */
const handleSearch = () => {
  pagination.current = 1
  loadPermissions()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  queryParams.permissionName = ''
  queryParams.permissionType = null
  queryParams.status = null
  handleSearch()
}

/**
 * 分页变化
 */
const handlePageChange = (page: number) => {
  pagination.current = page
  loadPermissions()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadPermissions()
}

/**
 * 选择变化
 */
const handleSelectionChange = (selection: Permission[]) => {
  selectedPermissionIds.value = selection.map(permission => permission.id)
}

/**
 * 提交权限表单
 */
const submitPermissionForm = async () => {
  if (!permissionFormRef.value) return
  
  await permissionFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (editingPermissionId.value) {
          await updatePermission()
        } else {
          await addPermission()
        }
      } catch (error) {
        console.error('提交表单失败:', error)
      }
    }
  })
}

/**
 * 添加权限
 */
const addPermission = async () => {
  try {
    // 兼容后端字段
    const createRequest = {
      name: newPermission.value.permissionName,
      code: newPermission.value.permissionCode,
      type: newPermission.value.permissionType === 1 ? 'menu' as const : 
            newPermission.value.permissionType === 2 ? 'button' as const : 'api' as const,
      description: newPermission.value.description,
      path: newPermission.value.resourceUrl,
      // 以防后端仍按旧字段接收
      permissionName: newPermission.value.permissionName,
      permissionCode: newPermission.value.permissionCode,
      permissionType: newPermission.value.permissionType,
      resourceUrl: newPermission.value.resourceUrl
    }
    const response = await permissionApi.createPermission(createRequest)
    if (response) {
      ElMessage.success('权限添加成功')
      showAddPermissionModal.value = false
      resetPermissionForm()
      loadPermissions()
    }
  } catch (error: unknown) {
    console.error('添加权限失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('添加权限失败: ' + errorMessage)
  }
}

/**
 * 更新权限
 */
const updatePermission = async () => {
  try {
    // 兼容后端字段
    const updateRequest = {
      id: editingPermissionId.value!,
      name: newPermission.value.permissionName,
      code: newPermission.value.permissionCode,
      type: newPermission.value.permissionType === 1 ? 'menu' as const : 
            newPermission.value.permissionType === 2 ? 'button' as const : 'api' as const,
      description: newPermission.value.description,
      path: newPermission.value.resourceUrl,
      // 以防后端仍按旧字段接收
      permissionName: newPermission.value.permissionName,
      permissionCode: newPermission.value.permissionCode,
      permissionType: newPermission.value.permissionType,
      resourceUrl: newPermission.value.resourceUrl
    }
    const response = await permissionApi.updatePermission(updateRequest)
    if (response) {
      ElMessage.success('权限更新成功')
      showAddPermissionModal.value = false
      resetPermissionForm()
      loadPermissions()
    }
  } catch (error: unknown) {
    console.error('更新权限失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('更新权限失败: ' + errorMessage)
  }
}

/**
 * 编辑权限
 */
const editPermission = (permission: Permission) => {
  editingPermissionId.value = permission.id
  newPermission.value = {
    permissionName: permission.name,
    permissionCode: permission.code,
    permissionType: permission.type === 'menu' ? 1 : permission.type === 'button' ? 2 : 3,
    resourceUrl: permission.path || '',
    description: permission.description || '',
    status: permission.status
  }
  showAddPermissionModal.value = true
}

/**
 * 删除权限
 */
const deletePermission = (permissionId: number) => {
  ElMessageBox.confirm(
    '确定要删除该权限吗？此操作不可逆',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await permissionApi.deletePermission(permissionId)
      ElMessage.success('权限删除成功')
      loadPermissions()
    } catch (error: unknown) {
      console.error('删除权限失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('删除权限失败: ' + errorMessage)
    }
  }).catch(() => {
    // 取消删除操作
  })
}

/**
 * 切换权限状态
 */
const togglePermissionStatus = async (permission: Permission) => {
  try {
    const newStatus = permission.status === 1 ? 0 : 1
    await permissionApi.updatePermissionStatus(permission.id, newStatus)
    ElMessage.success(`权限${newStatus === 1 ? '启用' : '禁用'}成功`)
    loadPermissions()
  } catch (error: unknown) {
    console.error('切换权限状态失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('切换权限状态失败: ' + errorMessage)
  }
}

/**
 * 批量禁用权限
 */
const batchDisablePermissions = async () => {
  if (selectedPermissionIds.value.length === 0) {
    ElMessage.warning('请选择要禁用的权限')
    return
  }
  
  ElMessageBox.confirm(
    `确定要禁用选中的 ${selectedPermissionIds.value.length} 个权限吗？`,
    '批量禁用确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await permissionApi.batchUpdatePermissionStatus(selectedPermissionIds.value, 0)
      ElMessage.success('批量禁用成功')
      selectedPermissionIds.value = []
      loadPermissions()
    } catch (error: unknown) {
      console.error('批量禁用失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('批量禁用失败: ' + errorMessage)
    }
  })
}

/**
 * 批量启用权限
 */
const batchEnablePermissions = async () => {
  if (selectedPermissionIds.value.length === 0) {
    ElMessage.warning('请选择要启用的权限')
    return
  }
  
  ElMessageBox.confirm(
    `确定要启用选中的 ${selectedPermissionIds.value.length} 个权限吗？`,
    '批量启用确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await permissionApi.batchUpdatePermissionStatus(selectedPermissionIds.value, 1)
      ElMessage.success('批量启用成功')
      selectedPermissionIds.value = []
      loadPermissions()
    } catch (error: unknown) {
      console.error('批量启用失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('批量启用失败: ' + errorMessage)
    }
  })
}

/**
 * 重置权限表单
 */
const resetPermissionForm = () => {
  if (permissionFormRef.value) {
    permissionFormRef.value.resetFields()
  }
  
  newPermission.value = {
    permissionName: '',
    permissionCode: '',
    permissionType: 1,
    resourceUrl: '',
    description: '',
    status: 1
  }
  
  editingPermissionId.value = null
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
  loadPermissions()
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.permission-management {
  padding: 20px;
  background: #f8f9fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e9ecef;
}

.page-header h1 {
  color: #2c3e50;
  margin: 0 0 10px 0;
  font-size: 1.8rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-header p {
  color: #6c757d;
  margin: 0;
  font-size: 14px;
}

.content-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.search-area {
  padding: 16px;
  border-bottom: 1px solid #e9ecef;
  background: #f8f9fa;
}

.actions {
  padding: 16px;
  border-bottom: 1px solid #e9ecef;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left-actions {
  display: flex;
  gap: 10px;
}

.right-actions {
  display: flex;
  align-items: center;
}

.selected-count {
  color: #409eff;
  font-size: 14px;
}

.pagination-area {
  padding: 16px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .permission-management {
    padding: 15px;
  }
  
  .actions {
    flex-direction: column;
    gap: 10px;
    align-items: stretch;
  }
  
  .left-actions {
    justify-content: center;
  }
}
</style>