<template>
  <div class="school-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>印尼高校管理</h1>
        <div class="actions">
          <el-button type="primary" @click="openAddModal" :icon="Plus">
            添加学校
          </el-button>
          <el-button type="success" @click="exportSchools" :icon="Download">
            导出数据
          </el-button>
          <el-upload
            ref="uploadRef"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :headers="uploadHeaders"
            action="http://localhost:8080/api/schools/indonesia/import"
            accept=".xlsx,.xls"
            style="display: inline-block; margin-left: 10px;"
          >
            <el-button type="warning" :icon="Upload">
              导入数据
            </el-button>
          </el-upload>
          <el-button type="info" @click="downloadTemplate" :icon="Download" style="margin-left: 10px;">
            下载模板
          </el-button>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索学校..."
            :prefix-icon="Search"
            @input="searchSchools"
            style="width: 300px; margin-left: 10px;"
            clearable
          />
        </div>
      </div>
    </el-card>

    <!-- 筛选器 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-container">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-select v-model="typeFilter" placeholder="学校性质" @change="applyFilters" clearable>
              <el-option label="国立本科" value="national_undergraduate" />
              <el-option label="私立本科" value="private_undergraduate" />
              <el-option label="国立理工" value="national_polytechnic" />
              <el-option label="私立理工" value="private_polytechnic" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select v-model="cooperationFilter" placeholder="合作需求" @change="applyFilters" clearable>
              <el-option label="海外实训室共建" value="overseas_training_room" />
              <el-option label="人才联合培养" value="talent_training" />
              <el-option label="联合国际竞赛" value="international_competition" />
              <el-option label="师资交流互访" value="faculty_exchange" />
              <el-option label="学生短期技能提升" value="student_skills" />
              <el-option label="综合项目共建" value="comprehensive_project" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select v-model="locationFilter" placeholder="地理位置" @change="applyFilters" clearable>
              <el-option label="爪哇岛" value="java" />
              <el-option label="苏门答腊岛" value="sumatra" />
              <el-option label="加里曼丹岛" value="kalimantan" />
              <el-option label="苏拉威西岛" value="sulawesi" />
              <el-option label="巴布亚岛" value="papua" />
              <el-option label="巴厘岛" value="bali" />
              <el-option label="马鲁古群岛" value="maluku" />
              <el-option label="努沙登加拉群岛" value="nusa-tenggara" />
              <el-option label="其他岛屿" value="other" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button @click="clearFilters">清除筛选</el-button>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 高校列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="paginatedSchools" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="学校名称" min-width="200" />
        <el-table-column prop="address" label="详细地址" min-width="200" />
        <el-table-column label="学校性质" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getSchoolTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入盟状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.allianceStatus === 'joined' ? 'success' : 'info'">
              {{ row.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewSchool(row)">查看</el-button>
            <el-button size="small" type="warning" @click="editSchool(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteSchool(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="filteredSchools.length"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑印尼高校对话框 -->
    <el-dialog
      v-model="showAddModal"
      :title="editingSchool ? '编辑印尼高校' : '添加印尼高校'"
      width="800px"
      :before-close="closeModal"
    >
      <el-form
        ref="schoolFormRef"
        :model="currentSchool"
        :rules="schoolRules"
        label-width="120px"
      >
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校名称" prop="name">
              <el-input v-model="currentSchool.name" placeholder="请输入学校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名称" prop="englishName">
              <el-input v-model="currentSchool.englishName" placeholder="请输入英文名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校性质" prop="type">
              <el-select v-model="currentSchool.type" placeholder="请选择学校性质" style="width: 100%">
                <el-option label="国立本科" value="national_undergraduate" />
                <el-option label="私立本科" value="private_undergraduate" />
                <el-option label="国立理工" value="national_polytechnic" />
                <el-option label="私立理工" value="private_polytechnic" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入盟状态" prop="allianceStatus">
              <el-select v-model="currentSchool.allianceStatus" style="width: 100%">
                <el-option label="未入盟" value="not_joined" />
                <el-option label="已入盟" value="joined" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="官方网站" prop="website">
              <el-input v-model="currentSchool.website" placeholder="请输入官方网站地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地理位置" prop="location">
              <el-select v-model="currentSchool.location" placeholder="请选择地理位置" style="width: 100%">
                <el-option label="爪哇岛" value="java" />
                <el-option label="苏门答腊岛" value="sumatra" />
                <el-option label="加里曼丹岛" value="kalimantan" />
                <el-option label="苏拉威西岛" value="sulawesi" />
                <el-option label="巴布亚岛" value="papua" />
                <el-option label="巴厘岛" value="bali" />
                <el-option label="马鲁古群岛" value="maluku" />
                <el-option label="努沙登加拉群岛" value="nusa-tenggara" />
                <el-option label="其他岛屿" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="address">
          <el-input v-model="currentSchool.address" placeholder="请输入详细地址" />
        </el-form-item>

        <!-- 学校介绍 -->
        <el-divider content-position="left">学校介绍</el-divider>
        <el-form-item label="学校简介" prop="description">
          <el-input
            v-model="currentSchool.description"
            type="textarea"
            :rows="3"
            placeholder="请输入学校简介"
          />
        </el-form-item>

        <el-form-item label="院系介绍" prop="departments">
          <el-input
            v-model="currentSchool.departments"
            type="textarea"
            :rows="3"
            placeholder="请输入院系介绍"
          />
        </el-form-item>

        <el-form-item label="主要专业" prop="majors">
          <el-input
            v-model="currentSchool.majors"
            type="textarea"
            :rows="3"
            placeholder="请输入主要专业"
          />
        </el-form-item>

        <el-form-item label="合作专业" prop="cooperationMajors">
          <el-input
            v-model="currentSchool.cooperationMajors"
            type="textarea"
            :rows="3"
            placeholder="请输入合作专业"
          />
        </el-form-item>

        <!-- 合作需求 -->
        <el-divider content-position="left">合作需求</el-divider>
        <el-form-item label="合作需求" prop="cooperationNeeds">
          <el-select v-model="currentSchool.cooperationNeeds" placeholder="请选择合作需求" style="width: 100%">
            <el-option label="海外实训室共建" value="overseas_training_room" />
            <el-option label="人才联合培养" value="talent_training" />
            <el-option label="联合国际竞赛" value="international_competition" />
            <el-option label="师资交流互访" value="faculty_exchange" />
            <el-option label="学生短期技能提升" value="student_skills" />
            <el-option label="综合项目共建" value="comprehensive_project" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="需求详细内容" prop="cooperationDetails">
          <el-input
            v-model="currentSchool.cooperationDetails"
            type="textarea"
            :rows="3"
            placeholder="请输入需求详细内容"
          />
        </el-form-item>

        <!-- 联系信息 -->
        <el-divider content-position="left">联系信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人姓名" prop="contactName">
              <el-input v-model="currentSchool.contactName" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位" prop="contactPosition">
              <el-input v-model="currentSchool.contactPosition" placeholder="请输入职位" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="currentSchool.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="contactEmail">
              <el-input v-model="currentSchool.contactEmail" placeholder="请输入邮箱地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联系地址" prop="contactAddress">
          <el-input v-model="currentSchool.contactAddress" placeholder="请输入联系地址" />
        </el-form-item>

        <!-- 图片上传 -->
        <el-divider content-position="left">图片上传</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校Logo">
              <el-upload
                class="logo-uploader"
                :show-file-list="false"
                :before-upload="beforeLogoUpload"
                :on-change="handleLogoChange"
                action="#"
                :auto-upload="false"
              >
                <img v-if="currentSchool.logoUrl" :src="getImageUrl(currentSchool.logoUrl)" class="logo" />
                <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校照片">
              <el-upload
                :file-list="photosList"
                list-type="picture-card"
                :on-preview="handlePictureCardPreview"
                :on-remove="handleRemove"
                :on-change="handlePhotosChange"
                action="#"
                :auto-upload="false"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeModal">取消</el-button>
          <el-button type="primary" @click="saveSchool">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="showViewModal" title="高校详情" width="600px">
      <div v-if="viewingSchool" class="school-detail">
        <!-- Logo显示 -->
        <div v-if="viewingSchool.logo" style="display: flex; justify-content: center; align-items: center; margin-bottom: 20px;">
          <img :src="getImageUrl(viewingSchool.logo)" :alt="viewingSchool.name + ' Logo'"
               style="max-width: 200px; max-height: 100px; object-fit: contain; border: 1px solid #ddd; border-radius: 8px;" />
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="高校名称">{{ viewingSchool.name || '无信息' }}</el-descriptions-item>
          <el-descriptions-item label="英文名称">{{ viewingSchool.englishName || '无信息' }}</el-descriptions-item>
          <el-descriptions-item label="详细地址">{{ viewingSchool.address || '无信息' }}</el-descriptions-item>
          <el-descriptions-item label="高校类型">{{ getSchoolTypeText(viewingSchool.type) || '无信息' }}</el-descriptions-item>
          <el-descriptions-item label="地理位置">{{ viewingSchool.location || '无信息' }}</el-descriptions-item>
          <el-descriptions-item label="入盟状态">
            <el-tag :type="viewingSchool.allianceStatus === 'joined' ? 'success' : 'info'">
              {{ viewingSchool.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="官方网站" :span="2">
            <el-link v-if="viewingSchool.website" :href="viewingSchool.website" target="_blank" type="primary">
              {{ viewingSchool.website }}
            </el-link>
            <span v-else>无信息</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">学校介绍</el-divider>
        <div class="info-section">
          <div class="info-content">
            <div class="info-item">
              <i class="fas fa-info-circle"></i>
              <span><strong>高校简介：</strong>{{ viewingSchool.description || '无信息' }}</span>
            </div>
            <div class="info-item">
              <i class="fas fa-building"></i>
              <span><strong>院系介绍：</strong>{{ viewingSchool.departments || '无信息' }}</span>
            </div>
            <div class="info-item">
              <i class="fas fa-graduation-cap"></i>
              <span><strong>主要专业：</strong>{{ viewingSchool.majors || '无信息' }}</span>
            </div>
            <div class="info-item">
              <i class="fas fa-handshake"></i>
              <span><strong>合作专业：</strong>{{ viewingSchool.cooperationMajors || '无信息' }}</span>
            </div>
          </div>
        </div>

        <el-divider content-position="left">合作需求</el-divider>
        <div class="info-section">
          <div class="info-content">
            <div class="info-item">
              <i class="fas fa-bullseye"></i>
              <span><strong>合作需求：</strong>{{ getCooperationNeedsText(viewingSchool.cooperationNeeds || '') || '无信息' }}</span>
            </div>
            <div class="info-item">
              <i class="fas fa-clipboard-list"></i>
              <span><strong>需求详细内容：</strong>{{ viewingSchool.cooperationDetails || '无信息' }}</span>
            </div>
          </div>
        </div>

        <el-divider content-position="left">联系信息</el-divider>
        <div class="contact-section">
          <!-- 联系信息显示 -->
          <div class="contact-info">
            <div class="contact-item">
              <i class="fas fa-user"></i>
              <span><strong>联系人：</strong>{{ viewingSchool.contactName || '无信息' }}</span>
            </div>
            <div class="contact-item">
              <i class="fas fa-briefcase"></i>
              <span><strong>职位：</strong>{{ viewingSchool.contactPosition || '无信息' }}</span>
            </div>
            <div class="contact-item">
              <i class="fas fa-phone"></i>
              <span><strong>电话：</strong>{{ viewingSchool.contactPhone || '无信息' }}</span>
            </div>
            <div class="contact-item">
              <i class="fas fa-envelope"></i>
              <span><strong>邮箱：</strong>{{ viewingSchool.contactEmail || '无信息' }}</span>
            </div>
            <div class="contact-item">
              <i class="fas fa-map-marker-alt"></i>
              <span><strong>地址：</strong>{{ viewingSchool.contactAddress || '无信息' }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="dialogVisible">
      <img w-full :src="dialogImageUrl" alt="Preview Image" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Download, Upload } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'
import { indonesiaSchoolApi } from '@/api/modules/school'


/**
 * 印尼高校接口定义
 */
interface IndonesiaSchool {
  id: number
  name: string
  englishName: string
  address: string
  type: 'national_undergraduate' | 'private_undergraduate' | 'national_polytechnic' | 'private_polytechnic'
  allianceStatus: 'joined' | 'not_joined'
  website?: string
  location?: string
  description?: string
  departments?: string
  majors?: string
  cooperationMajors?: string
  cooperationNeeds?: string
  cooperationDetails?: string
  contactName?: string
  contactPosition?: string
  contactPhone?: string
  contactEmail?: string
  contactAddress?: string
  logo?: string
  photos?: string[]
}

/**
 * 新高校表单接口定义
 */
interface NewIndonesiaSchool {
  name: string
  englishName: string
  address: string
  type: 'national_undergraduate' | 'private_undergraduate' | 'national_polytechnic' | 'private_polytechnic'
  allianceStatus: 'joined' | 'not_joined'
  website: string
  location: string
  description: string
  departments: string
  majors: string
  cooperationMajors: string
  cooperationNeeds: string
  cooperationDetails: string
  contactName: string
  contactPosition: string
  contactPhone: string
  contactEmail: string
  contactAddress: string
  logoUrl: string
  photos: string[]
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

/**
 * 响应式数据
 */
const schools = ref<IndonesiaSchool[]>([])
const searchKeyword = ref<string>('')
const currentPage = ref<number>(1)
const pageSize = ref<number>(5)
const showAddModal = ref<boolean>(false)
const showViewModal = ref<boolean>(false)
const editingSchool = ref<IndonesiaSchool | null>(null)
const viewingSchool = ref<IndonesiaSchool | null>(null)
const schoolFormRef = ref<FormInstance>()

// 筛选器
const typeFilter = ref<string>('')
const cooperationFilter = ref<string>('')
const locationFilter = ref<string>('')

// 图片上传相关
const dialogImageUrl = ref('')
const dialogVisible = ref(false)
const photosList = ref<any[]>([])

/**
 * 新高校表单数据
 */
const currentSchool = ref<NewIndonesiaSchool>({
  name: '',
  englishName: '',
  address: '',
  type: 'national_undergraduate',
  allianceStatus: 'not_joined',
  website: '',
  location: '',
  description: '',
  departments: '',
  majors: '',
  cooperationMajors: '',
  cooperationNeeds: '',
  cooperationDetails: '',
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  logoUrl: '',
  photos: []
})

/**
 * 表单验证规则
 */
const schoolRules: FormRules = {
  name: [
    { required: true, message: '请输入学校名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择学校性质', trigger: 'change' }
  ]
}

/**
 * 计算属性
 */
const filteredSchools = computed(() => {
  let filtered = schools.value
  
  // 搜索过滤
  if (searchKeyword.value) {
    const query = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(school => 
      school.name.toLowerCase().includes(query) ||
      school.englishName.toLowerCase().includes(query) ||
      school.address.toLowerCase().includes(query)
    )
  }
  
  // 类型筛选
  if (typeFilter.value) {
    filtered = filtered.filter(school => school.type === typeFilter.value)
  }
  
  // 合作需求筛选
  if (cooperationFilter.value) {
    filtered = filtered.filter(school => school.cooperationNeeds === cooperationFilter.value)
  }
  
  // 地理位置筛选
  if (locationFilter.value) {
    filtered = filtered.filter(school => school.location === locationFilter.value)
  }
  
  return filtered
})

const paginatedSchools = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredSchools.value.slice(start, end)
})

const uploadHeaders = computed(() => {
  const token = adminAuthStore.adminToken
  return token ? { Authorization: `Bearer ${token}` } : {}
})

/**
 * 方法
 */
const loadSchools = async () => {
  console.log('🔍 开始加载印尼高校数据...')
  try {
    // 检查管理员登录状态
    const adminAuthStore = useAdminAuthStore()
    await adminAuthStore.restoreFromStorage()
    
    if (!adminAuthStore.isAdminLoggedIn) {
      console.warn('⚠️ 管理员未登录，无法加载数据')
      ElMessage.warning('请先登录管理后台')
      return
    }
    
    console.log('📡 调用API: indonesiaSchoolApi.getSchoolPage')
    const response = await indonesiaSchoolApi.getSchoolPage({
      current: 1,
      size: 1000,
      maskSensitive: false
    })
    
    console.log('📥 API响应:', response)
    
    if (response && response.records) {
      console.log('✅ 成功获取数据，记录数:', response.records.length)
      console.log('🔍 第一条记录的详细数据:', response.records[0]) // 添加调试日志查看数据结构
      
      // 专门调试majorPrograms和cooperationPrograms字段
      if (response.records.length > 0) {
        const firstRecord = response.records[0]
        console.log('🔍 majorPrograms字段:', firstRecord.majorPrograms, '类型:', typeof firstRecord.majorPrograms)
        console.log('🔍 cooperationPrograms字段:', firstRecord.cooperationPrograms, '类型:', typeof firstRecord.cooperationPrograms)
      }
      
      schools.value = response.records.map((item: any) => ({
        id: item.id,
        name: item.name,
        englishName: item.englishName || '',
        address: item.address || '',
        type: item.schoolNature || 'national_undergraduate',
        allianceStatus: item.allianceStatus || 'not_joined',
        website: item.website || '',
        location: item.location || 'java',
        description: item.description || '',
        departments: item.departmentIntroduction || '', // 从后端的departmentIntroduction字段映射
        majors: item.majorPrograms || '', // 直接使用字符串
        cooperationMajors: item.cooperationPrograms || '', // 直接使用字符串
        cooperationNeeds: item.cooperationNeeds || '',
        cooperationDetails: item.cooperationNeedsDetail || '',
        contactName: item.contactName || '',
        contactPosition: item.contactPosition || '',
        contactPhone: item.contactPhone || '',
        contactEmail: item.contactEmail || '',
        contactAddress: item.contactAddress || '',
        logo: item.logoUrl || ''
      }))
      console.log('🎯 处理后的学校数据:', schools.value)
    } else {
      console.warn('⚠️ API响应格式异常:', response)
    }
  } catch (error) {
    console.error('❌ 加载印尼高校数据失败:', error)
    ElMessage.error('加载高校数据失败，使用模拟数据')
    
    // 如果API调用失败，使用模拟数据
    schools.value = [
      {
        id: 1,
        name: '印度尼西亚大学',
        englishName: 'University of Indonesia',
        address: '印度尼西亚雅加达德波克市',
        type: 'national_undergraduate',
        allianceStatus: 'joined',
        website: 'https://www.ui.ac.id',
        location: 'java',
        description: '印度尼西亚最古老和最著名的大学之一，成立于1849年。',
        departments: '医学院、工程学院、法学院、经济学院等',
        majors: '医学、工程、法律、经济、社会科学',
        cooperationMajors: '国际商务、工程技术、医学研究',
        cooperationNeeds: 'talent_training',
        cooperationDetails: '希望在工程技术和医学研究领域开展深度合作',
        contactName: 'Dr. Ahmad Sutanto',
        contactPosition: '国际合作部主任',
        contactPhone: '+62-21-7863479',
        contactEmail: 'international@ui.ac.id',
        contactAddress: 'Kampus UI Depok, Jawa Barat 16424',
        photos: [
          'https://example.com/ui-campus1.jpg',
          'https://example.com/ui-campus2.jpg'
        ]
      },
      {
        id: 2,
        name: '万隆理工学院',
        englishName: 'Bandung Institute of Technology',
        address: '印度尼西亚西爪哇省万隆市',
        type: 'national_polytechnic',
        allianceStatus: 'not_joined',
        website: 'https://www.itb.ac.id',
        location: 'java',
        description: '印尼顶尖的理工科大学，在工程和技术领域享有盛誉。',
        departments: '工程学院、科学学院、艺术设计学院',
        majors: '土木工程、机械工程、电气工程、计算机科学',
        cooperationMajors: '工程技术、工业设计',
        cooperationNeeds: 'overseas_training_room',
        cooperationDetails: '希望建立海外实训基地，提升学生实践能力',
        contactName: 'Prof. Siti Rahayu',
        contactPosition: '副校长',
        contactPhone: '+62-22-2500935',
        contactEmail: 'intl@itb.ac.id',
        contactAddress: 'Jl. Ganesha 10, Bandung 40132',
        photos: [
          'https://example.com/itb-campus1.jpg'
        ]
      },
      {
        id: 3,
        name: '加札马达大学',
        englishName: 'Gadjah Mada University',
        address: '印度尼西亚日惹特区',
        type: 'national_undergraduate',
        allianceStatus: 'joined',
        website: 'https://www.ugm.ac.id',
        location: 'java',
        description: '印尼最大的公立大学之一，以其多元化的学科设置而闻名。',
        departments: '文学院、社会政治学院、经济商业学院、农业学院',
        majors: '文学、政治学、经济学、农业科学',
        cooperationMajors: '国际关系、农业技术',
        cooperationNeeds: 'faculty_exchange',
        cooperationDetails: '希望开展师资交流项目，提升教学质量',
        contactName: 'Dr. Bambang Wijaya',
        contactPosition: '国际事务处长',
        contactPhone: '+62-274-588688',
        contactEmail: 'oia@ugm.ac.id',
        contactAddress: 'Bulaksumur, Yogyakarta 55281',
        photos: []
      }
    ]
  }
}

const getSchoolTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    // 新的统一枚举值
    'public': '公立大学',
    'private': '私立大学',
    'vocational': '职业学院',
    'technical': '技术学院',
    // 保留旧的枚举值以兼容旧数据（连字符格式）
    'national-undergraduate': '国立本科',
    'private-undergraduate': '私立本科',
    'national-polytechnic': '国立理工',
    'private-polytechnic': '私立理工',
    // 添加后端数据库实际使用的下划线格式
    'national_undergraduate': '国立本科',
    'private_undergraduate': '私立本科',
    'national_polytechnic': '国立理工',
    'private_polytechnic': '私立理工'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type: string) => {
  // 支持新旧枚举值的标签类型映射
  if (type === 'public' || type === 'national-undergraduate' || type === 'national_undergraduate') {
    return 'success'
  } else if (type === 'private' || type === 'private-undergraduate' || type === 'private_undergraduate') {
    return 'warning'
  } else if (type === 'technical' || type === 'national-polytechnic' || type === 'national_polytechnic') {
    return 'info'
  } else if (type === 'vocational' || type === 'private-polytechnic' || type === 'private_polytechnic') {
    return 'danger'
  }
  return 'info'
}

const searchSchools = () => {
  currentPage.value = 1
}

const handlePageChange = (page: number) => {
  currentPage.value = page
}

const viewSchool = (school: IndonesiaSchool) => {
  viewingSchool.value = school
  showViewModal.value = true
}

const editSchool = (school: IndonesiaSchool) => {
  editingSchool.value = school
  currentSchool.value = {
    name: school.name,
    englishName: school.englishName,
    address: school.address,
    type: school.type,
    allianceStatus: school.allianceStatus,
    website: school.website || '',
    location: school.location || '',
    description: school.description || '',
    departments: school.departments || '',
    majors: school.majors || '',
    cooperationMajors: school.cooperationMajors || '',
    cooperationNeeds: school.cooperationNeeds || '',
    cooperationDetails: school.cooperationDetails || '',
    contactName: school.contactName || '',
    contactPosition: school.contactPosition || '',
    contactPhone: school.contactPhone || '',
    contactEmail: school.contactEmail || '',
    contactAddress: school.contactAddress || '',
    logoUrl: school.logo || '',
    photos: school.photos ? (typeof school.photos === 'string' ? JSON.parse(school.photos) : school.photos) : []
  }
  // 加载学校照片到上传组件
  let photosArray = []
  if (school.photos) {
    if (typeof school.photos === 'string') {
      try {
        photosArray = JSON.parse(school.photos)
      } catch (e) {
        photosArray = []
      }
    } else if (Array.isArray(school.photos)) {
      photosArray = school.photos
    }
  }
  
  if (photosArray.length > 0) {
    photosList.value = photosArray.map((url: string, index: number) => ({
      uid: `photo-${index}`,
      name: `photo-${index}.jpg`,
      status: 'done',
      url: url
    }))
  } else {
    photosList.value = []
  }
  showAddModal.value = true
}

// 筛选器方法
const applyFilters = () => {
  currentPage.value = 1
}

const clearFilters = () => {
  typeFilter.value = ''
  cooperationFilter.value = ''
  locationFilter.value = ''
  currentPage.value = 1
}

// 文件上传处理
const handleLogoSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {
  // handleLogoSuccess不再需要处理URL，因为handleLogoChange已经处理了
  // 这里只是Element Plus上传组件的成功回调，实际的URL设置在handleLogoChange中完成
}

const handleLogoChange: UploadProps['onChange'] = async (uploadFile) => {
  console.log('=== Logo上传事件触发 ===')
  console.log('uploadFile对象:', uploadFile)
  console.log('uploadFile.raw存在:', !!uploadFile.raw)
  console.log('uploadFile状态:', uploadFile.status)
  console.log('当前currentSchool.logoUrl:', currentSchool.value.logoUrl)
  
  if (uploadFile.raw) {
    try {
      // 创建FormData对象
      const formData = new FormData()
      formData.append('file', uploadFile.raw)
      formData.append('directory', 'school-logos')
      
      console.log('准备上传Logo文件:', uploadFile.raw.name)
      console.log('文件大小:', uploadFile.raw.size)
      console.log('文件类型:', uploadFile.raw.type)
      
      // 获取管理员认证头信息
      const adminAuthStore = useAdminAuthStore()
      const headers: Record<string, string> = {}
      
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
      
      console.log('Logo上传响应状态:', response.status)
      console.log('响应头:', response.headers)
      
      if (response.ok) {
        const result = await response.json()
        console.log('Logo上传响应数据:', result)
        
        if (result.code === 200) {
          // 更新logo URL为服务器返回的路径
          const oldLogoUrl = currentSchool.value.logoUrl
          
          // 处理服务器返回的数据格式
          let logoUrl = ''
          if (typeof result.data === 'string') {
            logoUrl = result.data
          } else if (result.data && typeof result.data === 'object') {
            // 如果返回的是对象，优先使用fileUrl，其次使用filePath
            logoUrl = result.data.fileUrl || result.data.filePath || ''
          }
          
          currentSchool.value.logoUrl = logoUrl
          
          console.log('Logo上传成功!')
          console.log('旧logoUrl:', oldLogoUrl)
          console.log('服务器返回数据:', result.data)
          console.log('处理后的logoUrl:', logoUrl)
          console.log('更新后currentSchool.logoUrl:', currentSchool.value.logoUrl)
          console.log('currentSchool对象:', JSON.stringify(currentSchool.value, null, 2))
          
          ElMessage.success('Logo上传成功')
        } else {
          throw new Error(result.message || '上传失败')
        }
      } else {
        const errorText = await response.text()
        console.error('上传失败响应:', errorText)
        throw new Error('上传失败')
      }
    } catch (error) {
      console.error('Logo上传失败:', error)
      ElMessage.error('Logo上传失败，请重试')
    }
  } else {
    console.log('uploadFile.raw不存在，跳过上传')
  }
}

/**
 * 处理学校照片文件上传
 */
const handlePhotosChange = async (uploadFile: any, fileList: any[]) => {
  console.log('=== 照片上传事件触发 ===')
  console.log('uploadFile对象:', uploadFile)
  console.log('fileList:', fileList)
  console.log('uploadFile.raw存在:', !!uploadFile.raw)
  
  if (!uploadFile.raw) {
    console.log('uploadFile.raw不存在，跳过上传')
    return
  }
  
  const formData = new FormData()
  formData.append('file', uploadFile.raw)
  formData.append('directory', 'school-photos')
  
  console.log('准备上传照片文件:', uploadFile.raw.name)
  
  try {
    const response = await fetch('http://localhost:8080/api/files/upload', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`
      },
      body: formData
    })
    
    console.log('照片上传响应状态:', response.status)
    
    if (response.ok) {
      const result = await response.json()
      console.log('照片上传响应数据:', result)
      
      if (result.code === 200) {
        // 处理服务器返回的数据格式
        let photoUrl = ''
        if (typeof result.data === 'string') {
          photoUrl = result.data
        } else if (result.data && typeof result.data === 'object') {
          // 如果返回的是对象，优先使用fileUrl，其次使用filePath
          photoUrl = result.data.fileUrl || result.data.filePath || ''
        }
        
        console.log('处理后的photoUrl:', photoUrl)
        
        // 更新文件列表中对应文件的URL
        const index = photosList.value.findIndex(item => item.uid === uploadFile.uid)
        if (index !== -1) {
          photosList.value[index].url = photoUrl
          console.log('更新现有文件URL，索引:', index)
        } else {
          // 如果找不到对应的文件，添加新的文件项
          photosList.value.push({
            uid: uploadFile.uid,
            name: uploadFile.name,
            status: 'done',
            url: photoUrl
          })
          console.log('添加新文件到列表')
        }
        
        // 同步更新currentSchool.photos数组
        currentSchool.value.photos = photosList.value
          .filter(item => item.url && item.url.length > 0)
          .map(item => item.url)
        
        console.log('更新后的photosList:', photosList.value)
        console.log('更新后的currentSchool.photos:', currentSchool.value.photos)
        
        ElMessage.success('照片上传成功')
       } else {
         ElMessage.error(result.message || '照片上传失败')
       }
     } else {
       ElMessage.error('照片上传失败')
     }
   } catch (error) {
     console.error('照片上传失败:', error)
     ElMessage.error('照片上传失败')
   }
 }

const beforeLogoUpload: UploadProps['beforeUpload'] = (rawFile) => {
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
const getImageUrl = (relativePath: string | null | undefined) => {
  if (!relativePath || typeof relativePath !== 'string') return ''
  if (relativePath.startsWith('http') || relativePath.startsWith('blob:')) {
    return relativePath
  }
  return `/api/files/${relativePath}`
}

const handleRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  // 处理图片移除
  const index = photosList.value.findIndex(item => item.uid === uploadFile.uid)
  if (index > -1) {
    photosList.value.splice(index, 1)
    // 同步更新currentSchool.photos数组
    currentSchool.value.photos = photosList.value
      .filter(item => item.url && item.url.length > 0)
      .map(item => item.url)
  }
}

const handlePictureCardPreview: UploadProps['onPreview'] = (uploadFile) => {
  dialogImageUrl.value = uploadFile.url!
  dialogVisible.value = true
}

const saveSchool = async () => {
  if (!schoolFormRef.value) return
  
  await schoolFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const adminAuthStore = useAdminAuthStore()
        const headers = {
          'Content-Type': 'application/json',
          'Authorization': adminAuthStore.adminToken ? `Bearer ${adminAuthStore.adminToken}` : ''
        }

        // 准备要发送的数据
        const schoolData = {
          name: currentSchool.value.name,
          englishName: currentSchool.value.englishName,
          address: currentSchool.value.address,
          schoolNature: currentSchool.value.type, // 后端字段名是schoolNature
          allianceStatus: currentSchool.value.allianceStatus,
          website: currentSchool.value.website,
          location: currentSchool.value.location,
          description: currentSchool.value.description,
          departmentIntroduction: currentSchool.value.departments, // 院系介绍
          majorPrograms: currentSchool.value.majors && currentSchool.value.majors.trim() 
            ? currentSchool.value.majors.trim() 
            : '', // 主要专业 - 直接发送字符串
          cooperationPrograms: currentSchool.value.cooperationMajors && currentSchool.value.cooperationMajors.trim() 
            ? currentSchool.value.cooperationMajors.trim() 
            : '', // 合作专业 - 直接发送字符串
          cooperationNeeds: currentSchool.value.cooperationNeeds,
          cooperationNeedsDetail: currentSchool.value.cooperationDetails,
          contactName: currentSchool.value.contactName,
          contactPosition: currentSchool.value.contactPosition,
          contactPhone: currentSchool.value.contactPhone,
          contactEmail: currentSchool.value.contactEmail,
          contactAddress: currentSchool.value.contactAddress,
          logoUrl: typeof currentSchool.value.logoUrl === 'string' ? currentSchool.value.logoUrl : '',
          photos: JSON.stringify(currentSchool.value.photos || []) // 将数组转换为JSON字符串
        }

        if (editingSchool.value) {
          // 编辑现有高校 - 调用后端更新API
          const response = await fetch(`http://localhost:8080/api/schools/indonesia/${editingSchool.value.id}`, {
            method: 'PUT',
            headers: headers,
            body: JSON.stringify(schoolData)
          })

          if (response.ok) {
            const result = await response.json()
            if (result.code === 200) {
              // 更新本地数据
              const school = schools.value.find(s => s.id === editingSchool.value!.id)
              if (school) {
                Object.assign(school, {
                    name: currentSchool.value.name,
                    englishName: currentSchool.value.englishName,
                    address: currentSchool.value.address,
                    type: currentSchool.value.type,
                    allianceStatus: currentSchool.value.allianceStatus,
                    website: currentSchool.value.website,
                    location: currentSchool.value.location,
                    description: currentSchool.value.description,
                    departments: currentSchool.value.departments,
                    majors: currentSchool.value.majors,
                    cooperationMajors: currentSchool.value.cooperationMajors,
                    cooperationNeeds: currentSchool.value.cooperationNeeds,
                    cooperationDetails: currentSchool.value.cooperationDetails,
                    contactName: currentSchool.value.contactName,
                    contactPosition: currentSchool.value.contactPosition,
                    contactPhone: currentSchool.value.contactPhone,
                    contactEmail: currentSchool.value.contactEmail,
                    contactAddress: currentSchool.value.contactAddress,
                    logo: currentSchool.value.logoUrl,
                    photos: currentSchool.value.photos
                  })
              }
              ElMessage.success('高校信息更新成功')
            } else {
              throw new Error(result.message || '更新失败')
            }
          } else {
            throw new Error('网络请求失败')
          }
        } else {
          // 添加新高校 - 调用后端创建API
          console.log('准备提交的学校数据:', schoolData)
        
        const response = await fetch('http://localhost:8080/api/schools/indonesia', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify(schoolData)
          })

          if (response.ok) {
            const result = await response.json()
            if (result.code === 200) {
              // 后端创建成功，重新加载数据列表
              await loadSchools()
              ElMessage.success('高校添加成功')
            } else {
              throw new Error(result.message || '添加失败')
            }
          } else {
            throw new Error('网络请求失败')
          }
        }
        
        // 重置表单
        resetForm()
        showAddModal.value = false
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error(`保存失败: ${error instanceof Error ? error.message : '未知错误'}`)
      }
    }
  })
}

