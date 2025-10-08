<template>
  <!-- Element Plus 页眉 -->
  <header class="header">
    <div class="container mx-auto px-4">
      <div class="flex justify-between items-center py-4">
        <!-- Logo -->
        <div class="flex items-center">
          <div class="text-2xl font-bold text-primary flex items-center">
            <el-image 
              v-if="systemStore.systemLogo" 
              :src="systemStore.systemLogo" 
              alt="Logo" 
              class="h-8 w-auto mr-2"
              fit="contain"
              @error="handleLogoError"
            />
            <el-image 
              v-else
              src="/images/logo.svg"
              alt="中印尼国际产教融合信息平台 Logo"
              class="h-8 w-auto mr-2"
              fit="contain"
            />
            <span>{{ systemStore.systemName }}</span>
          </div>
        </div>

        <!-- 桌面导航 -->
        <div class="hidden lg:flex items-center">
          <el-menu
            mode="horizontal"
            :default-active="$route.path"
            router
            class="desktop-menu"
            background-color="transparent"
            text-color="#4b5563"
            active-text-color="#059669"
            :ellipsis="false"
          >
            <el-menu-item index="/">
              <el-icon><House /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/alliance">
              <el-icon><Connection /></el-icon>
              <span>产教联盟</span>
            </el-menu-item>
            <el-menu-item index="/news">
              <el-icon><Document /></el-icon>
              <span>联盟新闻</span>
            </el-menu-item>
            <el-menu-item 
              :index="authStore.isLoggedIn ? '/indonesia-universities' : ''"
              @click="handleProtectedNavigation('/indonesia-universities')"
            >
              <el-icon><OfficeBuilding /></el-icon>
              <span>印尼高校</span>
            </el-menu-item>
            <el-menu-item 
              :index="authStore.isLoggedIn ? '/china-companies' : ''"
              @click="handleProtectedNavigation('/china-companies')"
            >
              <el-icon><Shop /></el-icon>
              <span>印尼中资企业</span>
            </el-menu-item>
            <el-menu-item 
              :index="authStore.isLoggedIn ? '/china-universities' : ''"
              @click="handleProtectedNavigation('/china-universities')"
            >
              <el-icon><School /></el-icon>
              <span>中国高校</span>
            </el-menu-item>
            <el-menu-item 
              :index="authStore.isLoggedIn ? '/students' : ''"
              @click="handleProtectedNavigation('/students')"
            >
              <el-icon><User /></el-icon>
              <span>在华留学生</span>
            </el-menu-item>
          </el-menu>
          
          <!-- 用户操作区域 -->
          <div class="flex items-center space-x-4 ml-4">
            <!-- 未登录状态 -->
            <div v-if="!authStore.isLoggedIn">
              <el-button 
                class="login-btn" 
                type="primary" 
                @click="showLoginModal"
                :class="{'pulse-animation': pulseAnimation}"
                @mouseenter="startPulseAnimation"
                @mouseleave="stopPulseAnimation"
              >
                <el-icon class="login-icon"><User /></el-icon>
                <span class="login-text">登录</span>
              </el-button>
            </div>
            
            <!-- 已登录状态 -->
            <div v-else class="flex items-center space-x-3">
              <!-- 用户信息下拉菜单 -->
              <el-dropdown @command="handleUserCommand">
                <div class="flex items-center space-x-2 cursor-pointer hover:bg-gray-50 px-3 py-2 rounded-lg transition-colors">
                  <el-avatar :size="32" :src="authStore.userAvatar">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <div class="hidden sm:block">
                    <p class="text-sm font-medium text-gray-900">{{ authStore.user?.username }}</p>
                    <p class="text-xs text-gray-500">{{ authStore.userTypeLabel }}</p>
                  </div>
                  <el-icon class="text-gray-400"><ArrowDown /></el-icon>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <!-- 未审核用户只显示账户审核中和退出登录 -->
                    <template v-if="!authStore.isUserApproved">
                      <el-dropdown-item disabled>
                        <el-icon><Warning /></el-icon>
                        账户审核中
                      </el-dropdown-item>
                      <el-dropdown-item divided command="logout">
                        <el-icon><SwitchButton /></el-icon>
                        退出登录
                      </el-dropdown-item>
                    </template>
                    
                    <!-- 已审核用户显示完整菜单 -->
                    <template v-else>
                      <el-dropdown-item command="profile">
                        <el-icon><User /></el-icon>
                        个人资料
                      </el-dropdown-item>
                      <el-dropdown-item command="settings">
                        <el-icon><Setting /></el-icon>
                        账户设置
                      </el-dropdown-item>
                      <!-- 根据用户类型显示我的学校或我的企业 -->
                      <el-dropdown-item 
                        v-if="authStore.user?.userType === 'china_university' || authStore.user?.userType === 'indonesia_university'"
                        command="my-school"
                      >
                        <el-icon><School /></el-icon>
                        我的学校
                      </el-dropdown-item>
                      <el-dropdown-item 
                        v-if="authStore.user?.userType === 'china_company'"
                        command="my-company"
                      >
                        <el-icon><Shop /></el-icon>
                        我的企业
                      </el-dropdown-item>
                      <el-dropdown-item divided command="logout">
                        <el-icon><SwitchButton /></el-icon>
                        退出登录
                      </el-dropdown-item>
                    </template>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>

        <!-- 移动端菜单按钮 -->
        <div class="md:hidden flex items-center">
          <el-button
            type="text"
            @click="toggleMobileMenu"
            :icon="Menu"
            size="large"
          />
        </div>
      </div>

      <!-- 移动端导航菜单 -->
      <el-drawer
        v-model="showMobileMenu"
        title="导航菜单"
        direction="rtl"
        size="280px"
      >
        <el-menu
          :default-active="$route.path"
          router
          @select="closeMobileMenu"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/alliance">
            <el-icon><Connection /></el-icon>
            <span>产教联盟</span>
          </el-menu-item>
          <el-menu-item index="/news">
            <el-icon><Document /></el-icon>
            <span>联盟新闻</span>
          </el-menu-item>
          <el-menu-item 
            :index="authStore.isLoggedIn ? '/indonesia-universities' : ''"
            @click="handleProtectedNavigation('/indonesia-universities')"
          >
            <el-icon><OfficeBuilding /></el-icon>
            <span>印尼高校</span>
          </el-menu-item>
          <el-menu-item 
            :index="authStore.isLoggedIn ? '/china-companies' : ''"
            @click="handleProtectedNavigation('/china-companies')"
          >
            <el-icon><Shop /></el-icon>
            <span>印尼中资企业</span>
          </el-menu-item>
          <el-menu-item 
            :index="authStore.isLoggedIn ? '/china-universities' : ''"
            @click="handleProtectedNavigation('/china-universities')"
          >
            <el-icon><School /></el-icon>
            <span>中国高校</span>
          </el-menu-item>
          <el-menu-item 
            :index="authStore.isLoggedIn ? '/students' : ''"
            @click="handleProtectedNavigation('/students')"
          >
            <el-icon><User /></el-icon>
            <span>在华留学生</span>
          </el-menu-item>
        </el-menu>

        <!-- 移动端用户操作 -->
        <div class="mt-6 px-4">
          <el-divider />
          <div v-if="!authStore.isLoggedIn">
            <el-button type="primary" @click="showLoginModal" style="width: 100%">
              <el-icon class="mr-1"><User /></el-icon>
              登录
            </el-button>
          </div>
          <div v-else class="space-y-3">
            <div class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg">
              <el-avatar :size="40" :src="authStore.userAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="flex-1">
                <p class="text-sm font-medium text-gray-900">{{ authStore.user?.username }}</p>
                <p class="text-xs text-gray-500">{{ authStore.userTypeLabel }}</p>
              </div>
            </div>
            <el-button @click="handleLogout" style="width: 100%">
              <el-icon class="mr-1"><SwitchButton /></el-icon>
              退出登录
            </el-button>
          </div>
        </div>
      </el-drawer>
    </div>
    
    <!-- 登录模态框 -->
    <LoginModal :is-visible="isLoginModalVisible" @close="closeLoginModal" />
    
    <!-- 学校详情/编辑模态框 -->
     <SchoolCompanyModal
       v-model="showEditSchoolModal"
       type="school"
       :mode="schoolModalMode"
       :data="schoolForm"
       :user-type="authStore.user?.userType"
       @update:mode="schoolModalMode = $event"
       @saved="handleSchoolSaved"
       @close="closeEditSchoolModal"
     />

    <!-- 企业详情/编辑模态框 -->
     <SchoolCompanyModal
       v-model="showEditCompanyModal"
       type="company"
       :mode="companyModalMode"
       :data="companyForm"
       :user-type="authStore.user?.userType"
       @update:mode="companyModalMode = $event"
       @saved="handleCompanySaved"
       @close="closeEditCompanyModal"
     />

    <!-- 用户个人资料模态框 -->
    <UserProfileModal
      v-model="showUserProfileModal"
      :mode="userProfileModalMode"
      :data="userProfileData"
      @update:mode="userProfileModalMode = $event"
      @saved="handleUserProfileSaved"
      @close="closeUserProfileModal"
    />

    <!-- 账号设置模态框 -->
    <AccountSettingsModal
      v-model="showAccountSettingsModal"
      @close="closeAccountSettingsModal"
    />
  </header>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  House,
  Connection,
  Document,
  OfficeBuilding,
  Shop,
  School,
  User,
  Menu,
  ArrowDown,
  Setting,
  SwitchButton,
  Warning
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { useUIStore } from '../stores/ui'
import { useSystemStore } from '../stores/system'
import LoginModal from './LoginModal.vue'
import SchoolCompanyModal from './SchoolCompanyModal.vue'
import UserProfileModal from './UserProfileModal.vue'
import AccountSettingsModal from './AccountSettingsModal.vue'
import { chinaSchoolApi, indonesiaSchoolApi } from '../api/modules/school'
import { companyApi } from '../api/modules/company'
import { userProfileApi, type UserProfile } from '../api/modules/userProfile'

