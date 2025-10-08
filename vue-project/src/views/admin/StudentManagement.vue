<template>
  <div class="student-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>在华留学生管理</h1>
        <div class="actions">
          <el-button type="primary" @click="showAddModal = true" :icon="Plus">
            添加留学生
          </el-button>
          <el-button type="success" @click="batchApprove" :disabled="selectedStudents.length === 0">
            批量通过
          </el-button>
          <el-input
            v-model="searchQuery"
            placeholder="搜索学生姓名、学校、专业或国籍"
            :prefix-icon="Search"
            clearable
            style="width: 300px;"
            @input="handleSearch"
            @clear="handleSearch"
          />
        </div>
      </div>
    </el-card>

    <!-- 学生列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="paginatedStudents" style="width: 100%" stripe v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="100" />
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="school" label="院校" min-width="150" />
        <el-table-column prop="major" label="专业" min-width="120" />
        <el-table-column label="学历" width="100">
          <template #default="{ row }">
            {{ getEducationLevelText(row.educationLevel) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="approveStudent(row.id)" v-if="row.status === 'pending' || row.status === '待审核'">
              审核通过
            </el-button>
            <el-button size="small" @click="viewStudent(row)">查看</el-button>
            <el-button size="small" type="warning" @click="editStudent(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteStudent(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalStudents"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 查看学生详情对话框 -->
    <el-dialog v-model="showViewModal" title="学生详情" width="700px">
      <div v-if="selectedStudent" class="student-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ selectedStudent.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ selectedStudent.gender || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="国籍">{{ selectedStudent.nationality || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="院校">{{ selectedStudent.school }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ selectedStudent.major }}</el-descriptions-item>
          <el-descriptions-item label="学历层次">{{ getEducationLevelText(selectedStudent.educationLevel) }}</el-descriptions-item>
          <el-descriptions-item label="入学年份">{{ selectedStudent.enrollmentYear || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="毕业年份">{{ selectedStudent.graduationYear || '未提供' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">技能与求职信息</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="技能特长">{{ selectedStudent.skills || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="求职意向">{{ selectedStudent.careerGoal || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="中文水平">{{ selectedStudent.chineseLevel || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="期望薪资">{{ selectedStudent.expectedSalary || '未提供' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">联系信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="邮箱">{{ selectedStudent.email || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedStudent.phone || '未提供' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">状态信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="审核状态">
            <el-tag :type="getStatusTagType(selectedStudent.status)">
              {{ getStatusText(selectedStudent.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ selectedStudent.applyTime || '未知' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 编辑学生对话框 -->
    <el-dialog
      v-model="showEditModal"
      title="编辑学生信息"
      width="800px"
      :before-close="closeEditModal"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="studentRules"
        label-width="120px"
      >
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="editForm.name" placeholder="请输入学生姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="editForm.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" value="male" />
                <el-option label="女" value="female" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="国籍" prop="nationality">
              <el-input v-model="editForm.nationality" placeholder="请输入国籍" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="院校" prop="school">
              <el-input v-model="editForm.school" placeholder="请输入就读院校" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="editForm.major" placeholder="请输入专业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历层次" prop="educationLevel">
              <el-select v-model="editForm.educationLevel" placeholder="请选择学历" style="width: 100%">
                <el-option label="本科" value="bachelor" />
                <el-option label="硕士" value="master" />
                <el-option label="博士" value="phd" />
                <el-option label="高职" value="vocational" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入学年份" prop="enrollmentYear">
              <el-input-number v-model="editForm.enrollmentYear" :min="2000" :max="2100" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业年份" prop="graduationYear">
              <el-input-number v-model="editForm.graduationYear" :min="2000" :max="2100" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 技能与求职信息 -->
        <el-divider content-position="left">技能与求职信息</el-divider>
        <el-form-item label="技能特长" prop="skills">
          <el-input
            v-model="editForm.skills"
            type="textarea"
            :rows="3"
            placeholder="请描述技能特长"
          />
        </el-form-item>

        <el-form-item label="求职意向" prop="careerGoal">
          <el-input
            v-model="editForm.careerGoal"
            type="textarea"
            :rows="3"
            placeholder="请描述求职意向"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="中文水平" prop="chineseLevel">
              <el-select v-model="editForm.chineseLevel" placeholder="请选择中文水平" style="width: 100%">
                <el-option label="母语水平" value="native" />
                <el-option label="高级" value="advanced" />
                <el-option label="中级" value="intermediate" />
                <el-option label="初级" value="beginner" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-input v-model="editForm.expectedSalary" placeholder="例如：8,000-12,000 USD/年" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 联系信息 -->
        <el-divider content-position="left">联系信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="editForm.email" type="email" placeholder="请输入邮箱地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="editForm.phone" placeholder="如：+62-21-12345678" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 状态设置 -->
        <el-divider content-position="left">状态设置</el-divider>
        <el-form-item label="审核状态" prop="status">
          <el-select v-model="editForm.status" style="width: 200px">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeEditModal">取消</el-button>
          <el-button type="primary" @click="updateStudent">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 添加学生对话框 -->
    <el-dialog
      v-model="showAddModal"
      title="添加学生信息"
      width="800px"
      :before-close="closeAddModal"
    >
      <el-form
        ref="addFormRef"
        :model="newStudent"
        :rules="studentRules"
        label-width="120px"
      >
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="newStudent.name" placeholder="请输入学生姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="newStudent.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" value="male" />
                <el-option label="女" value="female" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="国籍" prop="nationality">
              <el-input v-model="newStudent.nationality" placeholder="请输入国籍" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="院校" prop="school">
              <el-input v-model="newStudent.school" placeholder="请输入就读院校" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="newStudent.major" placeholder="请输入专业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历层次" prop="educationLevel">
              <el-select v-model="newStudent.educationLevel" placeholder="请选择学历" style="width: 100%">
                <el-option label="本科" value="bachelor" />
                <el-option label="硕士" value="master" />
                <el-option label="博士" value="phd" />
                <el-option label="高职" value="vocational" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入学年份" prop="enrollmentYear">
              <el-input-number v-model="newStudent.enrollmentYear" :min="2000" :max="2100" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业年份" prop="graduationYear">
              <el-input-number v-model="newStudent.graduationYear" :min="2000" :max="2100" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 技能与求职信息 -->
        <el-divider content-position="left">技能与求职信息</el-divider>
        <el-form-item label="技能特长" prop="skills">
          <el-input
            v-model="newStudent.skills"
            type="textarea"
            :rows="3"
            placeholder="请描述技能特长"
          />
        </el-form-item>

        <el-form-item label="求职意向" prop="careerGoal">
          <el-input
            v-model="newStudent.careerGoal"
            type="textarea"
            :rows="3"
            placeholder="请描述求职意向"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="中文水平" prop="chineseLevel">
              <el-select v-model="newStudent.chineseLevel" placeholder="请选择中文水平" style="width: 100%">
                <el-option label="母语水平" value="native" />
                <el-option label="高级" value="advanced" />
                <el-option label="中级" value="intermediate" />
                <el-option label="初级" value="beginner" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-input v-model="newStudent.expectedSalary" placeholder="例如：8,000-12,000 USD/年" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 联系信息 -->
        <el-divider content-position="left">联系信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="newStudent.email" type="email" placeholder="请输入邮箱地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="newStudent.phone" placeholder="如：+62-21-12345678" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 状态设置 -->
        <el-divider content-position="left">状态设置</el-divider>
        <el-form-item label="审核状态" prop="status">
          <el-select v-model="newStudent.status" style="width: 200px">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeAddModal">取消</el-button>
          <el-button type="primary" @click="addStudent">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import studentApi from '@/api/modules/student'

/**
 * 学生接口定义
 */
interface Student {
  id: string
  name: string
  school: string
  major: string
  educationLevel: string
  status: string
  contact: string
  applyTime: string
  gender?: string
  nationality?: string
  enrollmentYear?: number
  graduationYear?: number
  skills?: string
  careerGoal?: string
  chineseLevel?: string
  expectedSalary?: string
  email?: string
  phone?: string
}

/**
 * 新学生表单接口定义
 */
interface NewStudent {
  name: string
  gender: string
  nationality: string
  school: string
  major: string
  educationLevel: string
  enrollmentYear: number | null
  graduationYear: number | null
  skills: string
  careerGoal: string
  chineseLevel: string
  expectedSalary: string
  email: string
  phone: string
  status: string
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

/**
 * 响应式数据
 */
const students = ref<Student[]>([])
const searchQuery = ref<string>('')
const currentPage = ref<number>(1)
const pageSize = ref<number>(5)
const showAddModal = ref<boolean>(false)
const showViewModal = ref<boolean>(false)
const showEditModal = ref<boolean>(false)
const selectedStudent = ref<Student | null>(null)
const selectedStudents = ref<Student[]>([])
const addFormRef = ref<FormInstance>()
const editFormRef = ref<FormInstance>()
const loading = ref<boolean>(false)
const totalStudents = ref<number>(0)

/**
 * 表单数据
 */
const newStudent = ref<NewStudent>({
  name: '',
  gender: '',
  nationality: '',
  school: '',
  major: '',
  educationLevel: '',
  enrollmentYear: null,
  graduationYear: null,
  skills: '',
  careerGoal: '',
  chineseLevel: '',
  expectedSalary: '',
  email: '',
  phone: '',
  status: 'pending'
})

const editForm = ref<NewStudent>({
  name: '',
  gender: '',
  nationality: '',
  school: '',
  major: '',
  educationLevel: '',
  enrollmentYear: null,
  graduationYear: null,
  skills: '',
  careerGoal: '',
  chineseLevel: '',
  expectedSalary: '',
  email: '',
  phone: '',
  status: 'pending'
})

/**
 * 表单验证规则
 */
const studentRules: FormRules = {
  name: [
    { required: true, message: '请输入学生姓名', trigger: 'blur' }
  ],
  school: [
    { required: true, message: '请输入就读院校', trigger: 'blur' }
  ],
  major: [
    { required: true, message: '请输入专业名称', trigger: 'blur' }
  ],
  educationLevel: [
    { required: true, message: '请选择学历层次', trigger: 'change' }
  ]
}

/**
 * 计算属性
 */
const paginatedStudents = computed(() => {
  // 后端API已经处理了分页和搜索，直接返回当前页的数据
  return students.value
})

const totalPages = computed(() => {
  return Math.ceil(totalStudents.value / pageSize.value)
})

/**
 * 方法
 */
const loadStudents = async () => {
  try {
    loading.value = true
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      name: searchQuery.value || undefined,
      nationality: undefined,
      chineseLevel: undefined,
      educationLevel: undefined,
      status: undefined,
      school: undefined,
      major: undefined
    }
    
    const response = await studentApi.getStudents(params)
    students.value = response.records || []
    totalStudents.value = response.total || 0
  } catch (error) {
    console.error('加载学生数据失败:', error)
    ElMessage.error('加载学生数据失败，请稍后重试')
    students.value = []
    totalStudents.value = 0
  } finally {
    loading.value = false
  }
}

const getStatusTagType = (status: string) => {
  const statusMap: Record<string, string> = {
    'approved': 'success',
    'pending': 'warning', 
    '已通过': 'success',
    '待审核': 'warning'
  }
  return statusMap[status] || ''
}

/**
 * 获取状态显示文本
 */
const getStatusText = (status: string) => {
  const statusTextMap: Record<string, string> = {
    'approved': '已通过',
    'pending': '待审核',
    '已通过': '已通过',
    '待审核': '待审核'
  }
  return statusTextMap[status] || status
}

/**
 * 获取学历层次中文显示文本
 */
const getEducationLevelText = (educationLevel: string) => {
  const educationLevelMap: Record<string, string> = {
    'bachelor': '本科',
    'master': '硕士',
    'phd': '博士',
    'vocational': '高职',
    'other': '其他'
  }
  return educationLevelMap[educationLevel] || educationLevel
}
const handleSearch = () => {
  currentPage.value = 1
  loadStudents()
}

const viewStudent = (student: Student) => {
  selectedStudent.value = student
  showViewModal.value = true
}

const editStudent = (student: Student) => {
  editForm.value = {
    name: student.name,
    gender: student.gender || '',
    nationality: student.nationality || '',
    school: student.school,
    major: student.major,
    educationLevel: student.educationLevel,
    enrollmentYear: student.enrollmentYear || null,
    graduationYear: student.graduationYear || null,
    skills: student.skills || '',
    careerGoal: student.careerGoal || '',
    chineseLevel: student.chineseLevel || '',
    expectedSalary: student.expectedSalary || '',
    email: student.email || '',
    phone: student.phone || '',
    status: student.status
  }
  selectedStudent.value = student
  showEditModal.value = true
}

const updateStudent = async () => {
  if (!editFormRef.value || !selectedStudent.value) return
  
  try {
    const valid = await editFormRef.value.validate()
    if (valid) {
      loading.value = true
      await studentApi.updateStudent(selectedStudent.value.id, editForm.value)
      ElMessage.success('学生信息更新成功')
      closeEditModal()
      loadStudents() // 重新加载数据
    }
  } catch (error) {
    console.error('更新学生信息失败:', error)
    ElMessage.error('更新学生信息失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const deleteStudent = async (studentId: string) => {
  try {
    const student = students.value.find(s => s.id === studentId)
    if (!student) return
    
    await ElMessageBox.confirm(
      `确定要删除学生 "${student.name}" 吗？此操作不可撤销。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    loading.value = true
    await studentApi.deleteStudent(studentId)
    ElMessage.success('学生删除成功')
    loadStudents() // 重新加载数据
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除学生失败:', error)
      ElMessage.error('删除学生失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

/**
 * 处理选择变化
 */
const handleSelectionChange = (selection: Student[]) => {
  selectedStudents.value = selection
}

/**
 * 审核通过学生
 */
const approveStudent = async (studentId: string) => {
  try {
    await ElMessageBox.confirm(
      `确定要通过该学生的申请吗？`,
      '确认审核',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    loading.value = true
    await studentApi.reviewResume(studentId, 'approved')
    ElMessage.success(`学生审核通过成功`)
    await loadStudents() // 重新加载数据
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error(error.response?.data?.message || '审核失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

/**
 * 批量审核通过
 */
const batchApprove = async () => {
  if (selectedStudents.value.length === 0) {
    ElMessage.warning('请先选择要审核的学生')
    return
  }
  
  // 过滤出待审核的学生
  const pendingStudents = selectedStudents.value.filter(student => 
    student.status === 'pending' || student.status === '待审核'
  )
  
  if (pendingStudents.length === 0) {
    ElMessage.warning('所选学生中没有待审核的学生')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要批量通过 ${pendingStudents.length} 个学生的申请吗？`,
      '确认批量审核',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    loading.value = true
    const ids = pendingStudents.map(student => student.id)
    await studentApi.batchReviewResumes(ids, 'approved')
    ElMessage.success(`批量审核通过成功`)
    selectedStudents.value = []
    await loadStudents() // 重新加载数据
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
      ElMessage.error(error.response?.data?.message || '批量审核失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

const addStudent = async () => {
  if (!addFormRef.value) return
  
  try {
    const valid = await addFormRef.value.validate()
    if (valid) {
      loading.value = true
      await studentApi.createStudent(newStudent.value)
      ElMessage.success('学生添加成功')
      closeAddModal()
      loadStudents() // 重新加载数据
    }
  } catch (error) {
    console.error('添加学生失败:', error)
    ElMessage.error('添加学生失败，请检查输入信息')
  } finally {
    loading.value = false
  }
}

const resetAddForm = () => {
  newStudent.value = {
    name: '',
    gender: '',
    nationality: '',
    school: '',
    major: '',
    educationLevel: '',
    enrollmentYear: null,
    graduationYear: null,
    skills: '',
    careerGoal: '',
    chineseLevel: '',
    expectedSalary: '',
    email: '',
    phone: '',
    status: 'pending'
  }
  if (addFormRef.value) {
    addFormRef.value.resetFields()
  }
}

const resetEditForm = () => {
  editForm.value = {
    name: '',
    gender: '',
    nationality: '',
    school: '',
    major: '',
    educationLevel: '',
    enrollmentYear: null,
    graduationYear: null,
    skills: '',
    careerGoal: '',
    chineseLevel: '',
    expectedSalary: '',
    email: '',
    phone: '',
    status: 'pending'
  }
  if (editFormRef.value) {
    editFormRef.value.resetFields()
  }
}

const closeAddModal = () => {
  showAddModal.value = false
  resetAddForm()
}

const closeEditModal = () => {
  showEditModal.value = false
  resetEditForm()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadStudents()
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
  loadStudents()
})
</script>

<style scoped>
.student-management {
  padding: 20px;
}

.page-header-card {
  margin-bottom: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.actions {
  display: flex;
  gap: 16px;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.student-detail {
  padding: 20px 0;
}

.dialog-footer {
  text-align: right;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .actions {
    flex-direction: column;
    gap: 10px;
    width: 100%;
  }
}
</style>
