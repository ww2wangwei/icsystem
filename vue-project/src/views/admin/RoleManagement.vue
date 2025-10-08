<template>
  <div class="role-management">
    <div class="page-header">
      <h1>
        <el-icon><Key /></el-icon>
        角色权限
      </h1>
      <p>管理系统角色和权限配置</p>
    </div>

    <div class="content-container">
      <div class="actions">
        <el-button type="primary" @click="showAddRoleModal = true">
          <el-icon><Plus /></el-icon>
          添加角色
        </el-button>
      </div>

      <el-table :data="roles" style="width: 100%" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="description" label="权限描述" />
        <el-table-column label="用户数量" width="100">
          <template #default="scope">
            {{ scope.row.userCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="scope">
            {{ scope.row.createdAt ? new Date(scope.row.createdAt).toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editRole(scope.row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteRole(scope.row.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 添加/编辑角色对话框 -->
    <el-dialog
      v-model="showAddRoleModal"
      :title="editingRoleId ? '编辑角色' : '添加角色'"
      width="600px"
    >
      <el-form
        ref="roleFormRef"
        :model="newRole"
        :rules="roleRules"
        label-width="80px"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="newRole.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="权限描述" prop="description">
          <el-input
            v-model="newRole.description"
            type="textarea"
            :rows="3"
            placeholder="请输入权限描述"
          />
        </el-form-item>
        <el-form-item label="权限配置">
          <el-card class="permissions-card">
            <el-checkbox-group v-model="newRole.permissions">
              <el-row :gutter="20">
                <el-col :span="8" v-for="permission in availablePermissions" :key="permission.id">
                  <el-checkbox :label="permission.id">{{ permission.name }}</el-checkbox>
                </el-col>
              </el-row>
            </el-checkbox-group>
          </el-card>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddRoleModal = false">取消</el-button>
          <el-button type="primary" @click="submitRoleForm">
            {{ editingRoleId ? '保存' : '添加' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Key, Plus, Edit, Delete } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import roleApi from '@/api/modules/role'
import permissionApi from '@/api/modules/permission'
import type { Role, Permission } from '@/types/auth'

const router = useRouter()
const adminAuthStore = useAdminAuthStore()

// 表单引用
const roleFormRef = ref<FormInstance>()

// 模态框显示状态
const showAddRoleModal = ref(false)
const editingRoleId = ref<number | null>(null)

// 角色数据
const roles = ref<Role[]>([])
const loading = ref(false)

// 可用权限列表
const availablePermissions = ref<Permission[]>([])

// 新角色表单数据
const newRole = ref({
  name: '',
  description: '',
  permissions: [] as number[]
})

// 表单验证规则
const roleRules = reactive<FormRules>({
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入权限描述', trigger: 'blur' }
  ]
})

/**
 * 提交角色表单
 */
const submitRoleForm = async () => {
  if (!roleFormRef.value) return
  
  await roleFormRef.value.validate((valid) => {
    if (valid) {
      if (editingRoleId.value) {
        updateRole()
      } else {
        addRole()
      }
    }
  })
}

/**
 * 添加角色
 */
const addRole = async () => {
  try {
    const roleData = {
      name: newRole.value.name,
      description: newRole.value.description,
      permissionIds: newRole.value.permissions
    }
    
    await roleApi.createRole(roleData)
    showAddRoleModal.value = false
    resetRoleForm()
    loadRoles()
    
    ElMessage({
      type: 'success',
      message: '角色添加成功！'
    })
  } catch (error: unknown) {
    console.error('添加角色失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('添加角色失败: ' + errorMessage)
  }
}

/**
 * 更新角色
 */
const updateRole = async () => {
  try {
    const roleData = {
      id: editingRoleId.value!,
      name: newRole.value.name,
      description: newRole.value.description,
      permissionIds: newRole.value.permissions
    }
    
    await roleApi.updateRole(roleData)
    showAddRoleModal.value = false
    resetRoleForm()
    loadRoles()
    
    ElMessage({
      type: 'success',
      message: '角色更新成功！'
    })
  } catch (error: unknown) {
    console.error('更新角色失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('更新角色失败: ' + errorMessage)
  }
}

/**
 * 编辑角色
 * 加载该角色的权限并回填到表单的权限多选中，解决编辑时未回填的问题。
 * 若角色包含已禁用的权限，不在启用列表中，则补齐到可选项以便展示。
 * @param role 要编辑的角色对象
 */
const editRole = async (role: Role) => {
  try {
    editingRoleId.value = role.id

    // 确保可用权限选项已加载
    if (!availablePermissions.value || availablePermissions.value.length === 0) {
      await loadPermissions()
    }

    let permissionIds: number[] = []

    // 从接口获取角色权限（可能是权限对象数组或权限ID数组）
    const resp: any = await roleApi.getRolePermissions(role.id)
    if (Array.isArray(resp)) {
      if (resp.length > 0 && typeof resp[0] === 'number') {
        permissionIds = resp as number[]
      } else {
        permissionIds = (resp as any[])
          .map(p => (typeof p === 'number' ? p : p?.id))
          .filter(id => typeof id === 'number') as number[]
      }
    } else if (resp && Array.isArray(resp.data)) {
      const arr = resp.data
      if (arr.length > 0 && typeof arr[0] === 'number') {
        permissionIds = arr as number[]
      } else {
        permissionIds = arr
          .map((p: any) => (typeof p === 'number' ? p : p?.id))
          .filter((id: any) => typeof id === 'number') as number[]
      }
    }

    // 回退：若角色对象本身已包含权限数组
    if (permissionIds.length === 0 && Array.isArray((role as any).permissions)) {
      permissionIds = (role as any).permissions
        .map((p: any) => (typeof p === 'number' ? p : p?.id))
        .filter((id: any) => typeof id === 'number') as number[]
    }

    // 补齐：如果有权限ID不在可用列表中（可能为禁用状态），尝试按ID加载并追加到选项
    const missingIds = permissionIds.filter(id => !availablePermissions.value.some(p => p.id === id))
    if (missingIds.length > 0) {
      try {
        const fetched = await Promise.all(missingIds.map(id => permissionApi.getPermissionById(id)))
        const mapped = fetched.map(mapPermissionFromBackend)
        // 仅在不存在时追加
        mapped.forEach(perm => {
          if (!availablePermissions.value.some(p => p.id === perm.id)) {
            availablePermissions.value.push(perm)
          }
        })
      } catch (e) {
        console.warn('补齐禁用权限选项失败:', e)
      }
    }

    newRole.value = {
      name: role.name,
      description: role.description || '',
      permissions: permissionIds
    }

    showAddRoleModal.value = true
  } catch (error: unknown) {
    console.error('编辑角色初始化失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('编辑角色初始化失败: ' + errorMessage)
  }
}

/**
 * 删除角色
 */
const deleteRole = (roleId: number) => {
  ElMessageBox.confirm(
    '确定要删除该角色吗？此操作不可逆',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await roleApi.deleteRole(roleId)
      loadRoles()
      ElMessage({
        type: 'success',
        message: '角色删除成功！'
      })
    } catch (error: unknown) {
      console.error('删除角色失败:', error)
      const errorMessage = error instanceof Error ? error.message : '网络错误'
      ElMessage.error('删除角色失败: ' + errorMessage)
    }
  }).catch(() => {
    // 取消删除操作
  })
}

/**
 * 重置角色表单
 */
const resetRoleForm = () => {
  if (roleFormRef.value) {
    roleFormRef.value.resetFields()
  }
  
  newRole.value = {
    name: '',
    description: '',
    permissions: []
  }
  
  editingRoleId.value = null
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
 * 加载角色列表
 */
const loadRoles = async () => {
  try {
    loading.value = true
    const response = await roleApi.getAllRoles()
    
    // 检查响应格式：getAllRoles返回Role[]数组格式
    if (response && Array.isArray(response)) {
      // 数组格式：直接是角色数组
      roles.value = response
      console.log('角色列表加载成功:', roles.value.length, '个角色 (数组格式)')
    } else {
      // 处理异常情况
      console.warn('API响应数据格式异常:', response)
      roles.value = []
    }
  } catch (error: unknown) {
    console.error('加载角色列表失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('加载角色列表失败: ' + errorMessage)
    roles.value = []
  } finally {
    loading.value = false
  }
}

/**
 * 将后端权限对象映射为前端Permission类型
 * @param raw 后端返回的权限对象
 * @returns 前端使用的权限对象
 */
const mapPermissionFromBackend = (raw: any): Permission => {
  const path = raw.path ?? raw.apiUrl ?? raw.menuUrl ?? raw.componentPath ?? raw.resourceUrl ?? null
  const method = raw.method ?? raw.httpMethod ?? null
  const name = raw.name ?? raw.permissionName ?? ''
  const code = raw.code ?? raw.permissionCode ?? ''
  const type = raw.type ?? raw.permissionType ?? null
  const status = raw.status ?? raw.isActive ?? null
  return {
    id: raw.id,
    name,
    code,
    type,
    path,
    method,
    status
  } as Permission
}

/**
 * 加载权限列表
 */
const loadPermissions = async () => {
  try {
    console.log('开始加载权限列表...')
    const response = await permissionApi.getAllPermissions()
    console.log('权限API响应:', response)
    
    if (response && Array.isArray(response)) {
      availablePermissions.value = response.map(mapPermissionFromBackend)
      console.log('权限列表加载成功:', availablePermissions.value.length, '个权限')
    } else if (response && Array.isArray((response as any).data)) {
      availablePermissions.value = (response as any).data.map(mapPermissionFromBackend)
      console.log('权限列表加载成功(data包裹):', availablePermissions.value.length, '个权限')
    } else if (response === null || response === undefined) {
      console.warn('权限API响应为空:', response)
      availablePermissions.value = []
      ElMessage.warning('权限列表为空，请检查后端服务')
    } else {
      console.warn('权限API响应数据格式异常:', response, '类型:', typeof response)
      availablePermissions.value = []
      ElMessage.warning('权限数据格式异常，请联系管理员')
    }
  } catch (error: unknown) {
    console.error('加载权限列表失败:', error)
    const errorMessage = error instanceof Error ? error.message : '网络错误'
    ElMessage.error('加载权限列表失败: ' + errorMessage)
    availablePermissions.value = []
  }
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  await checkAdminAccess()
  await loadPermissions()
  loadRoles()
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.role-management {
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

.actions {
  padding: 16px;
  border-bottom: 1px solid #e9ecef;
  background: #f8f9fa;
}

.permissions-card {
  margin-top: 10px;
  margin-bottom: 10px;
}

@media (max-width: 768px) {
  .role-management {
    padding: 15px;
  }
}
</style>