/**
 * 路由实例
 */
const router = useRouter()

/**
 * 认证状态管理
 */
const authStore = useAuthStore()

/**
 * UI状态管理
 */
const uiStore = useUIStore()

/**
 * 系统配置状态管理
 */
const systemStore = useSystemStore()

/**
 * 移动端菜单显示状态
 */
const showMobileMenu = ref(false)

/**
 * 登录模态框显示状态（从UI store获取）
 */
const isLoginModalVisible = ref(false)

/**
 * 编辑模态框状态管理
 */
const showEditSchoolModal = ref(false)
const showEditCompanyModal = ref(false)
const showUserProfileModal = ref(false)
const showAccountSettingsModal = ref(false)
const editingSchoolData = ref(null)
const editingCompanyData = ref(null)
const userProfileData = ref<UserProfile | null>(null)
const schoolModalMode = ref('edit')
const companyModalMode = ref('edit')
const userProfileModalMode = ref<'view' | 'edit'>('view')

/**
 * 学校表单数据
 */
const schoolForm = ref({
  id: 0,
  name: '',
  englishName: '',
  province: '',
  city: '',
  // 兼容印尼高校提交位置字段
  location: '',
  nature: '',
  type: '',
  level: '',
  address: '',
  website: '',
  allianceStatus: '',
  description: '',
  cooperationProjects: '',
  jointTrainingNeeds: '',
  // 兼容印尼高校详细需求字段
  cooperationNeedsDetail: '',
  // 旧字段保留用于兼容显示
  overseasNeeds: '',
  // 下面三个为字符串字段，在提交时映射到后端 departmentIntroduction/majorPrograms/cooperationPrograms
  departments: '',
  majors: '',
  cooperationMajors: '',
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  // 新增：学校照片数组
  schoolPhotos: [],
  // 印尼高校专用字段
  schoolNature: '',
  cooperationNeeds: '',
  logoUrl: '',
  photoUrl: ''
})

