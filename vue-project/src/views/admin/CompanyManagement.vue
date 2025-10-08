<template>
  <div class="company-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>印尼中资企业管理</h1>
        <div class="actions">
          <el-button type="primary" @click="showAddModal = true" :icon="Plus">
            添加企业
          </el-button>
          <el-button type="success" @click="exportCompanies" :icon="Download">
            导出数据
          </el-button>
          <el-upload
            ref="uploadRef"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :headers="uploadHeaders"
            action="http://localhost:8080/api/companies/import"
            accept=".xlsx,.xls"
            style="display: inline-block;"
          >
            <el-button type="warning" :icon="Upload">
              导入数据
            </el-button>
          </el-upload>
          <el-button type="info" @click="downloadTemplate" :icon="Download">
            下载模板
          </el-button>
          <el-input
            v-model="searchQuery"
            placeholder="搜索企业..."
            :prefix-icon="Search"
            @input="handleSearch"
            style="width: 300px;"
            clearable
          />
        </div>
      </div>
    </el-card>

    <!-- 企业列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="filteredCompanies" style="width: 100%" stripe>
        <el-table-column prop="id" label="序号" width="60" />
        <el-table-column prop="name" label="企业名称" min-width="200" />
        <el-table-column prop="city" label="所在城市" width="120" />
        <el-table-column label="行业类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getIndustryTagType(row.industryType)">
              {{ getIndustryText(row.industryType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="企业性质" width="120">
          <template #default="{ row }">
            {{ getCompanyNatureText(row.companyNature) }}
          </template>
        </el-table-column>
        <el-table-column label="联系人" width="120">
          <template #default="{ row }">
            {{ row.contactName || '未提供' }}
          </template>
        </el-table-column>
        <el-table-column label="联系电话" width="150">
          <template #default="{ row }">
            {{ row.contactPhone || '未提供' }}
          </template>
        </el-table-column>
        <el-table-column label="入盟状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getAllianceStatusType(row.allianceStatus)">
              {{ getAllianceStatusText(row.allianceStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewCompany(row)">查看</el-button>
            <el-button size="small" type="warning" @click="editCompany(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCompany(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalCompanies"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 查看企业详情对话框 -->
    <el-dialog v-model="showViewModal" title="企业详情" width="700px">
      <div v-if="selectedCompany" class="company-detail">
        <!-- 企业Logo -->
        <div v-if="selectedCompany.logoUrl" class="company-logo" style="text-align: center; margin-bottom: 20px;">
          <img :src="getImageUrl(selectedCompany.logoUrl)" alt="企业Logo" style="max-width: 200px; max-height: 100px; object-fit: contain;" />
        </div>

        <!-- 基本信息 -->
        <el-descriptions :column="2" border>
          <el-descriptions-item label="企业名称">{{ selectedCompany.name }}</el-descriptions-item>
          <el-descriptions-item label="英文名称">{{ selectedCompany.englishName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="所在城市">{{ selectedCompany.city }}</el-descriptions-item>
          <el-descriptions-item label="详细地址">{{ selectedCompany.address || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="行业类型">
            <el-tag :type="getIndustryTagType(selectedCompany.industryType)">
              {{ getIndustryText(selectedCompany.industryType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="企业性质">{{ getCompanyNatureText(selectedCompany.companyNature) }}</el-descriptions-item>
          <el-descriptions-item label="官方网站">
            <el-link v-if="selectedCompany.website" :href="selectedCompany.website" target="_blank" type="primary">
              {{ selectedCompany.website }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
          <el-descriptions-item label="入盟状态">
            <el-tag :type="getAllianceStatusType(selectedCompany.allianceStatus)">
              {{ getAllianceStatusText(selectedCompany.allianceStatus) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 企业简介 -->
        <el-divider content-position="left" v-if="selectedCompany.description">企业简介</el-divider>
        <el-descriptions v-if="selectedCompany.description" :column="1" border>
          <el-descriptions-item label="企业简介">{{ selectedCompany.description }}</el-descriptions-item>
        </el-descriptions>

        <!-- 经营范围 -->
        <el-divider content-position="left" v-if="selectedCompany.businessScope">经营范围</el-divider>
        <el-descriptions v-if="selectedCompany.businessScope" :column="1" border>
          <el-descriptions-item label="经营范围">{{ selectedCompany.businessScope }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">联系方式</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="联系人">{{ selectedCompany.contactName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系人职位">{{ selectedCompany.contactPosition || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedCompany.contactPhone || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系邮箱">{{ selectedCompany.contactEmail || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系地址" v-if="selectedCompany.contactAddress">{{ selectedCompany.contactAddress }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left" v-if="selectedCompany.jobTitles">招聘信息</el-divider>
        <el-descriptions v-if="selectedCompany.jobTitles" :column="1" border>
          <el-descriptions-item label="职位名称">{{ selectedCompany.jobTitles }}</el-descriptions-item>
          <el-descriptions-item label="薪资范围" v-if="selectedCompany.jobSalaries">{{ selectedCompany.jobSalaries }}</el-descriptions-item>
          <el-descriptions-item label="职位描述" v-if="selectedCompany.jobDescriptions">{{ selectedCompany.jobDescriptions }}</el-descriptions-item>
          <el-descriptions-item label="任职要求" v-if="selectedCompany.jobRequirements">{{ selectedCompany.jobRequirements }}</el-descriptions-item>
          <el-descriptions-item label="福利" v-if="selectedCompany.jobBenefits">{{ selectedCompany.jobBenefits }}</el-descriptions-item>
          <el-descriptions-item label="招聘人数" v-if="selectedCompany.hiringNum">{{ selectedCompany.hiringNum }}人</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left" v-if="selectedCompany.trainingNeeds || selectedCompany.otherNeeds">需求信息</el-divider>
        <el-descriptions v-if="selectedCompany.trainingNeeds || selectedCompany.otherNeeds" :column="1" border>
          <el-descriptions-item label="培训需求" v-if="selectedCompany.trainingNeeds">{{ selectedCompany.trainingNeeds }}</el-descriptions-item>
          <el-descriptions-item label="其他需求" v-if="selectedCompany.otherNeeds">{{ selectedCompany.otherNeeds }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 添加/编辑企业对话框 -->
    <el-dialog
      v-model="showAddModal"
      :title="editingCompanyId ? '编辑企业' : '添加企业'"
      width="800px"
      :before-close="closeModal"
      class="company-dialog"
    >
      <el-form
        ref="companyFormRef"
        :model="newCompany"
        :rules="companyRules"
        label-width="100px"
      >
        <!-- 基本信息 -->
        <div class="dialog-section">
          <h3 class="section-title">基本信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="企业名称" prop="name" class="required-field">
                <el-input v-model="newCompany.name" placeholder="请输入企业名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="英文名称" prop="englishName">
                <el-input v-model="newCompany.englishName" placeholder="请输入英文名称" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="所在城市" prop="city">
                <el-select v-model="newCompany.city" placeholder="请选择城市" style="width: 100%">
                  <el-option label="雅加达" value="雅加达" />
                  <el-option label="万隆" value="万隆" />
                  <el-option label="泗水" value="泗水" />
                  <el-option label="棉兰" value="棉兰" />
                  <el-option label="三马林达" value="三马林达" />
                  <el-option label="巴厘岛" value="巴厘岛" />
                  <el-option label="日惹" value="日惹" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="详细地址" prop="address">
                <el-input v-model="newCompany.address" placeholder="请输入详细地址" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="行业类型" prop="industryType">
                <el-select v-model="newCompany.industryType" placeholder="请选择行业" style="width: 100%">
                  <el-option label="建筑工程" value="CONSTRUCTION" />
                  <el-option label="制造业" value="MANUFACTURING" />
                  <el-option label="矿业能源" value="ENERGY" />
                  <el-option label="科技信息" value="TECHNOLOGY" />
                  <el-option label="金融服务" value="FINANCE" />
                  <el-option label="贸易物流" value="TRANSPORTATION" />
                  <el-option label="教育培训" value="EDUCATION" />
                  <el-option label="医疗健康" value="HEALTHCARE" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="企业性质" prop="companyNature">
                <el-select v-model="newCompany.companyNature" placeholder="请选择企业性质" style="width: 100%">
                  <el-option label="央企" value="central-soe" />
                  <el-option label="国企" value="state-owned" />
                  <el-option label="民营上市企业" value="private-listed" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="官方网站" prop="website">
                <el-input v-model="newCompany.website" placeholder="https://..." />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="企业Logo">
                <el-upload
                  class="logo-uploader"
                  :show-file-list="false"
                  :on-success="handleLogoSuccess"
                  :before-upload="beforeLogoUpload"
                  :on-change="handleLogoChange"
                  action="#"
                  :auto-upload="false"
                >
                  <img v-if="newCompany.logoUrl" :src="getImageUrl(newCompany.logoUrl)" class="logo" />
                  <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
                </el-upload>
                <div class="upload-hint">支持PNG、JPG格式，建议尺寸200x200像素，文件大小不超过2MB</div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="入盟状态" prop="allianceStatus">
                <el-select v-model="newCompany.allianceStatus" style="width: 100%">
                  <el-option label="已入盟" value="joined" />
                  <el-option label="未入盟" value="not_joined" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="企业简介" prop="description">
            <el-input
              v-model="newCompany.description"
              type="textarea"
              :rows="3"
              placeholder="请输入企业简介"
            />
          </el-form-item>

          <el-form-item label="经营范围" prop="businessScope">
            <el-input
              v-model="newCompany.businessScope"
              type="textarea"
              :rows="3"
              placeholder="请输入经营范围"
            />
          </el-form-item>
        </div>

        <!-- 联系方式 -->
        <div class="dialog-section">
          <h3 class="section-title">联系方式</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="联系人" prop="contactName">
                <el-input v-model="newCompany.contactName" placeholder="请输入联系人姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系人职位" prop="contactPosition">
                <el-input v-model="newCompany.contactPosition" placeholder="请输入联系人职位" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input v-model="newCompany.contactPhone" placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系邮箱" prop="contactEmail">
                <el-input v-model="newCompany.contactEmail" type="email" placeholder="请输入联系邮箱" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="联系地址" prop="contactAddress">
            <el-input v-model="newCompany.contactAddress" placeholder="请输入联系地址" />
          </el-form-item>
        </div>

        <!-- 招聘信息 -->
        <div class="dialog-section">
          <h3 class="section-title">招聘信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="职位名称">
                <el-input
                  v-model="newCompany.jobTitles"
                  type="textarea"
                  :rows="3"
                  placeholder="每行一个职位，例如：&#10;工程项目经理&#10;安全工程师"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="薪资范围">
                <el-input
                  v-model="newCompany.jobSalaries"
                  type="textarea"
                  :rows="3"
                  placeholder="与职位一一对应，每行一个，例如：&#10;15,000-25,000 USD/年"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="职位描述">
                <el-input
                  v-model="newCompany.jobDescriptions"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入职位描述"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="任职要求">
                <el-input
                  v-model="newCompany.jobRequirements"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入任职要求"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="福利待遇">
                <el-input
                  v-model="newCompany.jobBenefits"
                  type="textarea"
                  :rows="2"
                  placeholder="请输入福利待遇"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="招聘人数">
                <el-input-number v-model="newCompany.hiringNum" :min="0" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 需求信息 -->
        <div class="dialog-section">
          <h3 class="section-title">需求信息</h3>
          <el-form-item label="培训需求">
            <el-input
              v-model="newCompany.trainingNeeds"
              type="textarea"
              :rows="2"
              placeholder="每行一条，例如：&#10;BIM 建模与协同应用"
            />
          </el-form-item>

          <el-form-item label="其他需求">
            <el-input
              v-model="newCompany.otherNeeds"
              type="textarea"
              :rows="2"
              placeholder="每行一条"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeModal">取消</el-button>
          <el-button type="primary" @click="addCompany">保存</el-button>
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
import { Plus, Search, Download, Upload } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'
import { companyApi } from '@/api/modules/company'
// 导入统一的映射配置
import { 
  getIndustryText, 
  getIndustryTagType, 
  getCompanyNatureText, 
  getCompanyNatureTagType,
  getAllianceStatusText, 
  getAllianceStatusType 
} from '@/utils/industryMapping'

/**
 * 企业接口定义
 */
interface Company {
  id: number
  name: string
  englishName?: string
  description?: string
  logoUrl?: string
  website?: string
  companyNature: string
  industryType: string
  city: string
  address?: string
  businessScope?: string
  contactName?: string
  contactPhone?: string
  contactEmail?: string
  contactPosition?: string
  contactAddress?: string
  allianceStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  ownerUserId: number
  createdAt: string
  updatedAt: string
  trainingNeeds?: string
  otherNeeds?: string
  jobTitles?: string
  jobSalaries?: string
  jobDescriptions?: string
  jobRequirements?: string
  jobBenefits?: string
  hiringNum?: number
}

/**
 * 新企业表单接口定义
 */
interface NewCompany {
  name: string
  englishName: string
  description: string
  logoUrl: string
  website: string
  companyNature: string
  industryType: string
  city: string
  address: string
  businessScope: string
  contactName: string
  contactPhone: string
  contactEmail: string
  contactPosition: string
  contactAddress: string
  allianceStatus: 'joined' | 'not_joined'
  trainingNeeds: string
  otherNeeds: string
  jobTitles: string
  jobSalaries: string
  jobDescriptions: string
  jobRequirements: string
  jobBenefits: string
  hiringNum: number
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

/**
 * 响应式数据
 */
const companies = ref<Company[]>([])
const searchQuery = ref<string>('')
const currentPage = ref<number>(1)
const pageSize = ref<number>(5)
const showAddModal = ref<boolean>(false)
const showViewModal = ref<boolean>(false)
const selectedCompany = ref<Company | null>(null)
const editingCompanyId = ref<string | null>(null)
const companyFormRef = ref<FormInstance>()
const uploadRef = ref()

/**
 * 新企业表单数据
 */
const newCompany = ref<NewCompany>({
  name: '',
  englishName: '',
  description: '',
  logoUrl: '',
  website: '',
  companyNature: '',
  industryType: '',
  city: '',
  address: '',
  businessScope: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  contactPosition: '',
  contactAddress: '',
  allianceStatus: 'not_joined',
  trainingNeeds: '',
  otherNeeds: '',
  jobTitles: '',
  jobSalaries: '',
  jobDescriptions: '',
  jobRequirements: '',
  jobBenefits: '',
  hiringNum: 0
})

/**
 * 表单验证规则
 */
const companyRules: FormRules = {
  name: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  companyNature: [
    { required: true, message: '请选择企业性质', trigger: 'change' }
  ],
  industryType: [
    { required: true, message: '请选择行业类型', trigger: 'change' }
  ],
  city: [
    { required: true, message: '请输入所在城市', trigger: 'blur' }
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  contactEmail: [
    { required: true, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

/**
 * 计算属性
 */
const filteredCompanies = computed(() => {
  // 由于后端已经处理了分页和搜索，直接返回数据
  return companies.value
})

const totalCompanies = ref<number>(0)

const uploadHeaders = computed(() => {
  const token = adminAuthStore.adminToken
  return token ? { Authorization: `Bearer ${token}` } : {}
})

/**
 * 处理Logo上传成功
 */
const handleLogoSuccess = (response: any, uploadFile: any) => {
  // 如果之前有blob URL，先清理
  if (newCompany.value.logoUrl && newCompany.value.logoUrl.startsWith('blob:')) {
    URL.revokeObjectURL(newCompany.value.logoUrl)
  }
  newCompany.value.logoUrl = URL.createObjectURL(uploadFile.raw!)
}

const handleLogoChange = async (uploadFile: any) => {
  if (uploadFile.raw) {
    // 如果之前有blob URL，先清理
    if (newCompany.value.logoUrl && newCompany.value.logoUrl.startsWith('blob:')) {
      URL.revokeObjectURL(newCompany.value.logoUrl)
    }
    
    // 创建预览URL（仅用于预览）
    const previewUrl = URL.createObjectURL(uploadFile.raw)
    newCompany.value.logoUrl = previewUrl
    
    // 立即上传文件到服务器
    try {
      const formData = new FormData()
      formData.append('file', uploadFile.raw)
      formData.append('directory', 'company-logos')
      
      // 获取管理员认证头信息
      const adminAuthStore = useAdminAuthStore()
      const headers: Record<string, string> = {}
      
      if (adminAuthStore.adminToken) {
        headers['Authorization'] = `Bearer ${adminAuthStore.adminToken}`
      }
      
      const response = await fetch('/api/files/upload', {
        method: 'POST',
        headers: headers,
        body: formData
      })
      
      if (response.ok) {
        const result = await response.json()
        console.log('文件上传响应:', result) // 添加调试日志
        if (result.code === 200) {
          // 使用服务器返回的相对路径
          const relativePath = result.data.fileUrl
          newCompany.value.logoUrl = relativePath
          console.log('Logo相对路径:', relativePath)
          ElMessage.success('Logo上传成功')
        } else {
          throw new Error(result.message || '上传失败')
        }
      } else {
        const errorText = await response.text()
        console.error('上传请求失败:', response.status, errorText)
        throw new Error(`上传请求失败: ${response.status}`)
      }
    } catch (error) {
      console.error('Logo上传失败:', error)
      ElMessage.error('Logo上传失败: ' + (error instanceof Error ? error.message : String(error)))
      // 上传失败时清除logo
      newCompany.value.logoUrl = ''
    } finally {
      // 清理预览URL
      URL.revokeObjectURL(previewUrl)
    }
  }
}

/**
 * 上传前的校验
 */
const beforeLogoUpload = (rawFile: File) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('Logo必须是JPG或PNG格式!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('Logo大小不能超过2MB!')
    return false
  }
  return true
}

/**
 * 方法
 */
const loadCompanies = async () => {
  try {
    const response = await companyApi.getCompanies({
      current: currentPage.value,
      size: pageSize.value,
      name: searchQuery.value,
      maskSensitive: false // 管理员可以查看完整数据
    })
    
    // 响应拦截器已经解包了数据，直接使用response
    companies.value = response.records || []
    totalCompanies.value = response.total || 0
  } catch (error) {
    console.error('加载企业数据失败:', error)
    ElMessage.error('加载企业数据失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadCompanies()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadCompanies()
}

const viewCompany = async (company: Company) => {
  try {
    const response = await companyApi.getCompanyById(company.id, false)
    selectedCompany.value = response
    showViewModal.value = true
  } catch (error) {
    console.error('获取企业详情失败:', error)
    ElMessage.error('获取企业详情失败')
  }
}

const editCompany = (company: Company) => {
  // 填充表单数据，使用后端实体类的字段名
  newCompany.value = {
    name: company.name || '',
    englishName: company.englishName || '',
    description: company.description || '',
    logoUrl: company.logoUrl || '',
    website: company.website || '',
    companyNature: company.companyNature || '',
    industryType: company.industryType || '',
    city: company.city || '',
    address: company.address || '',
    businessScope: company.businessScope || '',
    contactName: company.contactName || '',
    contactPhone: company.contactPhone || '',
    contactEmail: company.contactEmail || '',
    contactPosition: company.contactPosition || '',
    contactAddress: company.contactAddress || '',
    allianceStatus: company.allianceStatus === 'APPROVED' ? 'joined' : 'not_joined',
    trainingNeeds: company.trainingNeeds || '',
    otherNeeds: company.otherNeeds || '',
    jobTitles: company.jobTitles || '',
    jobSalaries: company.jobSalaries || '',
    jobDescriptions: company.jobDescriptions || '',
    jobRequirements: company.jobRequirements || '',
    jobBenefits: company.jobBenefits || '',
    hiringNum: company.hiringNum || 0
  }
  
  // 设置编辑模式
  editingCompanyId.value = company.id.toString()
  showAddModal.value = true
}

const deleteCompany = async (companyId: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个企业记录吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.deleteCompany(companyId)
    ElMessage.success('企业记录已删除')
    loadCompanies() // 重新加载数据
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除企业失败:', error)
      ElMessage.error('删除企业失败')
    }
  }
}

const addCompany = async () => {
  if (!companyFormRef.value) return
  
  await companyFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (editingCompanyId.value) {
          // 编辑模式：更新现有企业
          await companyApi.updateCompany(editingCompanyId.value, newCompany.value)
          ElMessage.success('企业更新成功')
        } else {
          // 添加模式：创建新企业
          await companyApi.createCompany(newCompany.value)
          ElMessage.success('企业添加成功')
        }
        
        // 关闭模态框并重置表单
        closeModal()
        // 重新加载数据
        loadCompanies()
      } catch (error) {
        console.error('保存企业失败:', error)
        ElMessage.error('保存企业失败')
      }
    }
  })
}

const resetForm = () => {
  newCompany.value = {
    name: '',
    englishName: '',
    description: '',
    logoUrl: '',
    website: '',
    companyNature: '',
    industryType: '',
    city: '',
    address: '',
    businessScope: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    contactPosition: '',
    contactAddress: '',
    allianceStatus: 'not_joined',
    trainingNeeds: '',
    otherNeeds: '',
    jobTitles: '',
    jobSalaries: '',
    jobDescriptions: '',
    jobRequirements: '',
    jobBenefits: '',
    hiringNum: 0
  }
  
  editingCompanyId.value = null
  if (companyFormRef.value) {
    companyFormRef.value.resetFields()
  }
}

const closeModal = () => {
  showAddModal.value = false
  resetForm()
}

/**
 * 导出企业数据
 */
const exportCompanies = async () => {
  try {
    ElMessage.info('正在导出数据...')
    const response: any = await companyApi.exportCompanies({})
    // 检查响应是否是有效的blob数据
    let blob: Blob
    if (response instanceof Blob) {
      blob = response
    } else if (response && response.data instanceof Blob) {
      blob = response.data
    } else {
      throw new Error('响应数据格式不正确')
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `中资企业数据_${new Date().toISOString().split('T')[0]}.xlsx`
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
    const response: any = await companyApi.downloadTemplate()
    // 检查响应是否是有效的blob数据
    let blob: Blob
    if (response instanceof Blob) {
      blob = response
    } else if (response && response.data instanceof Blob) {
      blob = response.data
    } else {
      throw new Error('响应数据格式不正确')
    }
    
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '中资企业导入模板.xlsx'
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
 * 上传前校验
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
 * 上传成功
 */
const handleUploadSuccess: UploadProps['onSuccess'] = (response: any) => {
  console.log('导入响应:', response)
  
  if (response && response.success !== false) {
    const successCount = response.successCount || 0
    const errorCount = response.errorCount || 0
    const totalCount = response.totalCount || 0
    
    if (errorCount > 0) {
      // 有错误，显示详细信息
      let message = `导入完成：成功 ${successCount} 条，失败 ${errorCount} 条`
      if (response.errors && response.errors.length > 0) {
        message += '\n错误详情：\n' + response.errors.slice(0, 5).join('\n')
        if (response.errors.length > 5) {
          message += `\n... 还有 ${response.errors.length - 5} 个错误`
        }
      }
      ElMessage.warning({
        message,
        duration: 8000,
        showClose: true
      })
    } else {
      ElMessage.success('数据导入成功')
    }
    
    // 显示警告信息（如果有）
    if (response.warnings && response.warnings.length > 0) {
      setTimeout(() => {
        ElMessage.info({
          message: '导入提醒：\n' + response.warnings.slice(0, 3).join('\n'),
          duration: 6000,
          showClose: true
        })
      }, 1000)
    }
  } else {
    ElMessage.success('数据导入成功')
  }
  
  // 重新加载数据
  loadCompanies()
}

/**
 * 上传失败
 */
const handleUploadError: UploadProps['onError'] = (err: any) => {
  console.error('上传失败:', err)
  
  let errorMessage = '数据导入失败'
  
  // 尝试解析错误信息
  if (err && err.response) {
    try {
      const errorData = JSON.parse(err.response)
      if (errorData.message) {
        errorMessage = errorData.message
      } else if (errorData.errors && errorData.errors.length > 0) {
        errorMessage = '导入失败：\n' + errorData.errors.slice(0, 3).join('\n')
      }
    } catch (e) {
      // 解析失败，使用默认错误信息
      if (err.message) {
        errorMessage = err.message
      }
    }
  }
  
  ElMessage.error({
    message: errorMessage,
    duration: 8000,
    showClose: true
  })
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
 * 获取图片完整URL
 */
const getImageUrl = (relativePath: string) => {
  if (!relativePath) return ''
  if (relativePath.startsWith('http')) return relativePath
  return `/api/files/${relativePath}`
}

/**
 * 生命周期钩子
 */
onMounted(async () => {
  await checkAdminAccess()
  loadCompanies()
})
</script>

<style scoped>
.company-management {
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
  padding: 20px 0;
}

.company-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .company-management {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .actions {
    justify-content: center;
  }
  
  .page-header h1 {
    text-align: center;
    font-size: 24px;
  }
}

/* 保持简洁的样式，与中国高校管理页面一致 */

.dialog-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 5px;
  border-bottom: 1px solid #eee;
}

.required-field :deep(.el-form-item__label)::before {
  content: '*';
  color: #f56c6c;
  margin-right: 4px;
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

.status-tag {
  margin-right: 4px;
}
</style>
