<template>
  <div class="school-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="120px"
      label-position="left"
      class="school-form-content"
    >
      <!-- 基本信息 -->
      <div class="form-section">
        <h3 class="section-title">基本信息</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入学校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名称" prop="englishName">
              <el-input v-model="formData.englishName" placeholder="请输入英文名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在省份" prop="province">
              <el-select v-model="formData.province" placeholder="请选择所在省份" style="width: 100%">
                <el-option label="北京市" value="北京市" />
                <el-option label="天津市" value="天津市" />
                <el-option label="河北省" value="河北省" />
                <el-option label="山西省" value="山西省" />
                <el-option label="内蒙古自治区" value="内蒙古自治区" />
                <el-option label="辽宁省" value="辽宁省" />
                <el-option label="吉林省" value="吉林省" />
                <el-option label="黑龙江省" value="黑龙江省" />
                <el-option label="上海市" value="上海市" />
                <el-option label="江苏省" value="江苏省" />
                <el-option label="浙江省" value="浙江省" />
                <el-option label="安徽省" value="安徽省" />
                <el-option label="福建省" value="福建省" />
                <el-option label="江西省" value="江西省" />
                <el-option label="山东省" value="山东省" />
                <el-option label="河南省" value="河南省" />
                <el-option label="湖北省" value="湖北省" />
                <el-option label="湖南省" value="湖南省" />
                <el-option label="广东省" value="广东省" />
                <el-option label="广西壮族自治区" value="广西壮族自治区" />
                <el-option label="海南省" value="海南省" />
                <el-option label="重庆市" value="重庆市" />
                <el-option label="四川省" value="四川省" />
                <el-option label="贵州省" value="贵州省" />
                <el-option label="云南省" value="云南省" />
                <el-option label="西藏自治区" value="西藏自治区" />
                <el-option label="陕西省" value="陕西省" />
                <el-option label="甘肃省" value="甘肃省" />
                <el-option label="青海省" value="青海省" />
                <el-option label="宁夏回族自治区" value="宁夏回族自治区" />
                <el-option label="新疆维吾尔自治区" value="新疆维吾尔自治区" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="办学层次" prop="level">
              <el-select v-model="formData.level" placeholder="请选择办学层次" style="width: 100%">
                <el-option label="本科" value="本科" />
                <el-option label="高职" value="高职" />
                <el-option label="技师学院" value="技师学院" />
                <el-option label="中职" value="中职" />
                <el-option label="研究生" value="研究生" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校类型" prop="type">
              <el-select v-model="formData.type" placeholder="请选择学校类型" style="width: 100%">
                <el-option label="综合" value="综合" />
                <el-option label="理工" value="理工" />
                <el-option label="财经" value="财经" />
                <el-option label="师范" value="师范" />
                <el-option label="医学" value="医学" />
                <el-option label="农林" value="农林" />
                <el-option label="艺术" value="艺术" />
                <el-option label="语言" value="语言" />
                <el-option label="政法" value="政法" />
                <el-option label="体育" value="体育" />
                <el-option label="民族" value="民族" />
                <el-option label="军事" value="军事" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="formData.city" placeholder="请输入所在城市" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="学校简介" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入学校简介和特色描述"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="成立年份" prop="establishedYear">
              <el-input-number
                v-model="formData.establishedYear"
                :min="1800"
                :max="new Date().getFullYear()"
                placeholder="请输入成立年份"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校网站" prop="website">
              <el-input v-model="formData.website" placeholder="请输入学校官网地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="学校地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入学校详细地址" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入盟状态" prop="allianceStatus">
              <el-select v-model="formData.allianceStatus" placeholder="请选择入盟状态" style="width: 100%">
                <el-option label="已入盟" value="joined" />
                <el-option label="未入盟" value="not_joined" />
                <el-option label="申请中" value="applying" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 联系信息 -->
      <div class="form-section">
        <h3 class="section-title">联系信息</h3>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="联系人" prop="contactName">
            <el-input v-model="formData.contactName" placeholder="请输入联系人姓名" />
          </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系人职位" prop="contactPosition">
              <el-input v-model="formData.contactPosition" placeholder="请输入联系人职位" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系邮箱" prop="contactEmail">
              <el-input v-model="formData.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系地址" prop="contactAddress">
              <el-input v-model="formData.contactAddress" placeholder="请输入联系地址" />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 规模信息 -->
      <div class="form-section">
        <h3 class="section-title">规模信息</h3>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="学生人数" prop="studentCount">
              <el-input-number
                v-model="formData.studentCount"
                :min="0"
                placeholder="请输入学生人数"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="教师人数" prop="teacherCount">
              <el-input-number
                v-model="formData.teacherCount"
                :min="0"
                placeholder="请输入教师人数"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="校园面积" prop="campusArea">
              <el-input-number
                v-model="formData.campusArea"
                :min="0"
                placeholder="请输入校园面积(平方米)"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 教学信息 -->
      <div class="form-section">
        <h3 class="section-title">教学信息</h3>
        <el-form-item label="专业课程" prop="programs">
          <el-input
            v-model="formData.programs"
            type="textarea"
            :rows="2"
            placeholder="请输入学校开设的专业课程信息"
          />
        </el-form-item>

        <el-form-item label="教学语言" prop="languageOfInstruction">
          <el-input v-model="formData.languageOfInstruction" placeholder="请输入主要教学语言" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学期制度" prop="semesterSystem">
              <el-select v-model="formData.semesterSystem" placeholder="请选择学期制度" style="width: 100%">
                <el-option label="两学期制" value="两学期制" />
                <el-option label="三学期制" value="三学期制" />
                <el-option label="四学期制" value="四学期制" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请截止日期" prop="applicationDeadline">
              <el-input v-model="formData.applicationDeadline" placeholder="请输入申请截止日期" />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 设施与服务 -->
      <div class="form-section">
        <h3 class="section-title">设施与服务</h3>
        <el-form-item label="校园设施" prop="facilities">
          <el-input
            v-model="formData.facilities"
            type="textarea"
            :rows="2"
            placeholder="请输入校园设施信息"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="住宿选择" prop="housingOptions">
              <el-input v-model="formData.housingOptions" placeholder="请输入住宿选择信息" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="餐饮选择" prop="diningOptions">
              <el-input v-model="formData.diningOptions" placeholder="请输入餐饮选择信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 费用信息 -->
      <div class="form-section">
        <h3 class="section-title">费用信息</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学费信息" prop="tuitionFees">
              <el-input v-model="formData.tuitionFees" placeholder="请输入学费信息" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="奖学金" prop="scholarships">
              <el-input v-model="formData.scholarships" placeholder="请输入奖学金信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 合作需求 -->
      <div class="form-section">
        <h3 class="section-title">合作需求</h3>
        <el-form-item label="出海需求" prop="overseasNeeds">
          <el-input
            v-model="formData.overseasNeeds"
            type="textarea"
            :rows="3"
            placeholder="请输入出海需求"
          />
        </el-form-item>

        <el-form-item label="合作项目" prop="cooperationProjects">
          <el-input
            v-model="formData.cooperationProjects"
            type="textarea"
            :rows="3"
            placeholder="请输入合作项目"
          />
        </el-form-item>

        <el-form-item label="联合培养需求" prop="jointTrainingNeeds">
          <el-input
            v-model="formData.jointTrainingNeeds"
            type="textarea"
            :rows="3"
            placeholder="请输入联合培养需求"
          />
        </el-form-item>
      </div>

      <!-- Logo上传 -->
      <div class="form-section">
        <h3 class="section-title">学校Logo</h3>
        <el-form-item label="Logo图片" prop="logoUrl">
          <el-input v-model="formData.logoUrl" placeholder="请输入Logo图片URL" />
        </el-form-item>
      </div>

      <!-- 表单操作按钮 -->
      <div class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEditMode ? '更新学校信息' : '创建学校信息' }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'

// Props
interface Props {
  schoolData: any
  isEditMode: boolean
}

const props = withDefaults(defineProps<Props>(), {
  isEditMode: false
})

// Emits
const emit = defineEmits<{
  save: [formData: any]
  cancel: []
}>()

// 表单引用
const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
const formData = reactive({ ...props.schoolData })

// 表单验证规则
const rules: FormRules = {
  name: [
    { required: true, message: '请输入学校名称', trigger: 'blur' },
    { min: 2, max: 100, message: '学校名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  contactEmail: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  website: [
    { type: 'url', message: '请输入正确的网站地址', trigger: 'blur' }
  ]
}

// 监听props变化，更新表单数据
watch(() => props.schoolData, (newData) => {
  Object.assign(formData, newData)
}, { deep: true })

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitting.value = true
    emit('save', { ...formData })
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    submitting.value = false
  }
}

/**
 * 取消操作
 */
const handleCancel = () => {
  emit('cancel')
}
</script>

<style scoped>
.school-form {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.school-form-content {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.form-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid #e4e7ed;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
}

:deep(.el-textarea__inner) {
  border-radius: 6px;
}

:deep(.el-select) {
  width: 100%;
}
</style>