/**
 * 企业表单数据
 */
const companyForm = ref({
  id: '',
  name: '',
  english_name: '',
  city: '',
  industry_type: '',
  company_nature: '',
  website: '',
  allianceStatus: '',
  description: '',
  address: '',
  businessScope: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  contactPosition: '',
  job_titles: '',
  job_salaries: '',
  job_descriptions: '',
  job_requirements: '',
  job_benefits: '',
  hiringNum: '',
  training_needs: '',
  other_needs: '',
  logoUrl: ''
})

/**
 * 控制登录按钮脉冲动画
 */
const pulseAnimation = ref(false)

// 系统配置现在通过 systemStore 管理

/**
 * 开始脉冲动画
 */
const startPulseAnimation = () => {
  pulseAnimation.value = true
}

/**
 * 停止脉冲动画
 */
const stopPulseAnimation = () => {
  pulseAnimation.value = false
}

/**
 * 切换移动端菜单显示状态
 */
const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

/**
 * 关闭移动端菜单
 */
const closeMobileMenu = () => {
  showMobileMenu.value = false
}

/**
 * 显示登录模态框
 */
const showLoginModal = () => {
  uiStore.openLoginModal()
  closeMobileMenu() // 关闭移动端菜单
}

/**
 * 关闭登录模态框
 */
const closeLoginModal = () => {
  uiStore.closeLoginModal()
}

/**
 * 处理用户下拉菜单命令
 */
const handleUserCommand = (command: string) => {
  console.log('🎯 Header组件: 下拉菜单命令被触发:', command)
  switch (command) {
    case 'profile':
      console.log('📋 Header组件: 处理个人资料命令')
      // 显示个人资料模态框
      handleUserProfile()
      break
    case 'settings':
      // 显示账号设置模态框
      handleAccountSettings()
      break
    case 'my-school':
      handleMySchool()
      break
    case 'my-company':
      handleMyCompany()
      break
    case 'logout':
      handleLogout()
      break
  }
}

/**
 * 处理受保护页面的导航
 */
const handleProtectedNavigation = (path: string) => {
  if (!authStore.isLoggedIn) {
    // 未登录，尝试导航（让路由守卫处理）
    router.push(path)
    closeMobileMenu() // 关闭移动端菜单
    return false
  }
  // 已登录，正常导航
  router.push(path)
  closeMobileMenu() // 关闭移动端菜单（如果打开的话）
  return true
}

/**
 * 处理我的学校功能
 */
