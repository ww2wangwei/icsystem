<template>
  <div class="school-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>印尼高校管理</h1>
        <div class="actions">
          <el-button type="primary" @click="showAddModal = true" :icon="Plus">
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
              <el-option label="国立本科" value="national-undergraduate" />
              <el-option label="私立本科" value="private-undergraduate" />
              <el-option label="国立理工" value="national-polytechnic" />
              <el-option label="私立理工" value="private-polytechnic" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select v-model="cooperationFilter" placeholder="合作需求" @change="applyFilters" clearable>
              <el-option label="海外实训室共建" value="overseas-training" />
              <el-option label="人才联合培养" value="joint-training" />
              <el-option label="联合国际竞赛" value="international-competition" />
              <el-option label="师资交流互访" value="faculty-exchange" />
              <el-option label="学生短期技能提升" value="short-term-skills" />
              <el-option label="综合项目共建" value="comprehensive-project" />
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
                <el-option label="国立本科" value="national-undergraduate" />
                <el-option label="私立本科" value="private-undergraduate" />
                <el-option label="国立理工" value="national-polytechnic" />
                <el-option label="私立理工" value="private-polytechnic" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入盟状态" prop="allianceStatus">
              <el-select v-model="currentSchool.allianceStatus" style="width: 100%">
                <el-option label="未入盟" value="not-joined" />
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
            <el-option label="海外实训室共建" value="overseas-training" />
            <el-option label="人才联合培养" value="joint-training" />
            <el-option label="联合国际竞赛" value="international-competition" />
            <el-option label="师资交流互访" value="faculty-exchange" />
            <el-option label="学生短期技能提升" value="short-term-skills" />
            <el-option label="综合项目共建" value="comprehensive-project" />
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
                :on-success="handleLogoSuccess"
                :before-upload="beforeLogoUpload"
                action="#"
                :auto-upload="false"
              >
                <img v-if="currentSchool.logo" :src="currentSchool.logo" class="logo" />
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
        <el-descriptions :column="2" border>
          <el-descriptions-item label="高校名称">{{ viewingSchool.name }}</el-descriptions-item>
          <el-descriptions-item label="英文名称">{{ viewingSchool.englishName }}</el-descriptions-item>
          <el-descriptions-item label="详细地址">{{ viewingSchool.address }}</el-descriptions-item>
          <el-descriptions-item label="高校类型">{{ getSchoolTypeText(viewingSchool.type) }}</el-descriptions-item>
          <el-descriptions-item label="地理位置">{{ viewingSchool.location || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="入盟状态">
            <el-tag :type="viewingSchool.allianceStatus === 'joined' ? 'success' : 'info'">
              {{ viewingSchool.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="官方网站" :span="2">
            <el-link v-if="viewingSchool.website" :href="viewingSchool.website" target="_blank" type="primary">
              {{ viewingSchool.website }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">学校介绍</el-divider>
        <div v-if="viewingSchool.description" class="detail-section">
          <p><strong>高校简介：</strong>{{ viewingSchool.description }}</p>
        </div>
        <div v-if="viewingSchool.departments" class="detail-section">
          <p><strong>院系介绍：</strong>{{ viewingSchool.departments }}</p>
        </div>
        <div v-if="viewingSchool.majors" class="detail-section">
          <p><strong>主要专业：</strong>{{ viewingSchool.majors }}</p>
        </div>
        <div v-if="viewingSchool.cooperationMajors" class="detail-section">
          <p><strong>合作专业：</strong>{{ viewingSchool.cooperationMajors }}</p>
        </div>

        <el-divider content-position="left">合作需求</el-divider>
        <div v-if="viewingSchool.cooperationNeeds" class="detail-section">
          <p><strong>合作需求：</strong>{{ viewingSchool.cooperationNeeds }}</p>
        </div>
        <div v-if="viewingSchool.cooperationDetails" class="detail-section">
          <p><strong>需求详细内容：</strong>{{ viewingSchool.cooperationDetails }}</p>
        </div>

        <el-divider content-position="left">联系信息</el-divider>
        <div v-if="viewingSchool.contactName" class="contact-section">
          <!-- 联系信息显示 -->
          <div class="contact-info">
            <div class="contact-item" v-if="viewingSchool.contactName">
              <i class="fas fa-user"></i>
              <span><strong>联系人：</strong>{{ viewingSchool.contactName }}</span>
            </div>
            <div class="contact-item" v-if="viewingSchool.contactPosition">
              <i class="fas fa-briefcase"></i>
              <span><strong>职位：</strong>{{ viewingSchool.contactPosition }}</span>
            </div>
            <div class="contact-item" v-if="viewingSchool.contactPhone">
              <i class="fas fa-phone"></i>
              <span><strong>电话：</strong>{{ viewingSchool.contactPhone }}</span>
            </div>
            <div class="contact-item" v-if="viewingSchool.contactEmail">
              <i class="fas fa-envelope"></i>
              <span><strong>邮箱：</strong>{{ viewingSchool.contactEmail }}</span>
            </div>
            <div class="contact-item" v-if="viewingSchool.contactAddress">
              <i class="fas fa-map-marker-alt"></i>
              <span><strong>地址：</strong>{{ viewingSchool.contactAddress }}</span>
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
  type: 'national-undergraduate' | 'private-undergraduate' | 'national-polytechnic' | 'private-polytechnic'
  allianceStatus: 'joined' | 'not-joined'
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
  type: 'national-undergraduate' | 'private-undergraduate' | 'national-polytechnic' | 'private-polytechnic'
  allianceStatus: 'joined' | 'not-joined'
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
  logo: string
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
  type: 'national-undergraduate',
  allianceStatus: 'not-joined',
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
  logo: ''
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
      schools.value = response.records.map((item: any) => ({
        id: item.id,
        name: item.name,
        englishName: item.englishName || '',
        address: item.address || '',
        type: item.schoolNature || 'national-undergraduate',
        allianceStatus: item.allianceStatus || 'not-joined',
        website: item.website || '',
        location: item.location || 'java',
        description: item.description || '',
        departments: item.departments || '',
        majors: item.majors || '',
        cooperationMajors: item.cooperationMajors || '',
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
        type: 'national-undergraduate',
        allianceStatus: 'joined',
        website: 'https://www.ui.ac.id',
        location: 'java',
        description: '印度尼西亚最古老和最著名的大学之一，成立于1849年。',
        departments: '医学院、工程学院、法学院、经济学院等',
        majors: '医学、工程、法律、经济、社会科学',
        cooperationMajors: '国际商务、工程技术、医学研究',
        cooperationNeeds: 'joint-training',
        cooperationDetails: '希望在工程技术和医学研究领域开展深度合作',
        contactName: 'Dr. Ahmad Sutanto',
        contactPosition: '国际合作部主任',
        contactPhone: '+62-21-7863479',
        contactEmail: 'international@ui.ac.id',
        contactAddress: 'Kampus UI Depok, Jawa Barat 16424'
      },
      {
        id: 2,
        name: '万隆理工学院',
        englishName: 'Bandung Institute of Technology',
        address: '印度尼西亚西爪哇省万隆市',
        type: 'national-polytechnic',
        allianceStatus: 'not-joined',
        website: 'https://www.itb.ac.id',
        location: 'java',
        description: '印尼顶尖的理工科大学，在工程和技术领域享有盛誉。',
        departments: '工程学院、科学学院、艺术设计学院',
        majors: '土木工程、机械工程、电气工程、计算机科学',
        cooperationMajors: '工程技术、工业设计',
        cooperationNeeds: 'overseas-training',
        cooperationDetails: '希望建立海外实训基地，提升学生实践能力',
        contactName: 'Prof. Siti Rahayu',
        contactPosition: '副校长',
        contactPhone: '+62-22-2500935',
        contactEmail: 'intl@itb.ac.id',
        contactAddress: 'Jl. Ganesha 10, Bandung 40132'
      },
      {
        id: 3,
        name: '加札马达大学',
        englishName: 'Gadjah Mada University',
        address: '印度尼西亚日惹特区',
        type: 'national-undergraduate',
        allianceStatus: 'joined',
        website: 'https://www.ugm.ac.id',
        location: 'java',
        description: '印尼最大的公立大学之一，以其多元化的学科设置而闻名。',
        departments: '文学院、社会政治学院、经济商业学院、农业学院',
        majors: '文学、政治学、经济学、农业科学',
        cooperationMajors: '国际关系、农业技术',
        cooperationNeeds: 'faculty-exchange',
        cooperationDetails: '希望开展师资交流项目，提升教学质量',
        contactName: 'Dr. Bambang Wijaya',
        contactPosition: '国际事务处长',
        contactPhone: '+62-274-588688',
        contactEmail: 'oia@ugm.ac.id',
        contactAddress: 'Bulaksumur, Yogyakarta 55281'
      }
    ]
  }
}

const getSchoolTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'national-undergraduate': '国立本科',
    'private-undergraduate': '私立本科',
    'national-polytechnic': '国立理工',
    'private-polytechnic': '私立理工'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type: string) => {
  const typeMap: Record<string, string> = {
    'national-undergraduate': 'success',
    'private-undergraduate': '',
    'national-polytechnic': 'warning',
    'private-polytechnic': 'info'
  }
  return typeMap[type] || ''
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
    logo: school.logo || ''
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
  // 如果之前有blob URL，先清理
  if (currentSchool.value.logo && currentSchool.value.logo.startsWith('blob:')) {
    URL.revokeObjectURL(currentSchool.value.logo)
  }
  currentSchool.value.logo = URL.createObjectURL(uploadFile.raw!)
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

const handleRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  // 处理图片移除
}

const handlePictureCardPreview: UploadProps['onPreview'] = (uploadFile) => {
  dialogImageUrl.value = uploadFile.url!
  dialogVisible.value = true
}

const saveSchool = async () => {
  if (!schoolFormRef.value) return
  
  await schoolFormRef.value.validate((valid) => {
    if (valid) {
      try {
        if (editingSchool.value) {
          // 编辑现有高校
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
              logo: currentSchool.value.logo
            })
          }
          ElMessage.success('高校信息更新成功')
        } else {
          // 添加新高校
          const newId = Math.max(...schools.value.map(s => s.id)) + 1
          const newSchoolItem: IndonesiaSchool = {
            id: newId,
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
            logo: currentSchool.value.logo
          }
          schools.value.unshift(newSchoolItem)
          ElMessage.success('高校添加成功')
        }
        
        // 重置表单
        resetForm()
        showAddModal.value = false
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }
  })
}

const resetForm = () => {
  currentSchool.value = {
    name: '',
    englishName: '',
    address: '',
    type: 'national-undergraduate',
    allianceStatus: 'not-joined',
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
    logo: ''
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
</style>
