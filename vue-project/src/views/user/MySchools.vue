<template>
  <div class="my-schools-container">
    <div class="page-header">
      <h1 class="page-title">我的学校</h1>
      <p class="page-description">查看和管理您的学校信息</p>
    </div>

    <div class="content-wrapper">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>正在加载学校信息...</span>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-container">
        <el-icon><Warning /></el-icon>
        <h3>{{ error }}</h3>
        <el-button type="primary" @click="loadMySchoolInfo">重新加载</el-button>
      </div>

      <!-- 无学校信息 - 显示创建表单 -->
      <div v-else-if="!mySchoolData" class="form-container">
        <div class="form-header">
          <el-icon><School /></el-icon>
          <h2>创建学校信息</h2>
          <p>请填写您的学校基本信息</p>
        </div>
        <school-form 
          :school-data="schoolForm" 
          :is-edit-mode="false"
          @save="handleSaveSchool"
          @cancel="handleCancel"
        />
      </div>

      <!-- 有学校信息 - 显示编辑表单 -->
      <div v-else class="form-container">
        <div class="form-header">
          <el-icon><School /></el-icon>
          <h2>编辑学校信息</h2>
          <p>修改您的学校信息</p>
        </div>
        <school-form 
          :school-data="schoolForm" 
          :is-edit-mode="true"
          @save="handleSaveSchool"
          @cancel="handleCancel"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Warning, School } from '@element-plus/icons-vue'
import { chinaSchoolApi, type ChinaSchoolData } from '@/api/modules/school'
import SchoolForm from '@/components/SchoolForm.vue'

// 响应式数据
const loading = ref(false)
const error = ref('')
const mySchoolData = ref<ChinaSchoolData | null>(null)
const schoolForm = ref({
  // 基本信息字段（与后端ChinaSchool实体类对应）
  name: '',
  englishName: '',
  description: '',
  province: '',
  city: '',
  level: '',
  type: '',
  address: '',
  website: '',
  logoUrl: '',
  
  // 联系信息字段（与后端ChinaSchool实体类对应）
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: '',
  
  // 合作需求字段（与后端ChinaSchool实体类对应）
  overseasNeeds: '',
  cooperationProjects: '',
  jointTrainingNeeds: '',
  
  // 状态字段（与后端ChinaSchool实体类对应）
  allianceStatus: 'not_joined'
})

/**
 * 加载用户学校信息
 */