const handleMySchool = async () => {
  try {
    const userType = authStore.user?.userType
    const currentUserId = authStore.user?.id
    const userTypeLower = String(userType || '').toLowerCase()
    console.log('当前用户类型:', userType)
    console.log('当前用户ID:', currentUserId)
    console.log('当前用户信息:', authStore.user)
    let schoolData = null
    
    if (userTypeLower === 'china_university') {
      // 获取中国高校信息 - 使用getMySchoolId获取用户学校ID，然后获取详细信息
      try {
        const schoolId = await chinaSchoolApi.getMySchoolId()
        console.log('获取到的学校ID:', schoolId)
        
        if (schoolId) {
          // 如果有学校ID，获取详细信息 - 设置maskSensitive为false以获取完整信息
          const schoolDetail = await chinaSchoolApi.getSchoolById(schoolId, false)
          console.log('获取到的学校详情:', schoolDetail)
          schoolData = schoolDetail
        }
      } catch (err) {
        console.error('获取中国高校信息失败:', err)
      }
      
      console.log('获取到的中国高校数据:', schoolData)
      console.log('中国高校联合培养需求字段值:', schoolData?.jointTrainingNeeds)
    } else if (userTypeLower === 'indonesia_university') {
      // 获取印尼高校信息 - 使用ownerOnly=true确保只获取当前用户拥有的数据
      console.log('开始获取印尼高校信息...')
      const response = await indonesiaSchoolApi.getSchoolPage({
        current: 1,
        size: 10,
        ownerOnly: true,
        maskSensitive: false
      })
      
      // ownerOnly已确保只返回当前用户数据：直接使用第一条记录，同时兼容 data.records 返回格式
      if (response?.records && response.records.length > 0) {
        schoolData = response.records[0]
      } else if (response?.data && Array.isArray(response.data.records) && response.data.records.length > 0) {
        schoolData = response.data.records[0]
      }
      
      console.log('印尼高校API响应:', response)
      console.log('印尼高校数据:', schoolData)
      console.log('联合培养需求字段值:', schoolData?.jointTrainingNeeds)
    }
    
    if (schoolData) {
      // 已有学校信息，显示编辑界面
      ElMessage.success('已找到您的学校信息，准备编辑...')
      editingSchoolData.value = schoolData
      // 填充表单数据，使用正确的数据库字段名
      if (userTypeLower === 'china_university') {
         schoolForm.value = {
          id: schoolData.id || 0,
          name: schoolData.name || '',
          englishName: schoolData.englishName || '',
          province: schoolData.province || '',
          city: schoolData.city || '',
          // 兼容印尼高校提交位置字段（中国高校可复用 city 值）
          location: schoolData.city || '',
          nature: '',
          type: schoolData.type || '',
          level: schoolData.level || '',
          address: schoolData.address || '',
          website: schoolData.website || '',
          allianceStatus: schoolData.allianceStatus || '',
          description: schoolData.description || '',
          cooperationProjects: schoolData.cooperationProjects || '',
          jointTrainingNeeds: schoolData.jointTrainingNeeds || '',
          // 兼容印尼高校详细需求字段（中国高校为空即可）
          cooperationNeedsDetail: schoolData.cooperationNeedsDetail || '',
          // 旧字段保留用于兼容显示
          overseasNeeds: schoolData.overseasNeeds || '',
          // 下面三个为字符串字段，在提交时映射到后端 departmentIntroduction/majorPrograms/cooperationPrograms
          departments: schoolData.departmentIntroduction || '',
          majors: schoolData.majorPrograms || '',
          cooperationMajors: schoolData.cooperationPrograms || '',
          contactName: schoolData.contactName || '',
          contactPosition: schoolData.contactPosition || '',
          contactPhone: schoolData.contactPhone || '',
          contactEmail: schoolData.contactEmail || '',
          contactAddress: schoolData.contactAddress || '',
          // 兼容类型要求：新增字段以满足类型检查
          schoolPhotos: [],
          schoolNature: '',
          cooperationNeeds: '',
          logoUrl: schoolData.logoUrl || '',
          photoUrl: ''
        }
      } else if (userTypeLower === 'indonesia_university') {
         schoolForm.value = {
           id: schoolData.id || 0,
           name: schoolData.name || '',
           englishName: schoolData.englishName || '',
           province: '',
           city: schoolData.location || '',
           // 兼容印尼高校提交位置字段
           location: schoolData.location || '',
           // 同时提供 schoolNature 与 nature 以兼容旧组件
           schoolNature: schoolData.schoolNature || '',
           nature: schoolData.schoolNature || '',
           type: '',
           level: '',
           address: schoolData.address || '',
           website: schoolData.website || '',
           allianceStatus: schoolData.allianceStatus || '',
           description: schoolData.description || '',
           cooperationProjects: schoolData.cooperationProjects || '',
           jointTrainingNeeds: schoolData.jointTrainingNeeds || '',
           // 兼容印尼高校详细需求字段（兼容旧字段overseasNeeds显示）
           cooperationNeedsDetail: schoolData.cooperationNeedsDetail || '',
           overseasNeeds: schoolData.cooperationNeedsDetail || '',
           // 新增：合作需求类型
           cooperationNeeds: schoolData.cooperationNeeds || '',
           // 下面三个为字符串字段
           departments: schoolData.departmentIntroduction || '',
           majors: schoolData.majorPrograms || '',
           cooperationMajors: schoolData.cooperationPrograms || '',
           contactName: schoolData.contactName || '',
           contactPosition: schoolData.contactPosition || '',
           contactPhone: schoolData.contactPhone || '',
           contactEmail: schoolData.contactEmail || '',
           contactAddress: schoolData.contactAddress || '',
           // 兼容 logoUrl / logo / logo_url
           logoUrl: (schoolData.logoUrl || schoolData.logo || schoolData.logo_url || ''),
           // 预填学校照片，兼容数组或逗号分隔字符串，以及后端可能返回的 schoolPhotos
           schoolPhotos: Array.isArray(schoolData.photos)
             ? schoolData.photos
             : (typeof schoolData.photos === 'string'
                ? schoolData.photos.split(',').map((s: string) => s.trim()).filter(Boolean)
                : (Array.isArray(schoolData.schoolPhotos)
                    ? schoolData.schoolPhotos
                    : (typeof schoolData.schoolPhotos === 'string'
                        ? schoolData.schoolPhotos.split(',').map((s: string) => s.trim()).filter(Boolean)
                        : []))),
           photoUrl: ''
         }
       }
      schoolModalMode.value = 'edit' // 直接进入编辑模式
      showEditSchoolModal.value = true
    } else {
      // 没有学校信息，显示添加界面
      ElMessage.info('您还没有添加学校信息，请先添加...')
      // 初始化空表单数据
      schoolForm.value = {
        id: 0,
        name: '',
        englishName: '',
        province: '',
        city: '',
        // 兼容印尼高校提交位置字段
        location: '',
        nature: '',
        type: '',
        level: '',
        address: '',
        website: '',
        allianceStatus: '',
        description: '',
        cooperationProjects: '',
        jointTrainingNeeds: '',
        // 兼容印尼高校详细需求字段
        cooperationNeedsDetail: '',
        // 旧字段保留用于兼容显示
        overseasNeeds: '',
        // 下面三个为字符串字段，在提交时映射到后端 departmentIntroduction/majorPrograms/cooperationPrograms
        departments: '',
        majors: '',
        cooperationMajors: '',
        contactName: '',
        contactPosition: '',
        contactPhone: '',
        contactEmail: '',
        contactAddress: '',
        // 新增：学校照片数组
        schoolPhotos: [],
        // 印尼高校专用字段
        schoolNature: '',
        cooperationNeeds: '',
        logoUrl: '',
        photoUrl: ''
      }
      schoolModalMode.value = 'add' // 设置为添加模式
      showEditSchoolModal.value = true
    }
  } catch (error) {
    console.error('获取学校信息失败:', error)
    ElMessage.error('获取学校信息失败，请稍后重试')
  }
}

