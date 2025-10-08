<template>
  <div class="china-universities">
    <!-- 页面标题区域 -->
    <section class="bg-gradient-to-r from-red-600 to-rose-600 text-white py-8 mb-10">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
          <div>
            <div class="flex items-center mb-2">
              <i class="fa fa-university text-2xl mr-3"></i>
              <h1 class="text-2xl md:text-3xl font-bold">中国高校 CN</h1>
            </div>
            <p class="text-white/90">优质中国职业教育资源</p>
          </div>
          <div class="mt-4 md:mt-0 w-full md:w-auto flex flex-col md:flex-row gap-3">
            <!-- 搜索框 -->
            <div class="relative">
              <input 
                type="text" 
                v-model="searchQuery"
                placeholder="搜索高校..." 
                class="py-2 px-4 pr-10 rounded-lg text-gray-800 focus:outline-none focus:ring-2 focus:ring-green-300"
                @input="handleSearch"
              >
              <button class="absolute right-0 top-0 h-full px-3 flex items-center justify-center text-gray-500 hover:text-gray-700 focus:outline-none" title="搜索">
                <i class="fa fa-search"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>


    <!-- 分类筛选器 -->
    <section class="container mx-auto px-4 mb-6 mt-8">
      <div class="flex flex-wrap gap-3">
        <!-- 办学层次筛选（与后台一致） -->
        <select 
          v-model="filters.schoolLevel"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300 filter-select" 
          aria-label="办学层次筛选"
        >
          <option value="">办学层次</option>
          <option value="undergraduate">本科</option>
          <option value="vocational">高职</option>
        </select>
        
        <!-- 办学类型筛选 -->
        <select 
          v-model="filters.schoolType"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300 filter-select" 
          aria-label="学校类型筛选"
        >
          <option value="">学校类型</option>
          <option value="985">985高校</option>
          <option value="211">211高校</option>
          <option value="double-first-class">双一流</option>
          <option value="regular-undergraduate">普通本科</option>
          <option value="vocational-college">高职专科</option>
          <option value="provincial-double-high">省双高</option>
          <option value="national-double-high">国双高</option>
        </select>
        
        <!-- 所在省份筛选（与后台一致，采用utils/cityData） -->
        <select 
          v-model="filters.province"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300 filter-select" 
          aria-label="所在省份筛选"
        >
          <option value="">所在省份</option>
          <option 
            v-for="province in provinceOptions" 
            :key="province.value" 
            :value="province.value"
          >
            {{ province.label }}
          </option>
        </select>
        
        <!-- 入盟状态筛选 -->
        <select 
          v-model="filters.allianceStatus"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300 filter-select" 
          aria-label="入盟状态筛选"
        >
          <option value="">入盟状态</option>
          <option value="joined">已入盟</option>
          <option value="not_joined">未入盟</option>
        </select>
        
        <!-- 已移除出海需求筛选 -->
      </div>
    </section>

    <!-- 高校列表 -->
    <section class="container mx-auto px-4 py-8">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center items-center py-20">
        <div class="text-center">
          <i class="fa fa-spinner fa-spin text-3xl text-red-500 mb-4"></i>
          <p class="text-gray-600">正在加载高校数据...</p>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else-if="filteredUniversities.length === 0" class="text-center py-20">
        <i class="fa fa-search text-6xl text-gray-300 mb-4"></i>
        <h3 class="text-xl font-semibold text-gray-600 mb-2">未找到相关高校</h3>
        <p class="text-gray-500">请尝试调整搜索条件或筛选器</p>
      </div>
      
      <!-- 高校列表 -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="university in paginatedUniversities" 
          :key="university.id"
          class="bg-white rounded-lg shadow-sm overflow-hidden hover:shadow-md transition-shadow border border-gray-100 university-card"
        >
          <!-- Logo展示区域 -->
          <div class="bg-gradient-to-r from-red-50 to-red-100 p-4 flex justify-center items-center">
            <div class="w-20 h-20 flex items-center justify-center logo-container china-university-logo">
              <img 
                :src="getUniversityLogo(university)" 
                :alt="university.name + 'Logo'" 
                class="w-16 h-16 object-contain logo-image" 
                @error="handleImageError"
                @load="handleImageLoad"
                crossorigin="anonymous"
              >
              <div 
                class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center text-red-600 font-bold text-lg logo-fallback hidden"
              >
                {{ university.shortName ? university.shortName.substring(0, 2) : '大学' }}
              </div>
            </div>
          </div>
          
          <div class="p-5">
            <div class="flex justify-between items-start mb-3">
              <h3 class="text-xl font-bold text-gray-800">{{ university.name }}</h3>
              <div class="space-x-2">
                <span 
                  class="text-xs font-semibold px-2 py-1 rounded"
                  :class="getSchoolLevelClass(university.schoolLevel)"
                >
                  {{ getSchoolLevelLabel(university.schoolLevel) }}
                </span>
                <span 
                  class="text-xs font-semibold px-2 py-1 rounded"
                  :class="university.isAllianceMember ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-700'"
                >
                  {{ university.isAllianceMember ? '已入盟' : '未入盟' }}
                </span>
              </div>
            </div>
            
            <p class="text-gray-500 text-sm mb-4">{{ getProvinceLabel(university.province) }} · {{ university.city }}</p>
            <p class="text-gray-600 mb-4">{{ university.description }}</p>



            <div class="mb-4">
              <h4 class="text-sm font-semibold text-gray-700 mb-2 flex items-center">
                <i class="fa fa-handshake-o mr-1"></i>合作项目
              </h4>
              <p class="text-gray-600 text-sm bg-red-50 p-3 rounded-md">{{ university.cooperationProjects }}</p>
            </div>

            <div class="mb-4">
              <h4 class="text-sm font-semibold text-gray-700 mb-2 flex items-center">
                <i class="fa fa-graduation-cap mr-1"></i>联合培养需求
              </h4>
              <p class="text-gray-600 text-sm bg-green-50 p-3 rounded-md">{{ university.jointTrainingNeeds || '暂无联合培养需求信息' }}</p>
            </div>

            <!-- 联系信息 -->
            <div class="mb-4">
              <h4 class="text-sm font-semibold text-gray-700 mb-2 flex items-center">
                <i class="fa fa-address-book mr-1"></i>联系信息
              </h4>
              <div class="bg-blue-50 p-3 rounded-md">
                <div class="flex items-center mb-2">
                  <i class="fa fa-user mr-2 text-gray-400"></i>
                  <span class="text-sm font-medium cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系人姓名')">***</span>
                  <span class="text-xs text-gray-500 ml-2 cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系人职位')">***</span>
                </div>
                <div class="flex items-center mb-2">
                  <i class="fa fa-phone mr-2 text-gray-400"></i>
                  <span class="text-sm cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系电话')">***</span>
                </div>
                <div class="flex items-center mb-2">
                  <i class="fa fa-envelope mr-2 text-gray-400"></i>
                  <span class="text-sm cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系邮箱')">***</span>
                </div>
                <div class="flex items-start">
                  <i class="fa fa-map-marker mt-1 mr-2 text-gray-400"></i>
                  <span class="text-sm cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系地址')">***</span>
                </div>
              </div>
            </div>

            <div class="flex justify-center pt-3 border-t border-gray-100 space-x-2">
              <a 
                :href="university.website" 
                target="_blank" 
                rel="noopener" 
                class="bg-gray-600 hover:bg-gray-700 text-white text-sm px-4 py-2 rounded-md transition-colors flex items-center btn-hover"
              >
                <i class="fa fa-external-link mr-2"></i>官网
              </a>
              
              <!-- 管理按钮 - 仅中国高校用户且是数据拥有者可见 -->
              <template v-if="canManageSchool(university)">
                <button 
                  @click="editSchool(university)"
                  class="bg-blue-600 hover:bg-blue-700 text-white text-sm px-4 py-2 rounded-md transition-colors flex items-center btn-hover"
                >
                  <i class="fa fa-edit mr-2"></i>编辑
                </button>
                <button 
                  @click="deleteSchool(university)"
                  class="bg-red-600 hover:bg-red-700 text-white text-sm px-4 py-2 rounded-md transition-colors flex items-center btn-hover"
                >
                  <i class="fa fa-trash mr-2"></i>删除
                </button>
              </template>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页控件 -->
      <div v-if="!loading && filteredUniversities.length > 0" class="mt-10 flex justify-center">
        <nav class="flex items-center space-x-1">
          <button 
            @click="goToPage(currentPage - 1)"
            :disabled="currentPage === 1"
            class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed pagination-btn"
          >
            <i class="fa fa-chevron-left"></i>
          </button>
          
          <button 
            v-for="page in visiblePages" 
            :key="page"
            @click="goToPage(page)"
            :class="[
              'px-4 py-2 rounded-lg font-medium pagination-btn',
              page === currentPage 
                ? 'bg-red-600 text-white' 
                : 'border border-gray-300 text-gray-600 hover:bg-gray-50'
            ]"
          >
            {{ page }}
          </button>
          
          <button 
            @click="goToPage(currentPage + 1)"
            :disabled="currentPage === totalPages"
            class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed pagination-btn"
          >
            <i class="fa fa-chevron-right"></i>
          </button>
        </nav>
      </div>
    </section>

    <!-- 二维码提示模态框 -->
    <div 
      v-if="showQRModal" 
      class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center"
      @click="closeQRModal"
    >
      <div 
        class="bg-white rounded-2xl shadow-2xl w-full max-w-md p-6"
        @click.stop
      >
        <div class="text-center">
          <div class="mb-4">
            <i class="fa fa-qrcode text-6xl text-blue-500"></i>
          </div>
          <h3 class="text-xl font-bold text-gray-800 mb-2">获取{{ qrModalTitle }}</h3>
          <p class="text-gray-600 mb-6">请扫描二维码获取相关信息</p>
          <div class="bg-gray-100 rounded-lg p-8 mb-6">
            <div class="w-32 h-32 mx-auto bg-white rounded-lg flex items-center justify-center border-2 border-dashed border-gray-300">
              <i class="fa fa-qrcode text-4xl text-gray-400"></i>
            </div>
          </div>
          <button 
            @click="closeQRModal"
            class="w-full bg-blue-500 text-white py-2 px-4 rounded-lg hover:bg-blue-600 transition-colors"
          >
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑高校模态框 -->
    <div 
      v-if="showEditModal" 
      class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4"
      @click="closeAddEditModal"
    >
      <div 
        class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-y-auto"
        @click.stop
      >
        <div class="p-6">
          <div class="flex justify-between items-center mb-6">
            <h3 class="text-2xl font-bold text-gray-800">
              编辑高校
            </h3>
            <button 
              @click="closeAddEditModal"
              class="text-gray-400 hover:text-gray-600 text-2xl"
            >
              <i class="fa fa-times"></i>
            </button>
          </div>

          <form @submit.prevent="submitSchoolForm" class="space-y-6">
            <!-- 基本信息 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">高校名称 *</label>
                <input 
                  v-model="schoolForm.name"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="请输入高校名称"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">英文名称</label>
                <input 
                  v-model="schoolForm.englishName"
                  type="text" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="请输入英文名称"
                >
              </div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">学校简介 *</label>
              <textarea 
                v-model="schoolForm.description"
                required
                rows="3"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                placeholder="请输入学校简介"
              ></textarea>
            </div>

            <!-- 地理位置 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">所在省份 *</label>
                <input 
                  v-model="schoolForm.province"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="如：北京市"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">所在城市 *</label>
                <input 
                  v-model="schoolForm.city"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="如：海淀区"
                >
              </div>
            </div>

            <!-- 学校性质 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">办学层次 *</label>
                <input 
                  v-model="schoolForm.level"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="如：本科"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">办学类型 *</label>
                <input 
                  v-model="schoolForm.type"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="如：综合类"
                >
              </div>
            </div>


            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">合作项目</label>
              <textarea 
                v-model="schoolForm.cooperationProjects"
                rows="3"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                placeholder="请输入合作项目详情"
              ></textarea>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">联合培养需求</label>
              <textarea 
                v-model="schoolForm.jointTrainingNeeds"
                rows="3"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                placeholder="请输入联合培养需求详情"
              ></textarea>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">官方网站</label>
                <input 
                  v-model="schoolForm.website"
                  type="url" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="请输入官方网站地址"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">入盟状态</label>
                <select 
                  v-model="schoolForm.allianceStatus"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                >
                  <option value="joined">已入盟</option>
                  <option value="not_joined">未入盟</option>
                  <option value="applying">申请中</option>
                </select>
              </div>
            </div>

            <!-- 联系人信息 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-800 mb-4">联系人信息</h4>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系人姓名</label>
                  <input 
                    v-model="schoolForm.contactName"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                    placeholder="请输入联系人姓名"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系人职位</label>
                  <input 
                    v-model="schoolForm.contactPosition"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                    placeholder="请输入联系人职位"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系电话</label>
                  <input 
                    v-model="schoolForm.contactPhone"
                    type="tel" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                    placeholder="请输入联系电话"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系邮箱</label>
                  <input 
                    v-model="schoolForm.contactEmail"
                    type="email" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                    placeholder="请输入联系邮箱"
                  >
                </div>
              </div>
              <div class="mt-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">联系地址</label>
                <textarea 
                  v-model="schoolForm.contactAddress"
                  rows="2"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-300"
                  placeholder="请输入详细联系地址"
                ></textarea>
              </div>
            </div>

            <!-- 提交按钮 -->
            <div class="flex justify-end space-x-4 pt-6 border-t">
              <button 
                type="button"
                @click="closeAddEditModal"
                class="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors"
              >
                取消
              </button>
              <button 
                type="submit"
                :disabled="submitting"
                class="px-6 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <i v-if="submitting" class="fa fa-spinner fa-spin mr-2"></i>
                {{ submitting ? '提交中...' : '保存修改' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { chinaSchoolApi, type ChinaSchoolData } from '@/api/modules/school'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useSystemStore } from '@/stores/system'
import '@/assets/css/logo.css'
import { getProvinceOptions } from '../utils/cityData'

// 定义高校接口
interface University {
  id: number
  name: string
  englishName?: string
  shortName: string
  logo: string
  schoolLevel: string
  schoolType: string
  level?: string
  type?: string
  province: string
  city: string
  description: string
  cooperationNeeds?: string
  cooperationProjects: string
  jointTrainingNeeds?: string
  isAllianceMember: boolean
  allianceStatus?: 'joined' | 'not-joined'
  website: string
  userId?: number
  contact: {
    name: string
    position: string
    phone: string
    email: string
    address: string
  }
}

// 用户认证
const authStore = useAuthStore()

// 系统配置
const systemStore = useSystemStore()

// 响应式数据
const searchQuery = ref('')
const currentPage = ref(1)
const itemsPerPage = ref(9)
const loading = ref(false)

// 省份选项（来源：utils/cityData）
const provinceOptions = ref(getProvinceOptions())

const filters = ref({
  schoolLevel: '',
  schoolType: '',
  province: '',
  allianceStatus: ''
})

// 高校数据
const universities = ref<University[]>([])

// 二维码模态框相关
const showQRModal = ref(false)
const qrModalTitle = ref('')

// 编辑模态框相关
const showEditModal = ref(false)
const showAddModal = ref(false)
const submitting = ref(false)

// 表单数据
const schoolForm = ref({
  id: 0,
  name: '',
  englishName: '',
  description: '',
  province: '',
  city: '',
  level: '',
  type: '',
  cooperationNeeds: '',
  cooperationProjects: '',
  jointTrainingNeeds: '',
  website: '',
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  allianceStatus: 'not-joined' as 'joined' | 'not-joined'
})

// 获取高校数据
/**
 * 获取高校数据：从后端分页接口获取中国高校列表
 * 参数：无
 * 返回值：无（通过更新组件内的 universities 响应式列表）
 * 说明：在开发环境且后端不可用时，会自动注入示例数据以便验证前端筛选与展示逻辑
 */
const fetchUniversities = async () => {
  try {
    loading.value = true
    const response = await chinaSchoolApi.getSchoolPage({
      current: 1,
      size: 1000, // 获取所有数据
      name: '',
      level: '',
      type: '',
      province: '',
      city: '',
      allianceStatus: '',
      maskSensitive: true
    })
    
    if (response && response.records) {
      console.log('API响应原始数据:', response)
      console.log('API响应records:', response.records)

      // 将API数据转换为组件需要的格式
      universities.value = response.records.map((item: ChinaSchoolData) => {
        // 处理logo路径，确保能够正确访问（与企业页一致）
        let logoPath = '/images/logos/default-logo.svg'
        if (item.logoUrl) {
          const raw = String(item.logoUrl).trim()
          if (raw.startsWith('http://') || raw.startsWith('https://')) {
            // 完整URL，直接使用
            logoPath = raw
          } else if (raw.startsWith('/api/files/') || raw.startsWith('/images/')) {
            // 已带静态前缀，直接使用
            logoPath = raw
          } else {
            // 相对路径：去除前导斜杠后拼接后端静态前缀
            const normalized = raw.replace(/^\/+/, '')
            logoPath = `/api/files/${normalized}`
          }
        }
        
        // 添加调试日志
        console.log(`学校: ${item.name}, 原始logoUrl: ${item.logoUrl}, 处理后logo: ${logoPath}`)
        
        return {
        id: item.id || 0,
        name: item.name,
        shortName: item.englishName || item.name.substring(0, 4),
        logo: logoPath,
        schoolLevel: item.level || 'other',
        schoolType: item.type || 'comprehensive',
        province: item.province || '',
        city: item.city || '',
        description: item.description || '暂无描述',
        cooperationProjects: item.cooperationProjects || '暂无合作项目信息',
        jointTrainingNeeds: item.jointTrainingNeeds || '',
        isAllianceMember: item.allianceStatus === 'joined',
        website: item.website || '',
        contact: {
          name: item.contactName || '',
          position: item.contactPosition || '',
          phone: item.contactPhone || '',
          email: item.contactEmail || '',
          address: item.contactAddress || ''
        }
      }
      })
    }
  } catch (error) {
    console.error('获取高校数据失败:', error)
    ElMessage.error('获取高校数据失败，请稍后重试')
    // 开发环境：注入示例数据以便在后端不可用时验证筛选与展示
    if (import.meta.env.DEV) {
      universities.value = [
        {
          id: 1,
          name: '示例大学A',
          shortName: '示A',
          logo: '/images/logos/default-logo.svg',
          schoolLevel: 'undergraduate',
          schoolType: 'regular-undergraduate',
          province: '北京市',
          city: '北京',
          description: '示例本科高校',
          cooperationProjects: '校企合作示例',
          jointTrainingNeeds: '联合培养示例',
          isAllianceMember: true,
          website: 'https://example.com',
          contact: { name: '张三', position: '招生办主任', phone: '010-12345678', email: 'a@example.com', address: '北京市海淀区' }
        },
        {
          id: 2,
          name: '示例职院B',
          shortName: '示B',
          logo: '/images/logos/default-logo.svg',
          schoolLevel: 'vocational',
          schoolType: 'vocational-college',
          province: '广东省',
          city: '广州',
          description: '示例高职院校',
          cooperationProjects: '产教融合示例',
          jointTrainingNeeds: '',
          isAllianceMember: false,
          website: 'https://example.org',
          contact: { name: '李四', position: '教务处处长', phone: '020-87654321', email: 'b@example.org', address: '广州市天河区' }
        },
        {
          id: 3,
          name: '示例双一流C',
          shortName: '示C',
          logo: '/images/logos/default-logo.svg',
          schoolLevel: 'undergraduate',
          schoolType: 'double-first-class',
          province: '浙江省',
          city: '杭州',
          description: '双一流示例高校',
          cooperationProjects: '科研合作示例',
          jointTrainingNeeds: '',
          isAllianceMember: true,
          website: '',
          contact: { name: '', position: '', phone: '', email: '', address: '' }
        },
        {
          id: 4,
          name: '示例省双高D',
          shortName: '示D',
          logo: '/images/logos/default-logo.svg',
          schoolLevel: 'provincial-double-high',
          schoolType: 'provincial-double-high',
          province: '江苏省',
          city: '南京',
          description: '省双高示例职院',
          cooperationProjects: '',
          jointTrainingNeeds: '',
          isAllianceMember: false,
          website: '',
          contact: { name: '', position: '', phone: '', email: '', address: '' }
        }
      ]
    }
  } finally {
    loading.value = false
  }
}

// 计算属性：筛选后的高校
const filteredUniversities = computed(() => {
  return universities.value.filter(university => {
    const matchesSearch = !searchQuery.value || 
      university.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      university.description.toLowerCase().includes(searchQuery.value.toLowerCase())
    
    const matchesSchoolLevel = !filters.value.schoolLevel || university.schoolLevel === filters.value.schoolLevel
    const matchesSchoolType = !filters.value.schoolType || university.schoolType === filters.value.schoolType
    const matchesProvince = !filters.value.province || university.province === filters.value.province
    const matchesAllianceStatus = !filters.value.allianceStatus ||
      (filters.value.allianceStatus === 'joined' && university.isAllianceMember) ||
      ((filters.value.allianceStatus === 'not_joined' || filters.value.allianceStatus === 'not-joined') && !university.isAllianceMember)
    
    return matchesSearch && matchesSchoolLevel && matchesSchoolType && matchesProvince && matchesAllianceStatus
  })
})

// 计算属性：总页数
const totalPages = computed(() => {
  return Math.ceil(filteredUniversities.value.length / itemsPerPage.value)
})

// 计算属性：当前页的高校
const paginatedUniversities = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredUniversities.value.slice(start, end)
})

