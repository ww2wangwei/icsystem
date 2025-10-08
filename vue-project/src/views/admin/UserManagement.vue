<template>
  <div class="user-management">
    <div class="page-header">
      <h1>
        <el-icon><User /></el-icon>
        用户管理
      </h1>
      <p>管理系统用户账户和基本信息</p>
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
          <el-form-item label="用户类型">
            <el-select
              v-model="queryParams.userType"
              placeholder="请选择用户类型"
              clearable
              style="width: 150px"
              @change="handleSearch"
            >
              <el-option
                v-for="option in userTypeOptions"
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
          <el-button type="primary" @click="showAddUserModal = true" v-permission="'USER_CREATE'">
            <el-icon><Plus /></el-icon>
            添加用户
          </el-button>
          <el-button 
            type="warning" 
            @click="batchLockUsers" 
            :disabled="selectedUserIds.length === 0"
            v-permission="'USER_BATCH_LOCK'"
          >
            <el-icon><Lock /></el-icon>
            批量锁定
          </el-button>
          <el-button 
            type="success" 
            @click="batchUnlockUsers" 
            :disabled="selectedUserIds.length === 0"
            v-permission="'USER_BATCH_UNLOCK'"
          >
            <el-icon><Unlock /></el-icon>
            批量解锁
          </el-button>
          <el-button 
            type="danger" 
            @click="batchDeleteUsers" 
            :disabled="selectedUserIds.length === 0"
            v-permission="'USER_BATCH_DELETE'"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </div>
        <div class="right-actions">
          <span class="selected-count" v-if="selectedUserIds.length > 0">
            已选择 {{ selectedUserIds.length }} 个用户
          </span>
        </div>
      </div>

      <!-- 表格区域 -->
      <el-table 
        :data="users" 
        style="width: 100%" 
        border 
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="真实姓名" min-width="100" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="用户类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.userType === 'admin' || scope.row.userType === 'super_admin' ? 'danger' : 'primary'">
              {{ getUserTypeLabel(scope.row.userType) }}
            </el-tag>
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editUser(scope.row)" v-permission="'USER_EDIT'">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button 
              :type="scope.row.status === 1 ? 'warning' : 'success'" 
              size="small" 
              @click="toggleUserStatus(scope.row)"
              v-permission="'USER_STATUS_CHANGE'"
            >
              <el-icon><Lock v-if="scope.row.status === 1" /><Unlock v-else /></el-icon>
              {{ scope.row.status === 1 ? '设为待审核' : '审核通过' }}
            </el-button>
            <el-button type="danger" size="small" @click="deleteUser(scope.row.id)" v-permission="'USER_DELETE'">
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

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="showAddUserModal"
      :title="editingUserId ? '编辑用户' : '添加用户'"
      width="600px"
      @close="resetUserForm"
    >
      <el-form
        ref="userFormRef"
        :model="newUser"
        :rules="userRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input 
                v-model="newUser.username" 
                placeholder="请输入用户名" 
                :disabled="!!editingUserId"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="newUser.realName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户类型" prop="userType">
              <el-select v-model="newUser.userType" placeholder="请选择用户类型" style="width: 100%">
                <el-option
                  v-for="option in userTypeOptions"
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
                v-model="newUser.status"
                :active-value="1"
                :inactive-value="0"
                active-text="已审核"
                inactive-text="待审核"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="newUser.email" type="email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="手机号">
          <el-input v-model="newUser.phone" placeholder="请输入手机号" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password" v-if="!editingUserId">
          <el-input 
            v-model="newUser.password" 
            type="password" 
            placeholder="请输入密码" 
            show-password 
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddUserModal = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm">
            {{ editingUserId ? '保存' : '添加' }}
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
import { User, Plus, Edit, Delete, Lock, Unlock, Refresh, Search } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import userApi from '@/api/modules/user'
import type { User as UserType, UserType as UserTypeEnum, UserStatus } from '@/types/auth'

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 表单引用
const userFormRef = ref<FormInstance>()

// 模态框显示状态
const showAddUserModal = ref(false)
const editingUserId = ref<number | null>(null)

// 分页和查询参数
const pagination = reactive({
  current: 1,
  size: 5,
  total: 0,
  pages: 1
})

const queryParams = reactive({
  username: '',
  userType: null as number | null,
  status: null as number | null
})

// 用户数据
const users = ref<UserType[]>([])
const loading = ref(false)
const selectedUserIds = ref<number[]>([])

