<template>
  <div class="user-role-assignment">
    <div class="page-header">
      <h1>
        <el-icon><UserFilled /></el-icon>
        用户角色分配
      </h1>
      <p>管理用户和角色的关联关系</p>
    </div>

    <div class="content-container">
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :model="queryParams" inline>
          <el-form-item label="用户名">
            <el-input
              v-model="queryParams.username"
              placeholder="请输入用户名"
              clearable
              style="width: 200px"
              @input="handleSearch"
            />
          </el-form-item>
          <el-form-item label="角色">
            <el-select
              v-model="queryParams.roleId"
              placeholder="请选择角色"
              clearable
              style="width: 150px"
              @change="handleSearch"
            >
              <el-option
                v-for="role in allRoles"
                :key="role.id"
                :label="role.name"
                :value="role.id"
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
          <el-button type="primary" @click="showBatchAssignModal = true" v-permission="'USER_ROLE_BATCH_ASSIGN'">
            <el-icon><Plus /></el-icon>
            批量分配角色
          </el-button>
          <el-button 
            type="warning" 
            @click="batchRemoveRoles" 
            :disabled="selectedUserRoleIds.length === 0"
            v-permission="'USER_ROLE_BATCH_REMOVE'"
          >
            <el-icon><Delete /></el-icon>
            批量移除角色
          </el-button>
          <el-button 
            type="info" 
            @click="refreshData" 
            :loading="isRefreshing"
            plain
          >
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
        <div class="right-actions">
          <span class="selected-count" v-if="selectedUserRoleIds.length > 0">
            已选择 {{ selectedUserRoleIds.length }} 个用户角色关系
          </span>
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table 
        :data="userRoles" 
        style="width: 100%" 
        border 
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="真实姓名" min-width="100" />
        <el-table-column label="用户类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.userType === 'admin' || scope.row.userType === 'super_admin' ? 'danger' : 'primary'">
              {{ getUserTypeLabel(scope.row.userType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roleId" label="角色ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" min-width="120" />
        <el-table-column prop="roleDescription" label="角色描述" min-width="200" />
        <el-table-column prop="assignTime" label="分配时间" width="160">
          <template #default="scope">
            {{ new Date(scope.row.assignTime).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editUserRole(scope.row)" v-permission="'USER_ROLE_EDIT'">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="removeUserRole(scope.row)" v-permission="'USER_ROLE_REMOVE'">
              <el-icon><Delete /></el-icon>
              移除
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

    <!-- 批量分配角色对话框 -->
    <el-dialog
      v-model="showBatchAssignModal"
      title="批量分配角色"
      width="800px"
      @close="resetBatchAssignForm"
    >
      <el-form
        ref="batchAssignFormRef"
        :model="batchAssignForm"
        :rules="batchAssignRules"
        label-width="100px"
      >
        <el-form-item label="选择用户" prop="userIds">
          <el-select
            v-model="batchAssignForm.userIds"
            multiple
            placeholder="请选择用户"
            style="width: 100%"
            filterable
            remote
            :remote-method="searchUsers"
            :loading="userSearchLoading"
          >
            <el-option
              v-for="user in searchedUsers"
              :key="user.id"
              :label="`${user.username} (${user.realName})`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="选择角色" prop="roleIds">
          <el-checkbox-group v-model="batchAssignForm.roleIds">
            <el-row :gutter="20">
              <el-col :span="8" v-for="role in allRoles" :key="role.id">
                <el-checkbox :label="role.id">{{ role.name }}</el-checkbox>
              </el-col>
            </el-row>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showBatchAssignModal = false">取消</el-button>
          <el-button type="primary" @click="submitBatchAssignForm">
            分配角色
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑用户角色对话框 -->
    <el-dialog
      v-model="showEditUserRoleModal"
      title="编辑用户角色"
      width="600px"
      @close="resetEditUserRoleForm"
    >
      <el-form
        ref="editUserRoleFormRef"
        :model="editUserRoleForm"
        :rules="editUserRoleRules"
        label-width="100px"
      >
        <el-form-item label="用户">
          <el-input :value="editUserRoleForm.username" disabled />
        </el-form-item>
        
        <el-form-item label="当前角色">
          <el-tag>{{ editUserRoleForm.currentRoleName }}</el-tag>
        </el-form-item>
        
        <el-form-item label="新角色" prop="newRoleId">
          <el-select v-model="editUserRoleForm.newRoleId" placeholder="请选择新角色" style="width: 100%">
            <el-option
              v-for="role in allRoles"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditUserRoleModal = false">取消</el-button>
          <el-button type="primary" @click="submitEditUserRoleForm">
            保存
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
import { UserFilled, Plus, Edit, Delete, Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import userRoleApi from '@/api/modules/userRole'
import userApi from '@/api/modules/user'
import roleApi from '@/api/modules/role'
import type { UserRole, User, Role } from '@/types/auth'

// 用户角色关系显示接口（包含扁平化的用户和角色信息）
interface UserRoleDisplay {
  id: number
  userId: number
  username: string
  realName: string
  userType: string
  roleId: number
  roleName: string
  roleDescription: string
  assignTime: string
}

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 表单引用
const batchAssignFormRef = ref<FormInstance>()
const editUserRoleFormRef = ref<FormInstance>()

// 模态框显示状态
const showBatchAssignModal = ref(false)
const showEditUserRoleModal = ref(false)

// 分页和查询参数
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 1
})

const queryParams = reactive({
  username: '',
  roleId: null as number | null
})

// 数据
const userRoles = ref<UserRoleDisplay[]>([])
const allRoles = ref<Role[]>([])
const searchedUsers = ref<User[]>([])
const loading = ref(false)
const userSearchLoading = ref(false)
const selectedUserRoleIds = ref<number[]>([])
const isRefreshing = ref(false)

// 批量分配表单
const batchAssignForm = ref({
  userIds: [] as number[],
  roleIds: [] as number[]
})

// 编辑用户角色表单
const editUserRoleForm = ref({
  id: 0,
  userId: 0,
  username: '',
  currentRoleId: 0,
  currentRoleName: '',
  newRoleId: null as number | null
})

// 表单验证规则
const batchAssignRules = computed<FormRules>(() => ({
  userIds: [
    { required: true, message: '请选择用户', trigger: 'change' }
  ],
  roleIds: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}))

const editUserRoleRules = computed<FormRules>(() => ({
  newRoleId: [
    { required: true, message: '请选择新角色', trigger: 'change' }
  ]
}))

// 计算属性
const getUserTypeLabel = (userType: string): string => {
  const typeMap: Record<string, string> = {
    'admin': '管理员',
    'super_admin': '超级管理员',
    'china_university': '中国高校',
    'indonesia_university': '印尼高校',
    'china_company': '中国企业',
    'student': '学生'
  }
  return typeMap[userType] || userType
}

/**
 * 将UserRole转换为UserRoleDisplay格式
 * 由于后端返回的UserRole缺少用户名、角色名等信息，这里提供默认值
 */
const transformUserRoleToDisplay = (userRole: UserRole): UserRoleDisplay => {
  return {
    id: userRole.id,
    userId: userRole.userId,
    roleId: userRole.roleId,
    username: userRole.user?.username || '未知用户',
    realName: userRole.user?.realName || '',
    userType: userRole.user?.userType || 'student',
    roleName: userRole.role?.name || '未知角色',
    roleDescription: userRole.role?.description || '',
    assignTime: userRole.createTime || new Date().toISOString()
  }
}

// 增强显示数据的缓存，避免重复请求
const userCache = new Map<number, User>()
const roleCache = new Map<number, Role>()

/**
 * 根据用户角色记录补全显示所需字段
 * 功能：当分页记录中缺少 user 或 role 的详细信息时，动态加载并缓存，确保表格完整展示
 * 参数：
 * - userRole: 后端返回的用户角色关联记录
 * 返回：Promise<UserRoleDisplay> 补全后的前端显示对象
 */
const enrichUserRoleRecord = async (userRole: UserRole): Promise<UserRoleDisplay> => {
  // 基础转换（包含默认值）
  const display = transformUserRoleToDisplay(userRole)

  // 补全用户信息
  if (!userRole.user || !userRole.user.username) {
    let user = userCache.get(userRole.userId)
    if (!user) {
      try {
        user = await userApi.getUserById(userRole.userId)
        userCache.set(userRole.userId, user)
      } catch (e) {
        console.warn('获取用户信息失败，使用默认值:', userRole.userId, e)
      }
    }
    if (user) {
      display.username = user.username
      display.realName = user.realName
      display.userType = user.userType
    }
  }

  // 补全角色信息
  if (!userRole.role || !userRole.role.name) {
    let role = roleCache.get(userRole.roleId) || allRoles.value.find(r => r.id === userRole.roleId)
    if (!role) {
      try {
        role = await roleApi.getRoleById(userRole.roleId)
        roleCache.set(userRole.roleId, role)
      } catch (e) {
        console.warn('获取角色信息失败，使用默认值:', userRole.roleId, e)
      }
    } else {
      // 确保缓存中存在
      roleCache.set(userRole.roleId, role)
    }
    if (role) {
      display.roleName = role.name
      display.roleDescription = role.description || ''
    }
  }

  return display
}

/**
 * 加载用户角色关系列表
 */
const loadUserRoles = async () => {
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
    const response = await userRoleApi.getUserRolePage(params)
    console.log('API响应数据:', response)
    
    if (response && response.records) {
      // 转换并补全显示数据
      const enriched = await Promise.all(response.records.map(enrichUserRoleRecord))
      userRoles.value = enriched
      pagination.total = response.total || 0
      pagination.pages = response.pages || 1
      console.log('用户角色关系列表加载成功:', userRoles.value.length, '条记录')
    } else {
      console.warn('API响应数据格式异常:', response)
      userRoles.value = []
      pagination.total = 0
      pagination.pages = 1
    }
  } catch (error: unknown) {
    console.error('加载用户角色关系列表失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('加载用户角色关系列表失败: ' + errorMessage)
    userRoles.value = []
    pagination.total = 0
    pagination.pages = 1
  } finally {
    loading.value = false
  }
}

/**
 * 加载所有角色
 */
const loadAllRoles = async () => {
  try {
    const response = await roleApi.getAllRoles()
    if (response && Array.isArray(response)) {
      allRoles.value = response
      // 刷新角色缓存，便于快速映射显示
      roleCache.clear()
      response.forEach(r => roleCache.set(r.id, r))
      console.log('角色列表加载成功:', allRoles.value.length, '个角色')
    } else {
      console.warn('角色API响应数据格式异常:', response)
      allRoles.value = []
    }
  } catch (error: unknown) {
    console.error('加载角色列表失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('加载角色列表失败: ' + errorMessage)
    allRoles.value = []
  }
}

/**
 * 搜索用户
 */
const searchUsers = async (query: string) => {
  if (!query) {
    searchedUsers.value = []
    return
  }
  
  try {
    userSearchLoading.value = true
    const response = await userApi.searchUsers({ username: query, size: 20 })
    if (response && response.records) {
      searchedUsers.value = response.records
    } else {
      searchedUsers.value = []
    }
  } catch (error: unknown) {
    console.error('搜索用户失败:', error)
    searchedUsers.value = []
  } finally {
    userSearchLoading.value = false
  }
}

/**
 * 搜索用户角色关系
 */
const handleSearch = () => {
  pagination.current = 1
  loadUserRoles()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  queryParams.username = ''
  queryParams.roleId = null
  handleSearch()
}

/**
 * 分页变化
 */
const handlePageChange = (page: number) => {
  pagination.current = page
  loadUserRoles()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadUserRoles()
}

/**
 * 选择变化
 */
const handleSelectionChange = (selection: UserRoleDisplay[]) => {
  selectedUserRoleIds.value = selection.map(userRole => userRole.id)
}

/**
 * 提交批量分配表单
 */
const submitBatchAssignForm = async () => {
  if (!batchAssignFormRef.value) return
  
  await batchAssignFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await batchAssignRoles()
      } catch (error) {
        console.error('提交批量分配表单失败:', error)
      }
    }
  })
}

/**
 * 批量分配角色
 */
const batchAssignRoles = async () => {
  try {
    const promises = batchAssignForm.value.userIds.map(userId => 
      userRoleApi.assignRolesToUser(userId, batchAssignForm.value.roleIds)
    )
    
    await Promise.all(promises)
    ElMessage.success('批量分配角色成功')
    showBatchAssignModal.value = false
    resetBatchAssignForm()
    loadUserRoles()
  } catch (error: unknown) {
    console.error('批量分配角色失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('批量分配角色失败: ' + errorMessage)
  }
}

/**
 * 批量移除角色
 */
const batchRemoveRoles = async () => {
  if (selectedUserRoleIds.value.length === 0) {
    ElMessage.warning('请选择要移除的用户角色关系')
    return
  }
  
  ElMessageBox.confirm(
    `确定要移除选中的 ${selectedUserRoleIds.value.length} 个用户角色关系吗？`,
    '批量移除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await userRoleApi.batchRemoveUserRoles(selectedUserRoleIds.value)
      ElMessage.success('批量移除成功')
      selectedUserRoleIds.value = []
      loadUserRoles()
    } catch (error: unknown) {
      console.error('批量移除失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('批量移除失败: ' + errorMessage)
    }
  })
}

/**
 * 编辑用户角色
 */
const editUserRole = (userRole: UserRoleDisplay) => {
  editUserRoleForm.value = {
    id: userRole.id,
    userId: userRole.userId,
    username: userRole.username,
    currentRoleId: userRole.roleId,
    currentRoleName: userRole.roleName,
    newRoleId: null
  }
  showEditUserRoleModal.value = true
}

/**
 * 提交编辑用户角色表单
 */
const submitEditUserRoleForm = async () => {
  if (!editUserRoleFormRef.value) return
  
  await editUserRoleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateUserRole()
      } catch (error) {
        console.error('提交编辑用户角色表单失败:', error)
      }
    }
  })
}