/**
 * 打开添加学校对话框
 */
const openAddModal = () => {
  resetForm()
  showAddModal.value = true
}

const resetForm = () => {
  currentSchool.value = {
    name: '',
    englishName: '',
    address: '',
    type: 'national_undergraduate',
    allianceStatus: 'not_joined',
    website: '',
    location: '',
    description: '',
    departments: '',
    majors: '',
    cooperationMajors: '',
    cooperationNeeds: '',
    cooperationDetails: '',
    contactName: '',
    contactPosition: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: '',
    logoUrl: '',
    photos: []
  }
  editingSchool.value = null
  photosList.value = []
  if (schoolFormRef.value) {
    schoolFormRef.value.resetFields()
  }
}

const closeModal = () => {
  showAddModal.value = false
  resetForm()
}

const deleteSchool = async (schoolId: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这所高校吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const index = schools.value.findIndex(s => s.id === schoolId)
    if (index > -1) {
      schools.value.splice(index, 1)
      ElMessage.success('高校删除成功')
    }
  } catch {
    // 用户取消删除
  }
}

/**
 * 导出印尼高校数据
 */
const exportSchools = async () => {
  try {
    ElMessage.info('正在导出数据...')
    
    // 调用导出API
    const response: any = await indonesiaSchoolApi.exportSchools()
    
    // 检查响应是否是有效的blob数据
    let blob: Blob
    if (response instanceof Blob) {
      blob = response
    } else if (response && response.data instanceof Blob) {
      blob = response.data
    } else {
      throw new Error('响应数据格式不正确')
    }
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `印尼高校数据_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('数据导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  }
}

/**
 * 下载导入模板
 */
const downloadTemplate = async () => {
  try {
    ElMessage.info('正在下载模板...')
    
    // 调用下载模板API
    const response: any = await indonesiaSchoolApi.downloadTemplate()
    
    // 检查响应是否是有效的blob数据
    let blob: Blob
    if (response instanceof Blob) {
      blob = response
    } else if (response && response.data instanceof Blob) {
      blob = response.data
    } else {
      throw new Error('响应数据格式不正确')
    }
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '印尼高校导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('模板下载失败:', error)
    ElMessage.error('模板下载失败，请稍后重试')
  }
}

/**
 * 文件上传前的验证
 */
const beforeUpload = (file: File) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || 
                  file.type === 'application/vnd.ms-excel'
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isExcel) {
    ElMessage.error('只能上传 Excel 文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB!')
    return false
  }
  
  ElMessage.info('正在上传文件...')
  return true
}

/**
 * 文件上传成功回调
 */
const handleUploadSuccess = (response: any) => {
  console.log('上传成功:', response)
  ElMessage.success('数据导入成功')
  // 重新加载数据
  loadSchools()
}

/**
 * 文件上传失败回调
 */
const handleUploadError = (error: any) => {
  console.error('上传失败:', error)
  ElMessage.error('数据导入失败，请检查文件格式')
}

/**
 * 检查管理员权限
 */
const checkAdminAccess = async () => {
  await adminAuthStore.restoreFromStorage()
  if (!adminAuthStore.isAdminLoggedIn) {
    router.push('/admin/login')
    return false
  }
  return true
}



/**
 * 获取合作需求的中文显示文本
 * @param {string} needs - 合作需求的英文标识
 * @returns {string} 对应的中文显示文本
 */
const getCooperationNeedsText = (needs: string): string => {
  const map: Record<string, string> = {
    'overseas_training_room': '海外实训室共建',
    'talent_training': '人才联合培养',
    'international_competition': '国际技能比赛',
    'faculty_exchange': '师资交流',
    'student_skills': '学生技能',
    'comprehensive_project': '综合项目',
    'other': '其他'
  }
  return map[needs] || needs
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  const ok = await checkAdminAccess()
  if (!ok) return
  loadSchools()
})
</script>

<style scoped>
.school-management {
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

.filter-card {
  margin-bottom: 20px;
}

.filter-container {
  padding: 10px 0;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.school-detail {
  padding: 20px 0;
}

.detail-section {
  margin: 15px 0;
}

.detail-section p {
  margin: 8px 0;
  line-height: 1.6;
}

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

.dialog-footer {
  text-align: right;
}

/* 联系信息样式 */
.contact-section {
  margin: 16px 0;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  line-height: 1.5;
  padding: 8px 0;
}

.contact-item i {
  width: 16px;
  color: #6c757d;
  font-size: 14px;
  flex-shrink: 0;
}

.contact-item span {
  color: #495057;
}

.contact-item strong {
  color: #212529;
  margin-right: 4px;
}

/* 信息展示样式 */
.info-section {
  margin: 16px 0;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  font-size: 14px;
  line-height: 1.5;
  padding: 8px 0;
}

.info-item i {
  width: 16px;
  color: #6c757d;
  font-size: 14px;
  flex-shrink: 0;
  margin-top: 2px;
}

.info-item span {
  color: #495057;
  flex: 1;
}

.info-item strong {
  color: #212529;
  margin-right: 4px;
}
</style>