// 计算属性：可见的页码
const visiblePages = computed(() => {
  const pages: (number | string)[] = []
  const total = totalPages.value
  const current = currentPage.value
  
  if (total <= 7) {
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    if (current <= 4) {
      for (let i = 1; i <= 5; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    } else if (current >= total - 3) {
      pages.push(1)
      pages.push('...')
      for (let i = total - 4; i <= total; i++) {
        pages.push(i)
      }
    } else {
      pages.push(1)
      pages.push('...')
      for (let i = current - 1; i <= current + 1; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    }
  }
  
  return pages
})

// 方法：跳转到指定页面
const goToPage = (page: number | string) => {
  if (typeof page === 'number' && page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

// 方法：处理图片加载错误
const handleImageError = (event: Event) => {
  const img = event.target as HTMLImageElement
  console.error('图片加载失败:', {
    src: img.src,
    alt: img.alt,
    naturalWidth: img.naturalWidth,
    naturalHeight: img.naturalHeight,
    complete: img.complete,
    currentSrc: img.currentSrc,
    baseURI: img.baseURI
  })
  
  // 尝试使用备用路径
  const originalSrc = img.src
  if (!originalSrc.includes('default-logo')) {
    console.log('尝试使用默认logo')
    img.src = '/images/logos/default-logo.svg'
    return
  }
  
  const container = img.parentElement
  if (container) {
    const fallback = container.querySelector('.logo-fallback') as HTMLElement
    if (fallback) {
      img.style.display = 'none'
      fallback.classList.remove('hidden')
      fallback.style.display = 'flex'
    }
  }
}

// 方法：处理图片加载成功
const handleImageLoad = (event: Event) => {
  const img = event.target as HTMLImageElement
  console.log('图片加载成功:', {
    src: img.src,
    alt: img.alt,
    naturalWidth: img.naturalWidth,
    naturalHeight: img.naturalHeight
  })
  
  const container = img.parentElement
  if (container) {
    const fallback = container.querySelector('.logo-fallback') as HTMLElement
    if (fallback) {
      fallback.classList.add('hidden')
      fallback.style.display = 'none'
    }
  }
}

// 获取高校Logo展示路径（与企业页逻辑一致）
const getUniversityLogo = (university: any) => {
  const raw = university.logo || university.logoUrl || ''
  if (!raw || !String(raw).trim()) {
    return '/images/logos/default-logo.svg'
  }
  let logoPath = String(raw).trim()
  if (logoPath.startsWith('http://') || logoPath.startsWith('https://')) {
    return logoPath
  }
  if (logoPath.startsWith('/api/files/') || logoPath.startsWith('/images/')) {
    return logoPath
  }
  logoPath = logoPath.replace(/^\/+/, '')
  return `/api/files/${logoPath}`
}

// 方法：获取办学层次标签
/**
 * 获取办学层次的中文标签
 * @param level 办学层次值：undergraduate(本科)、vocational(高职)、national-double-high(国双高)、provincial-double-high(省双高)、technical(技师学院)、other(其他)
 * @returns 对应的中文标签
 */
const getSchoolLevelLabel = (level: string) => {
  const labels: Record<string, string> = {
    'national-double-high': '国双高',
    'provincial-double-high': '省双高',
    'undergraduate': '本科',
    'vocational': '高职',
    'technical': '技师学院',
    'other': '其他'
  }
  return labels[level] || level
}

// 方法：获取办学层次样式类
/**
 * 根据办学层次返回用于标签显示的样式类
 * @param level 办学层次值
 * @returns Tailwind 样式类字符串
 */
const getSchoolLevelClass = (level: string) => {
  const classes: Record<string, string> = {
    'national-double-high': 'bg-red-100 text-red-600',
    'provincial-double-high': 'bg-orange-100 text-orange-600',
    'undergraduate': 'bg-green-100 text-green-600',
    'vocational': 'bg-blue-100 text-blue-600',
    'technical': 'bg-purple-100 text-purple-600',
    'other': 'bg-gray-100 text-gray-600'
  }
  return classes[level] || 'bg-gray-100 text-gray-600'
}

// 方法：获取省份标签（与utils/cityData保持一致）
/**
 * 根据省份值返回中文标签，数据源来自 utils/cityData 的 getProvinceOptions
 * @param province 省份值（中文名，如“北京市”、“广东省”等）
 * @returns 中文标签
 */
const provinceLabelMap: Record<string, string> = Object.fromEntries(
  getProvinceOptions().map(p => [p.value, p.label])
)
const getProvinceLabel = (province: string) => {
  return provinceLabelMap[province] || province
}



// 处理搜索输入
const handleSearch = () => {
  currentPage.value = 1
}

// 二维码模态框方法
const showQRCodeModal = (title: string) => {
  qrModalTitle.value = title
  showQRModal.value = true
}

const closeQRModal = () => {
  showQRModal.value = false
  qrModalTitle.value = ''
}

// 权限检查方法
const canManageSchool = (school: University) => {
  return authStore.isLoggedIn && authStore.user?.userType === 'china_university' && Number(authStore.user?.id) === Number(school.userId)
}

// 表单处理方法
const resetForm = () => {
  schoolForm.value = {
    id: 0,
    name: '',
    englishName: '',
    description: '',
    province: '',
    city: '',
    level: '',
    type: '',
    cooperationNeeds: '',
    cooperationProjects: '',
    jointTrainingNeeds: '',
    website: '',
    allianceStatus: 'not-joined' as 'joined' | 'not-joined',
    contactName: '',
    contactPosition: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: ''
  }
}

const closeAddEditModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  resetForm()
}

const editSchool = (school: University) => {
  schoolForm.value = {
    id: school.id || 0,
    name: school.name || '',
    englishName: school.englishName || '',
    description: school.description || '',
    province: school.province || '',
    city: school.city || '',
    level: school.level || school.schoolLevel || '',
    type: school.type || school.schoolType || '',
    cooperationNeeds: school.cooperationNeeds || '',
    cooperationProjects: school.cooperationProjects || '',
    jointTrainingNeeds: school.jointTrainingNeeds || '',
    website: school.website || '',
    allianceStatus: school.allianceStatus || (school.isAllianceMember ? 'joined' : 'not-joined'),
    contactName: school.contact?.name || '',
    contactPosition: school.contact?.position || '',
    contactPhone: school.contact?.phone || '',
    contactEmail: school.contact?.email || '',
    contactAddress: school.contact?.address || ''
  }
  showEditModal.value = true
}

const deleteSchool = async (school: University) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除高校"${school.name}"吗？此操作不可撤销。`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    await chinaSchoolApi.deleteSchool(school.id)
    ElMessage.success('删除成功')
    await fetchUniversities()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除高校失败:', error)
      ElMessage.error('删除失败：' + (error.message || '未知错误'))
    }
  }
}

const submitSchoolForm = async () => {
  try {
    submitting.value = true
    
    const formData = {
      name: schoolForm.value.name,
      englishName: schoolForm.value.englishName,
      description: schoolForm.value.description,
      province: schoolForm.value.province,
      city: schoolForm.value.city,
      level: schoolForm.value.level,
      type: schoolForm.value.type,
      cooperationProjects: schoolForm.value.cooperationProjects,
      jointTrainingNeeds: schoolForm.value.jointTrainingNeeds,
      website: schoolForm.value.website,
      allianceStatus: schoolForm.value.allianceStatus,
      contactName: schoolForm.value.contactName,
      contactPosition: schoolForm.value.contactPosition,
      contactPhone: schoolForm.value.contactPhone,
      contactEmail: schoolForm.value.contactEmail,
      contactAddress: schoolForm.value.contactAddress
    }
    
    if (showAddModal.value) {
      await chinaSchoolApi.createSchool(formData)
      ElMessage.success('添加成功')
    } else {
      await chinaSchoolApi.updateSchool(schoolForm.value.id!, formData)
      ElMessage.success('更新成功')
    }
    
    closeAddEditModal()
    await fetchUniversities()
  } catch (error: any) {
    console.error('提交表单失败:', error)
    ElMessage.error('提交失败：' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

// 状态转换函数
const getAllianceStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'joined': '已入盟',
    'not_joined': '未入盟',
    'not-joined': '未入盟',
    'applying': '申请中'
  }
  return statusMap[status] || status
}

// 生命周期
onMounted(async () => {
  try {
    await systemStore.loadSystemConfig()
  } catch (e) {
    console.error('系统配置加载失败:', e)
    if (import.meta.env.DEV) {
      ElMessage.warning('未连接后端，使用示例数据预览')
    }
  } finally {
    fetchUniversities()
  }
})
</script>

<style scoped>
/* Logo容器样式 */
.logo-container {
  background: white;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.china-university-logo .logo-image {
  transition: transform 0.3s ease;
}

.china-university-logo:hover .logo-image {
  transform: scale(1.1);
}

/* Logo图片基础样式 */
.logo-image {
  width: 64px;
  height: 64px;
  object-fit: contain;
  border-radius: 8px;
  background: white;
  padding: 4px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .logo-container {
    width: 60px;
    height: 60px;
  }
  
  .logo-image {
    width: 48px;
    height: 48px;
  }
  
  .logo-fallback {
    width: 48px;
    height: 48px;
    font-size: 14px;
  }
}

/* 高校卡片悬停效果 */
.university-card {
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.university-card:hover {
  border-color: #dc2626;
  box-shadow: 0 10px 25px rgba(220, 38, 38, 0.15);
}

/* 按钮悬停效果 */
.btn-hover {
  transition: all 0.3s ease;
}

.btn-hover:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

/* 搜索框焦点效果 */
.search-box:focus {
  border-color: #dc2626;
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
}

/* 筛选下拉框样式 */
.filter-select {
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 0.5rem center;
  background-repeat: no-repeat;
  background-size: 1.5em 1.5em;
  padding-right: 2.5rem;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
}

.filter-select:focus {
  border-color: #dc2626;
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
}

/* 分页按钮样式 */
.pagination-btn {
  transition: all 0.2s ease;
}

.pagination-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 标签样式 */
.tag {
  font-weight: 500;
  letter-spacing: 0.025em;
}

/* 渐变背景 */
.gradient-bg {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.university-card {
  animation: fadeIn 0.6s ease-out;
}

/* 响应式网格调整 */
@media (max-width: 640px) {
  .grid-cols-1 {
    gap: 1rem;
  }
}

@media (min-width: 768px) and (max-width: 1024px) {
  .md\:grid-cols-2 > * {
    min-height: 400px;
  }
}

@media (min-width: 1024px) {
  .lg\:grid-cols-3 > * {
    min-height: 420px;
  }
}

/* 加载状态样式 */
.loading {
  opacity: 0.6;
  pointer-events: none;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #6b7280;
}

.empty-state i {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

/* 联系信息区域样式 */
.contact-info {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
}

/* 需求信息区域样式 */
.needs-info {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
}

/* 高校名称样式 */
.university-name {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 筛选器容器样式 */
.filter-container {
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 2rem;
}

/* 页面标题区域样式 */
.page-header {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="grain" width="100" height="100" patternUnits="userSpaceOnUse"><circle cx="50" cy="50" r="1" fill="%23ffffff" opacity="0.1"/></pattern></defs><rect width="100" height="100" fill="url(%23grain)"/></svg>') repeat;
  opacity: 0.3;
}

/* 高校卡片内容区域样式 */
.university-content {
  position: relative;
  z-index: 1;
}

/* 分页导航样式 */
.pagination-nav {
  background: white;
  border-radius: 12px;
  padding: 1rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
}
</style>