/**
 * 更新用户角色
 */
const updateUserRole = async () => {
  try {
    // 先移除旧角色，再分配新角色
    await userRoleApi.removeUserRole(editUserRoleForm.value.userId, editUserRoleForm.value.currentRoleId)
    await userRoleApi.assignRolesToUser(editUserRoleForm.value.userId, [editUserRoleForm.value.newRoleId!])
    
    ElMessage.success('用户角色更新成功')
    showEditUserRoleModal.value = false
    resetEditUserRoleForm()
    loadUserRoles()
  } catch (error: unknown) {
    console.error('更新用户角色失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('更新用户角色失败: ' + errorMessage)
  }
}

/**
 * 移除用户角色
 */
const removeUserRole = (userRole: UserRoleDisplay) => {
  ElMessageBox.confirm(
    `确定要移除用户 "${userRole.username}" 的角色 "${userRole.roleName}" 吗？`,
    '移除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await userRoleApi.removeUserRole(userRole.userId, userRole.roleId)
      ElMessage.success('用户角色移除成功')
      loadUserRoles()
    } catch (error: unknown) {
      console.error('移除用户角色失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('移除用户角色失败: ' + errorMessage)
    }
  }).catch(() => {
    // 取消移除操作
  })
}

/**
 * 重置批量分配表单
 */