/**
 * 处理我的企业功能
 */
const handleMyCompany = async () => {
  try {
    const currentUserId = authStore.user?.id
    console.log('当前用户ID:', currentUserId)
    
    if (!currentUserId) {
      ElMessage.error('用户信息获取失败，请重新登录')
      return
    }
    
    // 使用专门的owned-by-user接口获取当前用户拥有的企业
    const response = await companyApi.getCompaniesOwnedByUser(false)
    
    console.log('=== API调试信息 ===')
    console.log('API返回结果:', response)
    console.log('API返回数据类型:', typeof response)
    console.log('API返回数据长度:', response?.length)
    if (response && response.length > 0) {
      console.log('第一个企业完整数据:', JSON.stringify(response[0], null, 2))
      console.log('企业数据所有字段:', Object.keys(response[0]))
    }
    console.log('=== API调试信息结束 ===')
    
    let companyData = null
    // 检查返回的企业列表
    if (response && response.length > 0) {
      companyData = response[0]
      console.log('找到用户企业:', companyData.name)
    } else {
      console.log('未找到属于当前用户的企业')
    }
    
    if (companyData) {
      // 已有企业信息，显示编辑界面
      ElMessage.success('已找到您的企业信息，准备编辑...')
      editingCompanyData.value = companyData
      
      console.log('=== Header企业编辑调试开始 ===')
      console.log('原始企业数据:', JSON.stringify(companyData, null, 2))
      
      console.log('=== 企业职位相关字段调试信息 ===')
        console.log('API返回的完整企业数据:', companyData)
        console.log('职位名称字段 (jobTitles):', companyData.jobTitles)
        console.log('薪资范围字段 (jobSalaries):', companyData.jobSalaries)
        console.log('培训需求字段 (trainingNeeds):', companyData.trainingNeeds)
        console.log('其他需求字段 (otherNeeds):', companyData.otherNeeds)
        console.log('=== 招聘信息字段 ===')
        console.log('职位描述字段 (jobDescriptions):', companyData.jobDescriptions)
        console.log('任职要求字段 (jobRequirements):', companyData.jobRequirements)
        console.log('福利待遇字段 (jobBenefits):', companyData.jobBenefits)
        console.log('招聘人数字段 (hiringNum):', companyData.hiringNum)
        console.log('=== 企业数据所有字段名 ===')
        console.log('所有字段:', Object.keys(companyData))
        
        // 填充表单数据 - 修复字段映射问题
      const mappedData = {
        id: companyData.id || '',
        name: companyData.name || '',
        english_name: companyData.englishName || companyData.english_name || '',
        city: companyData.city || '',
        industry_type: companyData.industryType || companyData.industry_type || '',
        company_nature: companyData.companyNature || companyData.company_nature || '',
        website: companyData.website || '',
        // 🔧 修复：SchoolCompanyModal期望的是驼峰命名的allianceStatus
        allianceStatus: companyData.allianceStatus || companyData.alliance_status || '',
        description: companyData.description || companyData.introduction || '',
        address: companyData.address || '',
        businessScope: companyData.businessScope || '',
        contactName: companyData.contactName || '',
        contactPhone: companyData.contactPhone || '',
        contactEmail: companyData.contactEmail || '',
        contactAddress: companyData.contactAddress || '',
        contactPosition: companyData.contactPosition || '',
        job_titles: companyData.jobTitles || companyData.job_titles || '',
        job_salaries: companyData.jobSalaries || companyData.job_salaries || '',
        job_descriptions: companyData.jobDescriptions || companyData.job_descriptions || '',
        job_requirements: companyData.jobRequirements || companyData.job_requirements || '',
        job_benefits: companyData.jobBenefits || companyData.job_benefits || '',
        hiringNum: companyData.hiringNum || companyData.hiring_num || '',
        training_needs: companyData.trainingNeeds || companyData.training_needs || '',
        other_needs: companyData.otherNeeds || companyData.other_needs || '',
        logoUrl: companyData.logoUrl || companyData.logo_url || ''
      }
      
      console.log('映射后的表单数据:', JSON.stringify(mappedData, null, 2))
      
      companyForm.value = mappedData
      companyModalMode.value = 'edit' // 直接进入编辑模式
      showEditCompanyModal.value = true
      
      console.log('表单设置完成，companyForm.value:', JSON.stringify(companyForm.value, null, 2))
      console.log('=== Header企业编辑调试结束 ===')
    } else {
      // 没有企业信息，显示添加界面
      ElMessage.info('您还没有添加企业信息，请先添加...')
      companyModalMode.value = 'add' // 设置为添加模式
      showEditCompanyModal.value = true
    }
  } catch (error) {
    console.error('获取企业信息失败:', error)
    ElMessage.error('获取企业信息失败，请稍后重试')
  }
}

