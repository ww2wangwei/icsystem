<template>
  <div class="school-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1>中国高校管理</h1>
        <div class="actions">
          <el-button type="primary" @click="showAddModal = true" :icon="Plus">
            添加高校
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
            action="http://localhost:8080/api/schools/china/import"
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
            placeholder="搜索高校..."
            :prefix-icon="Search"
            @input="searchSchools"
            style="width: 300px; margin-left: 10px;"
            clearable
          />
        </div>
      </div>
    </el-card>

    <!-- 高校列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="paginatedSchools" style="width: 100%" stripe>
        <el-table-column prop="id" label="学校ID" width="80" />
        <el-table-column prop="name" label="学校名称" min-width="200" />
        <el-table-column prop="city" label="所在城市" min-width="150" />
        <el-table-column label="办学层次" width="120">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)">
              {{ getSchoolLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入盟状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.allianceStatus === 'joined' ? 'success' : 'info'">
              {{ getAllianceStatusText(row.allianceStatus) }}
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

    <!-- 添加/编辑高校对话框 -->
    <el-dialog
      v-model="showAddModal"
      :title="editingSchool ? '编辑中国高校' : '添加中国高校'"
      width="700px"
      :before-close="closeModal"
    >
      <el-form
        ref="schoolFormRef"
        :model="currentSchool"
        :rules="schoolRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校名称" prop="name">
              <el-input v-model="currentSchool.name" placeholder="如：深圳职业技术学院" />
            </el-form-item>
          </el-col>
           <el-col :span="12">
            <el-form-item label="英文名称" prop="englishName">
              <el-input v-model="currentSchool.englishName" placeholder="如：Shenzhen Polytechnic" />
            </el-form-item>
          </el-col>
        </el-row>
 <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在省份" prop="province">
              <el-select v-model="currentSchool.province" placeholder="请选择所在省份" style="width: 100%" @change="handleProvinceChange">
                <el-option
                  v-for="province in provinceOptions"
                  :key="province.value"
                  :label="province.label"
                  :value="province.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-select v-model="currentSchool.city" placeholder="请选择所在城市" style="width: 100%">
                <el-option
                  v-for="city in currentCityOptions"
                  :key="city.value"
                  :label="city.label"
                  :value="city.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="办学层次" prop="level">
              <el-select v-model="currentSchool.level" placeholder="请选择办学层次" style="width: 100%">
                <el-option label="本科" value="undergraduate" />
                <el-option label="高职" value="vocational" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校类型" prop="type">
              <el-select v-model="currentSchool.type" placeholder="请选择学校类型" style="width: 100%">
                <el-option label="985高校" value="985" />
                <el-option label="211高校" value="211" />
                <el-option label="双一流" value="double-first-class" />
                <el-option label="普通本科" value="regular-undergraduate" />
                <el-option label="高职专科" value="vocational-college" />
                <el-option label="省双高" value="provincial-double-high" />
                <el-option label="国双高" value="national-double-high" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

       

         <el-row :gutter="20">
          <el-col>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="currentSchool.address" placeholder="如：西丽街道留仙大道7098号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col>
            <el-form-item label="官方网站" prop="website">
              <el-input v-model="currentSchool.website" placeholder="如：https://www.szpt.edu.cn" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入盟状态" prop="allianceStatus">
              <el-select v-model="currentSchool.allianceStatus" style="width: 100%">
                <el-option label="已入盟" value="joined" />
                <el-option label="未入盟" value="not_joined" />
              </el-select>
            </el-form-item>
          </el-col>

        </el-row>
<el-form-item label="学校Logo">
          <el-upload
            class="logo-uploader"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
            :before-upload="beforeLogoUpload"
            :on-change="handleLogoChange"
            action="#"
            :auto-upload="false"
          >
            <img v-if="currentSchool.logo" :src="getImageUrl(currentSchool.logo)" class="logo" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-hint">支持PNG、JPG格式，建议尺寸200x200像素，文件大小不超过2MB</div>
        </el-form-item>
        <el-form-item label="出海需求" prop="overseasNeeds">
          <el-input 
            v-model="currentSchool.overseasNeeds" 
            type="textarea" 
            :rows="3"
            placeholder="请输入出海需求" 
            style="width: 100%" 
          />
        </el-form-item>

        <el-form-item label="合作需求" prop="cooperationNeeds">
          <el-input
            v-model="currentSchool.cooperationNeeds"
            type="textarea"
            :rows="3"
            placeholder="请描述合作需求，如专业共建、课程共建、师资培训等"
          />
        </el-form-item>

        <el-form-item label="联合培养学生需求">
          <el-input
            v-model="currentSchool.jointTrainingNeeds"
            type="textarea"
            :rows="3"
            placeholder="请描述联合培养学生需求，如交换生项目、双学位项目、实习实训等"
          />

        </el-form-item>

           <el-form-item label="学校简介" prop="description">
          <el-input
            v-model="currentSchool.description"
            type="textarea"
            :rows="4"
            placeholder="学校的整体介绍和特色描述"
          />
        </el-form-item>

        <!-- 联系信息 -->
        <el-divider content-position="left">联系信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人姓名" prop="contactName">
              <el-input v-model="currentSchool.contactName" placeholder="如：张教授" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位" prop="contactPosition">
              <el-input v-model="currentSchool.contactPosition" placeholder="如：国际交流处处长" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="currentSchool.contactPhone" placeholder="如：+86-755-2673-1234" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系邮箱" prop="contactEmail">
              <el-input v-model="currentSchool.contactEmail" placeholder="如：international@szpt.edu.cn" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联系地址" prop="contactAddress">
          <el-input v-model="currentSchool.contactAddress" placeholder="如：深圳市南山区西丽街道留仙大道7098号" />
        </el-form-item>

        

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
        <!-- 入盟状态显示 -->
        <div style="text-align: center; margin-bottom: 20px;">
          <el-tag :type="viewingSchool.allianceStatus === 'joined' ? 'success' : 'info'" size="large">
            {{ viewingSchool.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
          </el-tag>
        </div>
        
        <!-- Logo显示区域 -->
        <div v-if="viewingSchool.logo" style="display: flex; justify-content: center; align-items: center; margin-bottom: 20px;">
          <img :src="getImageUrl(viewingSchool.logo)" :alt="viewingSchool.name + ' Logo'" 
               style="max-height: 80px; max-width: 200px; object-fit: contain; display: block;" 
               @error="handleImageError" />
        </div>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="高校名称">{{ viewingSchool.name || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="英文名称">{{ viewingSchool.englishName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="所在省份">{{ viewingSchool.province || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="所在城市">{{ viewingSchool.city || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="办学层次">{{ getSchoolLevelText(viewingSchool.level) || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="学校类型">{{ getSchoolTypeText(viewingSchool.type) || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="官方网站" :span="2">
            <el-link v-if="viewingSchool.website" :href="viewingSchool.website" target="_blank" type="primary">
              {{ viewingSchool.website }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
          <el-descriptions-item label="Logo地址" v-if="viewingSchool.logo">
            <el-link :href="viewingSchool.logo" target="_blank" type="primary">
              查看Logo
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="高校简介" :span="2">
              <div style="max-height: 100px; overflow-y: auto;">
                {{ viewingSchool.description || '暂无简介' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ viewingSchool.createTime ? formatDateTime(viewingSchool.createTime) : '未知' }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ viewingSchool.updateTime ? formatDateTime(viewingSchool.updateTime) : '未更新' }}</el-descriptions-item>
          </el-descriptions>

        <el-divider content-position="left">需求信息</el-divider>
        <div class="detail-section">
          <p><strong>出海需求：</strong>{{ viewingSchool.overseasNeeds || '暂无' }}</p>
        </div>
        <div class="detail-section">
          <p><strong>合作项目：</strong>{{ viewingSchool.cooperationProjects || viewingSchool.cooperationNeeds || '暂无' }}</p>
        </div>
        <div class="detail-section">
          <p><strong>联合培养学生需求：</strong>{{ viewingSchool.jointTrainingNeeds || '暂无' }}</p>
        </div>
        <div class="detail-section">
          <p><strong>详细地址：</strong>{{ viewingSchool.address || viewingSchool.contactAddress || '未提供' }}</p>
        </div>

        <el-divider content-position="left">联系信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="联系人">{{ viewingSchool.contactName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="职位">{{ viewingSchool.contactPosition || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">
            <el-link v-if="viewingSchool.contactPhone" :href="'tel:' + viewingSchool.contactPhone" type="primary">
              {{ viewingSchool.contactPhone }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
          <el-descriptions-item label="联系邮箱">
            <el-link v-if="viewingSchool.contactEmail" :href="'mailto:' + viewingSchool.contactEmail" type="primary">
              {{ viewingSchool.contactEmail }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
          <el-descriptions-item label="联系地址" :span="2">{{ viewingSchool.contactAddress || '未提供' }}</el-descriptions-item>
        </el-descriptions>
        

      </div>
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
import { chinaSchoolApi } from '@/api/modules/school'
import { getProvinceOptions, getCitiesByProvince } from '@/utils/cityData';


/**
 * 中国高校接口定义
 */
interface ChinaSchool {
  id: number
  name: string
  englishName?: string
  province?: string
  city: string
  level: string
  type: string
  overseasNeeds: string
  cooperationNeeds: string
  cooperationProjects?: string
  jointTrainingNeeds?: string
  allianceStatus: 'joined' | 'not_joined' | 'applying'
  website?: string
  officialWebsite?: string
  description?: string
  established?: number
  studentCount?: number
  logo?: string
  logoUrl?: string
  contactName?: string
  contactPosition?: string
  contactPhone?: string
  contactEmail?: string
  contactAddress?: string
  address?: string
  country?: string
  // BaseEntity 字段
  createTime?: string
  updateTime?: string
  createBy?: number
  updateBy?: number
  isDeleted?: number
  ownerUserId?: number
}

/**
 * 新高校表单接口定义
 */
interface NewChinaSchool {
  name: string
  englishName: string
  province: string
  city: string
  level: string
  type: string
  overseasNeeds: string
  cooperationNeeds: string
  jointTrainingNeeds: string
  allianceStatus: 'joined' | 'not_joined' | 'applying'
  website: string
  description: string
  established: number | null
  studentCount: number | null
  contactName: string
  contactPosition: string
  contactPhone: string
  contactEmail: string
  contactAddress: string
  address: string
  country: string
  logo: string
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

/**
 * 响应式数据
 */
const schools = ref<ChinaSchool[]>([])
const searchKeyword = ref<string>('')
const currentPage = ref<number>(1)
const pageSize = ref<number>(5)
const showAddModal = ref<boolean>(false)
const showViewModal = ref<boolean>(false)
const editingSchool = ref<ChinaSchool | null>(null)
const viewingSchool = ref<ChinaSchool | null>(null)
const schoolFormRef = ref<FormInstance>()

// 省份城市数据
const provinceOptions = ref(getProvinceOptions())
const currentCityOptions = ref<Array<{label: string, value: string}>>([])

// 省份变化处理函数
const handleProvinceChange = (provinceValue: string) => {
  currentCityOptions.value = getCitiesByProvince(provinceValue)
  currentSchool.value.city = '' // 清空城市选择
}

/**
 * 新高校表单数据
 */
const currentSchool = ref<NewChinaSchool>({
  name: '',
  englishName: '',
  province: '',
  city: '',
  level: '',
  type: '',
  overseasNeeds: '',
  cooperationNeeds: '',
  jointTrainingNeeds: '',
  allianceStatus: 'not_joined',
  website: '',
  description: '',
  established: null,
  studentCount: null,
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  address: '',
  country: '中国',
  logo: ''
})

/**
 * 表单验证规则
 */
const schoolRules: FormRules = {
  name: [
    { required: true, message: '请输入学校名称', trigger: 'blur' }
  ],
  city: [
    { required: true, message: '请输入所在城市', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择学校类型', trigger: 'change' }
  ],
  level: [
    { required: true, message: '请选择办学层次', trigger: 'change' }
  ],
  overseasNeeds: [
    { required: true, message: '请输入出海需求', trigger: 'blur' }
  ],
  cooperationNeeds: [
    { required: true, message: '请输入合作需求', trigger: 'blur' }
  ],
  website: [
    { 
      pattern: /^https?:\/\/.+/, 
      message: '请输入有效的网站地址，如：https://www.example.com', 
      trigger: 'blur' 
    }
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
      school.city.toLowerCase().includes(query) ||
      school.overseasNeeds.toLowerCase().includes(query) ||
      school.cooperationNeeds.toLowerCase().includes(query)
    )
  }
  
  return filtered
})

const paginatedSchools = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredSchools.value.slice(start, end)
})

const uploadHeaders = computed(() => {
  const token = adminAuthStore.adminToken;
  return token ? { Authorization: `Bearer ${token}` } : {};
});

/**
 * 方法
 */
const loadSchools = async () => {
  console.log('🔍 开始加载中国高校数据...')
  try {
    console.log('📡 调用API: chinaSchoolApi.getSchoolPage')
    const response = await chinaSchoolApi.getSchoolPage({
      current: 1,
      size: 1000, // 获取所有数据进行前端分页
      maskSensitive: false // 管理员不需要脱敏
    })
    
    console.log('📥 API响应:', response)
    
    if (response && response.records) {
      console.log('✅ 成功获取数据，记录数:', response.records.length)
      schools.value = response.records.map((item: any) => ({
        id: item.id,
        name: item.name,
        englishName: item.englishName,
        province: item.province,
        city: item.city || item.province,
        level: item.level || 'vocational',
        type: item.type || 'comprehensive',
        overseasNeeds: item.overseasNeeds || '',
        cooperationNeeds: item.cooperationProjects || '',
        jointTrainingNeeds: item.jointTrainingNeeds || '',
        allianceStatus: item.allianceStatus || 'not_joined',
        website: item.website || '',
        description: item.description || '',
        established: item.established || null,
        studentCount: item.studentCount || null,
        logo: item.logoUrl || '',
        address: item.address || '',
        contactName: item.contactName || '',
        contactPosition: item.contactPosition || '',
        contactPhone: item.contactPhone || '',
        contactEmail: item.contactEmail || '',
        contactAddress: item.contactAddress || '',
        country: '中国'
      }))
    }
  } catch (error) {
    console.error('加载高校数据失败:', error)
    ElMessage.error('加载高校数据失败，请检查网络连接')
    
    // 如果API调用失败，使用模拟数据作为后备
    schools.value = [
      {
        id: 1,
        name: '深圳职业技术学院',
        englishName: 'Shenzhen Polytechnic',
        province: '广东省',
        city: '广东省深圳市',
        level: 'national-double-high',
        type: 'science-engineering',
        overseasNeeds: '寻求印尼建立分校或校合办办学项目',
        cooperationNeeds: '智能制造、电子信息技术、国际贸易等',
        cooperationProjects: '智能制造技术合作项目、电子信息技术交流项目',
        jointTrainingNeeds: '希望与印尼高校开展"2+1"联合培养项目，学生前两年在国内学习，第三年到印尼实习实训',
        allianceStatus: 'joined',
        logo: '../images/logos/szpt-logo.png',
        website: 'https://www.szpt.edu.cn',
        description: '深圳职业技术学院是国家示范性高等职业院校，是教育部中国特色高水平高职学校和专业建设计划A档建设单位。',
        address: '广东省深圳市南山区留仙大道7098号',
        established: 1993,
        studentCount: 23000,
        contactName: '张教授',
        contactPosition: '国际交流处处长',
        contactPhone: '0755-26731000',
        contactEmail: 'international@szpt.edu.cn'
      },
      {
        id: 2,
        name: '北京电子科技职业学院',
        englishName: 'Beijing Polytechnic',
        province: '北京市',
        city: '北京市',
        level: 'national-double-high',
        type: 'science-engineering',
        overseasNeeds: '希望与印尼高校开展师资培训和学生交流项目',
        cooperationNeeds: '人工智能、物联网技术、数字媒体等',
        cooperationProjects: '人工智能技术合作、物联网应用开发项目',
        jointTrainingNeeds: '计划开展双学位项目，学生可获得中印尼两国高校的学位证书',
        allianceStatus: 'not_joined',
        logo: '../images/logos/bjdz-logo.png',
        website: 'https://www.dky.edu.cn',
        description: '北京电子科技职业学院是国家首批独立设置的高职学院，北京市属公办高等职业院校。',
        address: '北京市朝阳区太阳宫芍药居甲1号',
        established: 1958,
        studentCount: 12000,
        contactName: '李主任',
        contactPosition: '对外合作交流处主任',
        contactPhone: '010-87220988',
        contactEmail: 'cooperation@dky.edu.cn'
      },
      {
        id: 3,
        name: '上海交通职业技术学院',
        englishName: 'Shanghai Communications Polytechnic',
        province: '上海市',
        city: '上海市',
        level: 'provincial-double-high',
        type: 'science-engineering',
        overseasNeeds: '计划与印尼高校合作开展交通运输类专业人才培养',
        cooperationNeeds: '智能交通技术、物流管理、港口运营与管理等',
        cooperationProjects: '智能交通系统合作项目、港口物流管理培训项目',
        jointTrainingNeeds: '开展交换生项目，每年选派优秀学生到印尼合作院校学习一学期',
        allianceStatus: 'joined',
        logo: '../images/logos/shjt-logo.png',
        website: 'https://www.scp.edu.cn',
        description: '上海交通职业技术学院是上海市人民政府批准、教育部备案的公办全日制普通高等院校。',
        address: '上海市宝山区呼兰路883号',
        established: 2001,
        studentCount: 8000,
        contactName: '王处长',
        contactPosition: '国际合作处处长',
        contactPhone: '021-56996828',
        contactEmail: 'intl@scp.edu.cn'
      }
    ]
  }
}

const getSchoolLevelText = (level: string) => {
  const levelMap: Record<string, string> = {
    'national-double-high': '国双高',
    'provincial-double-high': '省双高',
    'undergraduate': '本科',
    'vocational': '高职',
    'technical': '技师学院'
  }
  return levelMap[level] || level
}

const getLevelTagType = (level: string) => {
  const typeMap: Record<string, string> = {
    'national-double-high': 'success',
    'provincial-double-high': 'success',
    'undergraduate': '',
    'vocational': 'info',
    'technical': 'warning'
  }
  return typeMap[level] || ''
}

const getSchoolTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    comprehensive: '综合',
    'science-engineering': '理工',
    'finance-economics': '财经',
    normal: '师范',
    medical: '医学',
    agriculture: '农林',
    arts: '艺术',
    language: '语言'
  }
  return typeMap[type] || type
}

const getSchoolAbbr = (name: string) => {
  // 生成学校简称
  if (name.length <= 3) return name
  if (name.includes('职业技术学院')) return name.replace('职业技术学院', '').substring(0, 3)
  if (name.includes('大学')) return name.replace('大学', '').substring(0, 3)
  if (name.includes('学院')) return name.replace('学院', '').substring(0, 3)
  return name.substring(0, 3)
}

const getAllianceStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'joined': '已入盟',
    'not_joined': '未入盟',
    'applying': '申请中'
  }
  return statusMap[status] || status
}

// 工具函数：将相对路径转换为完整的图片URL
const getImageUrl = (relativePath: string): string => {
  if (!relativePath) return ''
  
  // 如果已经是完整URL（包含http或blob），直接返回
  if (relativePath.startsWith('http') || relativePath.startsWith('blob:')) {
    return relativePath
  }
  
  // 如果是相对路径，添加API前缀
  return `/api/files/${relativePath}`
}

const handleImageError = (event: Event) => {
  const img = event.target as HTMLImageElement
  img.style.display = 'none'
  const fallback = img.nextElementSibling as HTMLElement
  if (fallback) {
    fallback.style.display = 'flex'
  }
}

// 格式化日期时间
const formatDateTime = (dateTime: string | null) => {
  if (!dateTime) return null
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const searchSchools = () => {
  currentPage.value = 1
}

const handlePageChange = (page: number) => {
  currentPage.value = page
}

const viewSchool = (school: ChinaSchool) => {
  viewingSchool.value = school
  showViewModal.value = true
}

const editSchool = (school: ChinaSchool) => {
  console.log('🔧 开始编辑高校:', school)
  console.log('📋 原始数据:', JSON.stringify(school, null, 2))
  
  editingSchool.value = school
  currentSchool.value = {
    name: school.name || '',
    englishName: school.englishName || '',
    province: school.province || '',
    city: school.city || '',
    level: school.level,
    type: school.type,
    overseasNeeds: school.overseasNeeds,
    cooperationNeeds: school.cooperationNeeds,
    jointTrainingNeeds: school.jointTrainingNeeds || '',
    allianceStatus: school.allianceStatus,
    website: school.website || '',
    description: school.description || '',
    established: school.established || null,
    studentCount: school.studentCount || null,
    contactName: school.contactName || '',
    contactPosition: school.contactPosition || '',
    contactPhone: school.contactPhone || '',
    contactEmail: school.contactEmail || '',
    contactAddress: school.contactAddress || '',
    address: school.address || '',
    country: school.country || '中国',
    logo: school.logoUrl || ''
  }
  
  console.log('✅ 回填后的数据:', JSON.stringify(currentSchool.value, null, 2))
  
  // 如果有省份信息，需要更新城市选项
  if (school.province) {
    currentCityOptions.value = getCitiesByProvince(school.province)
  }
  
  showAddModal.value = true
}

// 文件上传处理
const handleLogoSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {
  // 如果之前有blob URL，先清理
  if (currentSchool.value.logo && currentSchool.value.logo.startsWith('blob:')) {
    URL.revokeObjectURL(currentSchool.value.logo)
  }
  currentSchool.value.logo = URL.createObjectURL(uploadFile.raw!)
}

const handleLogoChange: UploadProps['onChange'] = async (uploadFile) => {
  if (uploadFile.raw) {
    // 如果之前有blob URL，先清理
    if (currentSchool.value.logo && currentSchool.value.logo.startsWith('blob:')) {
      URL.revokeObjectURL(currentSchool.value.logo)
    }
    
    // 创建预览URL（仅用于预览）
    const previewUrl = URL.createObjectURL(uploadFile.raw)
    currentSchool.value.logo = previewUrl
    
    // 立即上传文件到服务器
    try {
      const formData = new FormData()
      formData.append('file', uploadFile.raw)
      formData.append('directory', 'school-logos')
      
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
          currentSchool.value.logo = relativePath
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
      currentSchool.value.logo = ''
    } finally {
      // 清理预览URL
      URL.revokeObjectURL(previewUrl)
    }
  }
}

const beforeLogoUpload: UploadProps['beforeUpload'] = (rawFile) => {
  // 检查文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(rawFile.type)) {
    ElMessage.error('Logo必须是JPG、PNG或GIF格式!')
    return false
  }
  
  // 检查文件大小 (5MB)
  if (rawFile.size / 1024 / 1024 > 5) {
    ElMessage.error('Logo大小不能超过5MB!')
    return false
  }
  
  return true
}

const saveSchool = async () => {
  if (!schoolFormRef.value) return
  
  await schoolFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const schoolData = {
          name: currentSchool.value.name,
          englishName: currentSchool.value.englishName,
          level: currentSchool.value.level,
          type: currentSchool.value.type,
          description: currentSchool.value.description,
          logoUrl: currentSchool.value.logo, // 修正字段名称为logoUrl以匹配后端实体类
          website: currentSchool.value.website,
          overseasNeeds: currentSchool.value.overseasNeeds,
          cooperationProjects: currentSchool.value.cooperationNeeds,
          jointTrainingNeeds: currentSchool.value.jointTrainingNeeds,
          province: currentSchool.value.province,
          city: currentSchool.value.city,
          address: currentSchool.value.address,
          contactName: currentSchool.value.contactName,
          contactPosition: currentSchool.value.contactPosition,
          contactPhone: currentSchool.value.contactPhone,
          contactEmail: currentSchool.value.contactEmail,
          contactAddress: currentSchool.value.contactAddress,
          allianceStatus: currentSchool.value.allianceStatus
        }
        
        if (editingSchool.value) {
          // 编辑现有高校
          await chinaSchoolApi.updateSchool(editingSchool.value.id, schoolData)
          ElMessage.success('高校信息更新成功')
        } else {
          // 添加新高校
          await chinaSchoolApi.createSchool(schoolData)
          ElMessage.success('高校添加成功')
        }
        
        // 重新加载数据
        await loadSchools()
        
        // 重置表单
        resetForm()
        showAddModal.value = false
      } catch (error: any) {
        console.error('保存失败:', error)
        ElMessage.error(error?.response?.data?.message || '保存失败')
      }
    }
  })
}

const resetForm = () => {
  // 如果有blob URL，先清理
  if (currentSchool.value.logo && currentSchool.value.logo.startsWith('blob:')) {
    URL.revokeObjectURL(currentSchool.value.logo)
  }
  
  currentSchool.value = {
    name: '',
    englishName: '',
    province: '',
    city: '',
    level: '',
    type: '',
    overseasNeeds: '',
    cooperationNeeds: '',
    jointTrainingNeeds: '',
    allianceStatus: 'not_joined',
    website: '',
    description: '',
    established: null,
    studentCount: null,
    contactName: '',
    contactPosition: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: '',
    address: '',
    country: '中国',
    logo: ''
  }
  editingSchool.value = null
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
    
    // 调用API删除
    await chinaSchoolApi.deleteSchool(schoolId)
    ElMessage.success('高校删除成功')
    
    // 重新加载数据
    await loadSchools()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error?.response?.data?.message || '删除失败')
    }
  }
}

/**
 * 导出中国高校数据
 */
const exportSchools = async () => {
  try {
    ElMessage.info('正在导出数据...')
    
    // 调用导出API
    const response: any = await chinaSchoolApi.exportSchools()
    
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
    link.download = `中国高校数据_${new Date().toISOString().split('T')[0]}.xlsx`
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
    const response: any = await chinaSchoolApi.downloadTemplate()
    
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
    link.download = '中国高校导入模板.xlsx'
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
  const ok = await checkAdminAccess();
  if (!ok) return;
  loadSchools();
});</script>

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

.upload-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  text-align: left;
}

.dialog-footer {
  text-align: right;
}
</style>
