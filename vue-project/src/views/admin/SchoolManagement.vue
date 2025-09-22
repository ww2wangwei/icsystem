<template>
  <div class="school-management">
    <!-- 页面标题 -->
    <div class="content-header">
      <h1>学校管理</h1>
    </div>

    <!-- 主要内容区域 -->
    <div class="management-container">
      <!-- 左侧内容区 -->
      <div class="content-area">
        <!-- 印尼高校管理 -->
        <div v-if="activeTab === 'indonesia'" class="tab-content">
          <div class="section-header">
            <h2>印尼高校管理</h2>
            <div class="actions">
              <button @click="showAddIndonesiaModal = true" class="btn btn-primary" title="添加印尼高校">
                <i class="fa fa-plus mr-2"></i>添加印尼高校
              </button>
              <button @click="exportIndonesiaSchools" class="btn btn-success" title="导出印尼高校数据">
                <i class="fa fa-download mr-2"></i>导出数据
              </button>
              <button @click="showImportIndonesiaModalFunc" class="btn btn-info" title="导入印尼高校数据">
                <i class="fa fa-upload mr-2"></i>导入数据
              </button>
              <div class="search-box">
                <input 
                  v-model="indonesiaSearchKeyword" 
                  type="text" 
                  placeholder="搜索印尼高校..."
                  @input="searchIndonesiaSchools"
                >
                <button class="btn-search" title="搜索"><i class="fa fa-search"></i></button>
              </div>
            </div>
          </div>

          <!-- 印尼高校列表 -->
          <div class="table-container">
            <!-- 加载状态 -->
            <div v-if="loading" class="loading-container">
              <div class="loading-spinner"></div>
              <p>正在加载印尼高校数据...</p>
            </div>
            
            <!-- 空状态 -->
            <div v-else-if="filteredIndonesiaSchools.length === 0" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-university"></i>
              </div>
              <h3>暂无印尼高校数据</h3>
              <p>{{ indonesiaSearchKeyword ? '没有找到匹配的高校' : '还没有添加任何印尼高校' }}</p>
              <button v-if="!indonesiaSearchKeyword" @click="showAddIndonesiaModal = true" class="btn btn-primary">
                <i class="fa fa-plus mr-2"></i>添加第一所印尼高校
              </button>
            </div>
            
            <!-- 数据表格 -->
            <div v-else class="enhanced-table">
              <table class="data-table">
                <thead>
                  <tr>
                    <th class="col-number">序号</th>
                    <th class="col-logo">Logo</th>
                    <th class="col-name">学校名称</th>
                    <th class="col-english-name">英文名称</th>
                    <th class="col-city">所在城市</th>
                    <th class="col-type">高校类型</th>
                    <th class="col-status">状态</th>
                    <th class="col-actions">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(school, index) in filteredIndonesiaSchools" :key="school.id" class="table-row">
                    <td class="col-number">{{ (indonesiaCurrentPage - 1) * pageSize + index + 1 }}</td>
                    <td class="col-logo">
                      <div class="enhanced-logo">
                        <img v-if="school.logoUrl" :src="school.logoUrl" :alt="school.name + 'Logo'" class="logo-img">
                        <div v-else class="logo-fallback"><i class="fas fa-university"></i></div>
                      </div>
                    </td>
                    <td class="col-name">
                      <div class="school-name-cell">
                        <span class="school-name">{{ school.name }}</span>
                        <span v-if="school.website" class="school-website">
                          <a :href="school.website" target="_blank" title="访问官网">
                            <i class="fas fa-external-link-alt"></i>
                          </a>
                        </span>
                      </div>
                    </td>
                    <td class="col-english-name">{{ school.englishName }}</td>
                    <td class="col-city">
                      <span class="city-tag">
                        <i class="fas fa-map-marker-alt"></i>
                        {{ school.city }}
                      </span>
                    </td>
                    <td class="col-type">
                      <span class="type-badge" :class="`type-${school.type}`">
                        {{ getIndonesiaSchoolTypeText(school.type) }}
                      </span>
                    </td>
                    <td class="col-status">
                      <span class="status-badge" :class="{
                        'status-active': school.status === 'active',
                        'status-inactive': school.status === 'inactive',
                        'status-pending': school.status === 'pending'
                      }">
                        <i class="status-icon" :class="{
                          'fas fa-check-circle': school.status === 'active',
                          'fas fa-times-circle': school.status === 'inactive',
                          'fas fa-clock': school.status === 'pending'
                        }"></i>
                        {{ school.status === 'active' ? '活跃' : school.status === 'inactive' ? '非活跃' : '待审核' }}
                      </span>
                    </td>
                    <td class="col-actions">
                      <div class="action-buttons">
                        <button @click="viewIndonesiaSchool(school)" class="btn-action btn-view" title="查看详情">
                          <i class="fas fa-eye"></i>
                        </button>
                        <button @click="editIndonesiaSchool(school)" class="btn-action btn-edit" title="编辑">
                          <i class="fas fa-edit"></i>
                        </button>
                        <button @click="deleteIndonesiaSchool(school.id)" class="btn-action btn-delete" title="删除">
                          <i class="fas fa-trash-alt"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- 印尼高校分页 -->
           <div v-if="filteredIndonesiaSchools.length > 0" class="pagination">
             <button 
               class="btn-prev" 
               :disabled="indonesiaCurrentPage === 1"
               @click="indonesiaCurrentPage--"
               title="上一页"
             >
               <i class="fas fa-chevron-left"></i>
             </button>
             <button 
               v-for="page in indonesiaVisiblePages" 
               :key="page"
               class="page"
               :class="{ active: page === indonesiaCurrentPage }"
               @click="indonesiaCurrentPage = page"
             >
               {{ page }}
             </button>
             <button 
               class="btn-next"
               :disabled="indonesiaCurrentPage === indonesiaTotalPages"
               @click="indonesiaCurrentPage++"
               title="下一页"
             >
               <i class="fas fa-chevron-right"></i>
             </button>
           </div>
         </div>

        <!-- 中国高校管理 -->
        <div v-if="activeTab === 'china'" class="tab-content">
          <div class="section-header">
            <h2>中国高校管理</h2>
            <div class="actions">
              <button @click="showAddChinaModal = true" class="btn btn-primary" title="添加中国高校">
                <i class="fa fa-plus mr-2"></i>添加中国高校
              </button>
              <button @click="exportChinaSchools" class="btn btn-success" title="导出中国高校数据">
                <i class="fa fa-download mr-2"></i>导出数据
              </button>
              <button @click="showImportChinaModalFunc" class="btn btn-info" title="导入中国高校数据">
                <i class="fa fa-upload mr-2"></i>导入数据
              </button>
              <div class="search-box">
                <input 
                  v-model="chinaSearchKeyword" 
                  type="text" 
                  placeholder="搜索中国高校..."
                  @input="searchChinaSchools"
                >
                <button class="btn-search" title="搜索"><i class="fa fa-search"></i></button>
              </div>
            </div>
          </div>

          <!-- 中国高校列表 -->
          <div class="table-container">
            <!-- 加载状态 -->
            <div v-if="loading" class="loading-container">
              <div class="loading-spinner"></div>
              <p>正在加载中国高校数据...</p>
            </div>
            
            <!-- 空状态 -->
            <div v-else-if="filteredChinaSchools.length === 0" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-university"></i>
              </div>
              <h3>暂无中国高校数据</h3>
              <p>{{ chinaSearchKeyword ? '没有找到匹配的高校' : '还没有添加任何中国高校' }}</p>
              <button v-if="!chinaSearchKeyword" @click="showAddChinaModal = true" class="btn btn-primary">
                <i class="fa fa-plus mr-2"></i>添加第一所中国高校
              </button>
            </div>
            
            <!-- 数据表格 -->
            <div v-else class="enhanced-table">
              <table class="data-table">
                <thead>
                  <tr>
                    <th class="col-number">序号</th>
                    <th class="col-logo">Logo</th>
                    <th class="col-name">学校名称</th>
                    <th class="col-city">所在城市</th>
                    <th class="col-level">办学层次</th>
                    <th class="col-type">学校类型</th>
                    <th class="col-status">入盟状态</th>
                    <th class="col-actions">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(school, index) in filteredChinaSchools" :key="school.id" class="table-row">
                    <td class="col-number">{{ (chinaCurrentPage - 1) * pageSize + index + 1 }}</td>
                    <td class="col-logo">
                      <div class="enhanced-logo">
                        <img v-if="school.logoUrl" :src="school.logoUrl" :alt="school.name + 'Logo'" class="logo-img">
                        <div v-else class="logo-fallback"><i class="fas fa-university"></i></div>
                      </div>
                    </td>
                    <td class="col-name">
                      <div class="school-name-cell">
                        <span class="school-name">{{ school.name }}</span>
                        <span v-if="school.website" class="school-website">
                          <a :href="school.website" target="_blank" title="访问官网">
                            <i class="fas fa-external-link-alt"></i>
                          </a>
                        </span>
                      </div>
                    </td>
                    <td class="col-city">
                      <span class="city-tag">
                        <i class="fas fa-map-marker-alt"></i>
                        {{ school.city }}
                      </span>
                    </td>
                    <td class="col-level">
                      <span class="level-badge" :class="getLevelBadgeClass(school.level)">
                        {{ getSchoolLevelText(school.level) }}
                      </span>
                    </td>
                    <td class="col-type">
                      <span class="type-badge" :class="`type-${school.type}`">
                        {{ getSchoolTypeText(school.type) }}
                      </span>
                    </td>
                    <td class="col-status">
                      <span class="status-badge" :class="{
                        'status-active': school.allianceStatus === 'joined',
                        'status-inactive': school.allianceStatus === 'not_joined',
                        'status-pending': school.allianceStatus === 'applying'
                      }">
                        <i class="status-icon" :class="{
                          'fas fa-check-circle': school.allianceStatus === 'joined',
                          'fas fa-times-circle': school.allianceStatus === 'not_joined',
                          'fas fa-clock': school.allianceStatus === 'applying'
                        }"></i>
                        {{ getAllianceStatusText(school.allianceStatus) }}
                      </span>
                    </td>
                    <td class="col-actions">
                      <div class="action-buttons">
                        <button @click="viewChinaSchool(school)" class="btn-action btn-view" title="查看详情">
                          <i class="fas fa-eye"></i>
                        </button>
                        <button @click="editChinaSchool(school)" class="btn-action btn-edit" title="编辑">
                          <i class="fas fa-edit"></i>
                        </button>
                        <button @click="deleteChinaSchool(school.id)" class="btn-action btn-delete" title="删除">
                          <i class="fas fa-trash-alt"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- 中国高校分页 -->
           <div v-if="filteredChinaSchools.length > 0" class="pagination">
             <button 
               class="btn-prev" 
               :disabled="chinaCurrentPage === 1"
               @click="chinaCurrentPage--"
               title="上一页"
             >
               <i class="fas fa-chevron-left"></i>
             </button>
             <button 
               v-for="page in chinaVisiblePages" 
               :key="page"
               class="page"
               :class="{ active: page === chinaCurrentPage }"
               @click="chinaCurrentPage = page"
             >
               {{ page }}
             </button>
             <button 
               class="btn-next"
               :disabled="chinaCurrentPage === chinaTotalPages"
               @click="chinaCurrentPage++"
               title="下一页"
             >
               <i class="fas fa-chevron-right"></i>
             </button>
           </div>
        </div>
      </div>

      <!-- 右侧导航栏 -->
      <div class="sidebar-nav">
        <div class="nav-header">
          <h3>管理导航</h3>
        </div>
        <nav class="nav-menu">
          <ul class="nav-list">
            <li class="nav-item">
              <button 
                @click="activeTab = 'indonesia'" 
                class="nav-button"
                :class="{ active: activeTab === 'indonesia' }"
              >
                <i class="fas fa-university"></i>
                <span>印尼高校管理</span>
              </button>
            </li>
            <li class="nav-item">
              <button 
                @click="activeTab = 'china'" 
                class="nav-button"
                :class="{ active: activeTab === 'china' }"
              >
                <i class="fas fa-graduation-cap"></i>
                <span>中国高校管理</span>
              </button>
            </li>
          </ul>
        </nav>
      </div>
    </div>

    <!-- 印尼高校添加/编辑模态框 -->
    <div v-if="showAddIndonesiaModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editingIndonesiaSchool ? '编辑印尼高校' : '添加印尼高校' }}</h3>
          <button @click="closeIndonesiaModal" class="modal-close" title="关闭">
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <form @submit.prevent="saveIndonesiaSchool" class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label for="indonesia-school-name">学校名称 *</label>
              <input 
                type="text" 
                id="indonesia-school-name" 
                v-model="currentIndonesiaSchool.name" 
                required
              >
            </div>
            
            <div class="form-group">
              <label for="indonesia-school-english-name">英文名称 *</label>
              <input 
                type="text" 
                id="indonesia-school-english-name" 
                v-model="currentIndonesiaSchool.englishName" 
                required
              >
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label for="indonesia-school-city">所在城市 *</label>
              <input 
                type="text" 
                id="indonesia-school-city" 
                v-model="currentIndonesiaSchool.city" 
                required
                placeholder="如：雅加达"
              >
            </div>
            
            <div class="form-group">
              <label for="indonesia-school-type">高校类型 *</label>
              <select id="indonesia-school-type" v-model="currentIndonesiaSchool.type" required>
                <option value="">请选择类型</option>
                <option value="public">公立大学</option>
                <option value="private">私立大学</option>
                <option value="vocational">职业学院</option>
                <option value="technical">技术学院</option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label for="indonesia-school-description">学校简介</label>
            <textarea 
              id="indonesia-school-description" 
              v-model="currentIndonesiaSchool.description" 
              rows="4" 
              placeholder="请输入学校简介..."
            ></textarea>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label for="indonesia-school-website">官方网站</label>
              <input 
                type="url" 
                id="indonesia-school-website" 
                v-model="currentIndonesiaSchool.website" 
                placeholder="https://"
              >
            </div>
            
            <div class="form-group">
              <label for="indonesia-school-status">状态</label>
              <select id="indonesia-school-status" v-model="currentIndonesiaSchool.status">
                <option value="active">活跃</option>
                <option value="inactive">非活跃</option>
                <option value="pending">待审核</option>
              </select>
            </div>
          </div>
          
          <!-- 联系信息 -->
          <div class="form-section">
            <h4>联系信息</h4>
            <div class="form-row">
              <div class="form-group">
                <label for="indonesia-contact-name">联系人姓名</label>
                <input 
                  type="text" 
                  id="indonesia-contact-name" 
                  v-model="currentIndonesiaSchool.contact!.name" 
                  placeholder="请输入联系人姓名"
                >
              </div>
              
              <div class="form-group">
                <label for="indonesia-contact-position">职位</label>
                <input 
                  type="text" 
                  id="indonesia-contact-position" 
                  v-model="currentIndonesiaSchool.contact!.position" 
                  placeholder="请输入职位"
                >
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label for="indonesia-contact-phone">联系电话</label>
                <input 
                  type="tel" 
                  id="indonesia-contact-phone" 
                  v-model="currentIndonesiaSchool.contact!.phone" 
                  placeholder="请输入联系电话"
                >
              </div>
              
              <div class="form-group">
                <label for="indonesia-contact-email">邮箱地址</label>
                <input 
                  type="email" 
                  id="indonesia-contact-email" 
                  v-model="currentIndonesiaSchool.contact!.email" 
                  placeholder="请输入邮箱地址"
                >
              </div>
            </div>
          </div>
          
          <div class="form-actions">
            <button type="button" @click="closeIndonesiaModal" class="btn btn-secondary">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 中国高校添加/编辑模态框 -->
    <div v-if="showAddChinaModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editingChinaSchool ? '编辑中国高校' : '添加中国高校' }}</h3>
          <button @click="closeChinaModal" class="modal-close" title="关闭">
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <form @submit.prevent="saveChinaSchool" class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label for="china-school-name">高校名称 *</label>
              <input 
                type="text" 
                id="china-school-name" 
                v-model="currentChinaSchool.name" 
                required
              >
            </div>
            
            <div class="form-group">
              <label for="china-school-city">所在城市 *</label>
              <input 
                type="text" 
                id="china-school-city" 
                v-model="currentChinaSchool.city" 
                required
                placeholder="如：广东省深圳市"
              >
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label for="china-school-level">办学层次 *</label>
              <select id="china-school-level" v-model="currentChinaSchool.level" required>
                <option value="">请选择层次</option>
                <option value="national-double-high">国双高</option>
                <option value="provincial-double-high">省双高</option>
                <option value="undergraduate">本科</option>
                <option value="vocational">高职</option>
                <option value="technical">技师学院</option>
              </select>
            </div>
            
            <div class="form-group">
              <label for="china-school-type">学校类型 *</label>
              <select id="china-school-type" v-model="currentChinaSchool.type" required>
                <option value="">请选择类型</option>
                <option value="comprehensive">综合</option>
                <option value="science-engineering">理工</option>
                <option value="finance-economics">财经</option>
                <option value="normal">师范</option>
                <option value="medical">医学</option>
                <option value="agriculture">农林</option>
                <option value="arts">艺术</option>
                <option value="language">语言</option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label for="china-overseas-needs">出海需求</label>
            <textarea 
              id="china-overseas-needs" 
              v-model="currentChinaSchool.overseasNeeds" 
              rows="3" 
              placeholder="请描述学校的海外发展需求..."
            ></textarea>
          </div>
          
          <div class="form-group">
            <label for="china-cooperation-needs">合作需求</label>
            <textarea 
              id="china-cooperation-needs" 
              v-model="currentChinaSchool.cooperationNeeds" 
              rows="3" 
              placeholder="请描述具体的合作专业和需求..."
            ></textarea>
          </div>
          
          <div class="form-group">
            <label for="china-joint-training-needs">联合培养学生需求</label>
            <textarea 
              id="china-joint-training-needs" 
              v-model="currentChinaSchool.jointTrainingNeeds" 
              rows="3" 
              placeholder="请描述联合培养学生需求，如交换生项目、双学位项目、实习实训等"
            ></textarea>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label for="china-school-website">官方网站</label>
              <input 
                type="url" 
                id="china-school-website" 
                v-model="currentChinaSchool.website" 
                placeholder="https://"
              >
            </div>
            
            <div class="form-group">
              <label for="china-alliance-status">入盟状态</label>
              <select id="china-alliance-status" v-model="currentChinaSchool.allianceStatus">
                <option value="joined">已入盟</option>
                <option value="not_joined">未入盟</option>
                <option value="applying">申请中</option>
              </select>
            </div>
          </div>
          
          <div class="form-actions">
            <button type="button" @click="closeChinaModal" class="btn btn-secondary">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 成功消息提示 -->
    <div v-if="showSuccessMessage" class="message-overlay">
      <div class="message-box success-message">
        <div class="message-icon">
          <i class="fas fa-check-circle"></i>
        </div>
        <div class="message-content">
          <h4>操作成功</h4>
          <p>{{ successMessage }}</p>
        </div>
        <button @click="hideSuccessMessage" class="message-close">
          <i class="fas fa-times"></i>
        </button>
      </div>
    </div>
    
    <!-- 错误消息提示 -->
    <div v-if="showErrorMessage" class="message-overlay">
      <div class="message-box error-message">
        <div class="message-icon">
          <i class="fas fa-exclamation-circle"></i>
        </div>
        <div class="message-content">
          <h4>操作失败</h4>
          <p>{{ errorMessage }}</p>
        </div>
        <button @click="hideErrorMessage" class="message-close">
          <i class="fas fa-times"></i>
        </button>
      </div>
    </div>
    
    <!-- 印尼高校导入模态框 -->
    <div v-if="showImportIndonesiaModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>导入印尼高校数据</h3>
          <button @click="closeImportIndonesiaModal" class="modal-close" title="关闭">
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="import-section">
            <div class="import-instructions">
              <h4><i class="fa fa-info-circle"></i> 导入说明</h4>
              <ul>
                <li>请选择Excel文件（.xlsx格式）</li>
                <li>文件大小不超过10MB</li>
                <li>请确保数据格式正确，可先下载模板参考</li>
                <li>重复的学校名称将被跳过</li>
              </ul>
            </div>
            
            <div class="template-download">
              <button @click="downloadIndonesiaTemplate" class="btn btn-outline">
                <i class="fa fa-download mr-2"></i>下载导入模板
              </button>
            </div>
            
            <div class="file-upload">
              <label for="indonesia-import-file" class="upload-label">
                <i class="fa fa-cloud-upload-alt"></i>
                <span v-if="!indonesiaImportFile">点击选择文件或拖拽文件到此处</span>
                <span v-else>{{ indonesiaImportFile.name }}</span>
              </label>
              <input 
                type="file" 
                id="indonesia-import-file" 
                @change="handleIndonesiaFileSelect" 
                accept=".xlsx,.xls"
                style="display: none;"
              >
            </div>
          </div>
          
          <div class="form-actions">
            <button type="button" @click="closeImportIndonesiaModal" class="btn btn-secondary">取消</button>
            <button 
              type="button" 
              @click="importIndonesiaSchools" 
              class="btn btn-primary"
              :disabled="!indonesiaImportFile || indonesiaImportLoading"
            >
              <i v-if="indonesiaImportLoading" class="fa fa-spinner fa-spin mr-2"></i>
              <i v-else class="fa fa-upload mr-2"></i>
              {{ indonesiaImportLoading ? '导入中...' : '开始导入' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 中国高校导入模态框 -->
    <div v-if="showImportChinaModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>导入中国高校数据</h3>
          <button @click="closeImportChinaModal" class="modal-close" title="关闭">
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="import-section">
            <div class="import-instructions">
              <h4><i class="fa fa-info-circle"></i> 导入说明</h4>
              <ul>
                <li>请选择Excel文件（.xlsx格式）</li>
                <li>文件大小不超过10MB</li>
                <li>请确保数据格式正确，可先下载模板参考</li>
                <li>重复的学校名称将被跳过</li>
              </ul>
            </div>
            
            <div class="template-download">
              <button @click="downloadChinaTemplate" class="btn btn-outline">
                <i class="fa fa-download mr-2"></i>下载导入模板
              </button>
            </div>
            
            <div class="file-upload">
              <label for="china-import-file" class="upload-label">
                <i class="fa fa-cloud-upload-alt"></i>
                <span v-if="!chinaImportFile">点击选择文件或拖拽文件到此处</span>
                <span v-else>{{ chinaImportFile.name }}</span>
              </label>
              <input 
                type="file" 
                id="china-import-file" 
                @change="handleChinaFileSelect" 
                accept=".xlsx,.xls"
                style="display: none;"
              >
            </div>
          </div>
          
          <div class="form-actions">
            <button type="button" @click="closeImportChinaModal" class="btn btn-secondary">取消</button>
            <button 
              type="button" 
              @click="importChinaSchools" 
              class="btn btn-primary"
              :disabled="!chinaImportFile || chinaImportLoading"
            >
              <i v-if="chinaImportLoading" class="fa fa-spinner fa-spin mr-2"></i>
              <i v-else class="fa fa-upload mr-2"></i>
              {{ chinaImportLoading ? '导入中...' : '开始导入' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 确认对话框 -->
    <div v-if="showConfirmDialog" class="dialog-overlay">
      <div class="confirm-dialog">
        <div class="dialog-header">
          <h4>确认操作</h4>
        </div>
        <div class="dialog-content">
          <div class="dialog-icon">
            <i class="fas fa-question-circle"></i>
          </div>
          <p>{{ confirmDialogData?.message || '确定要执行此操作吗？' }}</p>
        </div>
        <div class="dialog-actions">
          <button @click="cancelConfirm" class="btn btn-secondary">
            取消
          </button>
          <button @click="executeConfirm" class="btn btn-danger">
            确认
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useRouter } from 'vue-router'
import Pagination from '@/components/Pagination.vue'

// 印尼高校接口定义
interface IndonesiaSchool {
  id: number
  name: string
  englishName: string
  city: string
  type: string
  status: 'active' | 'inactive' | 'pending'
  website?: string
  description?: string
  logoUrl?: string
  contactName?: string
  contactPosition?: string
  contactPhone?: string
  contactEmail?: string
  contact?: {
    name: string
    position: string
    phone: string
    email: string
  }
}

// 中国高校接口定义
interface ChinaSchool {
  id: number
  name: string
  city: string
  level: string
  type: string
  overseasNeeds: string
  cooperationNeeds: string
  jointTrainingNeeds?: string
  allianceStatus: 'joined' | 'not_joined' | 'applying'
  website?: string
  logoUrl?: string
}

const adminAuthStore = useAdminAuthStore()
const router = useRouter()

// 响应式数据
const activeTab = ref<'indonesia' | 'china'>('indonesia')
const pageSize = ref<number>(5)
const loading = ref<boolean>(false)
const showSuccessMessage = ref<boolean>(false)
const showErrorMessage = ref<boolean>(false)
const successMessage = ref<string>('')
const errorMessage = ref<string>('')
const showConfirmDialog = ref<boolean>(false)
const confirmDialogData = ref<any>(null)

// 印尼高校数据
const indonesiaSchools = ref<IndonesiaSchool[]>([])
const indonesiaSearchKeyword = ref<string>('')
const indonesiaCurrentPage = ref<number>(1)
const showAddIndonesiaModal = ref<boolean>(false)
const showImportIndonesiaModal = ref<boolean>(false)
const editingIndonesiaSchool = ref<IndonesiaSchool | null>(null)
const currentIndonesiaSchool = ref<Partial<IndonesiaSchool>>({
  name: '',
  englishName: '',
  city: '',
  type: '',
  status: 'active',
  website: '',
  description: '',
  contact: {
    name: '',
    position: '',
    phone: '',
    email: ''
  }
})
const indonesiaImportFile = ref<File | null>(null)
const indonesiaImportLoading = ref<boolean>(false)

// 中国高校数据
const chinaSchools = ref<ChinaSchool[]>([])
const chinaSearchKeyword = ref<string>('')
const chinaCurrentPage = ref<number>(1)
const showAddChinaModal = ref<boolean>(false)
const showImportChinaModal = ref<boolean>(false)
const editingChinaSchool = ref<ChinaSchool | null>(null)
const currentChinaSchool = ref<Partial<ChinaSchool>>({
  name: '',
  city: '',
  level: '',
  type: '',
  overseasNeeds: '',
  cooperationNeeds: '',
  jointTrainingNeeds: '',
  allianceStatus: 'not_joined',
  website: ''
})
const chinaImportFile = ref<File | null>(null)
const chinaImportLoading = ref<boolean>(false)

// 印尼高校计算属性
const filteredIndonesiaSchools = computed(() => {
  let filtered = indonesiaSchools.value
  
  if (indonesiaSearchKeyword.value) {
    const query = indonesiaSearchKeyword.value.toLowerCase()
    filtered = filtered.filter(school => 
      school.name.toLowerCase().includes(query) ||
      school.englishName.toLowerCase().includes(query) ||
      school.city.toLowerCase().includes(query)
    )
  }
  
  return filtered
})

const indonesiaTotalPages = computed(() => {
  return Math.ceil(filteredIndonesiaSchools.value.length / pageSize.value)
})

const indonesiaVisiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, indonesiaCurrentPage.value - 2)
  const end = Math.min(indonesiaTotalPages.value, start + 4)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

// 中国高校计算属性
const filteredChinaSchools = computed(() => {
  let filtered = chinaSchools.value
  
  if (chinaSearchKeyword.value) {
    const query = chinaSearchKeyword.value.toLowerCase()
    filtered = filtered.filter(school => 
      school.name.toLowerCase().includes(query) ||
      school.city.toLowerCase().includes(query) ||
      school.overseasNeeds.toLowerCase().includes(query) ||
      school.cooperationNeeds.toLowerCase().includes(query)
    )
  }
  
  return filtered
})

const chinaTotalPages = computed(() => {
  return Math.ceil(filteredChinaSchools.value.length / pageSize.value)
})

const chinaVisiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, chinaCurrentPage.value - 2)
  const end = Math.min(chinaTotalPages.value, start + 4)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

// 方法
const loadIndonesiaSchools = async () => {
  try {
    loading.value = true
    
    // 检查管理员token是否存在
    if (!adminAuthStore.adminToken) {
      console.warn('管理员token不存在，尝试从localStorage恢复')
      await adminAuthStore.restoreFromStorage()
      
      if (!adminAuthStore.adminToken) {
        showError('管理员未登录，请重新登录')
        router.push('/admin/login')
        return
      }
    }
    
    console.log('正在调用印尼高校API...')
    // 调用真实API获取印尼高校数据
    const response = await fetch('http://localhost:8080/api/schools/indonesia/page?page=1&size=100', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    console.log('印尼高校API响应状态:', response.status)
    
    if (response.ok) {
      const result = await response.json()
      console.log('印尼高校API响应数据:', result)
      
      if (result.code === 200 && result.data && result.data.records) {
        indonesiaSchools.value = result.data.records.map((item: any) => ({
          id: item.id,
          name: item.name,
          englishName: item.englishName || '',
          city: item.city || item.address || '',
          type: item.schoolNature || 'public',
          status: item.status || 'active',
          website: item.website || '',
          description: item.description || ''
        }))
        console.log('成功加载印尼高校数据，数量:', indonesiaSchools.value.length)
      } else {
        console.error('印尼高校API返回错误:', result)
        showError('获取印尼高校数据失败：' + (result.message || '未知错误'))
      }
    } else {
      const errorText = await response.text()
      console.error('印尼高校API HTTP错误:', response.status, errorText)
      
      if (response.status === 401) {
        showError('管理员token已过期，请重新登录')
        adminAuthStore.logout()
        router.push('/admin/login')
      } else {
        showError('获取印尼高校数据失败：HTTP ' + response.status)
      }
    }
  } catch (error) {
    console.error('加载印尼高校数据失败:', error)
    showError('加载印尼高校数据失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

const loadChinaSchools = async () => {
  try {
    loading.value = true
    
    // 检查管理员token是否存在
    if (!adminAuthStore.adminToken) {
      console.warn('管理员token不存在，尝试从localStorage恢复')
      await adminAuthStore.restoreFromStorage()
      
      if (!adminAuthStore.adminToken) {
        showError('管理员未登录，请重新登录')
        router.push('/admin/login')
        return
      }
    }
    
    console.log('正在调用中国高校API...')
    // 调用真实API获取中国高校数据
    const response = await fetch('http://localhost:8080/api/schools/china/page?page=1&size=100', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    console.log('中国高校API响应状态:', response.status)
    
    if (response.ok) {
      const result = await response.json()
      console.log('中国高校API响应数据:', result)
      
      if (result.code === 200 && result.data && result.data.records) {
        chinaSchools.value = result.data.records.map((item: any) => ({
          id: item.id,
          name: item.name,
          city: item.city || item.province || '',
          level: item.level || 'vocational',
          type: item.type || 'comprehensive',
          overseasNeeds: item.overseasNeeds || '',
          cooperationNeeds: item.cooperationProjects || item.cooperationNeeds || '',
          allianceStatus: item.allianceStatus || 'not_joined',
          website: item.website || '',
          logo: item.logoUrl || ''
        }))
        console.log('成功加载中国高校数据，数量:', chinaSchools.value.length)
      } else {
        console.error('中国高校API返回错误:', result)
        showError('获取中国高校数据失败：' + (result.message || '未知错误'))
      }
    } else {
      const errorText = await response.text()
      console.error('中国高校API HTTP错误:', response.status, errorText)
      
      if (response.status === 401) {
        showError('管理员token已过期，请重新登录')
        adminAuthStore.logout()
        router.push('/admin/login')
      } else {
        showError('获取中国高校数据失败：HTTP ' + response.status)
      }
    }
  } catch (error) {
    console.error('加载中国高校数据失败:', error)
    showError('加载中国高校数据失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

const getSchoolAbbr = (name: string) => {
  if (name.length <= 3) return name
  return name.substring(0, 3)
}

const getIndonesiaSchoolTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    public: '公立大学',
    private: '私立大学',
    vocational: '职业学院',
    technical: '技术学院'
  }
  return typeMap[type] || type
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

const getLevelBadgeClass = (level: string) => {
  const classMap: Record<string, string> = {
    'national-double-high': 'status-active',
    'provincial-double-high': 'status-active',
    'undergraduate': 'badge-info',
    'vocational': 'badge-secondary',
    'technical': 'badge-warning'
  }
  return classMap[level] || 'badge-default'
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

// 印尼高校方法
const searchIndonesiaSchools = () => {
  indonesiaCurrentPage.value = 1
}

const handleIndonesiaPageChange = (page: number) => {
  indonesiaCurrentPage.value = page
}

const viewIndonesiaSchool = (school: IndonesiaSchool) => {
  console.log('查看印尼高校:', school)
}

const editIndonesiaSchool = (school: IndonesiaSchool) => {
  editingIndonesiaSchool.value = school
  currentIndonesiaSchool.value = {
    ...school,
    contact: {
      name: school.contactName || '',
      position: school.contactPosition || '',
      phone: school.contactPhone || '',
      email: school.contactEmail || ''
    }
  }
  showAddIndonesiaModal.value = true
}

const saveIndonesiaSchool = async () => {
  try {
    if (editingIndonesiaSchool.value) {
      const school = indonesiaSchools.value.find(s => s.id === editingIndonesiaSchool.value!.id)
      if (school) {
        Object.assign(school, currentIndonesiaSchool.value)
      }
    } else {
      const newId = Math.max(...indonesiaSchools.value.map(s => s.id)) + 1
      indonesiaSchools.value.unshift({
        id: newId,
        ...currentIndonesiaSchool.value
      } as IndonesiaSchool)
    }
    
    closeIndonesiaModal()
    console.log('印尼高校保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const closeIndonesiaModal = () => {
  showAddIndonesiaModal.value = false
  editingIndonesiaSchool.value = null
  currentIndonesiaSchool.value = {
    name: '',
    englishName: '',
    city: '',
    type: '',
    status: 'active',
    website: '',
    description: '',
    contact: {
      name: '',
      position: '',
      phone: '',
      email: ''
    }
  }
}

const deleteIndonesiaSchool = (schoolId: number) => {
  const school = indonesiaSchools.value.find(s => s.id === schoolId)
  const schoolName = school?.name || '该高校'
  
  showConfirm(`确定要删除印尼高校"${schoolName}"吗？此操作不可撤销。`, async () => {
    try {
      loading.value = true
      // 删除API调用待实现
      // await deleteIndonesiaSchoolAPI(schoolId)
      
      // 模拟API调用
      await new Promise(resolve => setTimeout(resolve, 1000))
      
      // 从本地数据中移除
      const index = indonesiaSchools.value.findIndex(s => s.id === schoolId)
      if (index > -1) {
        indonesiaSchools.value.splice(index, 1)
      }
      
      showSuccess(`印尼高校"${schoolName}"已成功删除`)
    } catch (error) {
      console.error('删除印尼高校失败:', error)
      showError('删除印尼高校失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}

// 中国高校方法
const searchChinaSchools = () => {
  chinaCurrentPage.value = 1
}

// 消息提示函数
const showSuccess = (message: string) => {
  successMessage.value = message
  showSuccessMessage.value = true
  setTimeout(() => {
    hideSuccessMessage()
  }, 3000)
}

const showError = (message: string) => {
  errorMessage.value = message
  showErrorMessage.value = true
  setTimeout(() => {
    hideErrorMessage()
  }, 5000)
}

const hideSuccessMessage = () => {
  showSuccessMessage.value = false
  successMessage.value = ''
}

const hideErrorMessage = () => {
  showErrorMessage.value = false
  errorMessage.value = ''
}

// 确认对话框函数
const showConfirm = (message: string, callback: () => void) => {
  confirmDialogData.value = {
    message,
    callback
  }
  showConfirmDialog.value = true
}

const cancelConfirm = () => {
  showConfirmDialog.value = false
  confirmDialogData.value = null
}

const executeConfirm = () => {
  if (confirmDialogData.value?.callback) {
    confirmDialogData.value.callback()
  }
  showConfirmDialog.value = false
  confirmDialogData.value = null
}

const viewChinaSchool = (school: ChinaSchool) => {
  console.log('查看中国高校:', school)
}

const editChinaSchool = (school: ChinaSchool) => {
  editingChinaSchool.value = school
  currentChinaSchool.value = { ...school }
  showAddChinaModal.value = true
}

const saveChinaSchool = async () => {
  try {
    if (editingChinaSchool.value) {
      const school = chinaSchools.value.find(s => s.id === editingChinaSchool.value!.id)
      if (school) {
        Object.assign(school, currentChinaSchool.value)
      }
    } else {
      const newId = Math.max(...chinaSchools.value.map(s => s.id)) + 1
      chinaSchools.value.unshift({
        id: newId,
        ...currentChinaSchool.value
      } as ChinaSchool)
    }
    
    closeChinaModal()
    console.log('中国高校保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const closeChinaModal = () => {
  showAddChinaModal.value = false
  editingChinaSchool.value = null
  currentChinaSchool.value = {
    name: '',
    city: '',
    level: '',
    type: '',
    overseasNeeds: '',
    cooperationNeeds: '',
    allianceStatus: 'not_joined',
    website: ''
  }
}

const deleteChinaSchool = (schoolId: number) => {
  const school = chinaSchools.value.find(s => s.id === schoolId)
  const schoolName = school?.name || '该高校'
  
  showConfirm(`确定要删除中国高校"${schoolName}"吗？此操作不可撤销。`, async () => {
    try {
      loading.value = true
      // 删除API调用待实现
      // await deleteChinaSchoolAPI(schoolId)
      
      // 模拟API调用
      await new Promise(resolve => setTimeout(resolve, 1000))
      
      // 从本地数据中移除
      const index = chinaSchools.value.findIndex(s => s.id === schoolId)
      if (index > -1) {
        chinaSchools.value.splice(index, 1)
      }
      
      showSuccess(`中国高校"${schoolName}"已成功删除`)
    } catch (error) {
      console.error('删除中国高校失败:', error)
      showError('删除中国高校失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}

// 导出功能方法
const exportIndonesiaSchools = async () => {
  try {
    loading.value = true
    
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    const response = await fetch('http://localhost:8080/api/schools/indonesia/export', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `印尼高校数据_${new Date().toISOString().split('T')[0]}.xlsx`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
      
      showSuccess('印尼高校数据导出成功')
    } else {
      const errorText = await response.text()
      showError('导出失败：' + errorText)
    }
  } catch (error) {
    console.error('导出印尼高校数据失败:', error)
    showError('导出失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

const exportChinaSchools = async () => {
  try {
    loading.value = true
    
    // 首先尝试恢复登录状态
    if (!adminAuthStore.adminToken) {
      console.log('没有token，尝试从存储恢复...')
      await adminAuthStore.restoreFromStorage()
    }
    
    // 如果仍然没有token，提示用户登录
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    console.log('当前token:', adminAuthStore.adminToken ? `${adminAuthStore.adminToken.substring(0, 20)}...` : 'null')
    console.log('当前用户:', adminAuthStore.adminUser)
    
    const makeRequest = async (token: string) => {
      console.log('发送导出请求，使用token:', token ? `${token.substring(0, 20)}...` : 'null')
      const timestamp = Date.now()
      return await fetch(`http://localhost:8080/api/schools/china/export?_t=${timestamp}`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      })
    }
    
    let response = await makeRequest(adminAuthStore.adminToken)
    console.log('首次请求响应状态:', response.status)
    
    // 如果返回401，尝试刷新token
    if (response.status === 401) {
      console.log('Token可能已过期，尝试刷新...')
      const oldToken = adminAuthStore.adminToken
      const refreshSuccess = await adminAuthStore.refreshAdminToken()
      
      console.log('Token刷新结果:', refreshSuccess)
      console.log('刷新前token:', oldToken ? `${oldToken.substring(0, 20)}...` : 'null')
      console.log('刷新后token:', adminAuthStore.adminToken ? `${adminAuthStore.adminToken.substring(0, 20)}...` : 'null')
      
      if (refreshSuccess && adminAuthStore.adminToken) {
        console.log('Token刷新成功，重新发送请求')
        // 等待一小段时间确保token更新完成
        await new Promise(resolve => setTimeout(resolve, 100))
        response = await makeRequest(adminAuthStore.adminToken)
        console.log('刷新token后请求响应状态:', response.status)
      } else {
        showError('登录已过期，请重新登录')
        // 清除过期的登录状态
        await adminAuthStore.logout()
        return
      }
    }
    
    if (response.ok) {
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `中国高校数据_${new Date().toISOString().split('T')[0]}.xlsx`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
      
      showSuccess('中国高校数据导出成功')
    } else if (response.status === 403) {
      showError('权限不足，需要管理员或超级管理员权限')
    } else if (response.status === 401) {
      showError('认证失败，请重新登录')
      await adminAuthStore.logout()
    } else {
      const errorText = await response.text()
      showError(`导出失败：${errorText || '未知错误'}`)
    }
  } catch (error) {
    console.error('导出中国高校数据失败:', error)
    showError('导出失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// 导入功能方法
 const showImportIndonesiaModalFunc = () => {
   showImportIndonesiaModal.value = true
 }
 
 const closeImportIndonesiaModal = () => {
   showImportIndonesiaModal.value = false
   indonesiaImportFile.value = null
   indonesiaImportLoading.value = false
 }
 
 const showImportChinaModalFunc = () => {
   showImportChinaModal.value = true
 }
 
 const closeImportChinaModal = () => {
   showImportChinaModal.value = false
   chinaImportFile.value = null
   chinaImportLoading.value = false
 }

const handleIndonesiaFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files.length > 0) {
    const file = target.files[0]
    if (file.size > 10 * 1024 * 1024) {
      showError('文件大小不能超过10MB')
      return
    }
    indonesiaImportFile.value = file
  }
}

const handleChinaFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files.length > 0) {
    const file = target.files[0]
    if (file.size > 10 * 1024 * 1024) {
      showError('文件大小不能超过10MB')
      return
    }
    chinaImportFile.value = file
  }
}

const downloadIndonesiaTemplate = async () => {
  try {
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    const response = await fetch('http://localhost:8080/api/schools/indonesia/template', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`
      }
    })
    
    if (response.ok) {
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '印尼高校导入模板.xlsx'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } else {
      showError('下载模板失败')
    }
  } catch (error) {
    console.error('下载印尼高校模板失败:', error)
    showError('下载模板失败，请检查网络连接')
  }
}

const downloadChinaTemplate = async () => {
  try {
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    const response = await fetch('http://localhost:8080/api/schools/china/template', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`
      }
    })
    
    if (response.ok) {
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '中国高校导入模板.xlsx'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } else {
      showError('下载模板失败')
    }
  } catch (error) {
    console.error('下载中国高校模板失败:', error)
    showError('下载模板失败，请检查网络连接')
  }
}

const importIndonesiaSchools = async () => {
  if (!indonesiaImportFile.value) {
    showError('请选择要导入的文件')
    return
  }
  
  try {
    indonesiaImportLoading.value = true
    
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    const formData = new FormData()
    formData.append('file', indonesiaImportFile.value)
    
    const response = await fetch('http://localhost:8080/api/schools/indonesia/import', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`
      },
      body: formData
    })
    
    if (response.ok) {
      const result = await response.json()
      if (result.code === 200) {
        showSuccess(`导入成功！共导入 ${result.data.successCount} 条数据，跳过 ${result.data.skipCount} 条重复数据`)
        closeImportIndonesiaModal()
        await loadIndonesiaSchools() // 重新加载数据
      } else {
        showError('导入失败：' + result.message)
      }
    } else {
      const errorText = await response.text()
      showError('导入失败：' + errorText)
    }
  } catch (error) {
    console.error('导入印尼高校数据失败:', error)
    showError('导入失败，请检查网络连接')
  } finally {
    indonesiaImportLoading.value = false
  }
}

const importChinaSchools = async () => {
  if (!chinaImportFile.value) {
    showError('请选择要导入的文件')
    return
  }
  
  try {
    chinaImportLoading.value = true
    
    if (!adminAuthStore.adminToken) {
      showError('管理员未登录，请重新登录')
      return
    }
    
    const formData = new FormData()
    formData.append('file', chinaImportFile.value)
    
    const response = await fetch('http://localhost:8080/api/schools/china/import', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${adminAuthStore.adminToken}`
      },
      body: formData
    })
    
    if (response.ok) {
      const result = await response.json()
      if (result.code === 200) {
        showSuccess(`导入成功！共导入 ${result.data.successCount} 条数据，跳过 ${result.data.skipCount} 条重复数据`)
        closeImportChinaModal()
        await loadChinaSchools() // 重新加载数据
      } else {
        showError('导入失败：' + result.message)
      }
    } else {
      const errorText = await response.text()
      showError('导入失败：' + errorText)
    }
  } catch (error) {
    console.error('导入中国高校数据失败:', error)
    showError('导入失败，请检查网络连接')
  } finally {
    chinaImportLoading.value = false
  }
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
 * 获取入盟状态的中文文本
 */
const getAllianceStatusText = (status: string) => {
  const statusMap = {
    'joined': '已入盟',
    'not_joined': '未入盟',
    'applying': '申请中',
    'JOINED': '已入盟',
    'NOT_JOINED': '未入盟',
    'APPLYING': '申请中'
  }
  return statusMap[status as keyof typeof statusMap] || status
}

/**
 * 组件挂载时的初始化操作
 */
onMounted(async () => {
  await checkAdminAccess()
  loadIndonesiaSchools()
  loadChinaSchools()
})
</script>

<style scoped>
@import '@/assets/css/admin.css';

.school-management {
  padding: 30px;
}

.management-container {
  display: flex;
  gap: 30px;
  min-height: 600px;
}

.content-area {
  flex: 1;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.sidebar-nav {
  width: 280px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  height: fit-content;
}

.nav-header {
  padding: 20px;
  border-bottom: 1px solid #e9ecef;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 8px 8px 0 0;
}

.nav-header h3 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 600;
}

.nav-menu {
  padding: 20px 0;
}

.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  margin-bottom: 5px;
}

.nav-button {
  width: 100%;
  padding: 15px 20px;
  border: none;
  background: transparent;
  color: #666;
  text-align: left;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 0.95rem;
  border-left: 3px solid transparent;
}

.nav-button:hover {
  background: #f8f9fa;
  color: #333;
  border-left-color: #667eea;
}

.nav-button.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  color: #667eea;
  border-left-color: #667eea;
  font-weight: 600;
}

.nav-button i {
  font-size: 1.1rem;
  width: 20px;
  text-align: center;
}

.tab-content {
  padding: 0;
}

.section-header {
  padding: 20px 30px;
  border-bottom: 1px solid #e9ecef;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f8f9fa;
}

.section-header h2 {
  margin: 0;
  font-size: 1.5rem;
  color: #333;
  font-weight: 600;
}

.actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.table-container {
  padding: 0;
  margin: 0;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 空状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
  color: #666;
}

.empty-icon {
  font-size: 64px;
  color: #ddd;
  margin-bottom: 20px;
}

.empty-state h3 {
  margin: 0 0 12px 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.empty-state p {
  margin: 0 0 24px 0;
  font-size: 14px;
  color: #666;
}

/* 增强的表格样式 */
.enhanced-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.data-table th {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  padding: 16px 12px;
  text-align: left;
  font-weight: 600;
  color: #495057;
  border-bottom: 2px solid #dee2e6;
  white-space: nowrap;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.data-table td {
  padding: 16px 12px;
  border-bottom: 1px solid #f1f3f4;
  vertical-align: middle;
}

.table-row {
  transition: all 0.2s ease;
}

.table-row:hover {
  background-color: #f8f9fa;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 列宽控制 */
.col-number { width: 60px; }
.col-logo { width: 80px; }
.col-name { min-width: 200px; }
.col-english-name { min-width: 180px; }
.col-city { width: 120px; }
.col-type { width: 120px; }
.col-level { width: 120px; }
.col-status { width: 100px; }
.col-actions { width: 140px; }

/* Logo样式增强 */
.enhanced-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
}

.logo-img {
  width: 44px;
  height: 44px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #f1f3f4;
  transition: all 0.2s ease;
}

.logo-img:hover {
  border-color: #667eea;
  transform: scale(1.05);
}

.logo-fallback {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 学校名称单元格 */
.school-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.school-name {
  font-weight: 600;
  color: #333;
}

.school-website a {
  color: #667eea;
  text-decoration: none;
  font-size: 12px;
  opacity: 0.7;
  transition: opacity 0.2s ease;
}

.school-website a:hover {
  opacity: 1;
}

/* 城市标签 */
.city-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: #f8f9fa;
  border-radius: 12px;
  font-size: 12px;
  color: #666;
}

.city-tag i {
  font-size: 10px;
  color: #999;
}

/* 类型和级别徽章 */
.type-badge, .level-badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
  text-align: center;
  min-width: 60px;
}

.type-badge {
  background: #e3f2fd;
  color: #1565c0;
}

.type-public {
  background: #e8f5e8;
  color: #2e7d32;
}

.type-private {
  background: #fff3e0;
  color: #ef6c00;
}

.type-vocational {
  background: #f3e5f5;
  color: #7b1fa2;
}

.type-technical {
  background: #e1f5fe;
  color: #0277bd;
}

.type-comprehensive {
  background: #f1f8e9;
  color: #558b2f;
}

.type-science-engineering {
  background: #e8eaf6;
  color: #3f51b5;
}

.type-finance-economics {
  background: #fff8e1;
  color: #f57c00;
}

.type-normal {
  background: #fce4ec;
  color: #c2185b;
}

.type-medical {
  background: #ffebee;
  color: #d32f2f;
}

.type-agriculture {
  background: #e8f5e8;
  color: #388e3c;
}

.type-arts {
  background: #f3e5f5;
  color: #7b1fa2;
}

.type-language {
  background: #e0f2f1;
  color: #00695c;
}

.level-badge {
  background: #f1f8e9;
  color: #558b2f;
}

.badge-info {
  background: #e3f2fd;
  color: #1565c0;
}

.badge-secondary {
  background: #f5f5f5;
  color: #6c757d;
}

.badge-warning {
  background: #fff8e1;
  color: #f57c00;
}

.badge-default {
  background: #f8f9fa;
  color: #495057;
}

/* 状态徽章增强 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  min-width: 80px;
  justify-content: center;
}

.status-active {
  background: #e8f5e8;
  color: #2e7d32;
}

.status-inactive {
  background: #ffebee;
  color: #c62828;
}

.status-pending {
  background: #fff8e1;
  color: #f57c00;
}

.status-icon {
  font-size: 10px;
}

/* 操作按钮增强 */
.action-buttons {
  display: flex;
  gap: 6px;
  justify-content: center;
}

.btn-action {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-view {
  background: #e3f2fd;
  color: #1565c0;
}

.btn-view:hover {
  background: #1565c0;
  color: white;
  transform: translateY(-1px);
}

.btn-edit {
  background: #fff8e1;
  color: #f57c00;
}

.btn-edit:hover {
  background: #f57c00;
  color: white;
  transform: translateY(-1px);
}

.btn-delete {
  background: #ffebee;
  color: #c62828;
}

.btn-delete:hover {
  background: #c62828;
  color: white;
  transform: translateY(-1px);
}

.table-logo {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  background: #f8f9fa;
  border: 1px solid #e9ecef;
}

.table-logo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.table-logo-fallback {
  font-size: 0.8rem;
  font-weight: 600;
  color: #666;
}

.overseas-needs,
.cooperation-needs {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.overseas-needs:hover,
.cooperation-needs:hover {
  white-space: normal;
  overflow: visible;
  background: #f8f9fa;
  padding: 5px;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  position: relative;
  z-index: 10;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .management-container {
    flex-direction: column;
  }
  
  .sidebar-nav {
    width: 100%;
    order: -1;
  }
  
  .nav-menu {
    padding: 10px 0;
  }
  
  .nav-list {
    display: flex;
    overflow-x: auto;
    padding: 0 10px;
  }
  
  .nav-item {
    margin-bottom: 0;
    margin-right: 10px;
    flex-shrink: 0;
  }
  
  .nav-button {
    white-space: nowrap;
    padding: 10px 20px;
    border-radius: 6px;
    border-left: none;
    border-bottom: 3px solid transparent;
  }
  
  .nav-button:hover,
  .nav-button.active {
    border-left: none;
    border-bottom-color: #667eea;
  }
  
  .col-english-name {
    display: none;
  }
}

@media (max-width: 768px) {
  .school-management {
    padding: 15px;
  }
  
  .management-container {
    gap: 15px;
  }
  
  .section-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
    padding: 15px 20px;
  }
  
  .actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .search-box {
    width: 100%;
  }
  
  .search-box input {
    width: 100%;
  }
  
  .col-city,
  .col-type {
    display: none;
  }
  
  .btn-action {
    width: 28px;
    height: 28px;
    font-size: 10px;
  }
  
  .empty-state {
    padding: 40px 20px;
  }
  
  .empty-icon {
     font-size: 48px;
   }
 }
 
 /* 消息提示样式 */
 .message-overlay {
   position: fixed;
   top: 0;
   left: 0;
   right: 0;
   bottom: 0;
   background: rgba(0, 0, 0, 0.5);
   display: flex;
   align-items: center;
   justify-content: center;
   z-index: 9999;
   animation: fadeIn 0.3s ease;
 }
 
 .message-box {
   background: white;
   border-radius: 12px;
   padding: 24px;
   max-width: 400px;
   width: 90%;
   box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
   display: flex;
   align-items: center;
   gap: 16px;
   position: relative;
   animation: slideIn 0.3s ease;
 }
 
 .success-message {
   border-left: 4px solid #4caf50;
 }
 
 .error-message {
   border-left: 4px solid #f44336;
 }
 
 .message-icon {
   font-size: 24px;
   flex-shrink: 0;
 }
 
 .success-message .message-icon {
   color: #4caf50;
 }
 
 .error-message .message-icon {
   color: #f44336;
 }
 
 .message-content h4 {
   margin: 0 0 8px 0;
   font-size: 16px;
   font-weight: 600;
 }
 
 .message-content p {
   margin: 0;
   font-size: 14px;
   color: #666;
   line-height: 1.4;
 }
 
 .message-close {
   position: absolute;
   top: 12px;
   right: 12px;
   background: none;
   border: none;
   font-size: 16px;
   color: #999;
   cursor: pointer;
   padding: 4px;
   border-radius: 4px;
   transition: all 0.2s ease;
 }
 
 .message-close:hover {
   background: #f5f5f5;
   color: #333;
 }
 
 /* 确认对话框样式 */
 .dialog-overlay {
   position: fixed;
   top: 0;
   left: 0;
   right: 0;
   bottom: 0;
   background: rgba(0, 0, 0, 0.5);
   display: flex;
   align-items: center;
   justify-content: center;
   z-index: 9999;
   animation: fadeIn 0.3s ease;
 }
 
 .confirm-dialog {
   background: white;
   border-radius: 12px;
   max-width: 400px;
   width: 90%;
   box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
   animation: slideIn 0.3s ease;
   overflow: hidden;
 }
 
 .dialog-header {
   padding: 20px 24px 0 24px;
 }
 
 .dialog-header h4 {
   margin: 0;
   font-size: 18px;
   font-weight: 600;
   color: #333;
 }
 
 .dialog-content {
   padding: 20px 24px;
   display: flex;
   align-items: center;
   gap: 16px;
 }
 
 .dialog-icon {
   font-size: 32px;
   color: #ff9800;
   flex-shrink: 0;
 }
 
 .dialog-content p {
   margin: 0;
   font-size: 14px;
   color: #666;
   line-height: 1.5;
 }
 
 .dialog-actions {
   padding: 0 24px 24px 24px;
   display: flex;
   gap: 12px;
   justify-content: flex-end;
 }
 
 .dialog-actions .btn {
   padding: 10px 20px;
   border: none;
   border-radius: 6px;
   font-size: 14px;
   font-weight: 500;
   cursor: pointer;
   transition: all 0.2s ease;
 }
 
 .btn-secondary {
   background: #f5f5f5;
   color: #666;
 }
 
 .btn-secondary:hover {
   background: #e0e0e0;
   color: #333;
 }
 
 .btn-danger {
   background: #f44336;
   color: white;
 }
 
 .btn-danger:hover {
   background: #d32f2f;
 }
 
 .btn-primary {
   background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
   color: white;
   border: none;
   padding: 12px 24px;
   border-radius: 8px;
   font-size: 14px;
   font-weight: 500;
   cursor: pointer;
   transition: transform 0.2s ease;
 }
 
 .btn-primary:hover {
   transform: translateY(-2px);
 }
 
 /* 导入模态框样式 */
 .import-section {
   padding: 20px 0;
 }
 
 .import-instructions {
   margin-bottom: 20px;
   padding: 15px;
   background: #f8f9fa;
   border-radius: 8px;
   border-left: 4px solid #007bff;
 }
 
 .import-instructions h4 {
   margin: 0 0 10px 0;
   color: #007bff;
   font-size: 14px;
   font-weight: 600;
 }
 
 .import-instructions ul {
   margin: 0;
   padding-left: 20px;
   color: #666;
   font-size: 13px;
   line-height: 1.6;
 }
 
 .import-instructions li {
   margin-bottom: 5px;
 }
 
 .template-download {
   margin-bottom: 20px;
   text-align: center;
 }
 
 .btn-outline {
   background: transparent;
   border: 2px solid #007bff;
   color: #007bff;
   padding: 8px 16px;
   border-radius: 6px;
   font-size: 14px;
   cursor: pointer;
   transition: all 0.3s ease;
 }
 
 .btn-outline:hover {
   background: #007bff;
   color: white;
 }
 
 .file-upload {
   margin-bottom: 20px;
 }
 
 .upload-label {
   display: flex;
   flex-direction: column;
   align-items: center;
   justify-content: center;
   padding: 40px 20px;
   border: 2px dashed #ddd;
   border-radius: 8px;
   cursor: pointer;
   transition: all 0.3s ease;
   background: #fafafa;
   color: #666;
   font-size: 14px;
   gap: 10px;
 }
 
 .upload-label:hover {
   border-color: #007bff;
   background: #f0f8ff;
   color: #007bff;
 }
 
 .upload-label i {
   font-size: 24px;
   margin-bottom: 5px;
 }
 
 .mr-2 {
   margin-right: 8px;
 }
 
 /* 动画效果 */
 @keyframes fadeIn {
   from {
     opacity: 0;
   }
   to {
     opacity: 1;
   }
 }
 
 @keyframes slideIn {
   from {
     transform: translateY(-20px);
     opacity: 0;
   }
   to {
     transform: translateY(0);
     opacity: 1;
   }
 }
 </style>