/**
 * 处理用户登出
 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    authStore.logout()
    closeMobileMenu() // 关闭移动端菜单
    
    // 重置UI状态，确保下次登录时LoginModal组件能够重新初始化
    uiStore.closeLoginModal()
  } catch {
    // 用户取消操作
  }
}

/**
 * 监听显示登录模态框的自定义事件
 */
const handleShowLoginEvent = () => {
  showLoginModal()
}

/**
 * 监听窗口大小变化，大屏幕时自动关闭移动菜单
 */
const handleResize = () => {
  if (window.innerWidth >= 768 && showMobileMenu.value) {
    closeMobileMenu()
  }
}

/**
 * 监听ESC键关闭菜单和模态框
 */
const handleKeyDown = (event: KeyboardEvent) => {
  if (event.key === 'Escape') {
    if (isLoginModalVisible.value) {
      closeLoginModal()
    } else if (showMobileMenu.value) {
      closeMobileMenu()
    }
  }
}

/**
 * 监听UI store中的登录模态框状态变化
 */
watch(
  () => uiStore.showLoginModal,
  (newValue) => {
    isLoginModalVisible.value = newValue
    if (newValue && uiStore.loginPromptMessage) {
      // 显示提示消息
      ElMessage({
        message: uiStore.loginPromptMessage,
        type: 'warning',
        duration: 3000
      })
    }
  },
  { immediate: true }
)

/**
 * 获取系统配置信息
 */
const loadSystemConfig = async () => {
  try {
    await systemStore.loadSystemConfig()
  } catch (error) {
    console.error('获取系统配置失败:', error)
  }
}

/**
 * 处理Logo加载错误
 */
const handleLogoError = () => {
  console.warn('系统Logo加载失败，使用默认Logo')
  systemStore.systemLogo = '/images/logo.svg' // 使用内置默认Logo
}

/**
 * 组件挂载时恢复登录状态并添加事件监听
 */
onMounted(async () => {
  authStore.restoreAuth()
  await loadSystemConfig()
  window.addEventListener('showLogin', handleShowLoginEvent)
  window.addEventListener('resize', handleResize)
  document.addEventListener('keydown', handleKeyDown)
})

/**
 * 关闭学校编辑模态框
 */
const closeEditSchoolModal = () => {
  showEditSchoolModal.value = false
  editingSchoolData.value = null
  schoolModalMode.value = 'edit'
  // 重置表单
  schoolForm.value = {
    id: 0,
    name: '',
    englishName: '',
    province: '',
    city: '',
    // 兼容印尼高校提交位置字段
    location: '',
    nature: '',
    type: '',
    level: '',
    address: '',
    website: '',
    allianceStatus: '',
    description: '',
    cooperationProjects: '',
    jointTrainingNeeds: '',
    // 兼容印尼高校详细需求字段
    cooperationNeedsDetail: '',
    // 旧字段保留用于兼容显示
    overseasNeeds: '',
    // 下面三个为字符串字段，在提交时映射到后端 departmentIntroduction/majorPrograms/cooperationPrograms
    departments: '',
    majors: '',
    cooperationMajors: '',
    contactName: '',
    contactPosition: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: '',
    // 新增：学校照片数组
    schoolPhotos: [],
    // 印尼高校专用字段
    schoolNature: '',
    cooperationNeeds: '',
    logoUrl: '',
    photoUrl: ''
  }
}

/**
 * 处理Logo上传
 */
const handleLogoUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('请选择图片文件')
      return
    }
    
    // 验证文件大小（限制为5MB）
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过5MB')
      return
    }
    
    // 创建预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      schoolForm.value.logoUrl = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

/**
 * 处理学校照片上传
 */
const handlePhotoUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('请选择图片文件')
      return
    }
    
    // 验证文件大小（限制为5MB）
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过5MB')
      return
    }
    
    // 创建预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      schoolForm.value.photoUrl = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

/**
 * 移除Logo图片
 */
const removeLogoImage = () => {
  schoolForm.value.logoUrl = ''
}

/**
 * 移除学校照片
 */
const removePhotoImage = () => {
  schoolForm.value.photoUrl = ''
}

/**
 * 关闭企业编辑模态框
 */