// 用户类型选项
const userTypeOptions = [
  // { label: '管理员', value: 'admin' },
  { label: '中国高校', value: 'china_university' },
  { label: '印尼高校', value: 'indonesia_university' },
  { label: '中国企业', value: 'china_company' },
  { label: '留学生', value: 'student' }
]

// 状态选项
const statusOptions = [
  { label: '已审核', value: 1 },
  { label: '待审核', value: 0 }
]

// 新用户表单数据
const newUser = ref({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  avatarUrl: '',
  userType: 'student', // 默认为学生
  status: 0 // 默认待审核
})

// 表单验证规则
const userRules = computed<FormRules>(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 16, message: '用户名必须为4-16位字母、数字或下划线', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  password: editingUserId.value ? [
    // 编辑模式下密码不是必填的
    { min: 6, max: 20, message: '密码长度必须为6-20位', trigger: 'blur' }
  ] : [
    // 新增模式下密码是必填的
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度必须为6-20位', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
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

const getStatusTag = (status: number) => {
  return {
    type: status === 1 ? 'success' : 'warning',
    text: status === 1 ? '已审核' : '待审核'
  }
}

/**
 * 加载用户列表
 */
const loadUsers = async () => {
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
    const response = await userApi.getUserPage(params)
    console.log('API响应数据:', response)
    
    // 根据API响应拦截器，response就是处理后的数据
    if (response && response.records) {
      users.value = response.records || []
      pagination.total = response.total || 0
      pagination.pages = response.pages || 1
      console.log('用户列表加载成功:', users.value.length, '条记录')
    } else {
      console.warn('API响应数据格式异常:', response)
      users.value = []
      pagination.total = 0
      pagination.pages = 1
    }
  } catch (error: any) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败: ' + (error?.message || '网络错误'))
    users.value = []
    pagination.total = 0
    pagination.pages = 1
  } finally {
    loading.value = false
  }
}

/**
 * 搜索用户
 */
const handleSearch = () => {
  pagination.current = 1
  loadUsers()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  queryParams.username = ''
  queryParams.userType = null
  queryParams.status = null
  handleSearch()
}

/**
 * 分页变化
 */
const handlePageChange = (page: number) => {
  pagination.current = page
  loadUsers()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  loadUsers()
}

/**
 * 选择变化
 */
const handleSelectionChange = (selection: UserType[]) => {
  selectedUserIds.value = selection.map(user => user.id)
}

/**
 * 提交用户表单
 */
const submitUserForm = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (editingUserId.value) {
          await updateUser()
        } else {
          await addUser()
        }
      } catch (error) {
        console.error('提交表单失败:', error)
      }
    }
  })
}

/**
 * 检查操作权限
 */
const checkOperationPermission = (operation: string): boolean => {
  const permissionMap: Record<string, string> = {
    'create': 'USER_CREATE',
    'edit': 'USER_EDIT',
    'delete': 'USER_DELETE',
    'status': 'USER_STATUS_CHANGE',
    'batch_lock': 'USER_BATCH_LOCK',
    'batch_unlock': 'USER_BATCH_UNLOCK',
    'batch_delete': 'USER_BATCH_DELETE'
  }
  
  const permission = permissionMap[operation]
  return permission ? adminAuthStore.hasPermission(permission) : false
}

/**
 * 添加用户
 */
const addUser = async () => {
  if (!checkOperationPermission('create')) {
    ElMessage.error('您没有创建用户的权限')
    return
  }
  
  try {
    const userData = { ...newUser.value }
    console.log('发送添加用户数据:', userData)
    await userApi.createUser(userData)
    ElMessage.success('用户添加成功！')
    showAddUserModal.value = false
    resetUserForm()
    loadUsers()
  } catch (error: any) {
    console.error('添加用户失败:', error)
    ElMessage.error(error.response?.data?.message || '用户添加失败')
  }
}

/**
 * 更新用户
 */
const updateUser = async () => {
  if (!editingUserId.value) return
  
  if (!checkOperationPermission('edit')) {
    ElMessage.error('您没有编辑用户的权限')
    return
  }
  
  try {
    const { password, ...updateData } = newUser.value
    console.log('发送更新用户数据:', updateData)
    await userApi.updateUser(editingUserId.value, updateData)
    ElMessage.success('用户更新成功！')
    showAddUserModal.value = false
    resetUserForm()
    loadUsers()
  } catch (error: any) {
    console.error('更新用户失败:', error)
    ElMessage.error(error.response?.data?.message || error.message || '用户更新失败')
  }
}