const resetBatchAssignForm = () => {
  if (batchAssignFormRef.value) {
    batchAssignFormRef.value.resetFields()
  }
  
  batchAssignForm.value = {
    userIds: [],
    roleIds: []
  }
  
  searchedUsers.value = []
}

/**
 * 重置编辑用户角色表单
 */
const resetEditUserRoleForm = () => {
  if (editUserRoleFormRef.value) {
    editUserRoleFormRef.value.resetFields()
  }
  
  editUserRoleForm.value = {
    id: 0,
    userId: 0,
    username: '',
    currentRoleId: 0,
    currentRoleName: '',
    newRoleId: null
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
 * 刷新页面数据
 */
const refreshData = async () => {
  isRefreshing.value = true
  
  try {
    // 重置搜索条件和分页
    queryParams.username = ''
    queryParams.roleId = null
    pagination.current = 1
    selectedUserRoleIds.value = []
    
    // 并行加载数据
    await Promise.all([
      loadAllRoles(),
      loadUserRoles()
    ])
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    console.error('刷新数据失败:', error)
    ElMessage.error('数据刷新失败，请重试')
  } finally {
    isRefreshing.value = false
  }
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  await checkAdminAccess()
  await loadAllRoles()
  loadUserRoles()
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.user-role-assignment {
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
  .user-role-assignment {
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