const closeEditCompanyModal = () => {
  showEditCompanyModal.value = false
  editingCompanyData.value = null
  companyModalMode.value = 'edit'
  // 重置表单
  companyForm.value = {
    id: '',
    name: '',
    english_name: '',
    city: '',
    industry_type: '',
    company_nature: '',
    website: '',
    allianceStatus: '',
    description: '',
    address: '',
    businessScope: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: '',
    contactPosition: '',
    job_titles: '',
    job_salaries: '',
    job_descriptions: '',
    job_requirements: '',
    job_benefits: '',
    hiringNum: '',
    training_needs: '',
    other_needs: '',
    logoUrl: ''
  }
}

/**
 * 提交学校表单
 */
const submitSchoolForm = async () => {
  try {
    const userType = authStore.user?.userType
    const userTypeLower = String(userType || '').toLowerCase()
    const formData = {
      name: schoolForm.value.name,
      englishName: schoolForm.value.englishName,
      description: schoolForm.value.description,
      // 中国高校使用 city；印尼高校使用 location，这里统一以编辑态所填的字段为准
      location: schoolForm.value.city || schoolForm.value.location || '',
      website: schoolForm.value.website,
      level: schoolForm.value.level,
      type: schoolForm.value.type,
      cooperationProjects: schoolForm.value.cooperationProjects,
      // 印尼高校的详细需求字段（兼容旧字段overseasNeeds）
      cooperationNeedsDetail: schoolForm.value.cooperationNeedsDetail || schoolForm.value.overseasNeeds,
      // 下面三个为字符串字段
      departmentIntroduction: schoolForm.value.departments || '',
      majorPrograms: schoolForm.value.majors || '',
      cooperationPrograms: schoolForm.value.cooperationMajors || '',
      address: schoolForm.value.address,
      contactName: schoolForm.value.contactName,
      contactPosition: schoolForm.value.contactPosition,
      contactPhone: schoolForm.value.contactPhone,
      contactEmail: schoolForm.value.contactEmail,
      contactAddress: schoolForm.value.contactAddress,
      allianceStatus: schoolForm.value.allianceStatus
    }
    
    if (userTypeLower === 'china_university') {
      await chinaSchoolApi.updateSchool(schoolForm.value.id, formData)
    } else if (userTypeLower === 'indonesia_university') {
      await indonesiaSchoolApi.updateSchool(schoolForm.value.id, formData)
    }
    
    ElMessage.success('学校信息更新成功')
    closeEditSchoolModal()
  } catch (error: any) {
    console.error('更新学校信息失败:', error)
    ElMessage.error('更新失败：' + (error.message || '未知错误'))
  }
}

/**
 * 提交企业表单
 */
const submitCompanyForm = async () => {
  try {
    const formData = {
      name: companyForm.value.name,
      englishName: companyForm.value.english_name,
      city: companyForm.value.city,
      industryType: companyForm.value.industry_type,
      companyNature: companyForm.value.company_nature,
      website: companyForm.value.website,
      allianceStatus: companyForm.value.allianceStatus,
      description: companyForm.value.description,
      address: companyForm.value.address,
      businessScope: companyForm.value.businessScope,
      contactName: companyForm.value.contactName,
      contactPhone: companyForm.value.contactPhone,
      contactEmail: companyForm.value.contactEmail,
      contactAddress: companyForm.value.contactAddress,
      contactPosition: companyForm.value.contactPosition,
      jobTitles: companyForm.value.job_titles,
      jobSalaries: companyForm.value.job_salaries,
      jobDescriptions: companyForm.value.job_descriptions,
      jobRequirements: companyForm.value.job_requirements,
      jobBenefits: companyForm.value.job_benefits,
      hiringNum: companyForm.value.hiringNum,
      trainingNeeds: companyForm.value.training_needs,
      otherNeeds: companyForm.value.other_needs,
      logoUrl: companyForm.value.logoUrl
    }
    
    if (companyModalMode.value === 'edit') {
      // 编辑模式：更新现有企业
      await companyApi.updateCompany(companyForm.value.id, formData)
      ElMessage.success('企业信息更新成功')
    } else {
      // 添加模式：创建新企业
      await companyApi.createCompanyForFrontend(formData)
      ElMessage.success('企业信息创建成功')
    }
    
    closeEditCompanyModal()
  } catch (error: any) {
    console.error('提交企业信息失败:', error)
    const operation = companyModalMode.value === 'edit' ? '更新' : '创建'
    ElMessage.error(`${operation}失败：` + (error.message || '未知错误'))
  }
}

/**
 * 处理学校保存事件
 */
const handleSchoolSaved = () => {
  ElMessage.success('学校信息保存成功')
  closeEditSchoolModal()
}

/**
 * 处理企业保存事件
 */
const handleCompanySaved = () => {
  ElMessage.success('企业信息保存成功')
  closeEditCompanyModal()
}

/**
 * 处理个人资料功能
 */