/**
 * 编辑用户
 */
const editUser = (user: UserType) => {
  editingUserId.value = user.id
  newUser.value = {
    username: user.username,
    password: '',
    realName: user.realName,
    email: user.email || '',
    phone: user.phone || '',
    avatarUrl: user.avatarUrl || '',
    userType: user.userType,
    status: user.status
  }
  showAddUserModal.value = true
}

/**
 * 获取用户类型字符串值
 */
const getUserTypeValue = (userType: string): string => {
  // 如果已经是字符串格式，直接返回
  if (typeof userType === 'string' && userType.includes('_')) {
    return userType
  }
  
  // 兼容旧的数字格式
  const typeMap: Record<string, string> = {
    'admin': 'admin',
    'super_admin': 'admin',
    'china_university': 'china_university',
    'indonesia_university': 'indonesia_university',
    'china_company': 'china_company',
    'student': 'student'
  }
  return typeMap[userType] || 'student'
}

/**
 * 删除用户
 */
const deleteUser = (userId: number) => {
  ElMessageBox.confirm(
    '确定要删除该用户吗？此操作不可逆',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await userApi.deleteUser(userId)
      ElMessage.success('用户删除成功！')
      // 无论删除成功还是失败都刷新列表，确保显示最新状态
      loadUsers()
    } catch (error: any) {
      console.error('删除用户失败:', error)
      ElMessage.error(error.response?.data?.message || error.message || '用户删除失败')
      // 即使出现异常也刷新列表
      loadUsers()
    }
  }).catch(() => {
    // 取消删除操作
  })
}

/**
 * 切换用户状态
 */
const toggleUserStatus = async (user: UserType) => {
  const newStatus = user.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '审核通过' : '设为待审核'
  
  try {
    await userApi.updateUserStatus(user.id, newStatus)
    ElMessage.success(`用户${action}成功！`)
    
    // 检查当前是否有状态过滤，如果有且与新状态不匹配，则清除状态过滤
    if (queryParams.status !== null && queryParams.status !== newStatus) {
      ElMessage.info('已清除状态过滤条件以显示更新后的用户')
      queryParams.status = null
    }
    
    loadUsers()
  } catch (error: any) {
    console.error(`${action}用户失败:`, error)
    ElMessage.error(error.response?.data?.message || error.message || `用户${action}失败`)
  }
}

/**
 * 锁定用户
 */
const lockUser = async (userId: number) => {
  try {
    await userApi.lockUser(userId)
    ElMessage.success('用户锁定成功！')
    loadUsers()
  } catch (error: any) {
    console.error('锁定用户失败:', error)
    ElMessage.error(error.response?.data?.message || '用户锁定失败')
  }
}

/**
 * 解锁用户
 */
const unlockUser = async (userId: number) => {
  try {
    await userApi.unlockUser(userId)
    ElMessage.success('用户解锁成功！')
    loadUsers()
  } catch (error: any) {
    console.error('解锁用户失败:', error)
    ElMessage.error(error.response?.data?.message || '用户解锁失败')
  }
}

/**
 * 批量操作
 */
const batchLockUsers = async () => {
  if (!checkOperationPermission('batch_lock')) {
    ElMessage.error('您没有批量锁定用户的权限')
    return
  }
  
  if (selectedUserIds.value.length === 0) {
    ElMessage.warning('请选择要锁定的用户')
    return
  }
  
  try {
    await userApi.batchLockUsers(selectedUserIds.value)
    ElMessage.success('批量锁定用户成功！')
    loadUsers()
  } catch (error: any) {
    console.error('批量锁定用户失败:', error)
    ElMessage.error(error.response?.data?.message || '批量锁定用户失败')
  }
}

const batchUnlockUsers = async () => {
  if (!checkOperationPermission('batch_unlock')) {
    ElMessage.error('您没有批量解锁用户的权限')
    return
  }
  
  if (selectedUserIds.value.length === 0) {
    ElMessage.warning('请选择要解锁的用户')
    return
  }
  
  try {
    await userApi.batchUnlockUsers(selectedUserIds.value)
    ElMessage.success('批量解锁用户成功！')
    loadUsers()
  } catch (error: any) {
    console.error('批量解锁用户失败:', error)
    ElMessage.error(error.response?.data?.message || '批量解锁用户失败')
  }
}