const loadMySchoolInfo = async () => {
  loading.value = true
  error.value = ''
  
  try {
    // 先获取用户的学校ID
    const idResponse = await chinaSchoolApi.getMySchoolId()
    
    if (idResponse.data.success && idResponse.data.data) {
      // 如果有学校ID，获取详细信息
      const schoolId = idResponse.data.data
      const detailResponse = await chinaSchoolApi.getSchoolById(schoolId)
      
      if (detailResponse.data.success && detailResponse.data.data) {
        mySchoolData.value = detailResponse.data.data
        // 填充表单数据 - 只映射后端ChinaSchool实体类中实际存在的字段
        const schoolData = detailResponse.data.data
        
        // 基本信息字段（后端实际存在）
        schoolForm.value.name = schoolData.name || ''
        schoolForm.value.englishName = schoolData.englishName || ''
        schoolForm.value.description = schoolData.description || ''
        schoolForm.value.province = schoolData.province || ''
        schoolForm.value.city = schoolData.city || ''
        schoolForm.value.level = schoolData.level || ''
        schoolForm.value.type = schoolData.type || ''
        schoolForm.value.address = schoolData.address || ''
        schoolForm.value.website = schoolData.website || ''
        schoolForm.value.logoUrl = schoolData.logoUrl || ''
        
        // 联系信息字段（后端实际存在）
        schoolForm.value.contactName = schoolData.contactName || ''
        schoolForm.value.contactPosition = schoolData.contactPosition || ''
        schoolForm.value.contactPhone = schoolData.contactPhone || ''
        schoolForm.value.contactEmail = schoolData.contactEmail || ''
        schoolForm.value.contactAddress = schoolData.contactAddress || ''
        
        // 合作需求字段（后端实际存在）
        schoolForm.value.overseasNeeds = schoolData.overseasNeeds || ''
        schoolForm.value.cooperationProjects = schoolData.cooperationProjects || ''
        schoolForm.value.jointTrainingNeeds = schoolData.jointTrainingNeeds || ''
        
        // 状态字段（后端实际存在）
        schoolForm.value.allianceStatus = schoolData.allianceStatus || 'not_joined'
        
        console.log('数据回填完成:', {
          name: schoolForm.value.name,
          province: schoolForm.value.province,
          level: schoolForm.value.level,
          type: schoolForm.value.type,
          description: schoolForm.value.description
        })
      } else {
        error.value = '获取学校详细信息失败'
      }
    } else {
      // 没有学校信息，保持 mySchoolData 为 null，显示创建表单
      mySchoolData.value = null
      // 重置表单为空
      resetForm()
    }
  } catch (err: any) {
    console.error('加载学校信息失败:', err)
    if (err.response?.status === 404) {
      // 404表示用户没有学校信息
      mySchoolData.value = null
      resetForm()
    } else {
      error.value = err.response?.data?.message || '加载学校信息失败，请稍后重试'
    }
  } finally {
    loading.value = false
  }
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  schoolForm.value = {
    // 基本信息字段（与后端ChinaSchool实体类对应）
    name: '',
    englishName: '',
    description: '',
    province: '',
    city: '',
    level: '',
    type: '',
    address: '',
    website: '',
    logoUrl: '',
    
    // 联系信息字段（与后端ChinaSchool实体类对应）
    contactName: '',
    contactPosition: '',
    contactPhone: '',
    contactEmail: '',
    contactAddress: '',
    
    // 合作需求字段（与后端ChinaSchool实体类对应）
    overseasNeeds: '',
    cooperationProjects: '',
    jointTrainingNeeds: '',
    
    // 状态字段（与后端ChinaSchool实体类对应）
    allianceStatus: 'not_joined'
  }
}

/**
 * 保存学校信息
 */
const handleSaveSchool = async (formData: any) => {
  try {
    if (mySchoolData.value) {
      // 编辑模式 - 更新学校信息
      const response = await chinaSchoolApi.updateSchool(mySchoolData.value!.id!, formData)
      if (response.data.success) {
        ElMessage.success('学校信息更新成功')
        await loadMySchoolInfo() // 重新加载数据
      } else {
        ElMessage.error(response.data.message || '更新失败')
      }
    } else {
      // 创建模式 - 创建新学校
      const response = await chinaSchoolApi.createSchoolForFrontend(formData)
      if (response.data.success) {
        ElMessage.success('学校信息创建成功')
        await loadMySchoolInfo() // 重新加载数据
      } else {
        ElMessage.error(response.data.message || '创建失败')
      }
    }
  } catch (err: any) {
    console.error('保存学校信息失败:', err)
    ElMessage.error(err.response?.data?.message || '保存失败，请稍后重试')
  }
}

/**
 * 取消操作
 */
const handleCancel = () => {
  if (mySchoolData.value) {
    // 编辑模式下取消，恢复原始数据
    Object.assign(schoolForm.value, mySchoolData.value)
  } else {
    // 创建模式下取消，重置表单
    resetForm()
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadMySchoolInfo()
})
</script>

<style scoped>
.my-schools-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
  color: white;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.page-description {
  font-size: 16px;
  opacity: 0.9;
  margin: 0;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  color: #606266;
}

.loading-container .el-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 16px;
}

.error-container .el-icon {
  font-size: 48px;
  color: #f56c6c;
  margin-bottom: 16px;
}

.error-container h3 {
  margin: 0 0 16px 0;
  color: #303133;
}

.form-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.form-header {
  background: linear-gradient(135deg, #409eff 0%, #36cfc9 100%);
  color: white;
  padding: 24px;
  text-align: center;
}

.form-header .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  display: block;
}

.form-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.form-header p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-schools-container {
    padding: 16px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .form-header h2 {
    font-size: 20px;
  }
  
  .form-header .el-icon {
    font-size: 36px;
  }
}
</style>