const handleUserProfile = async () => {
  console.log('🔍 Header组件: 个人资料菜单被点击')
  try {
    console.log('📡 Header组件: 开始获取用户资料')
    // 获取当前用户资料
    const response = await userProfileApi.getCurrentProfile()
    console.log('✅ Header组件: 用户资料获取成功', response)
    
    // 数据转换：将API返回的数据转换为UserProfile格式
    // 注意：响应拦截器已经处理了数据结构，response就是实际的用户数据
    const apiData = response
    console.log('🔍 Header组件: API返回的原始数据', apiData)
    
    // 检查apiData是否存在
    if (!apiData) {
      console.error('❌ Header组件: API返回数据为空', apiData)
      ElMessage.error('获取用户资料失败：数据为空')
      return
    }
    
    // 判断数据结构：如果有data属性则使用data，否则直接使用apiData
    const userData = apiData.data || apiData
    
    const profileData: UserProfile = {
      id: userData.id || userData.userId?.toString() || '',
      username: userData.username || '',
      realName: userData.realName || '',
      email: userData.email || '',
      phone: userData.phone || '',
      userType: userData.userType as 'student' | 'china_university' | 'indonesia_university' | 'china_company' | 'admin' | 'super_admin' || 'student',
      avatarUrl: userData.avatarUrl || '',
      status: userData.status || 1,
      createTime: userData.createTime || '',
      lastLoginTime: userData.lastLoginTime || '',
      userId: userData.userId || undefined,
      userTypeLabel: userData.userTypeLabel || '',
      lastLoginIp: userData.lastLoginIp || ''
    }
    
    console.log('🔄 Header组件: 数据转换完成', profileData)
    userProfileData.value = profileData
    userProfileModalMode.value = 'view'
    showUserProfileModal.value = true
    console.log('🎯 Header组件: 个人资料模态框已打开')
  } catch (error) {
    console.error('❌ Header组件: 获取用户资料失败:', error)
    ElMessage.error('获取用户资料失败，请稍后重试')
    userProfileData.value = null // 错误时设置为null
  }
}

/**
 * 处理账号设置功能
 */
const handleAccountSettings = () => {
  showAccountSettingsModal.value = true
}

/**
 * 关闭用户资料模态框
 */
const closeUserProfileModal = () => {
  showUserProfileModal.value = false
  userProfileData.value = null
}

/**
 * 关闭账号设置模态框
 */
const closeAccountSettingsModal = () => {
  showAccountSettingsModal.value = false
}

/**
 * 处理用户资料保存事件
 */
const handleUserProfileSaved = (data: any) => {
  ElMessage.success('个人资料保存成功')
  userProfileData.value = data
  
  // 检查数据是否存在，防止undefined错误
  if (data && typeof data === 'object') {
    // 更新认证store中的用户信息 - 只传递可更新的字段
    const updateData = {
      realName: data.realName || '',
      email: data.email || '',
      phone: data.phone || '',
      avatar: data.avatarUrl || '' // 注意：store中使用avatar字段，而API返回avatarUrl
    }
    authStore.updateUser(updateData)
  } else {
    console.error('用户资料数据格式错误:', data)
    ElMessage.error('用户资料数据格式错误')
  }
}

/**
 * 组件卸载时移除事件监听
 */
onUnmounted(() => {
  window.removeEventListener('showLogin', handleShowLoginEvent)
  window.removeEventListener('resize', handleResize)
  document.removeEventListener('keydown', handleKeyDown)
})
</script>

<style scoped>
.header {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* 登录按钮样式 */
.login-btn {
  background: linear-gradient(135deg, #4299e1 0%, #3182ce 100%);
  border: none;
  border-radius: 20px;
  padding: 10px 20px;
  box-shadow: 0 4px 10px rgba(49, 130, 206, 0.3);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.4), transparent);
  transition: left 0.6s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(49, 130, 206, 0.4);
  background: linear-gradient(135deg, #3182ce 0%, #2c5282 100%);
}

.login-btn:hover::before {
  left: 100%;
}

.login-btn:active {
  transform: translateY(1px);
  box-shadow: 0 2px 5px rgba(49, 130, 206, 0.4);
}

.login-icon {
  margin-right: 8px;
  font-size: 16px;
}

.login-text {
  font-weight: 600;
  letter-spacing: 1px;
}

/* 脉冲动画 */
@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(49, 130, 206, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(49, 130, 206, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(49, 130, 206, 0);
  }
}

.pulse-animation {
  animation: pulse 1.5s infinite;
}

.desktop-menu {
  border-bottom: none !important;
  min-width: 900px; /* 确保有足够空间显示所有菜单项 */
  flex-wrap: nowrap; /* 防止菜单项换行 */
}

.desktop-menu :deep(.el-menu-item) {
  border-bottom: 2px solid transparent !important;
  margin: 0 4px;
  border-radius: 8px;
  transition: all 0.3s ease;
  white-space: nowrap; /* 防止文字换行 */
  padding: 0 12px; /* 适当减少内边距以节省空间 */
  font-size: 14px; /* 稍微减小字体以节省空间 */
}

.desktop-menu :deep(.el-menu-item:hover) {
  background-color: rgba(5, 150, 105, 0.1) !important;
  color: #059669 !important;
}

.desktop-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(5, 150, 105, 0.1) !important;
  color: #059669 !important;
  border-bottom-color: #059669 !important;
}

.desktop-menu :deep(.el-menu-item .el-icon) {
  margin-right: 4px;
}

/* 移动端抽屉样式 */
:deep(.el-drawer__header) {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

:deep(.el-drawer__title) {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

/* 响应式隐藏桌面菜单的边框 */
@media (max-width: 768px) {
  .desktop-menu {
    display: none;
  }
}
</style>