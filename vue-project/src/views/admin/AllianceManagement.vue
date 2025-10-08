<template>
  <div class="alliance-management">
    <!-- 页面标题 -->
    <el-card class="page-header-card" shadow="never">
      <div class="page-header">
        <h1 class="page-title">产教联盟管理</h1>
        <div class="header-actions">
          <el-button type="primary" @click="showAllianceModal = true" :icon="Edit">
            编辑联盟信息
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 导航菜单 -->
    <div class="alliance-nav">
      <el-menu mode="horizontal" :default-active="activeSection" @select="handleSectionChange">
        <el-menu-item index="alliance-info">联盟信息</el-menu-item>
        <el-menu-item index="member-management">成员管理</el-menu-item>
        <el-menu-item index="cooperation-projects">合作项目</el-menu-item>
      </el-menu>
    </div>

    <!-- 联盟基本信息 -->
    <div class="card" id="alliance-info">
      <div class="card-header">
        <h3 class="section-title">联盟基本信息</h3>
      </div>
      <div class="card-content">
        <div v-if="allianceLoading" class="loading-container">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>正在加载联盟信息...</span>
        </div>
        <div v-else class="alliance-info">
          <div class="info-row">
            <div class="info-item">
              <label>联盟名称：</label>
              <span>{{ allianceInfo.name }}</span>
            </div>
            <div class="info-item">
              <label>英文名称：</label>
              <span>{{ allianceInfo.englishName }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <label>联盟描述：</label>
              <span>{{ allianceInfo.description }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <label>联盟使命：</label>
              <span>{{ allianceInfo.mission }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <label>联盟愿景：</label>
              <span>{{ allianceInfo.vision }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <label>联系地址：</label>
              <span>{{ allianceInfo.address }}</span>
            </div>
            <div class="info-item">
              <label>联系电话：</label>
              <span>{{ allianceInfo.phone }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <label>联系邮箱：</label>
              <span>{{ allianceInfo.email }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 联盟成员管理 -->
    <div class="card" id="member-management">
      <div class="card-header">
        <h3 class="section-title">联盟成员管理</h3>
        <div class="header-actions">
          <el-button type="success" @click="showAddMemberModal = true" :icon="UserFilled">
            添加成员
          </el-button>
          <el-button type="success" @click="exportMembers" :icon="Download">
            导出数据
          </el-button>
          <el-button type="info" @click="triggerFileInput" :icon="Upload">
            导入数据
          </el-button>
          <!-- 隐藏的文件输入元素 -->
          <input 
            ref="fileInput" 
            type="file" 
            accept=".xlsx,.xls" 
            style="display: none" 
            @change="handleFileSelect"
          />
          <el-button type="primary" @click="downloadMemberTemplate" :icon="Download" :loading="templateDownloading">
            下载模板
          </el-button>
          <el-select 
            v-model="memberCountryFilter" 
            placeholder="全部类型" 
            @change="handleMemberFilter"
            style="width: 150px; margin-left: 10px;"
          >
            <el-option label="全部类型" value="" />
            <el-option label="中国高校" value="china_university" />
            <el-option label="印尼高校" value="indonesia_university" />
            <el-option label="中资企业" value="china_company" />
          </el-select>
        </div>
      </div>
      <div class="card-content">
        <div v-if="membersLoading" class="loading-container">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>正在加载成员数据...</span>
        </div>
        <div v-else>
          <div class="stats-cards">
            <div class="card">
              <div class="card-title">中国高校</div>
              <p class="card-value">{{ stats.chinaUniversities }}</p>
            </div>
            <div class="card">
              <div class="card-title">印尼高校</div>
              <p class="card-value">{{ stats.indonesiaUniversities }}</p>
            </div>
            <div class="card">
              <div class="card-title">中资企业</div>
              <p class="card-value">{{ stats.companies }}</p>
            </div>
          </div>
          <el-table :data="paginatedMembers" style="width: 100%" stripe>
            <el-table-column prop="name" label="名称" min-width="200" />
            <el-table-column label="机构类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getMemberTagType(row.type)">
                  {{ getMemberTypeText(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="joinDate" label="加入时间" width="120">
              <template #default="{ row }">
                {{ formatDate(row.joinDate) }}
              </template>
            </el-table-column>
            <el-table-column label="当前状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'info'">
                  {{ getStatusText(row.status || 'active') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="viewMember(row)">查看</el-button>
                <el-button size="small" type="warning" @click="editMember(row)">编辑</el-button>
                <el-button 
                  size="small" 
                  :type="row.status === 'active' ? 'danger' : 'success'"
                  @click="toggleMemberStatus(row.id, row.status === 'active' ? 'inactive' : 'active')"
                >
                  {{ row.status === 'active' ? '停用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="filteredMembers.length"
              layout="total, prev, pager, next, jumper"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 合作项目管理 -->
    <div class="card" id="cooperation-projects">
      <div class="card-header">
        <h3 class="section-title">合作项目管理</h3>
        <div class="header-actions">
          <el-button plain @click="showAddProjectModal = true" :icon="FolderAdd">
            添加项目
          </el-button>
          <el-select 
            v-model="projectTypeFilter" 
            placeholder="全部类型" 
            @change="handleProjectFilter"
            style="width: 150px; margin-left: 10px;"
          >
            <el-option label="全部类型" value="" />
            <el-option label="培训项目" value="training" />
            <el-option label="研究项目" value="research" />
            <el-option label="实习项目" value="internship" />
            <el-option label="交流项目" value="exchange" />
          </el-select>
        </div>
      </div>
      <div class="card-content">
        <div v-if="projectsLoading" class="loading-container">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <span class="loading-text">正在加载项目数据...</span>
        </div>
        <div v-else>
          <el-table :data="paginatedProjects" style="width: 100%" stripe>
            <el-table-column prop="projectName" label="项目名称" min-width="200">
              <template #default="{ row }">
                {{ row.projectName || row.name }}
              </template>
            </el-table-column>
            <el-table-column label="项目类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getProjectTagType(row.projectType || row.type)">
                  {{ getProjectTypeText(row.projectType || row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="项目周期" min-width="200">
              <template #default="{ row }">
                <span v-if="row.startDate && row.endDate">
                  {{ formatDate(row.startDate) }} ~ {{ formatDate(row.endDate) }}
                </span>
                <span v-else-if="row.startDate">
                  {{ formatDate(row.startDate) }} ~ 进行中
                </span>
                <span v-else>
                  未设定
                </span>
              </template>
            </el-table-column>
            <el-table-column label="项目状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getProjectStatusTagType(row.projectStatus || row.status || 'planning')">
                  {{ getProjectStatusText(row.projectStatus || row.status || 'planning') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="viewProject(row)">查看</el-button>
                <el-button size="small" type="warning" @click="editProject(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteProject(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="projectCurrentPage"
              :page-size="projectPageSize"
              :total="filteredProjects.length"
              layout="total, prev, pager, next, jumper"
              @current-change="handleProjectPageChange"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- Element Plus 对话框 - 联盟信息编辑 -->
    <el-dialog
      v-model="showAllianceModal"
      title="编辑联盟信息"
      width="700px"
      :before-close="closeAllianceModal"
    >
      <el-form
        ref="allianceFormRef"
        :model="editingAlliance"
        :rules="allianceRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联盟名称" prop="name">
              <el-input v-model="editingAlliance.name" placeholder="请输入联盟名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名称" prop="englishName">
              <el-input v-model="editingAlliance.englishName" placeholder="请输入英文名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联盟描述" prop="description">
          <el-input
            v-model="editingAlliance.description"
            type="textarea"
            :rows="3"
            placeholder="请输入联盟描述"
          />
        </el-form-item>

        <el-form-item label="联盟使命" prop="mission">
          <el-input
            v-model="editingAlliance.mission"
            type="textarea"
            :rows="3"
            placeholder="请输入联盟使命"
          />
        </el-form-item>

        <el-form-item label="联盟愿景" prop="vision">
          <el-input
            v-model="editingAlliance.vision"
            type="textarea"
            :rows="3"
            placeholder="请输入联盟愿景"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系地址" prop="address">
              <el-input v-model="editingAlliance.address" placeholder="请输入联系地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="editingAlliance.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联系邮箱" prop="email">
          <el-input v-model="editingAlliance.email" type="email" placeholder="请输入联系邮箱" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeAllianceModal">取消</el-button>
          <el-button type="primary" @click="saveAllianceInfo">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 添加成员 -->
    <el-dialog
      v-model="showAddMemberModal"
      title="添加联盟成员"
      width="600px"
      :before-close="closeAddMemberModal"
    >
      <el-form
        ref="memberFormRef"
        :model="newMember"
        :rules="memberRules"
        label-width="120px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="newMember.name" placeholder="请输入成员名称" />
        </el-form-item>

        <el-form-item label="机构类型" prop="type">
          <el-select v-model="newMember.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="中国高校" value="china_university" />
            <el-option label="印尼高校" value="indonesia_university" />
            <el-option label="中资企业" value="china_company" />
          </el-select>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="newMember.description"
            type="textarea"
            :rows="3"
            placeholder="请输入成员描述"
          />
        </el-form-item>

        <el-form-item label="Logo URL" prop="logoUrl">
          <el-input v-model="newMember.logoUrl" placeholder="请输入Logo链接" />
        </el-form-item>

        <el-form-item label="网站" prop="website">
          <el-input v-model="newMember.website" placeholder="请输入网站地址" />
        </el-form-item>



        <el-form-item label="加入时间" prop="joinDate">
          <el-date-picker
            v-model="newMember.joinDate"
            type="date"
            placeholder="选择加入时间"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="当前状态" prop="status">
          <el-select v-model="newMember.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="活跃" value="active" />
            <el-option label="暂停" value="inactive" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeAddMemberModal">取消</el-button>
          <el-button type="primary" @click="addMember">添加</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 添加项目 -->
    <el-dialog
      v-model="showAddProjectModal"
      title="添加合作项目"
      width="600px"
      :before-close="closeAddProjectModal"
    >
      <el-form
        ref="projectFormRef"
        :model="newProject"
        :rules="projectRules"
        label-width="120px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="newProject.projectName" placeholder="请输入项目名称" />
        </el-form-item>

        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="newProject.description"
            type="textarea"
            :rows="3"
            placeholder="请输入项目描述"
          />
        </el-form-item>

        <el-form-item label="项目类型" prop="projectType">
          <el-select v-model="newProject.projectType" placeholder="请选择类型" style="width: 100%">
            <el-option label="科研合作" value="research" />
            <el-option label="教育交流" value="education" />
            <el-option label="培训项目" value="training" />
            <el-option label="会议活动" value="conference" />
          </el-select>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="newProject.startDate"
                type="date"
                placeholder="选择开始日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="newProject.endDate"
                type="date"
                placeholder="选择结束日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="项目状态" prop="projectStatus">
          <el-select v-model="newProject.projectStatus" placeholder="请选择状态" style="width: 100%">
            <el-option label="规划中" value="planning" />
            <el-option label="进行中" value="active" />
            <el-option label="已完成" value="completed" />
            <el-option label="已暂停" value="paused" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目编号" prop="projectCode">
              <el-input v-model="newProject.projectCode" placeholder="请输入项目编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目优先级" prop="priority">
              <el-select v-model="newProject.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="高优先级" value="high" />
                <el-option label="中优先级" value="medium" />
                <el-option label="低优先级" value="low" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目预算" prop="budget">
              <el-input v-model="newProject.budget" placeholder="请输入预算金额" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际花费" prop="actualCost">
              <el-input v-model="newProject.actualCost" placeholder="请输入实际花费" type="number" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="牵头单位" prop="leadOrganization">
              <el-input v-model="newProject.leadOrganization" placeholder="请输入牵头单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目进度" prop="progress">
              <el-input v-model="newProject.progress" placeholder="请输入进度百分比" type="number" min="0" max="100" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="参与单位" prop="participatingOrganizations">
          <el-input
            v-model="newProject.participatingOrganizations"
            type="textarea"
            :rows="2"
            placeholder="请输入参与单位，多个单位用逗号分隔"
          />
        </el-form-item>

        <el-form-item label="项目目标" prop="objectives">
          <el-input
            v-model="newProject.objectives"
            type="textarea"
            :rows="3"
            placeholder="请输入项目目标"
          />
        </el-form-item>

        <el-form-item label="项目成果" prop="achievements">
          <el-input
            v-model="newProject.achievements"
            type="textarea"
            :rows="3"
            placeholder="请输入项目成果"
          />
        </el-form-item>

        <el-divider content-position="left">联系人信息</el-divider>

        <el-form-item label="项目负责人" prop="contactName">
          <el-input v-model="newProject.contactName" placeholder="请输入负责人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="newProject.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="newProject.contactEmail" placeholder="请输入联系邮箱" type="email" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeAddProjectModal">取消</el-button>
          <el-button type="primary" @click="addProject">添加</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 查看成员详情 -->
    <el-dialog
      v-model="showViewMemberModal"
      title="成员详情"
      width="600px"
    >
      <div v-if="currentMember" class="member-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="名称">{{ currentMember.name }}</el-descriptions-item>
          <el-descriptions-item label="机构类型">{{ getMemberTypeText(currentMember.type) }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ currentMember.description || '暂无描述' }}</el-descriptions-item>
          <el-descriptions-item label="Logo URL">
            <el-link v-if="currentMember.logoUrl" :href="currentMember.logoUrl" target="_blank">{{ currentMember.logoUrl }}</el-link>
            <span v-else>暂无Logo</span>
          </el-descriptions-item>
          <el-descriptions-item label="网站">
            <el-link v-if="currentMember.website" :href="currentMember.website" target="_blank">{{ currentMember.website }}</el-link>
            <span v-else>暂无网站</span>
          </el-descriptions-item>
          <el-descriptions-item label="加入时间">{{ formatDate(currentMember.joinDate) }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="currentMember.status === 'active' ? 'success' : 'danger'">
              {{ getStatusText(currentMember.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showViewMemberModal = false">关闭</el-button>
          <el-button type="primary" @click="handleEditMember">编辑</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 编辑成员 -->
    <el-dialog
      v-model="showEditMemberModal"
      title="编辑成员信息"
      width="600px"
    >
      <el-form
        ref="editMemberFormRef"
        :model="editingMember"
        :rules="memberRules"
        label-width="120px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="editingMember.name" placeholder="请输入成员名称" />
        </el-form-item>

        <el-form-item label="机构类型" prop="type">
          <el-select v-model="editingMember.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="中国高校" value="china_university" />
            <el-option label="印尼高校" value="indonesia_university" />
            <el-option label="中资企业" value="china_company" />
          </el-select>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="editingMember.description"
            type="textarea"
            :rows="3"
            placeholder="请输入成员描述"
          />
        </el-form-item>

        <el-form-item label="Logo URL" prop="logoUrl">
          <el-input v-model="editingMember.logoUrl" placeholder="请输入Logo链接" />
        </el-form-item>

        <el-form-item label="网站" prop="website">
          <el-input v-model="editingMember.website" placeholder="请输入网站地址" />
        </el-form-item>



        <el-form-item label="加入时间" prop="joinDate">
          <el-date-picker
            v-model="editingMember.joinDate"
            type="date"
            placeholder="选择加入时间"
            style="width: 100%"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="当前状态">
          <el-switch
            v-model="editingMember.status"
            :active-value="'active'"
            :inactive-value="'inactive'"
            active-text="活跃"
            inactive-text="暂停"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showEditMemberModal = false">取消</el-button>
          <el-button type="primary" @click="updateMember">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 查看项目详情 -->
    <el-dialog
      v-model="showViewProjectModal"
      title="项目详情"
      width="800px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      class="project-detail-dialog"
    >
      <div v-if="currentProject" class="project-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目名称" :span="2">{{ currentProject.projectName || currentProject.name }}</el-descriptions-item>
          <el-descriptions-item label="项目描述" :span="2" v-if="currentProject.description">
            <div class="project-description">{{ currentProject.description }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="项目类型">{{ getProjectTypeText(currentProject.projectType || currentProject.type) }}</el-descriptions-item>
          <el-descriptions-item label="项目状态">
            <span class="status-badge" :class="getProjectStatusClass(currentProject.projectStatus || currentProject.status || 'planning')">
              {{ getProjectStatusText(currentProject.projectStatus || currentProject.status || 'planning') }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ formatDate(currentProject.startDate) }}</el-descriptions-item>
          <el-descriptions-item label="结束日期">{{ formatDate(currentProject.endDate) }}</el-descriptions-item>
          <el-descriptions-item label="项目编号">{{ currentProject.projectCode || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="项目优先级">
            <el-tag v-if="currentProject.priority" :type="getPriorityTagType(currentProject.priority)">{{ getPriorityText(currentProject.priority) }}</el-tag>
            <span v-else>暂无</span>
          </el-descriptions-item>
          <el-descriptions-item label="项目预算">
             <span v-if="currentProject.budget">¥{{ formatBudgetDetailed(currentProject.budget) }}</span>
             <span v-else>暂无</span>
           </el-descriptions-item>
           <el-descriptions-item label="实际花费">
             <span v-if="currentProject.actualCost">¥{{ formatBudgetDetailed(currentProject.actualCost) }}</span>
             <span v-else>暂无</span>
           </el-descriptions-item>
          <el-descriptions-item label="牵头单位">{{ currentProject.leadOrganization || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="项目进度">
            <el-progress v-if="currentProject.progress !== undefined" :percentage="currentProject.progress || 0" :stroke-width="8" />
            <span v-else>暂无</span>
          </el-descriptions-item>
          <el-descriptions-item label="参与单位" :span="2">
            {{ currentProject.participatingOrganizations || currentProject.participants || '暂无' }}
          </el-descriptions-item>
          <el-descriptions-item label="项目目标" :span="2">
            <div v-if="currentProject.objectives" class="project-objectives">{{ currentProject.objectives }}</div>
            <span v-else>暂无</span>
          </el-descriptions-item>
          <el-descriptions-item label="项目成果" :span="2">
            <div v-if="currentProject.achievements" class="project-achievements">{{ currentProject.achievements }}</div>
            <span v-else>暂无</span>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 联系人信息 -->
        <el-divider content-position="left">联系人信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目负责人">{{ currentProject.contactName || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentProject.contactPhone || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="联系邮箱" :span="2">{{ currentProject.contactEmail || '暂无' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showViewProjectModal = false">关闭</el-button>
          <el-button type="primary" @click="handleEditProject">编辑</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Element Plus 对话框 - 编辑项目 -->
    <el-dialog
      v-model="showEditProjectModal"
      title="编辑项目信息"
      width="600px"
    >
      <el-form
        ref="editProjectFormRef"
        :model="editingProject"
        :rules="projectRules"
        label-width="120px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="editingProject.projectName" placeholder="请输入项目名称" />
        </el-form-item>

        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="editingProject.description"
            type="textarea"
            :rows="3"
            placeholder="请输入项目描述"
          />
        </el-form-item>

        <el-form-item label="项目类型" prop="projectType">
          <el-select v-model="editingProject.projectType" placeholder="请选择类型" style="width: 100%">
            <el-option label="科研合作" value="research" />
            <el-option label="教育交流" value="education" />
            <el-option label="培训项目" value="training" />
            <el-option label="会议活动" value="conference" />
          </el-select>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="editingProject.startDate"
                type="date"
                placeholder="选择开始日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="editingProject.endDate"
                type="date"
                placeholder="选择结束日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="项目状态" prop="projectStatus">
          <el-select v-model="editingProject.projectStatus" placeholder="请选择状态" style="width: 100%">
            <el-option label="规划中" value="planning" />
            <el-option label="进行中" value="active" />
            <el-option label="已完成" value="completed" />
            <el-option label="已暂停" value="paused" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目编号" prop="projectCode">
              <el-input v-model="editingProject.projectCode" placeholder="请输入项目编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目优先级" prop="priority">
              <el-select v-model="editingProject.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="高优先级" value="high" />
                <el-option label="中优先级" value="medium" />
                <el-option label="低优先级" value="low" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目预算" prop="budget">
              <el-input v-model="editingProject.budget" placeholder="请输入预算金额" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际花费" prop="actualCost">
              <el-input v-model="editingProject.actualCost" placeholder="请输入实际花费" type="number" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="牵头单位" prop="leadOrganization">
              <el-input v-model="editingProject.leadOrganization" placeholder="请输入牵头单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目进度" prop="progress">
              <el-input v-model="editingProject.progress" placeholder="请输入进度百分比" type="number" min="0" max="100" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="参与单位" prop="participatingOrganizations">
          <el-input
            v-model="editingProject.participatingOrganizations"
            type="textarea"
            :rows="2"
            placeholder="请输入参与单位，多个单位用逗号分隔"
          />
        </el-form-item>

        <el-form-item label="项目目标" prop="objectives">
          <el-input
            v-model="editingProject.objectives"
            type="textarea"
            :rows="3"
            placeholder="请输入项目目标"
          />
        </el-form-item>

        <el-form-item label="项目成果" prop="achievements">
          <el-input
            v-model="editingProject.achievements"
            type="textarea"
            :rows="3"
            placeholder="请输入项目成果"
          />
        </el-form-item>

        <el-divider content-position="left">联系人信息</el-divider>

        <el-form-item label="项目负责人" prop="contactName">
          <el-input v-model="editingProject.contactName" placeholder="请输入负责人姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="editingProject.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="editingProject.contactEmail" placeholder="请输入联系邮箱" type="email" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showEditProjectModal = false">取消</el-button>
          <el-button type="primary" @click="updateProject">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 联盟成员导入模态框 -->
    <el-dialog
      v-model="showImportMemberModal"
      title="导入联盟成员"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="import-content">
        <el-alert
          title="导入说明"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <p>1. 请下载并使用标准模板填写成员信息</p>
            <p>2. 支持Excel格式文件(.xlsx, .xls)</p>
            <p>3. 单次最多导入1000条记录</p>
            <p>4. 导入前请确保数据格式正确</p>
          </template>
        </el-alert>

        <div class="import-actions" style="margin: 20px 0;">
          <el-button
            type="primary"
            :icon="Download"
            @click="downloadMemberTemplate"
            :loading="templateDownloading"
          >
            下载导入模板
          </el-button>
        </div>

        <el-upload
          ref="memberUploadRef"
          class="upload-demo"
          drag
          action="#"
          :http-request="handleMemberImport"
          :before-upload="beforeMemberUpload"
          :on-success="onMemberImportSuccess"
          :on-error="onMemberImportError"
          :file-list="memberFileList"
          :limit="1"
          accept=".xlsx,.xls"
        >
          <el-icon class="el-icon--upload"><Upload /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              只能上传Excel文件，且不超过10MB
            </div>
          </template>
        </el-upload>

        <div v-if="importResult" class="import-result" style="margin-top: 20px;">
          <el-alert
            :title="importResult.title"
            :type="importResult.type"
            :closable="false"
            show-icon
          >
            <template #default>
              <p v-if="importResult.successCount">成功导入：{{ importResult.successCount }} 条</p>
              <p v-if="importResult.failCount">导入失败：{{ importResult.failCount }} 条</p>
              <div v-if="importResult.errors && importResult.errors.length > 0">
                <p>错误详情：</p>
                <ul>
                  <li v-for="(error, index) in importResult.errors" :key="index">
                    {{ error }}
                  </li>
                </ul>
              </div>
            </template>
          </el-alert>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeImportMemberModal">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { Edit, UserFilled, FolderAdd, View, Delete, Document, Upload, Download, Loading } from '@element-plus/icons-vue'
import Pagination from '@/components/Pagination.vue'
import allianceApi from '@/api/modules/alliance'
import publicApi from '@/api/modules/public'

// 当前活动的导航部分
const activeSection = ref('alliance-info')

// 处理导航切换
const handleSectionChange = (section) => {
  activeSection.value = section
  
  // 滚动到对应的部分
  const element = document.getElementById(section)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' })
  }
}

// 表单引用
const allianceFormRef = ref(null)
const memberFormRef = ref(null)
const projectFormRef = ref(null)
const editProjectFormRef = ref(null)

// 表单验证规则
const allianceRules = {
  name: [
    { required: true, message: '请输入联盟名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符之间', trigger: 'blur' }
  ],
  englishName: [
    { required: true, message: '请输入英文名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在2到100个字符之间', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入联盟描述', trigger: 'blur' },
    { min: 10, max: 500, message: '长度在10到500个字符之间', trigger: 'blur' }
  ],
  mission: [
    { required: true, message: '请输入联盟使命', trigger: 'blur' }
  ],
  vision: [
    { required: true, message: '请输入联盟愿景', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入联系地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^[+]?[\d\s-]{8,20}$/, message: '请输入有效的电话号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
}

const memberRules = {
  name: [
    { required: true, message: '请输入成员名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择机构类型', trigger: 'change' }
  ],
  joinDate: [
    { required: true, message: '请选择加入时间', trigger: 'change' }
  ]
}

const projectRules = {
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 200, message: '长度在2到200个字符之间', trigger: 'blur' }
  ],
  description: [
    { required: false, message: '请输入项目描述', trigger: 'blur' }
  ],
  projectType: [
    { required: false, message: '请选择项目类型', trigger: 'change' }
  ],
  startDate: [
    { required: false, message: '请选择开始日期', trigger: 'change' }
  ],
  endDate: [
    { required: false, message: '请选择结束日期', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (value && newProject.value.startDate && value < newProject.value.startDate) {
          callback(new Error('结束日期不能早于开始日期'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  projectStatus: [
    { required: false, message: '请选择项目状态', trigger: 'change' }
  ],
  projectCode: [
    { required: false, message: '请输入项目编号', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在3到50个字符之间', trigger: 'blur' }
  ],
  priority: [
    { required: false, message: '请选择项目优先级', trigger: 'change' }
  ],
  budget: [
    { required: false, message: '请输入项目预算', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '请输入有效的金额', trigger: 'blur' }
  ],
  actualCost: [
    { required: false, message: '请输入实际花费', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '请输入有效的金额', trigger: 'blur' }
  ],
  leadOrganization: [
    { required: false, message: '请输入牵头单位', trigger: 'blur' },
    { max: 200, message: '长度不能超过200个字符', trigger: 'blur' }
  ],
  progress: [
    { required: false, message: '请输入项目进度', trigger: 'blur' },
    {
      type: 'number',
      min: 0,
      max: 100,
      message: '进度必须在0-100之间',
      trigger: 'blur',
      transform: (value) => Number(value)
    }
  ],
  contactName: [
    { required: false, message: '请输入项目负责人姓名', trigger: 'blur' },
    { max: 100, message: '长度不能超过100个字符', trigger: 'blur' }
  ],
  contactPhone: [
    { required: false, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^[+]?[\d\s-]{8,20}$/, message: '请输入有效的电话号码', trigger: 'blur' }
  ],
  contactEmail: [
    { required: false, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' },
    { max: 100, message: '长度不能超过100个字符', trigger: 'blur' }
  ]
}

// 企业表单验证规则
const companyRules = {
  name: [
    { required: true, message: '请输入企业名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在2到100个字符之间', trigger: 'blur' }
  ],
  city: [
    { required: true, message: '请选择所在城市', trigger: 'change' }
  ],
  industry: [
    { required: true, message: '请选择行业类型', trigger: 'change' }
  ],
  allianceStatus: [
    { required: true, message: '请选择入盟状态', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择企业性质', trigger: 'change' }
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^[+]?[\d\s-]{8,20}$/, message: '请输入有效的电话号码', trigger: 'blur' }
  ],
  contactEmail: [
    { required: true, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

// 响应式数据
const showAllianceModal = ref(false)
const showAddMemberModal = ref(false)
const showAddProjectModal = ref(false)
const showViewMemberModal = ref(false)
const showEditMemberModal = ref(false)
const showViewProjectModal = ref(false)
const showEditProjectModal = ref(false)
const showImportMemberModal = ref(false)
const currentPage = ref(1)
const projectCurrentPage = ref(1)
const itemsPerPage = ref(5)
const memberCountryFilter = ref('')
const projectTypeFilter = ref('')

// 搜索和筛选相关
const selectedAllianceId = ref(1) // 默认联盟ID
const memberSearchName = ref('')
const memberStatusFilter = ref('')

// 导入/导出相关
const memberUploadRef = ref(null)
const memberFileList = ref([])
const templateDownloading = ref(false)
const importResult = ref(null)

// 加载状态
const loading = ref(false)
const allianceLoading = ref(false)
const membersLoading = ref(false)
const projectsLoading = ref(false)

// 当前查看/编辑的成员和项目
const currentMember = ref(null)
const editingMember = ref({
  name: '',
  type: '',
  description: '',
  logoUrl: '',
  website: '',
  joinDate: '',
  status: 'active'
})
const currentProject = ref(null)
const editingProject = ref({
  id: null,
  projectName: '',
  description: '',
  projectType: '',
  startDate: '',
  endDate: '',
  projectStatus: 'planning',
  projectCode: '',
  priority: 'medium',
  budget: '',
  actualCost: '',
  leadOrganization: '',
  progress: 0,
  participatingOrganizations: '',
  objectives: '',
  achievements: '',
  contactName: '',
  contactPhone: '',
  contactEmail: ''
})

// 企业数据
const companies = ref([
  {
    id: 1,
    name: '华为技术有限公司',
    city: 'shenzhen',
    website: 'https://www.huawei.com',
    industry: 'it',
    allianceStatus: 'joined',
    type: 'private',
    contactName: '张三',
    contactPhone: '13800138000',
    contactEmail: 'contact@huawei.com',
    jobTitle: '软件工程师\n人工智能研究员',
    salaryRange: '20,000-30,000 元/月\n30,000-50,000 元/月',
    status: 'active'
  },
  {
    id: 2,
    name: '阿里巴巴集团',
    city: 'hangzhou',
    website: 'https://www.alibaba.com',
    industry: 'it',
    allianceStatus: 'joined',
    type: 'private',
    contactName: '李四',
    contactPhone: '13900139000',
    contactEmail: 'contact@alibaba.com',
    jobTitle: '产品经理\n数据分析师',
    salaryRange: '25,000-35,000 元/月\n20,000-30,000 元/月',
    status: 'active'
  }
])

// 新企业数据
const newCompany = ref({
  name: '',
  city: '',
  website: '',
  industry: '',
  allianceStatus: 'not_joined',
  type: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  jobTitle: '',
  salaryRange: '',
  status: 'active'
})

// 联盟信息
const allianceInfo = ref({
  name: '中印尼国际产教融合联盟',
  englishName: 'China-Indonesia International Industry-Education Integration Alliance',
  description: '中印尼国际产教融合联盟致力于推动中国与印度尼西亚两国在高等教育和职业教育领域的深度合作与交流。通过建立产教融合的创新模式，联盟旨在培养具有国际视野、跨文化交流能力和实践技能的高素质人才，为两国的经济社会发展和"一带一路"倡议的实施提供强有力的人才支撑和智力保障。',
  mission: '搭建中印尼两国教育与产业合作的桥梁，通过产教融合模式培养国际化高素质人才，促进两国教育资源共享和优势互补，推动区域教育现代化和产业升级。',
  vision: '成为亚太地区最具影响力的产教融合国际合作平台，引领"一带一路"沿线国家教育合作新模式，为构建人类命运共同体贡献教育力量。',
  address: '中国北京市海淀区学院路37号北京理工大学国际交流合作处',
  phone: '+86-10-68912345',
  email: 'alliance@ciie-cooperation.org'
})

const editingAlliance = ref({
  name: '中印尼国际产教融合联盟',
  englishName: 'China-Indonesia International Industry-Education Integration Alliance',
  description: '中印尼国际产教融合联盟致力于推动中国与印度尼西亚两国在高等教育和职业教育领域的深度合作与交流。通过建立产教融合的创新模式，联盟旨在培养具有国际视野、跨文化交流能力和实践技能的高素质人才，为两国的经济社会发展和"一带一路"倡议的实施提供强有力的人才支撑和智力保障。',
  mission: '搭建中印尼两国教育与产业合作的桥梁，通过产教融合模式培养国际化高素质人才，促进两国教育资源共享和优势互补，推动区域教育现代化和产业升级。',
  vision: '成为亚太地区最具影响力的产教融合国际合作平台，引领"一带一路"沿线国家教育合作新模式，为构建人类命运共同体贡献教育力量。',
  address: '中国北京市海淀区学院路37号北京理工大学国际交流合作处',
  phone: '+86-10-68912345',
  email: 'alliance@ciie-cooperation.org'
})

// 统计数据
const stats = ref({
  totalMembers: 0,
  chinaUniversities: 0,
  indonesiaUniversities: 0,
  companies: 0,
  totalProjects: 0,
  activeProjects: 0
})

// 成员数据
const members = ref([])

const newMember = ref({
  name: '',
  type: '',
  description: '',
  logoUrl: '',
  website: '',
  joinDate: '',
  status: 'active'
})

// 项目数据
const projects = ref([])

const newProject = ref({
  projectName: '',
  description: '',
  projectType: '',
  startDate: '',
  endDate: '',
  projectStatus: 'planning',
  projectCode: '',
  priority: 'medium',
  budget: '',
  actualCost: '',
  leadOrganization: '',
  progress: 0,
  participatingOrganizations: '',
  objectives: '',
  achievements: '',
  contactName: '',
  contactPhone: '',
  contactEmail: ''
})

// 计算属性
const filteredMembers = computed(() => {
  let filtered = members.value
  if (memberCountryFilter.value) {
    filtered = filtered.filter(member => member.type === memberCountryFilter.value)
  }
  return filtered
})

const filteredProjects = computed(() => {
  let filtered = projects.value
  if (projectTypeFilter.value) {
    filtered = filtered.filter(project => (project.projectType || project.type) === projectTypeFilter.value)
  }
  return filtered
})

const memberTotalPages = computed(() => {
  return Math.ceil(filteredMembers.value.length / itemsPerPage.value)
})

const projectTotalPages = computed(() => {
  return Math.ceil(filteredProjects.value.length / itemsPerPage.value)
})

const totalPages = computed(() => {
  return Math.max(memberTotalPages.value, projectTotalPages.value)
})

const paginatedMembers = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredMembers.value.slice(start, end)
})

const paginatedProjects = computed(() => {
  const start = (projectCurrentPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredProjects.value.slice(start, end)
})

const projectPageSize = computed(() => {
  return itemsPerPage.value
})

// 方法
const handleMemberFilter = () => {
  currentPage.value = 1
}

const handleProjectFilter = () => {
  projectCurrentPage.value = 1
}

const saveAllianceInfo = async () => {
  if (!allianceFormRef.value) return
  
  await allianceFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 调用API更新联盟信息
        await allianceApi.updateAlliance(editingAlliance.value.id.toString(), editingAlliance.value)
        
        // 更新本地数据
        allianceInfo.value = { ...editingAlliance.value }
        showAllianceModal.value = false
        ElMessage.success('联盟信息保存成功')
        
        // 重新加载联盟数据
        await loadAllianceData()
      } catch (error) {
        console.error('保存联盟信息失败:', error)
        ElMessage.error('保存联盟信息失败，请重试')
      }
    }
  })
}

const addMember = async () => {
  if (!memberFormRef.value) return
  
  await memberFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 准备提交数据，映射字段名
        const memberData = {
          allianceId: 1, // 默认联盟ID，实际应该从当前联盟获取
          memberName: newMember.value.name,
          memberType: newMember.value.type,
          description: newMember.value.description,
          logoUrl: newMember.value.logoUrl,
          website: newMember.value.website,
          joinDate: newMember.value.joinDate || new Date().toISOString().split('T')[0],
          memberStatus: newMember.value.status || 'active'
        }
        
        // 调用API添加成员
        await allianceApi.addAllianceMember('1', memberData)
        
        // API调用成功，执行后续操作
        await loadMembersData()
        
        resetMemberForm()
        showAddMemberModal.value = false
        ElMessage.success('成员添加成功')
      } catch (error) {
        console.error('添加成员失败:', error)
        ElMessage.error(error.message || '添加成员失败，请重试')
      }
    }
  })
}

/**
 * @description 添加新项目
 * @returns {Promise<void>}
 */
const addProject = async () => {
  if (!projectFormRef.value) return;

  await projectFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await allianceApi.createAllianceProject('1', newProject.value); // 假设 allianceId 为 '1'
        ElMessage.success('项目添加成功');

        resetProjectForm();
        showAddProjectModal.value = false;

        try {
          await loadProjectsData(); // Re-fetch projects to show the new one
        } catch (fetchError) {
          console.error('刷新项目列表失败:', fetchError);
          ElMessage.error('刷新项目列表失败，请手动刷新');
        }
      } catch (createError) {
        console.error('添加项目失败:', createError);
        ElMessage.error('添加项目失败，请重试');
      }
    }
  });
};

// 关闭模态框方法
const closeAllianceModal = () => {
  showAllianceModal.value = false
  editingAlliance.value = { ...allianceInfo.value }
  if (allianceFormRef.value) {
    allianceFormRef.value.resetFields()
  }
}

const closeAddMemberModal = () => {
  showAddMemberModal.value = false
  resetMemberForm()
}

const closeAddProjectModal = () => {
  showAddProjectModal.value = false
  resetProjectForm()
}

// 重置表单方法
const resetMemberForm = () => {
  newMember.value = {
    name: '',
    type: '',
    description: '',
    logoUrl: '',
    website: '',
    joinDate: '',
    status: 'active'
  }
  if (memberFormRef.value) {
    memberFormRef.value.resetFields()
  }
}

const resetProjectForm = () => {
  newProject.value = {
    projectName: '',
    description: '',
    projectType: '',
    startDate: '',
    endDate: '',
    projectStatus: 'planning',
    projectCode: '',
    priority: 'medium',
    budget: '',
    actualCost: '',
    leadOrganization: '',
    progress: 0,
    participatingOrganizations: '',
    objectives: '',
    achievements: '',
    contactName: '',
    contactPhone: '',
    contactEmail: ''
  }
  if (projectFormRef.value) {
    projectFormRef.value.resetFields()
  }
}

const resetCompanyForm = () => {
  newCompany.value = {
    name: '',
    city: '',
    website: '',
    industry: '',
    allianceStatus: 'not_joined',
    type: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    jobTitle: '',
    salaryRange: '',
    status: 'active'
  }
  if (projectFormRef.value) {
    projectFormRef.value.resetFields()
  }
}

const viewMember = (member) => {
  currentMember.value = { ...member }
  showViewMemberModal.value = true
}

const editMember = (member) => {
  currentMember.value = { ...member }
  editingMember.value = { ...member }
  showEditMemberModal.value = true
}

const handleEditMember = () => {
  showViewMemberModal.value = false
  editingMember.value = { ...currentMember.value }
  showEditMemberModal.value = true
}

const updateMember = async () => {
  if (!currentMember.value) return
  
  try {
    // 转换字段名以匹配后端实体类
    const memberData = {
      memberName: editingMember.value.name,
      memberType: editingMember.value.type,
      memberStatus: editingMember.value.status,
      description: editingMember.value.description,
      logoUrl: editingMember.value.logoUrl,
      website: editingMember.value.website,
      joinDate: editingMember.value.joinDate,
      allianceId: currentMember.value.allianceId || 1
    }
    
    console.log('发送更新数据:', memberData)
    
    // 调用API更新成员信息
    await allianceApi.updateAllianceMember(currentMember.value.id.toString(), memberData)
    
    // 更新本地数据
    const index = members.value.findIndex(m => m.id === currentMember.value.id)
    if (index > -1) {
      members.value[index] = { ...editingMember.value, id: currentMember.value.id }
    }
    
    ElMessage.success('成员信息更新成功')
    showEditMemberModal.value = false
  } catch (error) {
    console.error('更新成员信息失败:', error)
    ElMessage.error('更新成员信息失败，请重试')
  }
}

const toggleMemberStatus = async (id, status) => {
  try {
    console.log('更新成员状态:', { id, status })
    
    // 调用API更新成员状态
    await allianceApi.updateAllianceMemberStatus(id.toString(), status)
    
    // 更新本地数据
    const member = members.value.find(m => m.id === id)
    if (member) {
      member.status = status
    }
    
    ElMessage.success(`成员状态已${status === 'active' ? '激活' : '停用'}`)
  } catch (error) {
    console.error('更新成员状态失败:', error)
    ElMessage.error('更新成员状态失败，请重试')
  }
}

const viewProject = (project) => {
  currentProject.value = { ...project }
  showViewProjectModal.value = true
}

const editProject = (project) => {
  currentProject.value = { ...project }
  editingProject.value = { ...project }
  showEditProjectModal.value = true
}

const handleEditProject = () => {
  showViewProjectModal.value = false
  editingProject.value = { ...currentProject.value }
  showEditProjectModal.value = true
}

const updateProject = async () => {
  if (!currentProject.value) return
  
  // 表单验证
  if (!editProjectFormRef.value) return
  
  try {
    const valid = await editProjectFormRef.value.validate()
    if (!valid) return
    
    console.log('开始更新项目:', editingProject.value)
    
    // 调用API更新项目信息到数据库
    await allianceApi.updateAllianceProject(
      '1', // 联盟ID
      currentProject.value.id.toString(),
      editingProject.value
    )
    
    // 更新本地数据
    const index = projects.value.findIndex(p => p.id === currentProject.value.id)
    if (index > -1) {
      projects.value[index] = { ...editingProject.value, id: currentProject.value.id }
      
      // 更新当前项目信息，确保视图同步更新
      currentProject.value = { ...editingProject.value, id: currentProject.value.id }
    }
    
    ElMessage.success('项目信息更新成功')
    showEditProjectModal.value = false
    
    // 重新加载项目数据以确保数据同步
    await loadProjectsData()
    
  } catch (error) {
    console.error('更新项目信息失败:', error)
    ElMessage.error('更新项目信息失败，请重试')
  }
}

const deleteProject = (id) => {
  ElMessageBox.confirm(
    '确定要删除该项目吗？此操作不可恢复。',
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const index = projects.value.findIndex(p => p.id === id)
    if (index > -1) {
      projects.value.splice(index, 1)
      ElMessage.success('项目已成功删除')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

const checkAdminAccess = async () => {
  try {
    console.log('开始管理员权限验证...')
    
    // 恢复管理员状态
    const restored = await adminAuthStore.restoreFromStorage()
    console.log('状态恢复结果:', restored)
    
    // 检查是否已登录
    if (!adminAuthStore.isAdminLoggedIn) {
      console.warn('管理员未登录，重定向到登录页', {
        adminUser: adminAuthStore.adminUser,
        adminToken: adminAuthStore.adminToken ? '已设置' : '未设置',
        isLoggedIn: adminAuthStore.isAdminLoggedIn
      })
      router.push('/admin/login')
      return false
    }
    
    console.log('管理员权限验证通过:', {
      username: adminAuthStore.adminUser?.username,
      role: adminAuthStore.adminUser?.role,
      permissions: adminAuthStore.adminUser?.permissions,
      token: adminAuthStore.adminToken ? '已设置' : '未设置'
    })
    
    return true
  } catch (error) {
    console.error('权限验证失败:', error)
    router.push('/admin/login')
    return false
  }
}

// 调试：快速登录功能
const quickLogin = () => {
  adminAuthStore.quickLogin()
  console.log('快速登录完成，管理员状态:', adminAuthStore.isAdminLoggedIn)
}

const loadData = async () => {
  console.log('加载联盟管理数据')
  loading.value = true
  
  try {
    // 并行加载所有数据
    await Promise.all([
      loadAllianceData(),
      loadMembersData(),
      loadProjectsData()
    ])
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 加载联盟基本信息
const loadAllianceData = async () => {
  try {
    allianceLoading.value = true
    // 获取ID为1的联盟详细信息（中印尼国际产教融合联盟）
    const alliance = await allianceApi.getAllianceById('1')
    if (alliance) {
      console.log('获取到的联盟详细信息:', alliance)
      allianceInfo.value = {
        id: alliance.id || 1,
        name: alliance.name || '中印尼国际产教融合联盟',
        englishName: alliance.englishName || alliance.english_name || 'China-Indonesia International Industry-Education Integration Alliance',
        description: alliance.description || '中印尼国际产教融合联盟致力于推动中国与印度尼西亚两国在高等教育和职业教育领域的深度合作与交流。',
        mission: alliance.mission || '搭建中印尼两国教育与产业合作的桥梁，通过产教融合模式培养国际化高素质人才，促进两国教育资源共享和优势互补，推动区域教育现代化和产业升级。',
        vision: alliance.vision || '成为亚太地区最具影响力的产教融合国际合作平台，引领"一带一路"沿线国家教育合作新模式，为构建人类命运共同体贡献教育力量。',
        establishedDate: alliance.establishedDate || alliance.established_date || '2020-01-01',
        address: alliance.contactAddress || alliance.contact_address || '中国北京市海淀区学院路37号北京理工大学国际交流合作处',
        phone: alliance.contactPhone || alliance.contact_phone || '+86-10-68912345',
        email: alliance.contactEmail || alliance.contact_email || 'alliance@ciie-cooperation.org',
        website: alliance.website || 'https://www.china-indonesia-alliance.org',
        logo: alliance.logo || '/images/alliance-logo.png'
      }
      
      // 同时更新editingAlliance以保持一致性
      editingAlliance.value = { ...allianceInfo.value }
      
      console.log('联盟信息更新完成:', allianceInfo.value)
    }
  } catch (error) {
    console.error('加载联盟信息失败:', error)
    ElMessage.error('加载联盟信息失败，请检查网络连接或联系管理员')
  } finally {
    allianceLoading.value = false
  }
}

// 加载成员数据
const loadMembersData = async () => {
  try {
    membersLoading.value = true
    
    // 并行加载成员列表和统计数据
    const [membersResponse, statsData] = await Promise.all([
      allianceApi.getAllianceMembers('1', { current: 1, size: 1000 }), // 获取所有成员列表
      allianceApi.getAllianceMemberStatistics('1', false) // 获取联盟成员统计数据
    ])
    
    console.log('成员API响应:', membersResponse)
    console.log('统计API响应:', statsData)
    
    // 处理成员列表数据
    if (membersResponse && membersResponse.records) {
      console.log('成员原始数据:', membersResponse.records)
      members.value = membersResponse.records.map(member => ({
        id: member.id,
        name: member.memberName || member.name,
        type: member.memberType || member.type,
        joinDate: member.joinDate || member.join_date,
        status: member.memberStatus || member.status || 'active',
        description: member.description,
        logoUrl: member.logoUrl || member.logo_url,
        website: member.website
      }))
      console.log('处理后的成员数据:', members.value)
    } else {
      console.warn('成员API响应数据为空或格式错误:', membersResponse)
      members.value = []
    }
    
    // 处理统计数据
    if (statsData) {
      console.log('统计API原始响应:', statsData)
      
      // 根据后端返回的数据结构进行映射
      stats.value.totalMembers = statsData.totalCount || 0
      
      // 处理typeStats数据
      if (statsData.typeStats) {
        stats.value.chinaUniversities = statsData.typeStats.china_university || 0
        stats.value.indonesiaUniversities = statsData.typeStats.indonesia_university || 0
        stats.value.companies = statsData.typeStats.china_company || 0
      } else {
        // 如果没有typeStats，尝试直接从根级别获取
        stats.value.chinaUniversities = statsData.chinaUniversities || 0
        stats.value.indonesiaUniversities = statsData.indoUniversities || statsData.indonesiaUniversities || 0
        stats.value.companies = statsData.chinaCompanies || statsData.companies || 0
      }
      
      console.log('从API获取的统计数据:', {
        总成员数: stats.value.totalMembers,
        中国高校: stats.value.chinaUniversities,
        印尼高校: stats.value.indonesiaUniversities,
        中资企业: stats.value.companies,
        原始typeStats: statsData.typeStats
      })
    } else {
      // 如果统计API失败，回退到本地计算
      stats.value.totalMembers = members.value.length
      stats.value.chinaUniversities = members.value.filter(m => m.type === 'china_university').length
      stats.value.indonesiaUniversities = members.value.filter(m => m.type === 'indonesia_university').length
      stats.value.companies = members.value.filter(m => m.type === 'china_company').length
      
      console.log('使用本地计算的统计数据:', {
        总成员数: stats.value.totalMembers,
        中国高校: stats.value.chinaUniversities,
        印尼高校: stats.value.indonesiaUniversities,
        中资企业: stats.value.companies
      })
    }
  } catch (error) {
    console.error('加载成员数据失败:', error)
    ElMessage.error('加载成员数据失败')
  } finally {
    membersLoading.value = false
  }
}

// 加载项目数据
const loadProjectsData = async () => {
  try {
    projectsLoading.value = true
    const response = await allianceApi.getAllianceProjects(1) // 假设联盟ID为1
    
    console.log('项目API响应:', response)
    
    if (response && response.records) {
      console.log('项目原始数据:', response.records)
      projects.value = response.records.map(project => ({
        id: project.id,
        projectName: project.projectName || project.name,
        name: project.projectName || project.name, // 兼容性字段
        description: project.description,
        projectType: project.projectType || project.type,
        type: project.projectType || project.type, // 兼容性字段
        startDate: project.startDate,
        endDate: project.endDate,
        projectStatus: project.projectStatus || project.status || 'active',
        status: project.projectStatus || project.status || 'active', // 兼容性字段
        budget: project.budget,
        actualCost: project.actualCost, // 实际花费
        participants: project.participants || [],
        participatingOrganizations: project.participatingOrganizations, // 参与单位
        attachments: project.attachments || [],
        progress: project.progress || 0,
        projectCode: project.projectCode, // 项目编号
        priority: project.priority, // 项目优先级
        leadOrganization: project.leadOrganization, // 牵头单位
        objectives: project.objectives, // 项目目标
        achievements: project.achievements, // 项目成果
        contactName: project.contactName, // 项目负责人
        contactPhone: project.contactPhone, // 联系电话
        contactEmail: project.contactEmail // 联系邮箱
      }))
      
      console.log('处理后的项目数据:', projects.value)
      
      // 更新项目统计
      stats.value.totalProjects = projects.value.length
      stats.value.activeProjects = projects.value.filter(p => p.status === 'active').length
    } else {
      console.warn('项目API响应数据为空或格式错误:', response)
      projects.value = []
    }
  } catch (error) {
    console.error('加载项目数据失败:', error)
    ElMessage.error('加载项目数据失败')
  } finally {
    projectsLoading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const handleProjectPageChange = (page) => {
  projectCurrentPage.value = page
}

// 辅助方法
const getMemberTypeText = (type) => {
  const typeMap = {
    china_university: '中国高校',
    indonesia_university: '印尼高校',
    china_company: '中资企业',
    company: '中资企业',  // 兼容旧数据
    university: '高校'  // 添加对旧数据的兼容
  }
  return typeMap[type] || type
}

const getMemberTypeClass = (type) => {
  const classMap = {
    china_university: 'type-china-university',
    indonesia_university: 'type-indonesia-university',
    china_company: 'type-company',
    company: 'type-company'
  }
  return classMap[type] || 'type-default'
}

const getMembershipLevelText = (level) => {
  const levelMap = {
    founding: '创始成员',
    core: '核心成员',
    regular: '普通成员',
    observer: '观察员'
  }
  return levelMap[level] || level
}

const getMembershipLevelClass = (level) => {
  const classMap = {
    founding: 'level-founding',
    core: 'level-core',
    regular: 'level-regular',
    observer: 'level-observer'
  }
  return classMap[level] || 'level-default'
}

const getProjectTypeText = (type) => {
  const typeMap = {
    research: '科研合作',
    education: '教育交流',
    training: '培训项目',
    conference: '会议活动'
  }
  return typeMap[type] || type
}

const getProjectTypeClass = (type) => {
  const classMap = {
    research: 'project-research',
    education: 'project-education',
    training: 'project-training',
    conference: 'project-conference'
  }
  return classMap[type] || 'project-default'
}

const getCountryText = (country) => {
  const countryMap = {
    china: '中国',
    indonesia: '印度尼西亚'
  }
  return countryMap[country] || country
}

const getCountryIcon = (country) => {
  const iconMap = {
    china: 'fas fa-flag china-flag',
    indonesia: 'fas fa-flag indonesia-flag'
  }
  return iconMap[country] || 'fas fa-flag'
}

const getStatusText = (status) => {
  const statusMap = {
    active: '活跃',
    inactive: '暂停'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    active: 'status-active',
    inactive: 'status-inactive'
  }
  return classMap[status] || 'status-default'
}

const getProjectStatusText = (status) => {
  const statusMap = {
    active: '进行中',
    in_progress: '进行中',
    planning: '规划中',
    completed: '已完成',
    paused: '已暂停',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getProjectStatusClass = (status) => {
  const classMap = {
    active: 'project-status-active',
    in_progress: 'project-status-active',
    planning: 'project-status-planning',
    completed: 'project-status-completed',
    paused: 'project-status-paused',
    cancelled: 'project-status-cancelled'
  }
  return classMap[status] || 'project-status-default'
}

const formatBudget = (budget) => {
  if (!budget) return ''
  if (budget >= 1000000) {
    return (budget / 1000000).toFixed(1) + 'M'
  } else if (budget >= 1000) {
    return (budget / 1000).toFixed(1) + 'K'
  }
  return budget.toString()
}

const calculateDuration = (startDate, endDate) => {
  if (!startDate || !endDate) return ''
  const start = new Date(startDate)
  const end = new Date(endDate)
  const diffTime = Math.abs(end - start)
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays < 30) {
    return diffDays + ' 天'
  } else if (diffDays < 365) {
    return Math.ceil(diffDays / 30) + ' 个月'
  } else {
    return Math.ceil(diffDays / 365) + ' 年'
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 优先级相关方法
const getPriorityTagType = (priority) => {
  const priorityMap = {
    'high': 'danger',
    'medium': 'warning', 
    'low': 'info'
  }
  return priorityMap[priority] || 'info'
}

// 成员类型标签类型
const getMemberTagType = (type) => {
  const typeMap = {
    'china_university': 'primary',
    'indonesia_university': 'success',
    'china_company': 'warning',
    'company': 'warning'
  }
  return typeMap[type] || 'info'
}

// 成员状态标签类型
const getStatusTagType = (status) => {
  const statusMap = {
    'active': 'success',
    'inactive': 'danger'
  }
  return statusMap[status] || 'info'
}

// 项目状态标签类型
const getProjectStatusTagType = (status) => {
  const statusMap = {
    'active': 'success',
    'in_progress': 'success',
    'planning': 'warning',
    'completed': 'primary',
    'paused': 'info',
    'cancelled': 'danger'
  }
  return statusMap[status] || 'info'
}

// 项目类型标签类型
const getProjectTagType = (type) => {
  const typeMap = {
    'research': 'primary',
    'education': 'success',
    'training': 'warning',
    'conference': 'info'
  }
  return typeMap[type] || 'info'
}

const getPriorityText = (priority) => {
  const priorityMap = {
    'high': '高优先级',
    'medium': '中优先级',
    'low': '低优先级'
  }
  return priorityMap[priority] || '未设置'
}

// 预算格式化方法（详细版本）
const formatBudgetDetailed = (amount) => {
  if (!amount) return '0.00'
  return Number(amount).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 附件上传相关
const fileList = ref([])

const handleFileUpload = (options) => {
  const { file } = options
  // 模拟文件上传
  setTimeout(() => {
    // 创建一个新的附件对象
    const attachment = {
      id: Date.now(),
      name: file.name,
      type: file.name.split('.').pop().toLowerCase(),
      url: URL.createObjectURL(file)
    }
    
    // 如果当前项目没有附件数组，则创建一个
    if (!editingProject.value.attachments) {
      editingProject.value.attachments = []
    }
    
    // 添加附件到项目
    editingProject.value.attachments.push(attachment)
    
    ElMessage.success(`文件 ${file.name} 上传成功`)
  }, 500)
}

const handleFileRemove = (file) => {
  // 从附件列表中移除文件
  if (editingProject.value.attachments) {
    const index = editingProject.value.attachments.findIndex(item => item.name === file.name)
    if (index !== -1) {
      const attachment = editingProject.value.attachments[index]
      // 清理blob URL以防止内存泄漏
      if (attachment.url && attachment.url.startsWith('blob:')) {
        URL.revokeObjectURL(attachment.url)
      }
      editingProject.value.attachments.splice(index, 1)
    }
  }
}

const beforeFileUpload = (file) => {
  // 检查文件类型
  const allowedTypes = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'jpg', 'jpeg', 'png']
  const extension = file.name.split('.').pop().toLowerCase()
  
  if (!allowedTypes.includes(extension)) {
    ElMessage.error('不支持的文件类型！请上传PDF、Word、Excel、PPT或图片文件')
    return false
  }
  
  // 检查文件大小（10MB）
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB！')
    return false
  }
  
  return true
}

const getFileTypeLabel = (type) => {
  const typeMap = {
    'pdf': 'PDF文档',
    'doc': 'Word文档',
    'docx': 'Word文档',
    'xls': 'Excel表格',
    'xlsx': 'Excel表格',
    'ppt': 'PPT演示文稿',
    'pptx': 'PPT演示文稿',
    'txt': '文本文件',
    'jpg': '图片',
    'jpeg': '图片',
    'png': '图片'
  }
  return typeMap[type] || type
}

const previewAttachment = (attachment) => {
  // 根据文件类型选择不同的预览方式
  if (['jpg', 'jpeg', 'png'].includes(attachment.type)) {
    // 图片预览
    const img = new Image()
    img.src = attachment.url
    const newWindow = window.open('')
    newWindow.document.write(img.outerHTML)
    newWindow.document.title = attachment.name
  } else if (attachment.type === 'pdf') {
    // PDF预览
    window.open(attachment.url, '_blank')
  } else {
    // 其他文件类型，提示下载
    ElMessage.info('该文件类型不支持在线预览，请下载后查看')
    downloadAttachment(attachment)
  }
}

const downloadAttachment = (attachment) => {
  // 创建一个下载链接
  const link = document.createElement('a')
  link.href = attachment.url
  link.download = attachment.name
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

// 导入/导出相关方法
const exportMembers = async () => {
  try {
    loading.value = true
    
    // 构建查询参数
    const params = {
      allianceId: selectedAllianceId.value || undefined,
      name: memberSearchName.value || undefined,
      type: memberCountryFilter.value || undefined,
      status: memberStatusFilter.value || undefined
    }
    
    const response = await allianceApi.exportMembers(params)
    
    // 创建下载链接
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `联盟成员数据_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功！')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const downloadMemberTemplate = async () => {
  try {
    templateDownloading.value = true
    const response = await allianceApi.downloadMemberTemplate()
    
    // 创建下载链接
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '联盟成员导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('模板下载成功！')
  } catch (error) {
    console.error('模板下载失败:', error)
    ElMessage.error('模板下载失败，请稍后重试')
  } finally {
    templateDownloading.value = false
  }
}

// 触发文件选择
const triggerFileInput = () => {
  const fileInput = document.querySelector('input[type="file"]')
  if (fileInput) {
    fileInput.click()
  }
}

// 处理文件选择
const handleFileSelect = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 验证文件类型
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || 
                  file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件！')
    return
  }
  
  // 验证文件大小
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB！')
    return
  }
  
  // 直接执行导入
  try {
    loading.value = true
    
    const formData = new FormData()
    formData.append('file', file)
    
    const response = await allianceApi.importMembers(formData)
    
    console.log('handleFileSelect - 完整响应数据:', response)
    
    // 检查响应数据是否包含必要字段
    if (response && typeof response.successCount !== 'undefined' && typeof response.errorCount !== 'undefined') {
      const { successCount, errorCount } = response
      console.log('handleFileSelect - 解析的数据:', { successCount, errorCount })
      
      if (errorCount === 0) {
        ElMessage.success('导入成功！')
        console.log('handleFileSelect - 显示导入成功消息')
      } else if (successCount > 0) {
        ElMessage.warning(`部分导入成功！成功 ${successCount} 条，失败 ${errorCount} 条`)
        console.log('handleFileSelect - 显示部分成功消息')
      } else {
        ElMessage.error('导入失败！')
        console.log('handleFileSelect - 显示导入失败消息')
      }
      await loadMembersData() // 刷新列表
    } else {
      console.log('handleFileSelect - 响应格式不正确或失败')
      ElMessage.error('导入失败，响应格式不正确')
    }
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败，请稍后重试')
  } finally {
    loading.value = false
    // 清空文件输入
    event.target.value = ''
  }
}

const beforeMemberUpload = (file) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || 
                  file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件！')
    return false
  }
  
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB！')
    return false
  }
  
  return true
}

const handleMemberImport = async (options) => {
  try {
    loading.value = true
    importResult.value = null
    
    const formData = new FormData()
    formData.append('file', options.file)
    
    const response = await allianceApi.importMembers(formData)
    
    console.log('完整响应数据:', response)
    
    // 根据后端R类结构，成功时code为200，数据在data字段中
    if (response && response.code === 200 && response.data) {
      const { successCount, errorCount, errors } = response.data
      
      console.log('解析的数据:', { successCount, errorCount, errors })
      
      // 判断导入结果类型
      const isSuccess = successCount > 0
      const hasErrors = errorCount > 0
      
      console.log('导入结果调试:', { successCount, errorCount, isSuccess, hasErrors })
      
      importResult.value = {
        title: isSuccess ? (hasErrors ? '导入部分成功' : '导入完成') : '导入失败',
        type: isSuccess ? (hasErrors ? 'warning' : 'success') : 'error',
        successCount: successCount || 0,
        failCount: errorCount || 0,
        errors: errors || []
      }
      
      // 刷新成员列表
      await loadMembersData()
      
      // 显示相应的消息
      if (isSuccess && !hasErrors) {
        console.log('应该显示成功消息')
        ElMessage.success('导入成功！')
      } else if (isSuccess && hasErrors) {
        console.log('应该显示警告消息')
        ElMessage.warning(`导入完成！成功：${successCount} 条，失败：${errorCount} 条`)
      } else {
        console.log('应该显示失败消息')
        ElMessage.error('导入失败！')
      }
    } else {
      console.log('响应格式不正确:', response)
      importResult.value = {
        title: '导入失败',
        type: 'error',
        successCount: 0,
        failCount: 0,
        errors: [response?.message || '导入失败']
      }
      ElMessage.error(response?.message || '导入失败')
    }
  } catch (error) {
    console.error('导入失败:', error)
    importResult.value = {
      title: '导入失败',
      type: 'error',
      successCount: 0,
      failCount: 0,
      errors: [error.message || '导入过程中发生错误']
    }
    ElMessage.error('导入失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const onMemberImportSuccess = () => {
  // 上传成功后的处理
  memberFileList.value = []
}

const onMemberImportError = () => {
  // 上传失败后的处理
  ElMessage.error('文件上传失败')
  memberFileList.value = []
}

const closeImportMemberModal = () => {
  showImportMemberModal.value = false
  memberFileList.value = []
  importResult.value = null
  if (memberUploadRef.value) {
    memberUploadRef.value.clearFiles()
  }
}

// 组件挂载时检查权限并加载数据
onMounted(async () => {
  if (await checkAdminAccess()) {
    await loadData()
  }
})

// 组件卸载时清理所有blob URL
onUnmounted(() => {
  // 清理项目附件中的blob URL
  projects.value.forEach(project => {
    if (project.attachments && Array.isArray(project.attachments)) {
      project.attachments.forEach(attachment => {
        if (attachment.url && attachment.url.startsWith('blob:')) {
          URL.revokeObjectURL(attachment.url)
        }
      })
    }
  })
  
  // 清理编辑项目中的blob URL
  if (editingProject.value && editingProject.value.attachments) {
    editingProject.value.attachments.forEach(attachment => {
      if (attachment.url && attachment.url.startsWith('blob:')) {
        URL.revokeObjectURL(attachment.url)
      }
    })
  }
})
</script>

<style scoped>
/* 添加企业模态框样式 */
:deep(.company-dialog .el-dialog__header) {
  background: white;
  color: #333;
  border-bottom: 1px solid #eee;
}

:deep(.company-dialog .el-dialog__title) {
  color: #333;
  font-size: 18px;
  font-weight: bold;
}

:deep(.company-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: #333;
}

.dialog-section {
  margin-bottom: 20px;
  padding-bottom: 10px;
}

.section-subtitle {
  font-size: 16px;
  font-weight: bold;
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

.alliance-management {
  padding: 0;
  background-color: #f5f5f5;
  min-height: 100vh;
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.page-title {
  margin: 0;
  color: #2c3e50;
  font-size: 28px;
  font-weight: bold;
}

.section-title {
  margin: 0;
  color: #2c3e50;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 10px;
  border-bottom: 2px solid #3498db;
  display: inline-block;
  padding-bottom: 5px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 20px;
}

.card-header {
  padding: 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.card-content {
  padding: 20px;
}

.alliance-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-row {
  display: flex;
  gap: 30px;
}

.info-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
}

.info-item label {
  font-weight: bold;
  color: #666;
  min-width: 80px;
}

.info-item span {
  color: #333;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stats-cards .card {
  text-align: center;
  padding: 20px;
  margin: 0;
}

.card-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #2c5aa0;
  margin: 0;
}

.table-container {
  overflow-x: auto;
  margin-bottom: 20px;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.data-table th,
.data-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background-color: #f8f9fa;
  font-weight: bold;
  color: #333;
}

.member-info,
.project-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-logo {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
}

.member-logo.china {
  background-color: #dc3545;
}

.member-logo.indonesia {
  background-color: #28a745;
}

.member-name,
.project-name {
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.member-english,
.project-description {
  font-size: 12px;
  color: #666;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.status-active {
  background-color: #d4edda;
  color: #155724;
}

.status-inactive {
  background-color: #f8d7da;
  color: #721c24;
}



/* 成员类型标签样式 */
.type-badge {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.type-china-university {
  background-color: #e3f2fd;
  color: #1565c0;
}

.type-indonesia-university {
  background-color: #f3e5f5;
  color: #7b1fa2;
}

.type-company {
  background-color: #e8f5e8;
  color: #2e7d32;
}

.type-default {
  background-color: #f5f5f5;
  color: #666;
}

/* 会员级别标签样式 */
.level-badge {
  padding: 4px 8px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 600;
}

.level-founding {
  background-color: #fff8e1;
  color: #f57c00;
  border: 1px solid #ffb74d;
}

.level-core {
  background-color: #fce4ec;
  color: #c2185b;
  border: 1px solid #f48fb1;
}

.level-regular {
  background-color: #e8f5e8;
  color: #388e3c;
  border: 1px solid #81c784;
}

.level-observer {
  background-color: #f3e5f5;
  color: #7b1fa2;
  border: 1px solid #ba68c8;
}

.level-default {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ccc;
}

/* 项目类型标签样式 */
.project-research {
  background-color: #e3f2fd;
  color: #1565c0;
}

.project-education {
  background-color: #e8f5e8;
  color: #2e7d32;
}

.project-training {
  background-color: #fff3e0;
  color: #ef6c00;
}

.project-conference {
  background-color: #f3e5f5;
  color: #7b1fa2;
}

.project-default {
  background-color: #f5f5f5;
  color: #666;
}

/* 项目状态标签样式 */
.project-status-active {
  background-color: #e8f5e8;
  color: #2e7d32;
}

.project-status-planning {
  background-color: #fff3e0;
  color: #ef6c00;
}

.project-status-completed {
  background-color: #e3f2fd;
  color: #1565c0;
}

.project-status-paused {
  background-color: #fff8e1;
  color: #f57c00;
}

.project-status-cancelled {
  background-color: #ffebee;
  color: #c62828;
}

.project-status-default {
  background-color: #f5f5f5;
  color: #666;
}

/* 国家信息样式 */
.country-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.china-flag {
  color: #d32f2f;
}

.indonesia-flag {
  color: #1976d2;
}

/* 联系信息样式 */
.contact-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.contact-item i {
  width: 12px;
  color: #666;
}

.contact-item a {
  color: #1976d2;
  text-decoration: none;
}

.contact-item a:hover {
  text-decoration: underline;
}

/* 成员网站样式 */
.member-website {
  font-size: 11px;
  color: #666;
  margin-top: 4px;
}

.member-website i {
  margin-right: 4px;
}

.member-website a {
  color: #1976d2;
  text-decoration: none;
}

.member-website a:hover {
  text-decoration: underline;
}

/* 项目元信息样式 */
.project-meta {
  display: flex;
  gap: 12px;
  margin-top: 6px;
  font-size: 11px;
  color: #666;
}

.budget-info,
.location-info {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 日期范围样式 */
.date-range {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.date-item,
.duration {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

/* 分页容器样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.date-item i,
.duration i {
  width: 12px;
  color: #666;
}

/* 负责人信息样式 */
.leader-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.leader-name,
.leader-contact {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.leader-name i,
.leader-contact i {
  width: 12px;
  color: #666;
}

.leader-contact a {
  color: #1976d2;
  text-decoration: none;
}

.leader-contact a:hover {
  text-decoration: underline;
}

/* 参与成员样式 */
.participants-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.participant-count {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
}

.participant-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.participant-tag {
  background-color: #e3f2fd;
  color: #1565c0;
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 500;
}

.more-participants {
  background-color: #f5f5f5;
  color: #666;
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 10px;
  font-style: italic;
}

/* 进度信息样式 */
.progress-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 80px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background-color: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4caf50, #8bc34a);
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 11px;
  font-weight: 600;
  color: #333;
  text-align: center;
}

.milestones {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #666;
}

.milestones i {
  color: #ff9800;
}

.action-buttons {
  display: flex;
  gap: 5px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover {
  background-color: #0056b3;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #1e7e34;
}

.btn-info {
  background-color: #17a2b8;
  color: white;
}

.btn-info:hover {
  background-color: #117a8b;
}

.btn-warning {
  background-color: #ffc107;
  color: #212529;
}

.btn-warning:hover {
  background-color: #e0a800;
}

.btn-danger {
  background-color: #dc3545;
  color: white;
}

.btn-danger:hover {
  background-color: #c82333;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #545b62;
}

.btn-sm {
  padding: 4px 8px;
  font-size: 12px;
}

.pagination {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 20px;
}

.btn-prev,
.btn-next {
  padding: 8px 12px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-prev:hover,
.btn-next:hover {
  background-color: #f8f9fa;
}

.btn-prev:disabled,
.btn-next:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 导航菜单样式 */
.alliance-nav {
  margin-bottom: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.alliance-nav :deep(.el-menu--horizontal) {
  border-bottom: none;
  display: flex;
  justify-content: center;
}

.alliance-nav :deep(.el-menu-item) {
  font-size: 16px;
  font-weight: 500;
  height: 56px;
  line-height: 56px;
}

.alliance-nav :deep(.el-menu-item.is-active) {
  color: #409EFF;
  font-weight: 700;
}

.form-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.modal-close {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
}

.modal-close:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
  color: #333;
}

.form-input,
.form-textarea,
.form-select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-textarea {
  min-height: 80px;
  resize: vertical;
}

.form-input:focus,
.form-textarea:focus,
.form-select:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 2px rgba(0, 123, 255, 0.25);
}

@media (max-width: 768px) {
  .alliance-management {
    padding: 10px;
  }
  
  .content-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .header-actions {
    flex-direction: column;
  }
  
  .info-row {
    flex-direction: column;
    gap: 15px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }
  
  .modal-content {
    width: 95%;
    margin: 20px;
  }
}

/* 项目详情样式 */
.project-detail {
  padding: 20px;
}

/* 项目详情对话框样式 */
:deep(.project-detail-dialog .el-dialog__body) {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px;
}

:deep(.project-detail-dialog .el-dialog) {
  max-height: 90vh;
}

.project-objectives,
.project-description,
.project-achievements {
  max-height: 120px;
  overflow-y: auto;
  padding: 8px;
  background-color: #f8f9fa;
  border-radius: 4px;
  border: 1px solid #e9ecef;
  line-height: 1.5;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.project-objectives:empty,
.project-description:empty,
.project-achievements:empty {
  display: none;
}

:deep(.el-descriptions__body .el-descriptions__table .el-descriptions__cell) {
  vertical-align: top;
}

:deep(.el-progress-bar__outer) {
  background-color: #f0f0f0;
}

:deep(.el-progress-bar__inner) {
  background: linear-gradient(90deg, #67c23a, #85ce61);
}
</style>