const batchDeleteUsers = async () => {
  if (!checkOperationPermission('batch_delete')) {
    ElMessage.error('您没有批量删除用户的权限')
    return
  }
  
  if (selectedUserIds.value.length === 0) {
    ElMessage.warning('请选择要删除的用户')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的${selectedUserIds.value.length}个用户吗？此操作不可逆`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await userApi.batchDeleteUsers(selectedUserIds.value)
      ElMessage.success('批量删除用户成功！')
      // 无论删除成功还是失败都刷新列表，确保显示最新状态
      loadUsers()
    } catch (error: any) {
      console.error('批量删除用户失败:', error)
      ElMessage.error(error.response?.data?.message || '批量删除用户失败')
      // 即使出现异常也刷新列表
      loadUsers()
    }
  })
}

/**
 * 重置用户表单
 */
const resetUserForm = () => {
  if (userFormRef.value) {
    userFormRef.value.resetFields()
  }
  
  newUser.value = {
    username: '',
    password: '',
    realName: '',
    email: '',
    phone: '',
    avatarUrl: '',
    userType: 'student',
    status: 1
  }
  
  editingUserId.value = null
}

/**
 * 检查管理员权限
 */
const checkAdminAccess = async () => {
  console.log('检查管理员访问权限...')
  
  // 先尝试从本地存储恢复状态
  await adminAuthStore.restoreFromStorage()
  
  console.log('管理员认证状态:', {
    isAdminLoggedIn: adminAuthStore.isAdminLoggedIn,
    adminUser: adminAuthStore.adminUser,
    adminToken: adminAuthStore.adminToken ? '存在(隐藏)' : '不存在'
  })
  
  if (!adminAuthStore.isAdminLoggedIn) {
    console.warn('管理员未登录，跳转到登录页面')
    ElMessage.warning('请先登录管理员账户')
    router.push('/admin/login')
    return false
  }
  
  console.log('管理员认证通过')
  return true
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  console.log('用户管理组件开始挂载...')
  
  // 先检查管理员访问权限
  const hasAccess = await checkAdminAccess()
  if (!hasAccess) {
    console.log('管理员访问检查失败，停止加载')
    return
  }
  
  // 检查通过后加载用户列表
  console.log('开始加载用户列表...')
  await loadUsers()
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.user-management {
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
  padding: 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.search-area .el-form {
  margin-bottom: 0;
}

.actions {
  padding: 16px 20px;
  border-bottom: 1px solid #e9ecef;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left-actions {
  display: flex;
  gap: 8px;
}

.right-actions {
  display: flex;
  align-items: center;
}

.selected-count {
  color: #606266;
  font-size: 14px;
  margin-left: 10px;
}

.pagination-area {
  padding: 20px;
  display: flex;
  justify-content: center;
  background: #fff;
}

.el-table {
  border-radius: 0;
}

.el-table .el-table__header {
  background: #f5f7fa;
}

.el-table .el-table__header th {
  background: #f5f7fa;
  color: #303133;
  font-weight: 600;
}

.el-table .el-table__row:hover {
  background: #f5f7fa;
}

.el-dialog .el-form {
  padding: 0 10px;
}

.el-dialog .el-form-item {
  margin-bottom: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-management {
    padding: 15px;
  }
  
  .search-area {
    padding: 15px;
  }
  
  .search-area .el-form {
    display: block;
  }
  
  .search-area .el-form-item {
    margin-bottom: 15px;
    margin-right: 0;
  }
  
  .actions {
    flex-direction: column;
    gap: 10px;
    align-items: stretch;
  }
  
  .left-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .right-actions {
    justify-content: center;
  }
  
  .el-table {
    font-size: 12px;
  }
  
  .el-dialog {
    width: 95% !important;
    margin: 20px auto;
  }
}

@media (max-width: 480px) {
  .el-table .el-table__body-wrapper {
    overflow-x: auto;
  }
  
  .el-table .el-button {
    padding: 4px 8px;
    font-size: 12px;
  }
  
  .el-table .el-button .el-icon {
    margin-right: 2px;
  }
}

/* 状态标签样式 */
.el-tag {
  font-weight: 500;
}

/* 表格操作按钮样式 */
.el-table .el-button + .el-button {
  margin-left: 4px;
}

/* 加载状态样式 */
.el-loading-mask {
  background-color: rgba(255, 255, 255, 0.9);
}
</style>
