<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="800px"
    :before-close="handleClose"
    class="school-company-dialog"
  >
    <!-- 详情模式 -->
    <div v-if="mode === 'view'" class="detail-view">
      <div v-if="type === 'school'" class="school-detail">
        <!-- 中国高校信息展示 -->
        <div v-if="data.schoolType === 'china' || (!data.schoolType && (data.level || data.type || data.province))">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="学校名称">{{ data.name }}</el-descriptions-item>
            <el-descriptions-item label="英文名称">{{ data.english_name || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="所在省份">{{ data.province || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="所在城市">{{ data.city || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="办学层次">{{ data.level || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="学校类型">{{ data.type || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="学校地址">{{ data.address || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="官方网站">
              <el-link v-if="data.website" :href="data.website" target="_blank" type="primary">
                {{ data.website }}
              </el-link>
              <span v-else>未提供</span>
            </el-descriptions-item>
            <el-descriptions-item label="入盟状态">
              <el-tag :type="getAllianceStatusType(data.alliance_status)">
                {{ getAllianceStatusText(data.alliance_status) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 印尼高校信息展示 -->
        <div v-else>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="学校名称">{{ data.name }}</el-descriptions-item>
            <el-descriptions-item label="英文名称">{{ data.english_name || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="地理位置">{{ getLocationText(data.location) || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="学校性质">{{ getSchoolNatureText(data.schoolNature) || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="学校地址">{{ data.address || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="官方网站">
              <el-link v-if="data.website" :href="data.website" target="_blank" type="primary">
                {{ data.website }}
              </el-link>
              <span v-else>未提供</span>
            </el-descriptions-item>
            <el-descriptions-item label="入盟状态">
              <el-tag :type="getAllianceStatusType(data.alliance_status)">
                {{ getAllianceStatusText(data.alliance_status) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 中国高校合作信息 -->
        <div v-if="data.schoolType === 'china' || (!data.schoolType && (data.level || data.type || data.province))">
          <el-divider content-position="left">出海需求</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="出海需求">
              {{ data.overseas_needs || '暂无内容' }}
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider content-position="left">合作需求</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="合作需求">
              {{ data.cooperation_projects || '暂无内容' }}
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider content-position="left">联合培养需求</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="联合培养需求">
              {{ data.joint_training_needs || '暂无联合培养需求信息' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 印尼高校合作信息 -->
        <div v-else>
          <el-divider content-position="left">合作需求</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="合作需求">
              {{ getCooperationNeedsText(data.cooperationNeeds) || '暂无内容' }}
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider content-position="left">需求详细内容</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="需求详细内容">
              {{ data.cooperationNeedsDetail || '暂无内容' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-divider content-position="left">学校简介</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="学校简介">
            {{ data.description || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">院系介绍</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="院系介绍">
            {{ data.departments || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">主要专业</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="主要专业">
            {{ data.majors || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">合作专业</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="合作专业">
            {{ data.cooperationMajors || data.cooperation_majors || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">联系方式</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="联系人姓名">{{ data.contact_name || data.contactName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系人职位">{{ data.contact_position || data.contactPosition || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ data.contact_phone || data.contactPhone || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系邮箱">{{ data.contact_email || data.contactEmail || '未提供' }}</el-descriptions-item>
        </el-descriptions>
        
        <el-descriptions :column="1" border>
          <el-descriptions-item label="联系地址">
            {{ data.contact_address || data.contactAddress || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <div v-else-if="type === 'company'" class="company-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="企业名称">{{ data.name }}</el-descriptions-item>
          <el-descriptions-item label="英文名称">{{ data.english_name || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="所在城市">{{ data.city }}</el-descriptions-item>
          <el-descriptions-item label="行业类型">
            <el-tag :type="getIndustryTagType(data.industry_type)">
              {{ getIndustryText(data.industry_type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="企业性质">{{ getCompanyNatureText(data.company_nature) }}</el-descriptions-item>
          <el-descriptions-item label="官方网站">
            <el-link v-if="data.website" :href="data.website" target="_blank" type="primary">
              {{ data.website }}
            </el-link>
            <span v-else>未提供</span>
          </el-descriptions-item>
          <el-descriptions-item label="入盟状态">
            <el-tag :type="getAllianceStatusType(data.alliance_status)">
              {{ getAllianceStatusText(data.alliance_status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">联系方式</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="联系人">{{ data.contact_name || data.contactName || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ data.contact_phone || '未提供' }}</el-descriptions-item>
          <el-descriptions-item label="联系邮箱">{{ data.contact_email || '未提供' }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">企业简介</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="企业简介">
            {{ data.description || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">培训需求</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="培训需求">
            {{ data.training_needs || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">其他需求</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="其他需求">
            {{ data.other_needs || '暂无内容' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <div class="detail-actions">
        <el-button type="primary" @click="switchToEdit">编辑</el-button>
        <el-button @click="handleClose">关闭</el-button>
      </div>
    </div>
    
    <!-- 编辑/添加模式 -->
    <div v-else-if="mode === 'edit' || mode === 'add'" class="edit-form">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <!-- 学校表单 -->
        <div v-if="type === 'school'" class="school-form">
          <!-- 印尼高校表单 -->
          <div v-if="userType === 'indonesia_university'" class="indonesia-school-form">
            <div class="dialog-section">
              <h3 class="section-title">基本信息</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="学校名称" prop="name" class="required-field">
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
                  <el-form-item label="地理位置" prop="location">
                    <el-select v-model="formData.location" placeholder="请选择地理位置" style="width: 100%">
                      <el-option label="爪哇岛" value="java" />
                      <el-option label="苏门答腊岛" value="sumatra" />
                      <el-option label="加里曼丹岛" value="kalimantan" />
                      <el-option label="苏拉威西岛" value="sulawesi" />
                      <el-option label="巴布亚岛" value="papua" />
                      <el-option label="巴厘岛" value="bali" />
                      <el-option label="其他" value="other" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="学校性质" prop="schoolNature">
                    <el-select v-model="formData.schoolNature" placeholder="请选择学校性质" style="width: 100%">
                      <el-option label="国立本科" value="national_undergraduate" />
                      <el-option label="私立本科" value="private_undergraduate" />
                      <el-option label="国立理工" value="national_polytechnic" />
                      <el-option label="私立理工" value="private_polytechnic" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="详细地址" prop="address">
                    <el-input v-model="formData.address" placeholder="请输入详细地址" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="官方网站" prop="website">
                    <el-input v-model="formData.website" placeholder="请输入官方网站" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="入盟状态" prop="allianceStatus">
                    <el-select v-model="formData.allianceStatus" placeholder="请选择入盟状态" style="width: 100%">
                      <el-option label="已入盟" value="joined" />
                      <el-option label="未入盟" value="not_joined" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="合作需求" prop="cooperationNeeds">
                <el-select v-model="formData.cooperationNeeds" placeholder="请选择合作需求" style="width: 100%">
                  <el-option label="海外实训室共建" value="overseas_training_room" />
                  <el-option label="人才联合培养" value="talent_training" />
                  <el-option label="国际技能比赛" value="international_competition" />
                  <el-option label="师资交流" value="faculty_exchange" />
                  <el-option label="学生技能" value="student_skills" />
                  <el-option label="综合项目" value="comprehensive_project" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="需求详细内容" prop="cooperationNeedsDetail">
                <el-input v-model="formData.cooperationNeedsDetail" type="textarea" :rows="3" placeholder="请输入需求详细内容" />
              </el-form-item>
              
              <el-form-item label="学校简介" prop="description">
                <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入学校简介" />
              </el-form-item>
              <el-form-item label="院系介绍" prop="departments">
                <el-input v-model="formData.departments" type="textarea" :rows="3" placeholder="请输入院系介绍" />
              </el-form-item>
              <el-form-item label="主要专业" prop="majors">
                <el-input v-model="formData.majors" type="textarea" :rows="3" placeholder="请输入主要专业" />
              </el-form-item>
              <el-form-item label="合作专业" prop="cooperationMajors">
                <el-input v-model="formData.cooperationMajors" type="textarea" :rows="3" placeholder="请输入合作专业" />
              </el-form-item>
            </div>
            
            <!-- 联系信息 -->
            <div class="dialog-section">
              <h3 class="section-title">联系信息</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="联系人姓名" prop="contactName">
                    <el-input v-model="formData.contactName" placeholder="请输入联系人姓名" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系人职位" prop="contactPosition">
                    <el-input v-model="formData.contactPosition" placeholder="请输入联系人职位" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系邮箱" prop="contactEmail">
                    <el-input v-model="formData.contactEmail" type="email" placeholder="请输入联系邮箱" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="联系地址" prop="contactAddress">
                <el-input v-model="formData.contactAddress" placeholder="请输入联系地址" />
              </el-form-item>
            </div>
            
            <!-- 图片上传 -->
            <div class="dialog-section">
              <h3 class="section-title">图片上传</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="学校Logo">
                    <el-upload
                      class="logo-uploader"
                      :show-file-list="false"
                      :on-success="handleLogoSuccess"
                      :before-upload="beforeLogoUpload"
                      action="#"
                      :auto-upload="true"
                      :data="{ directory: 'school-logos' }"
                      :http-request="handleCustomUpload"
                    >
                      <img v-if="formData.logoUrl" :src="normalizeFileUrl(formData.logoUrl)" class="logo" />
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
                      :on-success="handlePhotoSuccess"
                      :before-upload="beforePhotoUpload"
                      action="#"
                      :auto-upload="true"
                      :data="{ directory: 'school-photos' }"
                      :http-request="handleCustomUpload"
                      accept=".jpg,.jpeg,.png"
                    >
                      <el-icon><Plus /></el-icon>
                    </el-upload>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </div>
          
          <!-- 中国高校表单 -->
          <div v-else-if="userType === 'china_university'" class="china-school-form">
            <div class="dialog-section">
              <h3 class="section-title">基本信息</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="高校名称" prop="name" class="required-field">
                    <el-input v-model="formData.name" placeholder="请输入高校名称" />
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
                    <el-select v-model="formData.province" placeholder="请选择省份" style="width: 100%" @change="handleProvinceChange">
                      <el-option 
                        v-for="province in getProvinceOptions()" 
                        :key="province.value" 
                        :label="province.label" 
                        :value="province.value" 
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="所在城市" prop="city">
                    <el-select v-model="formData.city" placeholder="请选择城市" style="width: 100%">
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
                    <el-select v-model="formData.level" placeholder="请选择办学层次" style="width: 100%">
                      <el-option label="本科" value="本科" />
                      <el-option label="高职" value="高职" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="学校类型" prop="type">
                    <el-select v-model="formData.type" placeholder="请选择学校类型" style="width: 100%">
                      <el-option label="985高校" value="985高校" />
                      <el-option label="211高校" value="211高校" />
                      <el-option label="双一流" value="双一流" />
                      <el-option label="普通本科" value="普通本科" />
                      <el-option label="高职专科" value="高职专科" />
                      <el-option label="省双高" value="省双高" />
                      <el-option label="国双高" value="国双高" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="详细地址" prop="address">
                    <el-input v-model="formData.address" placeholder="请输入详细地址" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="官方网站" prop="website">
                    <el-input v-model="formData.website" placeholder="请输入官方网站" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="Logo图片" prop="logoUrl">
                    <el-upload
                      class="logo-uploader"
                      action="#"
                      :show-file-list="false"
                      :on-success="handleLogoSuccess"
                      :before-upload="beforeLogoUpload"
                      :http-request="handleCustomUpload"
                      :auto-upload="true"
                      :data="{ directory: 'school-logos' }"
                      accept=".jpg,.jpeg,.png"
                    >
                      <img v-if="formData.logoUrl" :src="normalizeFileUrl(formData.logoUrl)" class="logo" />
                      <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
                    </el-upload>
                    <div class="upload-hint">支持PNG、JPG格式，建议尺寸200x200像素，文件大小不超过2MB</div>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="入盟状态" prop="allianceStatus">
                    <el-select v-model="formData.allianceStatus" placeholder="请选择入盟状态" style="width: 100%">
                      <el-option label="已入盟" value="JOINED" />
                      <el-option label="未入盟" value="NOT_JOINED" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="出海需求" prop="overseasNeeds">
                    <el-input v-model="formData.overseasNeeds" type="textarea" :rows="3" placeholder="请输入出海需求" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="合作需求" prop="cooperationProjects">
                    <el-input v-model="formData.cooperationProjects" type="textarea" :rows="3" placeholder="请输入合作需求" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="联合培养需求" prop="jointTrainingNeeds">
                    <el-input v-model="formData.jointTrainingNeeds" type="textarea" :rows="3" placeholder="请输入联合培养需求" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="学校简介" prop="description">
                <el-input v-model="formData.description" type="textarea" :rows="4" placeholder="请输入学校简介" />
              </el-form-item>
            </div>
            

            
            <!-- 联系方式 -->
            <div class="dialog-section">
              <h3 class="section-title">联系方式</h3>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="联系人姓名" prop="contactName">
                    <el-input v-model="formData.contactName" placeholder="请输入联系人姓名" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系人职位" prop="contactPosition">
                    <el-input v-model="formData.contactPosition" placeholder="请输入联系人职位" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系邮箱" prop="contactEmail">
                    <el-input v-model="formData.contactEmail" type="email" placeholder="请输入联系邮箱" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="24">
                  <el-form-item label="联系地址" prop="contactAddress">
                    <el-input v-model="formData.contactAddress" placeholder="请输入联系地址" />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </div>
        </div>
        
        <!-- 企业表单 -->
        <div v-else-if="type === 'company'" class="company-form">
          <div class="dialog-section">
            <h3 class="section-title">基本信息</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="企业名称" prop="name" class="required-field">
                  <el-input v-model="formData.name" placeholder="请输入企业名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="英文名称" prop="english_name">
                  <el-input v-model="formData.english_name" placeholder="请输入英文名称" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="所在城市" prop="city">
                  <el-select v-model="formData.city" placeholder="请选择城市" style="width: 100%">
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
                <el-form-item label="行业类型" prop="industry_type">
                  <el-select v-model="formData.industry_type" placeholder="请选择行业" style="width: 100%">
                    <el-option label="建筑工程" value="CONSTRUCTION" />
                    <el-option label="制造业" value="MANUFACTURING" />
                    <el-option label="矿业能源" value="ENERGY" />
                    <el-option label="科技信息" value="TECHNOLOGY" />
                    <el-option label="金融服务" value="FINANCE" />
                    <el-option label="贸易物流" value="TRANSPORTATION" />
                    <el-option label="教育培训" value="EDUCATION" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="企业性质" prop="company_nature">
                  <el-select v-model="formData.company_nature" placeholder="请选择企业性质" style="width: 100%">
                    <el-option label="央企" value="central-soe" />
                    <el-option label="国企" value="state-owned" />
                    <el-option label="民营上市企业" value="private-listed" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="官方网站" prop="website">
                  <el-input v-model="formData.website" placeholder="https://..." />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="Logo图片" prop="logoUrl">
                  <el-upload
                    class="logo-uploader"
                    action="#"
                    :show-file-list="false"
                    :on-success="handleLogoSuccess"
                    :before-upload="beforeLogoUpload"
                    :http-request="handleCustomUpload"
                    :auto-upload="true"
                    :data="{ directory: 'company-logos' }"
                    accept=".jpg,.jpeg,.png"
                  >
                    <img v-if="formData.logoUrl" :src="normalizeFileUrl(formData.logoUrl)" class="logo" />
                    <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
                  </el-upload>
                  <div class="upload-hint">支持PNG、JPG格式，建议尺寸200x200像素，文件大小不超过2MB</div>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="入盟状态" prop="allianceStatus">
                  <el-select v-model="formData.allianceStatus" placeholder="请选择入盟状态" style="width: 100%">
                    <el-option label="已入盟" value="joined" />
                    <el-option label="未入盟" value="not_joined" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label="详细地址" prop="address">
                  <el-input v-model="formData.address" placeholder="请输入详细地址" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="经营范围" prop="businessScope">
              <el-input v-model="formData.businessScope" type="textarea" :rows="3" placeholder="请输入经营范围" />
            </el-form-item>
            
            <el-form-item label="企业简介" prop="description">
              <el-input v-model="formData.description" type="textarea" :rows="4" placeholder="请输入企业简介" />
            </el-form-item>
          </div>
          
          <!-- 联系方式 -->
          <div class="dialog-section">
            <h3 class="section-title">联系方式</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="联系人姓名" prop="contactName">
                  <el-input v-model="formData.contactName" placeholder="请输入联系人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话" prop="contactPhone">
                  <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="联系人职位" prop="contactPosition">
                  <el-input v-model="formData.contactPosition" placeholder="请输入联系人职位" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系邮箱" prop="contactEmail">
                  <el-input v-model="formData.contactEmail" type="email" placeholder="请输入联系邮箱" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="联系地址" prop="contactAddress">
              <el-input v-model="formData.contactAddress" placeholder="请输入联系地址" />
            </el-form-item>
          </div>
          
          <!-- 招聘信息 -->
          <div class="dialog-section">
            <h3 class="section-title">招聘信息</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="职位名称">
                  <el-input
                    v-model="formData.job_titles"
                    type="textarea"
                    :rows="3"
                    placeholder="每行一个职位，例如：&#10;工程项目经理&#10;安全工程师"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="薪资范围">
                  <el-input
                    v-model="formData.job_salaries"
                    type="textarea"
                    :rows="3"
                    placeholder="与职位一一对应，每行一个，例如：&#10;15,000-25,000 USD/年"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label="职位描述">
                  <el-input
                    v-model="formData.job_descriptions"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入职位描述，详细说明工作内容和职责"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label="任职要求">
                  <el-input
                    v-model="formData.job_requirements"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入任职要求，包括学历、经验、技能等要求"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label="福利待遇">
                  <el-input
                    v-model="formData.job_benefits"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入福利待遇，如五险一金、带薪年假、培训机会等"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="招聘人数">
                  <el-input-number v-model="formData.hiringNum" :min="0" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
          </div>
          
          <!-- 需求信息 -->
          <div class="dialog-section">
            <h3 class="section-title">需求信息</h3>
            <el-form-item label="培训需求">
              <el-input
                v-model="formData.training_needs"
                type="textarea"
                :rows="2"
                placeholder="每行一条，例如：&#10;BIM 建模与协同应用"
              />
            </el-form-item>
            
            <el-form-item label="其他需求">
              <el-input
                v-model="formData.other_needs"
                type="textarea"
                :rows="2"
                placeholder="每行一条"
              />
            </el-form-item>
          </div>
        </div>
      </el-form>
      
      <div class="form-actions">
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
        <el-button @click="handleClose">取消</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick, onUnmounted, toRaw } from 'vue'
import { ElMessage } from 'element-plus'
import { chinaSchoolApi, indonesiaSchoolApi } from '@/api/modules/school'
import { companyApi } from '@/api/modules/company'
import { getProvinceOptions, getCitiesByProvince } from '@/utils/cityData'
import { useAuthStore } from '@/stores/auth'
import request from '@/api/request'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    required: true,
    validator: (value) => ['school', 'company'].includes(value)
  },
  mode: {
    type: String,
    default: 'view',
    validator: (value) => ['view', 'edit'].includes(value)
  },
  data: {
    type: Object,
    default: () => ({})
  },
  userType: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'update:mode', 'saved', 'close'])

// 初始化store
const authStore = useAuthStore()

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const formRef = ref()
const saving = ref(false)
const formData = ref({})

const dialogTitle = computed(() => {
  if (props.mode === 'view') {
    return props.type === 'school' ? '学校详情' : '企业详情'
  } else if (props.mode === 'add') {
    return props.type === 'school' ? '添加学校信息' : '添加企业信息'
  } else {
    return props.type === 'school' ? '编辑学校信息' : '编辑企业信息'
  }
})

const formRules = computed(() => {
  // URL验证规则
  const urlValidator = (rule, value, callback) => {
    if (!value || value.trim() === '') {
      callback() // 允许为空
    } else {
      const urlPattern = /^https?:\/\/.+/
      if (!urlPattern.test(value)) {
        callback(new Error('请输入有效的网址，格式如：http://example.com 或 https://example.com'))
      } else {
        callback()
      }
    }
  }

  if (props.type === 'school') {
    const baseRules = {
      name: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
      contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
      contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
      contactEmail: [{ required: true, message: '请输入联系邮箱', trigger: 'blur' }],
      website: [{ validator: urlValidator, trigger: 'blur' }]
    }
    
    if (props.userType === 'china_university') {
      return {
        ...baseRules,
        city: [{ required: true, message: '请选择所在城市', trigger: 'change' }],
        province: [{ required: true, message: '请选择所在省份', trigger: 'change' }],
        englishName: [{ required: true, message: '请输入英文名称', trigger: 'blur' }],
        level: [{ required: true, message: '请选择办学层次', trigger: 'change' }],
        type: [{ required: true, message: '请选择学校类型', trigger: 'change' }]
      }
    }
    
    // 印尼高校验证规则
    return {
      ...baseRules,
      location: [{ required: true, message: '请选择地理位置', trigger: 'change' }],
      schoolNature: [{ required: true, message: '请选择学校性质', trigger: 'change' }],
      cooperationNeeds: [{ required: true, message: '请选择合作项目', trigger: 'change' }],
      contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
      contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
      contactEmail: [{ required: true, message: '请输入联系邮箱', trigger: 'blur' }]
    }
  } else {
    return {
      name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
      english_name: [{ required: true, message: '请输入英文名称', trigger: 'blur' }],
      city: [{ required: true, message: '请选择所在城市', trigger: 'change' }],
      industry_type: [{ required: true, message: '请选择行业类型', trigger: 'change' }],
      company_nature: [{ required: true, message: '请选择企业性质', trigger: 'change' }],
      contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
      contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
      contactEmail: [{ required: true, message: '请输入联系邮箱', trigger: 'blur' }],
      website: [{ validator: urlValidator, trigger: 'blur' }]
    }
  }
})

// 城市选项相关
const currentCityOptions = ref([])

// 处理省份变化
const handleProvinceChange = (provinceValue) => {
  // 清空城市选择
  formData.value.city = ''
  // 更新城市选项
  currentCityOptions.value = getCitiesByProvince(provinceValue)
}

// 监听数据变化，初始化表单
watch(() => props.data, (newData) => {
  console.log('🔍 SchoolCompanyModal 接收到的数据:', newData)
  console.log('📍 接收到的地址字段:', newData?.address)
  console.log('📍 接收到的联系地址字段:', newData?.contactAddress)
  
  // 调试Proxy对象
  if (newData) {
    console.log('🔧 Proxy对象的所有键:', Object.keys(newData))
    console.log('🔧 直接访问contactAddress:', newData.contactAddress)
    const rawData = toRaw(newData)
    console.log('🔧 toRaw后的数据:', rawData)
    console.log('🔧 toRaw后的contactAddress:', rawData.contactAddress)
  }
  
  if (newData && Object.keys(newData).length > 0) {
    // 使用toRaw获取原始数据
    const rawData = toRaw(newData)
    formData.value = { 
      ...rawData,
      contactAddress: rawData.contactAddress || newData.contactAddress || ''
    }
    console.log('📝 SchoolCompanyModal 表单数据:', formData.value)
    console.log('📍 表单地址字段:', formData.value.address)
    console.log('📍 表单联系地址字段:', formData.value.contactAddress)
    console.log('🔧 强制赋值后的contactAddress:', formData.value.contactAddress)
    
    // 印尼高校字段回填映射，确保编辑态表单能正确显示并以字符串提交
    if (props.userType === 'indonesia_university') {
      formData.value.departments = formData.value.departmentIntroduction || formData.value.departments || ''
      formData.value.majors = formData.value.majorPrograms || formData.value.majors || ''
      formData.value.cooperationMajors = formData.value.cooperationPrograms || formData.value.cooperationMajors || ''
      // 保持 location 与 city 的区分：location 为后端字段，city 为中国高校使用
      formData.value.location = formData.value.location || ''
    }

    // 如果有省份数据，初始化城市选项
    if (formData.value.province) {
      currentCityOptions.value = getCitiesByProvince(formData.value.province)
    }
    // 初始同步学校照片展示列表（延迟到当前调用栈结束，避免函数/变量未初始化）
    setTimeout(() => syncPhotosListFromFormData(), 0)
  } else {
    // 添加模式下初始化空表单
    if (props.type === 'company') {
      formData.value = {
        job_descriptions: '',
        job_requirements: '',
        job_benefits: '',
        hiringNum: 0
      }
    } else {
      formData.value = {}
    }
    // 清空城市选项
    currentCityOptions.value = []
  }
}, { immediate: true, deep: true })

// 监听显示状态变化，确保数据正确初始化
watch(() => props.visible, (newVisible) => {
  if (newVisible && props.data && Object.keys(props.data).length > 0) {
    // 确保城市选项在模态框显示时正确初始化
    if (props.data.province) {
      currentCityOptions.value = getCitiesByProvince(props.data.province)
    }
  }
})

// 获取城市选项
const getCityOptions = () => {
  return [
    { label: '雅加达', value: '雅加达' },
    { label: '万隆', value: '万隆' },
    { label: '泗水', value: '泗水' },
    { label: '棉兰', value: '棉兰' },
    { label: '三马林达', value: '三马林达' },
    { label: '巴厘岛', value: '巴厘岛' },
    { label: '日惹', value: '日惹' },
    { label: '其他', value: '其他' }
  ]
}

// 获取中国城市选项
const getChinaCityOptions = () => {
  return [
    { label: '北京', value: '北京' },
    { label: '上海', value: '上海' },
    { label: '广州', value: '广州' },
    { label: '深圳', value: '深圳' },
    { label: '杭州', value: '杭州' },
    { label: '南京', value: '南京' },
    { label: '武汉', value: '武汉' },
    { label: '成都', value: '成都' },
    { label: '西安', value: '西安' },
    { label: '天津', value: '天津' },
    { label: '重庆', value: '重庆' },
    { label: '苏州', value: '苏州' },
    { label: '青岛', value: '青岛' },
    { label: '大连', value: '大连' },
    { label: '厦门', value: '厦门' },
    { label: '其他', value: '其他' }
  ]
}

// 工具函数

const getSchoolTypeText = (type) => {
  const map = {
    'COMPREHENSIVE': '综合类',
    'SCIENCE_ENGINEERING': '理工类',
    'LIBERAL_ARTS': '文科类',
    'NORMAL': '师范类',
    'MEDICAL': '医学类',
    'AGRICULTURAL': '农业类',
    'FINANCIAL': '财经类',
    'ARTS': '艺术类',
    'SPORTS': '体育类',
    'LANGUAGE': '语言类',
    'POLITICAL_LAW': '政法类',
    'ETHNIC': '民族类',
    'MILITARY': '军事类'
  }
  return map[type] || type
}

const getEducationLevelText = (level) => {
  const map = {
    'UNDERGRADUATE': '本科',
    'GRADUATE': '研究生',
    'DOCTORAL': '博士',
    'VOCATIONAL': '职业教育'
  }
  return map[level] || level
}

const getCompanyNatureText = (nature) => {
  const map = {
    'central-soe': '央企',
    'state-owned': '国企',
    'private-listed': '民营上市企业',
    'other': '其他',
    // 兼容旧的格式
    'central_enterprise': '央企',
    'state_owned': '国企',
    'private_listed': '民营上市企业',
    'CENTRAL_SOE': '央企',
    'STATE_OWNED': '国企',
    'PRIVATE_LISTED': '民营上市企业',
    'OTHER': '其他'
  }
  return map[nature] || nature
}

const getIndustryText = (industry) => {
  const map = {
    'CONSTRUCTION': '建筑工程',
    'MANUFACTURING': '制造业',
    'ENERGY': '矿业能源',
    'TECHNOLOGY': '科技信息',
    'FINANCE': '金融服务',
    'TRANSPORTATION': '贸易物流',
    'EDUCATION': '教育培训'
  }
  return map[industry] || industry
}

const getIndustryTagType = (industry) => {
  const map = {
    'CONSTRUCTION': 'warning',
    'MANUFACTURING': 'success',
    'ENERGY': 'danger',
    'TECHNOLOGY': 'primary',
    'FINANCE': 'info',
    'TRANSPORTATION': '',
    'EDUCATION': 'success'
  }
  return map[industry] || ''
}

const getAllianceStatusText = (status) => {
  const map = {
    'JOINED': '已入盟',
    'NOT_JOINED': '未入盟',
    'APPLYING': '申请中',
    'not_joined': '未入盟',
    'joined': '已入盟',
    'applying': '申请中'
  }
  return map[status] || status
}

const getAllianceStatusType = (status) => {
  const map = {
    'JOINED': 'success',
    'NOT_JOINED': 'info',
    'APPLYING': 'warning',
    'not_joined': 'info',
    'joined': 'success',
    'applying': 'warning'
  }
  return map[status] || ''
}

// 印尼高校相关映射方法
const getLocationText = (location) => {
  const map = {
    'java': '爪哇岛',
    'sumatra': '苏门答腊岛',
    'kalimantan': '加里曼丹岛',
    'sulawesi': '苏拉威西岛',
    'papua': '巴布亚岛',
    'bali': '巴厘岛',
    'other': '其他'
  }
  return map[location] || location
}

const getSchoolNatureText = (nature) => {
  const map = {
    'national_undergraduate': '国立本科',
    'private_undergraduate': '私立本科',
    'national_polytechnic': '国立理工',
    'private_polytechnic': '私立理工'
  }
  return map[nature] || nature
}

const getCooperationNeedsText = (needs) => {
  const map = {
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

// 切换到编辑模式
const switchToEdit = () => {
  emit('update:mode', 'edit')
}

/**
 * 将对象中的空字符串标准化为 null，避免后端校验或NPE导致 500。
 * 仅处理一层属性，保持结构不变。
 * @param {Record<string, any>} obj 待处理对象
 * @returns {Record<string, any>} 新对象，空字符串已转换为 null
 */
const sanitizeForBackend = (obj) => {
  const cloned = { ...obj }
  Object.keys(cloned).forEach((k) => {
    const v = cloned[k]
    if (typeof v === 'string' && v.trim() === '') {
      cloned[k] = null
    }
  })
  return cloned
}

/**
 * 将文件URL标准化为相对路径：
 * - 若以 /api/files/ 前缀，去掉前缀返回相对路径
 * - 若为 http(s) 绝对URL，原样返回（可能是外部资源）
 * - 其他情况直接返回原值
 * @param {string} url 文件URL或相对路径
 * @returns {string} 相对路径或原始URL
 */
const toRelativeFilePath = (url) => {
  if (!url) return ''
  const s = String(url).trim()
  if (s.startsWith('/api/files/')) return s.replace('/api/files/', '')
  return s
}

/**
 * 将照片列表标准化为仅包含相对路径或保留外部绝对URL。
 * @param {string[]} list 照片URL列表
 * @returns {string[]} 处理后的列表
 */
const toRelativePhotoList = (list) => {
  if (!Array.isArray(list)) return []
  return list.map((u) => {
    const s = String(u || '').trim()
    if (!s) return ''
    if (s.startsWith('http://') || s.startsWith('https://')) return s
    if (s.startsWith('/api/files/')) return s.replace('/api/files/', '')
    return s
  }).filter(Boolean)
}

/**
 * 规范化网站地址，去除包裹的引号/反引号并自动补全协议。
 * - 输入为空或仅空白时返回 null（让后端通过校验）
 * - 去除两端的 ' " ` 与空白字符
 * - 若以 http(s) 开头则原样返回
 * - 若缺少协议但形似域名，则自动加上 http:// 前缀
 * @param {string | null | undefined} raw 原始网站地址
 * @returns {string | null} 规范化后的网站地址（或 null）
 */
const normalizeWebsiteForBackend = (raw) => {
  if (!raw) return null
  let s = String(raw).trim()
  // 去除包裹的引号与反引号
  s = s.replace(/^['"`]+|['"`]+$/g, '').trim()
  if (!s) return null
  // 已包含协议
  if (s.startsWith('http://') || s.startsWith('https://')) return s
  // 形似域名或路径，自动补全 http://
  const domainLike = /^[A-Za-z0-9.-]+\.[A-Za-z]{2,}([/:].*)?$/.test(s)
  return domainLike ? `http://${s}` : null
}

/**
 * 保存表单数据到后端（学校或企业）。
 * - 中国高校：按后端 ChinaSchoolData 字段构造 schoolData 并调用 chinaSchoolApi。
 * - 印尼高校：按后端 IndonesiaSchoolData 字段构造 schoolData 并调用 indonesiaSchoolApi。
 * - 企业：按后端字段统一映射构造 companyData 并调用 companyApi。
 * @returns {Promise<void>} 无返回值；成功后会触发 saved 事件并关闭弹窗。
 */
// 保存数据
const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    // 清理website字段 - 如果为空字符串则设为null
    if (formData.value.website && formData.value.website.trim() === '') {
      formData.value.website = null
    }
    
    let response
    if (props.type === 'school') {
      if (props.userType === 'china_university') {
        // 中国高校数据字段映射（统一使用后端实体类字段名）
        const schoolData = {
          id: formData.value.id,
          name: formData.value.name,
          englishName: formData.value.englishName || formData.value.english_name,
          level: formData.value.level,
          type: formData.value.type,
          description: formData.value.description,
          logoUrl: toRelativeFilePath(formData.value.logoUrl || formData.value.logo_url),
          website: normalizeWebsiteForBackend(formData.value.website),
          province: formData.value.province,
          city: formData.value.city,
          address: formData.value.address,
          contactName: formData.value.contactName,
          contactPosition: formData.value.contactPosition,
          contactPhone: formData.value.contactPhone,
          contactEmail: formData.value.contactEmail,
          contactAddress: formData.value.contactAddress,
          allianceStatus: formData.value.allianceStatus,
          cooperationProjects: formData.value.cooperationProjects,
          jointTrainingNeeds: formData.value.jointTrainingNeeds,
          overseasNeeds: formData.value.overseasNeeds,
          ownerUserId: formData.value.ownerUserId
        }
        if (formData.value.id) {
          console.log('更新中国高校，发送的数据:', schoolData)
          response = await chinaSchoolApi.updateSchool(formData.value.id, sanitizeForBackend(schoolData))
        } else {
          // 判断是否是前台用户，如果是则使用前台专用接口
          const userType = authStore.user?.userType
          console.log('Debug: authStore.user:', authStore.user)
          console.log('Debug: userType:', userType)
          console.log('Debug: props.userType:', props.userType)
          if (userType === 'china_university' && props.userType === 'china_university') {
            console.log('使用前台专用接口 createSchoolForFrontend')
            console.log('发送的数据:', schoolData)
            response = await chinaSchoolApi.createSchoolForFrontend(sanitizeForBackend(schoolData))
          } else {
            console.log('使用管理员接口 createSchool')
            console.log('发送的数据:', schoolData)
            response = await chinaSchoolApi.createSchool(sanitizeForBackend(schoolData))
          }
        }
      } else {
        // 印尼高校数据字段映射（统一使用后端实体类字段名）
        const schoolData = {
          id: formData.value.id,
          name: formData.value.name,
          englishName: formData.value.englishName,
          description: formData.value.description,
          logoUrl: toRelativeFilePath(formData.value.logoUrl || formData.value.logo_url),
          photos: toRelativePhotoList(formData.value.schoolPhotos),
          website: normalizeWebsiteForBackend(formData.value.website),
          schoolNature: formData.value.schoolNature,
          cooperationNeeds: formData.value.cooperationNeeds,
          cooperationNeedsDetail: formData.value.cooperationNeedsDetail,
          location: formData.value.location,
          departmentIntroduction: formData.value.departments,
          majorPrograms: formData.value.majors,
          cooperationPrograms: formData.value.cooperationMajors,
          address: formData.value.address,
          contactName: formData.value.contactName,
          contactPosition: formData.value.contactPosition,
          contactPhone: formData.value.contactPhone,
          contactEmail: formData.value.contactEmail,
          contactAddress: formData.value.contactAddress,
          allianceStatus: formData.value.allianceStatus,
          ownerUserId: formData.value.ownerUserId
        }
        if (formData.value.id) {
          console.log('更新印尼高校，发送的数据:', schoolData)
          response = await indonesiaSchoolApi.updateSchool(formData.value.id, sanitizeForBackend(schoolData))
        } else {
          console.log('创建印尼高校，发送的数据:', schoolData)
          response = await indonesiaSchoolApi.createSchool(sanitizeForBackend(schoolData))
        }
      }
    } else {
      // 企业数据字段映射处理 - 统一使用后端实体类字段名
      const companyData = {
        id: formData.value.id,
        name: formData.value.name,
        englishName: formData.value.english_name || formData.value.englishName,
        description: formData.value.description,
        logoUrl: toRelativeFilePath(formData.value.logo_url || formData.value.logoUrl),
        website: normalizeWebsiteForBackend(formData.value.website),
        companyNature: formData.value.company_nature || formData.value.companyNature,
        industryType: formData.value.industry_type || formData.value.industryType,
        city: formData.value.city,
        address: formData.value.address,
        businessScope: formData.value.businessScope,
        contactName: formData.value.contactName || formData.value.contact_name,
        contactPhone: formData.value.contact_phone || formData.value.contactPhone,
        contactEmail: formData.value.contact_email || formData.value.contactEmail,
        contactPosition: formData.value.contact_position || formData.value.contactPosition,
        contactAddress: formData.value.contact_address || formData.value.contactAddress,
        jobTitles: formData.value.job_titles || formData.value.jobTitles,
        jobSalaries: formData.value.job_salaries || formData.value.jobSalaries,
        // 新增招聘相关字段映射
        jobDescriptions: formData.value.job_descriptions || formData.value.jobDescriptions,
        jobRequirements: formData.value.job_requirements || formData.value.jobRequirements,
        jobBenefits: formData.value.job_benefits || formData.value.jobBenefits,
        hiringNum: formData.value.hiringNum || formData.value.hiring_num,
        trainingNeeds: formData.value.training_needs || formData.value.trainingNeeds,
        otherNeeds: formData.value.other_needs || formData.value.otherNeeds,
        allianceStatus: formData.value.alliance_status || formData.value.allianceStatus,
        ownerUserId: formData.value.ownerUserId
      }
      
      if (formData.value.id) {
        response = await companyApi.updateCompany(formData.value.id, sanitizeForBackend(companyData))
      } else {
        // 判断是否是前台中资企业用户，如果是则使用前台专用接口
        const userType = authStore.user?.userType
        console.log('Debug: authStore.user:', authStore.user)
        console.log('Debug: userType:', userType)
        
        if (userType === 'china_company') {
          console.log('使用前台专用接口 createCompanyForFrontend')
          console.log('发送的数据:', companyData)
          response = await companyApi.createCompanyForFrontend(sanitizeForBackend(companyData))
        } else {
          console.log('使用管理员接口 createCompany')
          console.log('发送的数据:', companyData)
          response = await companyApi.createCompany(sanitizeForBackend(companyData))
        }
      }
    }
    
    ElMessage.success('保存成功')
    emit('saved', response?.data || response)
    handleClose()
  } catch (error) {
    // 优先打印后端返回体，便于快速定位 500 具体原因
    const errData = (error && error.response && error.response.data) ? error.response.data : null
    console.error('保存失败:', errData || error)
    const backendMsg = errData && (errData.message || errData.error)
      ? (errData.message || errData.error)
      : (error && error.message ? error.message : '')
    ElMessage.error(backendMsg ? `保存失败：${backendMsg}` : '保存失败，请重试')
  } finally {
    saving.value = false
  }
}

/**
 * 规范化文件URL：将相对路径转换为 /api/files/<path>；保持 http(s) 与 blob 原样。
 * @param {string} raw 原始路径或URL
 * @returns {string} 可用于 img/src 的可访问URL
 */
const normalizeFileUrl = (raw) => {
  if (!raw) return ''
  const s = String(raw).trim()
  if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('/api/files/')) return s
  if (s.startsWith('blob:')) return s
  return `/api/files/${s}`
}

// 学校照片文件列表（用于 ElUpload 展示）
const photosList = ref([])

/**
 * 从表单的 schoolPhotos（相对路径或绝对URL）同步生成展示用 photosList。
 * @returns {void}
 */
const syncPhotosListFromFormData = () => {
  const arr = Array.isArray(formData.value.schoolPhotos) ? formData.value.schoolPhotos : []
  photosList.value = arr.filter(Boolean).map((p, idx) => ({
    uid: `${Date.now()}_${idx}`,
    name: `photo_${idx + 1}`,
    status: 'done',
    url: normalizeFileUrl(p)
  }))
}

watch(() => formData.value.schoolPhotos, () => {
  syncPhotosListFromFormData()
}, { deep: true })

/**
 * 预览图片：在新窗口打开上传文件的预览地址。
 * @param {{ url?: string }} file 上传文件对象，需包含 url 字段
 * @returns {void}
 */
const handlePictureCardPreview = (file) => {
  const url = file?.url || ''
  if (url) window.open(url, '_blank')
}

/**
 * 移除图片时同步更新 photosList 与表单的 schoolPhotos（仅保存相对路径或绝对URL）。
 * @param {any} file 被移除的文件对象
 * @param {Array<any>} fileList 当前剩余文件列表
 * @returns {void}
 */
const handleRemove = (file, fileList) => {
  photosList.value = fileList || []
  // 将展示URL还原为相对路径或保留绝对URL
  formData.value.schoolPhotos = photosList.value.map(f => {
    const u = f.url || ''
    const s = String(u).trim()
    if (!s) return ''
    if (s.startsWith('http://') || s.startsWith('https://')) return s
    if (s.startsWith('/api/files/')) return s.replace('/api/files/', '')
    return s
  }).filter(Boolean)
}

// 图片上传相关方法
/**
 * Logo上传成功回调：解析服务端返回，优先保存相对路径（用于持久化），预览走 normalize。
 * @param {any} response 服务端返回对象或字符串（相对路径）
 * @param {File} file 上传文件对象
 * @returns {void}
 */
const handleLogoSuccess = (response, file) => {
  // 解析服务端返回，优先使用相对路径
  let relativePath = ''
  if (response) {
    if (typeof response === 'string') {
      relativePath = response
    } else if (typeof response === 'object') {
      const dataObj = response.data || response
      relativePath = dataObj.fileUrl || dataObj.filePath || ''
    }
  }
  if (relativePath) {
    // 存储相对路径，预览由模板 normalizeFileUrl 处理
    formData.value.logoUrl = relativePath
  } else {
    // 未获取到服务端返回路径：静默处理，不弹出提示，避免打扰用户提交流程
    // 可选调试：console.debug('[handleLogoSuccess] 未获取到服务端返回路径，已跳过存储', response)
  }
}

/**
 * 学校照片上传成功：解析返回并同步 photosList（用于预览）与 formData.schoolPhotos（仅保存相对路径）。
 * @param {any} response 服务端返回对象或字符串（相对路径）
 * @param {File} file 上传文件对象
 * @returns {void}
 */
const handlePhotoSuccess = (response, file) => {
  let relativePath = ''
  if (response) {
    if (typeof response === 'string') {
      relativePath = response
    } else if (typeof response === 'object') {
      const dataObj = response.data || response
      relativePath = dataObj.fileUrl || dataObj.filePath || ''
    }
  }
  const displayUrl = relativePath ? normalizeFileUrl(relativePath) : ''

  if (!Array.isArray(formData.value.schoolPhotos)) {
    formData.value.schoolPhotos = []
  }
  if (relativePath) {
    formData.value.schoolPhotos.push(relativePath)
  }

  // 同步到展示列表
  if (file) {
    const idx = photosList.value.findIndex(item => item.uid === file.uid)
    if (idx !== -1) {
      photosList.value[idx].url = displayUrl
    } else {
      photosList.value.push({ uid: file.uid || `${Date.now()}`, name: file.name || 'photo', status: 'done', url: displayUrl })
    }
  } else {
    syncPhotosListFromFormData()
  }
}

const beforeLogoUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('上传头像图片只能是 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传头像图片大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

const beforePhotoUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isJPG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
  }
  if (!isLt5M) {
    ElMessage.error('上传图片大小不能超过 5MB!')
  }
  return isJPG && isLt5M
}

/**
 * 自定义上传请求：通过 request.upload 调用后端 /files/upload 接口。
 * 将返回结果标准化为 { data: { fileUrl, filePath } }，供 on-success 回调解析。
 * @param {{ file: File, data?: { directory?: string }, onSuccess: Function, onError: Function }} options 上传选项
 * @returns {Promise<void>} 异步无返回，成功后调用 onSuccess
 */
const handleCustomUpload = async (options) => {
  const { file, data, onSuccess, onError } = options
  try {
    const directory = data?.directory || 'common'
    const result = await request.upload('/files/upload', file, { directory })
    // 统一封装成 { data: { fileUrl, filePath } } 结构，便于 handle*Success 解析
    const respObj = { data: {} }
    if (typeof result === 'string') {
      respObj.data.fileUrl = result
    } else if (result && typeof result === 'object') {
      respObj.data.fileUrl = result.fileUrl || result.data?.fileUrl || ''
      respObj.data.filePath = result.filePath || result.data?.filePath || ''
    }
    onSuccess && onSuccess(respObj, file)
  } catch (e) {
    console.error('文件上传失败:', e)
    ElMessage.error('文件上传失败，请重试')
    onError && onError(e)
  }
}

/**
 * 关闭弹窗并清理 blob URL，发出 close 事件。
 * @returns {void}
 */
const handleClose = () => {
  // 清理blob URL
  if (formData.value.logoUrl && formData.value.logoUrl.startsWith('blob:')) {
    URL.revokeObjectURL(formData.value.logoUrl)
  }
  if (formData.value.schoolPhotos && Array.isArray(formData.value.schoolPhotos)) {
    formData.value.schoolPhotos.forEach(url => {
      if (url && url.startsWith('blob:')) {
        URL.revokeObjectURL(url)
      }
    })
  }
  
  visible.value = false
  emit('close')
}

// 组件卸载时清理所有blob URL
onUnmounted(() => {
  if (formData.value.logoUrl && formData.value.logoUrl.startsWith('blob:')) {
    URL.revokeObjectURL(formData.value.logoUrl)
  }
  if (formData.value.schoolPhotos && Array.isArray(formData.value.schoolPhotos)) {
    formData.value.schoolPhotos.forEach(url => {
      if (url && url.startsWith('blob:')) {
        URL.revokeObjectURL(url)
      }
    })
  }
})
</script>

<style scoped>
.school-company-dialog {
  .dialog-section {
    margin-bottom: 20px;
  }
  
  .section-title {
    margin: 0 0 15px 0;
    padding-bottom: 8px;
    border-bottom: 1px solid #e4e7ed;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
  
  .required-field :deep(.el-form-item__label::before) {
    content: '*';
    color: #f56c6c;
    margin-right: 4px;
  }
  
  .detail-actions,
  .form-actions {
    margin-top: 20px;
    text-align: right;
    padding-top: 20px;
    border-top: 1px solid #e4e7ed;
  }
  
  .detail-actions .el-button,
  .form-actions .el-button {
    margin-left: 10px;
  }
  
  :deep(.el-descriptions__label) {
    font-weight: 600;
  }
  
  :deep(.el-divider__text) {
    font-weight: 600;
    color: #303133;
  }
  
  .logo-upload-area {
    .upload-placeholder {
      width: 100px;
      height: 100px;
      border: 2px dashed #d9d9d9;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: border-color 0.3s;
      
      &:hover {
        border-color: #409eff;
      }
      
      .el-icon {
        font-size: 28px;
        color: #8c939d;
      }
    }
  }
  
  .logo-uploader {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: 0.2s;
    
    &:hover {
      border-color: #409eff;
    }
  }
  
  .logo-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 148px;
    height: 148px;
    text-align: center;
    line-height: 148px;
  }
  
  .logo {
    width: 148px;
    height: 148px;
    display: block;
  }
}
</style>