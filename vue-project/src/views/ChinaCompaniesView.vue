<template>
  <div class="bg-gray-50 text-gray-800">
    <!-- 页面标题区域 -->
    <section class="bg-gradient-to-r from-green-600 to-emerald-600 text-white py-8 mb-10">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
          <div>
            <div class="flex items-center mb-2">
              <i class="fa fa-building text-2xl mr-3"></i>
              <h1 class="text-2xl md:text-3xl font-bold">中资企业</h1>
            </div>
            <p class="text-white/90">发现在印尼的中资企业机会</p>
          </div>
          <div class="mt-4 md:mt-0 w-full md:w-auto flex flex-col md:flex-row gap-3">
            <div class="relative">
              <input 
                type="text" 
                v-model="searchQuery"
                placeholder="搜索企业..." 
                class="py-2 px-4 pr-10 rounded-lg text-gray-800 focus:outline-none focus:ring-2 focus:ring-green-300"
                @input="handleSearch"
              >
              <button class="absolute right-0 top-0 h-full px-3 flex items-center justify-center text-gray-500 hover:text-gray-700 focus:outline-none" title="搜索企业">
                <i class="fa fa-search"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 分类筛选器 -->
    <section class="container mx-auto px-4 mb-6">
      <div class="flex flex-wrap gap-3">
        <!-- 行业分类筛选 -->
        <select 
          v-model="filters.industry"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="行业分类筛选"
        >
          <option value="">行业分类</option>
          <option value="construction">建筑工程</option>
          <option value="manufacturing">制造业</option>
          <option value="mining">矿业能源</option>
          <option value="technology">科技信息</option>
          <option value="finance">金融服务</option>
          <option value="trade">贸易物流</option>
          <option value="education">教育培训</option>
          <option value="healthcare">医疗健康</option>
          <option value="other">其他</option>
        </select>
        
        <!-- 企业性质筛选 -->
        <select 
          v-model="filters.companyType"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="企业性质筛选"
        >
          <option value="">企业性质</option>
          <option value="central-soe">央企</option>
          <option value="state-owned">国企</option>
          <option value="private-listed">民营上市企业</option>
          <option value="other">其他</option>
        </select>
        
        <!-- 入盟状态筛选 -->
        <select 
          v-model="filters.allianceStatus"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="入盟状态筛选"
        >
          <option value="">入盟状态</option>
          <option value="joined">已入盟</option>
          <option value="not_joined">未入盟</option>
        </select>
      </div>
    </section>

    <!-- 企业卡片网格 -->
    <section class="container mx-auto px-4">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="company in paginatedCompanies" 
          :key="company.id"
          class="bg-green-50 rounded-xl shadow-sm p-5 transition-transform hover:-translate-y-1"
        >
          <!-- Logo展示区域 -->
          <div class="flex justify-center mb-4">
            <div class="w-20 h-20 flex items-center justify-center logo-container china-company-logo">
              <img 
                :src="getCompanyLogo(company) + '?t=' + Date.now()"
                :alt="company.name + 'Logo'" 
                class="w-16 h-16 object-contain logo-image" 
                @error="handleImageError"
                @load="handleImageLoad"
                crossorigin="anonymous"
              >
              <div 
                class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center text-green-600 font-bold text-lg logo-fallback hidden"
              >
                <i class="fa fa-building text-2xl"></i>
              </div>
            </div>
          </div>
          
          <div class="flex justify-between items-start mb-3">
            <h2 class="text-xl font-bold text-gray-800">{{ company.name }}</h2>
            <div class="space-x-2">
              <span :class="getIndustryTagClass(company.industry)">{{ getIndustryLabel(company.industry) }}</span>
              <span 
                :class="[
                  'text-xs px-2 py-1 rounded-full',
                  company.allianceStatus === 'joined' 
                    ? 'bg-green-100 text-green-700' 
                    : 'bg-gray-100 text-gray-700'
                ]"
              >
                {{ company.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
              </span>
            </div>
          </div>
          
          <p class="text-gray-600 text-sm mb-4">{{ company.description }}</p>
          
          <div class="space-y-1 text-gray-500 text-sm mb-4">
            <p class="flex items-center">
              <i class="fa fa-map-marker mr-2"></i> {{ company.location }}
            </p>
            <p class="flex items-center" v-if="company.website">
              <i class="fa fa-globe mr-2"></i> 
              <a :href="company.website" target="_blank" class="text-green-500 hover:underline">官方网站</a>
            </p>
            <p class="flex items-center" v-if="company.businessScope">
              <i class="fa fa-industry mr-2"></i> {{ company.businessScope }}
            </p>
            <p class="flex items-center" v-if="company.hiringNum">
              <i class="fa fa-briefcase mr-2"></i> 招聘{{ company.hiringNum }}人
            </p>
            <div class="flex items-center">
              <i class="fa fa-phone mr-2"></i>
              <span 
                v-if="canViewFullSensitiveData"
                class="text-sm"
              >
                {{ company.phone }}
              </span>
              <span 
                v-else
                class="text-sm cursor-pointer text-blue-500 hover:text-blue-600"
                @click="showQRCodeModal('联系电话')"
              >
                ***
              </span>
            </div>
          </div>
          
          <div class="flex gap-2">
            <button 
              @click="showCompanyDetail(company)"
              class="flex-1 bg-white border border-green-200 text-green-600 py-2 rounded-lg hover:bg-green-50 transition-colors"
            >
              查看详情 <i class="fa fa-arrow-right ml-1"></i>
            </button>
            
            <!-- 管理按钮 - 仅中资企业用户且是数据拥有者可见 -->
            <template v-if="canManageCompany(company)">
              <button 
                @click="editCompany(company)"
                class="px-3 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600 transition-colors"
                title="编辑企业"
              >
                <i class="fa fa-edit"></i>
              </button>
              <button 
                @click="deleteCompany(company)"
                class="px-3 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors"
                title="删除企业"
              >
                <i class="fa fa-trash"></i>
              </button>
            </template>
          </div>
        </div>
      </div>

      <!-- 分页控件 -->
      <div class="mt-10 flex justify-center">
        <nav class="flex items-center space-x-1">
          <button 
            @click="goToPage(currentPage - 1)"
            :disabled="currentPage === 1"
            class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <i class="fa fa-chevron-left"></i>
          </button>
          <button 
            v-for="page in visiblePages" 
            :key="page"
            @click="goToPage(page)"
            :class="[
              'px-4 py-2 rounded-lg font-medium',
              page === currentPage 
                ? 'bg-green-500 text-white' 
                : 'border border-gray-300 text-gray-600 hover:bg-gray-50'
            ]"
          >
            {{ page }}
          </button>
          <button 
            @click="goToPage(currentPage + 1)"
            :disabled="currentPage === totalPages"
            class="px-3 py-2 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <i class="fa fa-chevron-right"></i>
          </button>
        </nav>
      </div>
    </section>

    <!-- 企业详情模态框 -->
    <div 
      v-if="showModal" 
      class="fixed inset-0 z-50 overflow-y-auto bg-gray-500 bg-opacity-75 flex items-center justify-center"
      @click="closeModal"
    >
      <div 
        class="bg-white rounded-lg shadow-xl max-w-5xl w-full mx-4 max-h-screen overflow-y-auto"
        @click.stop
      >
        <div class="p-6">
          <div class="flex justify-between items-start mb-4">
            <div class="flex items-center">
              <h3 class="text-2xl font-bold text-gray-900">{{ selectedCompany?.name }}</h3>
              <span 
                :class="[
                  'ml-3 text-xs px-2 py-0.5 rounded-full',
                  selectedCompany?.allianceStatus === 'joined' 
                    ? 'bg-green-100 text-green-700' 
                    : 'bg-gray-100 text-gray-700'
                ]"
              >
                {{ selectedCompany?.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
              </span>
            </div>
            <button 
              @click="closeModal"
              class="text-gray-400 hover:text-gray-500 focus:outline-none"
              title="关闭模态框"
            >
              <i class="fa fa-times text-xl"></i>
            </button>
          </div>

          <!-- 企业简介 -->
          <div class="bg-green-50 p-4 rounded-lg mb-6">
            <h4 class="text-lg font-semibold text-gray-700 mb-2">企业简介</h4>
            <p class="text-gray-600">{{ selectedCompany?.intro || '暂无企业简介' }}</p>
          </div>

          <!-- 标签页导航 -->
          <div class="border-b border-gray-200 mb-6">
            <nav class="-mb-px flex space-x-8">
              <button
                v-for="tab in companyDetailTabs"
                :key="tab.id"
                @click="activeTab = tab.id"
                :class="[
                  'py-2 px-1 border-b-2 font-medium text-sm',
                  activeTab === tab.id
                    ? 'border-green-500 text-green-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                ]"
              >
                <i :class="tab.icon" class="mr-2"></i>
                {{ tab.name }}
              </button>
            </nav>
          </div>

          <!-- 标签页内容 -->
          <div class="min-h-[300px]">
            <!-- 基本信息标签页 -->
            <div v-if="activeTab === 'basic'" class="space-y-4">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-3">
                  <div class="flex items-center" v-if="selectedCompany?.name">
                    <i class="fa fa-building mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>企业名称：</strong>{{ selectedCompany.name }}</span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.englishName">
                    <i class="fa fa-globe mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>英文名称：</strong>{{ selectedCompany.englishName }}</span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.location">
                    <i class="fa fa-map-marker mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>所在城市：</strong>{{ selectedCompany.location }}</span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.industry">
                    <i class="fa fa-industry mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>行业类型：</strong>{{ getIndustryText(selectedCompany.industry) }}</span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.companyType">
                    <i class="fa fa-tag mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>企业性质：</strong>{{ getCompanyNatureText(selectedCompany.companyType) }}</span>
                  </div>
                </div>
                <div class="space-y-3">
                  <div class="flex items-center" v-if="selectedCompany?.website">
                    <i class="fa fa-link mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>官方网站：</strong>
                      <a :href="selectedCompany.website" target="_blank" class="text-green-500 hover:underline">{{ selectedCompany.website }}</a>
                    </span>
                  </div>
                  <div class="flex items-start" v-if="selectedCompany?.address">
                    <i class="fa fa-home mr-3 text-green-500 w-5 mt-1"></i>
                    <span class="text-gray-600"><strong>详细地址：</strong>{{ selectedCompany.address }}</span>
                  </div>
                  <div class="flex items-start" v-if="selectedCompany?.businessScope">
                    <i class="fa fa-briefcase mr-3 text-green-500 w-5 mt-1"></i>
                    <span class="text-gray-600"><strong>经营范围：</strong>{{ selectedCompany.businessScope }}</span>
                  </div>
                  <div class="flex items-start" v-if="selectedCompany?.registered_capital">
                    <i class="fa fa-money mr-3 text-green-500 w-5 mt-1"></i>
                    <span class="text-gray-600"><strong>注册资本：</strong>{{ selectedCompany.registered_capital }}</span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.establishedDate">
                    <i class="fa fa-calendar mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>成立时间：</strong>{{ selectedCompany.establishedDate }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 联系方式标签页 -->
            <div v-if="activeTab === 'contact'" class="space-y-4">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-3">
                  <div class="flex items-center">
                    <i class="fa fa-user mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>联系人姓名：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany?.contactName || '暂无' }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系人')">***</span>
                    </span>
                  </div>
                  <div class="flex items-center">
                    <i class="fa fa-phone mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>联系电话：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany?.phone || '暂无' }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系电话')">***</span>
                    </span>
                  </div>
                  <div class="flex items-center">
                    <i class="fa fa-id-badge mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>联系人职位：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany?.contactPosition || '暂无' }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系人职位')">***</span>
                    </span>
                  </div>
                </div>
                <div class="space-y-3">
                  <div class="flex items-center">
                    <i class="fa fa-envelope mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>联系邮箱：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany?.email || '暂无' }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系邮箱')">***</span>
                    </span>
                  </div>
                  <div class="flex items-start">
                    <i class="fa fa-map-marker mr-3 text-green-500 w-5 mt-1"></i>
                    <span class="text-gray-600"><strong>联系地址：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany?.contactAddress || selectedCompany?.address || '暂无' }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系地址')">***</span>
                    </span>
                  </div>
                  <div class="flex items-center" v-if="selectedCompany?.fax">
                    <i class="fa fa-fax mr-3 text-green-500 w-5"></i>
                    <span class="text-gray-600"><strong>传真号码：</strong>
                      <span v-if="canViewFullSensitiveData">{{ selectedCompany.fax }}</span>
                      <span v-else class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('传真号码')">***</span>
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 招聘信息标签页 -->
            <div v-if="activeTab === 'recruitment'" class="space-y-4">
              <div v-if="selectedCompany?.jobTitle || selectedCompany?.salary || selectedCompany?.jobDesc || selectedCompany?.jobReq || selectedCompany?.otherReq || selectedCompany?.hiringNum">
                <div class="border border-gray-200 rounded-lg p-4 space-y-3">
                  <div class="flex justify-between items-center" v-if="selectedCompany?.jobTitle || selectedCompany?.salary">
                    <h5 class="font-medium text-gray-900 flex items-center">
                      <i class="fa fa-briefcase mr-2 text-green-500"></i>
                      {{ selectedCompany?.jobTitle || '招聘职位' }}
                    </h5>
                    <span class="bg-green-100 text-green-800 text-xs px-2 py-1 rounded" v-if="selectedCompany?.salary">
                      {{ selectedCompany.salary }}
                    </span>
                  </div>
                  
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div class="space-y-3">
                      <div v-if="selectedCompany?.jobDesc" class="flex items-start">
                        <i class="fa fa-file-text mr-3 text-green-500 w-5 mt-1"></i>
                        <div>
                          <strong class="text-gray-700">职位描述：</strong>
                          <p class="text-gray-600 mt-1">{{ selectedCompany.jobDesc }}</p>
                        </div>
                      </div>
                      <div v-if="selectedCompany?.jobReq" class="flex items-start">
                        <i class="fa fa-list-ul mr-3 text-green-500 w-5 mt-1"></i>
                        <div>
                          <strong class="text-gray-700">任职要求：</strong>
                          <p class="text-gray-600 mt-1">{{ selectedCompany.jobReq }}</p>
                        </div>
                      </div>
                    </div>
                    <div class="space-y-3">
                      <div v-if="selectedCompany?.otherReq" class="flex items-start">
                        <i class="fa fa-gift mr-3 text-green-500 w-5 mt-1"></i>
                        <div>
                          <strong class="text-gray-700">福利待遇：</strong>
                          <p class="text-gray-600 mt-1">{{ selectedCompany?.otherReq || '暂无' }}</p>
                        </div>
                      </div>
                      <div v-if="selectedCompany?.hiringNum" class="flex items-center">
                        <i class="fa fa-users mr-3 text-green-500 w-5"></i>
                        <span class="text-gray-600"><strong>招聘人数：</strong>{{ selectedCompany.hiringNum }}人</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="text-center py-8 text-gray-400">
                <i class="fa fa-briefcase text-4xl mb-2"></i>
                <p>暂无招聘信息</p>
              </div>
            </div>

            <!-- 需求信息标签页 -->
            <div v-if="activeTab === 'requirements'" class="space-y-6">
              <!-- 培训需求 -->
              <div>
                <h5 class="text-lg font-semibold text-gray-700 mb-3 flex items-center">
                  <i class="fa fa-graduation-cap mr-2 text-green-500"></i>
                  培训需求
                </h5>
                <div class="border border-gray-200 rounded-lg p-4">
                  <ul v-if="selectedCompany?.trainingNeeds?.length" class="list-disc pl-5 space-y-2 text-gray-600">
                    <li v-for="need in selectedCompany.trainingNeeds" :key="need" class="leading-relaxed">{{ need }}</li>
                  </ul>
                  <div v-else class="text-center py-4 text-gray-400">
                    <i class="fa fa-graduation-cap text-2xl mb-2"></i>
                    <p>暂无培训需求</p>
                  </div>
                </div>
              </div>

              <!-- 其他需求 -->
              <div>
                <h5 class="text-lg font-semibold text-gray-700 mb-3 flex items-center">
                  <i class="fa fa-clipboard-list mr-2 text-green-500"></i>
                  其他需求
                </h5>
                <div class="border border-gray-200 rounded-lg p-4">
                  <ul v-if="selectedCompany?.otherNeeds?.length" class="list-disc pl-5 space-y-2 text-gray-600">
                    <li v-for="need in selectedCompany.otherNeeds" :key="need" class="leading-relaxed">{{ need }}</li>
                  </ul>
                  <div v-else class="text-center py-4 text-gray-400">
                    <i class="fa fa-clipboard-list text-2xl mb-2"></i>
                    <p>暂无其他需求</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="flex justify-end mt-6 pt-4 border-t border-gray-200">
            <button 
              @click="closeModal"
              class="bg-gray-200 hover:bg-gray-300 text-gray-800 px-6 py-2 rounded-lg transition-colors"
            >
              关闭
            </button>
          </div>
        </div>
      </div>
    </div>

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
            <i class="fa fa-qrcode text-6xl text-green-500"></i>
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
            class="w-full bg-green-500 text-white py-2 px-4 rounded-lg hover:bg-green-600 transition-colors"
          >
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑企业模态框 -->
    <div 
      v-if="showEditModal" 
      class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center overflow-y-auto"
      @click="closeAddEditModal"
    >
      <div 
        class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl mx-4 my-8 max-h-[90vh] overflow-y-auto"
        @click.stop
      >
        <div class="p-6">
          <div class="flex justify-between items-center mb-6">
            <h3 class="text-2xl font-bold text-gray-800">
              编辑企业
            </h3>
            <button 
              @click="closeAddEditModal"
              class="text-gray-400 hover:text-gray-600 transition-colors"
            >
              <i class="fa fa-times text-xl"></i>
            </button>
          </div>

          <form @submit.prevent="submitCompanyForm" class="space-y-6">
            <!-- 基本信息 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">企业名称 *</label>
                <input 
                  v-model="companyForm.name"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入企业名称"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">英文名称</label>
                <input 
                  v-model="companyForm.englishName"
                  type="text" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入企业英文名称"
                >
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">所在城市 *</label>
                <input 
                  v-model="companyForm.city"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="如：雅加达"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">详细地址</label>
                <input 
                  v-model="companyForm.address"
                  type="text" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入详细地址"
                >
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">行业类型 *</label>
                <select 
                  v-model="companyForm.industry"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                >
                  <option value="">请选择行业类型</option>
                  <option value="制造业">制造业</option>
                  <option value="建筑业">建筑业</option>
                  <option value="金融业">金融业</option>
                  <option value="信息技术">信息技术</option>
                  <option value="贸易">贸易</option>
                  <option value="服务业">服务业</option>
                  <option value="能源">能源</option>
                  <option value="农业">农业</option>
                  <option value="其他">其他</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">企业性质 *</label>
                <select 
                  v-model="companyForm.nature"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                >
                  <option value="">请选择企业性质</option>
                  <option value="国有企业">国有企业</option>
                  <option value="民营企业">民营企业</option>
                  <option value="外资企业">外资企业</option>
                  <option value="合资企业">合资企业</option>
                </select>
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">官方网站</label>
                <input 
                  v-model="companyForm.website"
                  type="url" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="https://"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">入盟状态</label>
                <select 
                  v-model="companyForm.allianceStatus"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                >
                  <option value="已入盟">已入盟</option>
                  <option value="未入盟">未入盟</option>
                  <option value="申请中">申请中</option>
                </select>
              </div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">业务范围</label>
              <textarea 
                v-model="companyForm.businessScope"
                rows="2"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                placeholder="请输入主要业务范围"
              ></textarea>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">企业简介 *</label>
              <textarea 
                v-model="companyForm.description"
                required
                rows="3"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                placeholder="请输入企业简介"
              ></textarea>
            </div>

            <!-- 联系方式 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-700 mb-4">联系方式</h4>
              <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系人</label>
                  <input 
                    v-model="companyForm.contactName"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入联系人姓名"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系电话</label>
                  <input 
                    v-model="companyForm.contactPhone"
                    type="tel" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入联系电话"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系邮箱</label>
                  <input 
                    v-model="companyForm.contactEmail"
                    type="email" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入联系邮箱"
                  >
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系人职位</label>
                  <input 
                    v-model="companyForm.contactPosition"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入联系人职位"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系地址</label>
                  <input 
                    v-model="companyForm.contactAddress"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入联系地址"
                  >
                </div>
              </div>
            </div>

            <!-- 招聘信息 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-700 mb-4">招聘信息</h4>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">职位名称</label>
                  <input 
                    v-model="companyForm.jobTitle"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入职位名称"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">薪资范围</label>
                  <input 
                    v-model="companyForm.salary"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="如：8000-12000元/月"
                  >
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">招聘人数</label>
                  <input 
                    v-model="companyForm.hiringNum"
                    type="number" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入招聘人数"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">福利待遇</label>
                  <input 
                    v-model="companyForm.jobBenefits"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入福利待遇"
                  >
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mt-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">职位描述</label>
                  <textarea 
                    v-model="companyForm.jobDesc"
                    rows="2"
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                    placeholder="请输入职位描述"
                  ></textarea>
                </div>
              </div>
              <div class="mt-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">任职要求</label>
                <textarea 
                  v-model="companyForm.jobReq"
                  rows="3"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入任职要求"
                ></textarea>
              </div>
            </div>



            <!-- 需求信息 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-700 mb-4">需求信息</h4>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">培训需求</label>
                <textarea 
                  v-model="companyForm.trainingNeedsText"
                  rows="3"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入培训需求，多个需求请用换行分隔"
                ></textarea>
              </div>
              <div class="mt-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">其他需求</label>
                <textarea 
                  v-model="companyForm.otherNeedsText"
                  rows="3"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                  placeholder="请输入其他需求，多个需求请用换行分隔"
                ></textarea>
              </div>
            </div>

            <!-- 提交按钮 -->
            <div class="flex justify-end gap-3 pt-6 border-t">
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
                class="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                {{ submitting ? '提交中...' : '更新企业' }}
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
import { ElMessage, ElMessageBox } from 'element-plus'
import companyApi from '@/api/modules/company'
import { useAuthStore } from '@/stores/auth'
import { useSystemStore } from '@/stores/system'

// 定义企业数据接口
interface Company {
  id: number
  name: string
  industry: string
  description: string
  location: string
  employees: string
  jobCount: number
  allianceStatus: 'joined' | 'not-joined'
  companyType: string
  businessNeeds: string
  intro: string
  contactName: string
  phone: string
  email: string
  jobTitle: string
  salary: string
  jobDesc: string
  jobReq: string
  otherReq: string
  hiringNum: string
  trainingNeeds: string[]
  otherNeeds: string[]
  userId?: number
  logoUrl?: string
  // 添加缺失的字段
  website?: string
  contactPosition?: string
  address?: string
  businessScope?: string
  englishName?: string
  establishedDate?: string
  contactAddress?: string
  fax?: string
  registered_capital?: string
}

// 引入认证store
const authStore = useAuthStore()
// 系统配置store
const systemStore = useSystemStore()

// 响应式数据
const searchQuery = ref('')
const showModal = ref(false)
const selectedCompany = ref<Company | null>(null)
const currentPage = ref(1)
const itemsPerPage = 9
const total = ref(0)

// 筛选器
const filters = ref({
  industry: '',
  companyType: '',
  allianceStatus: ''
})

// 企业数据
const companies = ref<Company[]>([])

// 二维码模态框相关
const showQRModal = ref(false)
const qrModalTitle = ref('')

// 管理功能相关状态
const showEditModal = ref(false)
const showAddModal = ref(false)
const submitting = ref(false)

// 企业表单数据
const companyForm = ref({
  id: null as number | null,
  name: '',
  englishName: '',
  city: '',
  address: '',
  industry: '',
  nature: '',
  businessScope: '',
  website: '',
  allianceStatus: '',
  description: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  contactPosition: '',
  contactAddress: '',
  jobTitle: '',
  salary: '',
  hiringNum: '',
  jobBenefits: '',
  jobDesc: '',
  jobReq: '',
  trainingNeedsText: '',
  otherNeedsText: ''
})

// 标签页相关数据
const activeTab = ref('basic')
const companyDetailTabs = ref([
  { id: 'basic', name: '基本信息', icon: 'fa fa-building' },
  { id: 'contact', name: '联系方式', icon: 'fa fa-phone' },
  { id: 'recruitment', name: '招聘信息', icon: 'fa fa-briefcase' },
  { id: 'requirements', name: '需求信息', icon: 'fa fa-list-alt' }
])

// 计算属性
const totalPages = computed(() => Math.ceil(total.value / itemsPerPage))

const paginatedCompanies = computed(() => companies.value)

// 判断用户是否有权限查看完整敏感信息
const canViewFullSensitiveData = computed(() => {
  // 前台所有用户（印尼高校、中资企业、中国高校、学生）都无法查看完整敏感信息
  // 只能看到脱敏后的信息（***）并可点击查看二维码
  return false
})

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
      pages.push('...', total)
    } else if (current >= total - 3) {
      pages.push(1, '...')
      for (let i = total - 4; i <= total; i++) {
        pages.push(i)
      }
    } else {
      pages.push(1, '...')
      for (let i = current - 1; i <= current + 1; i++) {
        pages.push(i)
      }
      pages.push('...', total)
    }
  }
  
  return pages.filter(page => page !== '...' || pages.indexOf(page) === pages.lastIndexOf(page))
})

// 方法
const handleSearch = () => {
  currentPage.value = 1
  loadCompanies()
}

const applyFilters = () => {
  currentPage.value = 1
  loadCompanies()
}

const goToPage = (page: number | string) => {
  if (typeof page === 'number' && page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadCompanies()
  }
}

const showCompanyDetail = async (company: Company) => {
  // 如果用户有权限查看完整信息，重新获取详细信息
  if (canViewFullSensitiveData.value) {
    try {
      const response = await companyApi.getCompanyById(company.id, false) // 获取完整信息
      selectedCompany.value = {
        ...company,
        contactName: response.contactName || response.contact_name || '',
        phone: response.contactPhone || '',
        email: response.contactEmail || ''
      }
    } catch (error) {
      console.error('获取企业详细信息失败:', error)
      selectedCompany.value = company
    }
  } else {
    selectedCompany.value = company
  }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  selectedCompany.value = null
}

// 二维码模态框方法
const showQRCodeModal = (title: string) => {
  // 只有在敏感信息被脱敏时才显示二维码
  if (!canViewFullSensitiveData.value) {
    qrModalTitle.value = title
    showQRModal.value = true
  }
}

const closeQRModal = () => {
  showQRModal.value = false
  qrModalTitle.value = ''
}

const getCompanyLogo = (company: Company) => {
  const raw = (company as any).logoUrl
  if (raw && String(raw).trim()) {
    let logoPath = String(raw).trim()
    // 完整URL直接返回
    if (logoPath.startsWith('http://') || logoPath.startsWith('https://')) {
      return logoPath
    }
    // 已带静态资源前缀或前端静态路径，直接返回，避免重复前缀
    if (logoPath.startsWith('/api/files/') || logoPath.startsWith('/images/')) {
      return logoPath
    }
    // 相对路径：去除多余前导斜杠后拼接后端静态前缀
    logoPath = logoPath.replace(/^\/+/, '')
    return `/api/files/${logoPath}`
  }
  // 如果没有logoUrl，使用默认logo（SVG更清晰）
  return '/images/logos/default-logo.svg'
}

const getCompanyInitials = (name: string) => {
  return name.split('').slice(0, 2).join('')
}

const handleImageError = (event: Event) => {
  const img = event.target as HTMLImageElement
  const container = img.closest('.logo-container')
  if (container) {
    const logoImage = container.querySelector('.logo-image') as HTMLElement
    const logoFallback = container.querySelector('.logo-fallback') as HTMLElement
    if (logoImage && logoFallback) {
      logoImage.style.display = 'none'
      logoFallback.classList.remove('hidden')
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

// 标签映射函数
const getIndustryLabel = (industry: string) => {
  const labels: Record<string, string> = {
    'construction': '建筑施工',
    'manufacturing': '制造业',
    'mining': '矿业能源',
    'technology': '通信技术',
    'finance': '金融服务',
    'trade': '贸易物流',
    'education': '教育培训',
    // 兼容大写格式
    'CONSTRUCTION': '建筑工程',
    'MANUFACTURING': '制造业',
    'ENERGY': '矿业能源',
    'TECHNOLOGY': '科技信息',
    'FINANCE': '金融服务',
    'TRANSPORTATION': '贸易物流',
    'EDUCATION': '教育培训'
  }
  return labels[industry] || industry
}

const getIndustryTagClass = (industry: string) => {
  const classes: Record<string, string> = {
    'construction': 'bg-green-100 text-green-800 text-xs px-2 py-1 rounded-full',
    'manufacturing': 'bg-red-100 text-red-800 text-xs px-2 py-1 rounded-full',
    'mining': 'bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded-full',
    'technology': 'bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded-full',
    'finance': 'bg-purple-100 text-purple-800 text-xs px-2 py-1 rounded-full',
    'trade': 'bg-indigo-100 text-indigo-800 text-xs px-2 py-1 rounded-full',
    'education': 'bg-pink-100 text-pink-800 text-xs px-2 py-1 rounded-full',
    // 兼容大写格式
    'CONSTRUCTION': 'bg-green-100 text-green-800 text-xs px-2 py-1 rounded-full',
    'MANUFACTURING': 'bg-red-100 text-red-800 text-xs px-2 py-1 rounded-full',
    'ENERGY': 'bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded-full',
    'TECHNOLOGY': 'bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded-full',
    'FINANCE': 'bg-purple-100 text-purple-800 text-xs px-2 py-1 rounded-full',
    'TRANSPORTATION': 'bg-indigo-100 text-indigo-800 text-xs px-2 py-1 rounded-full',
    'EDUCATION': 'bg-pink-100 text-pink-800 text-xs px-2 py-1 rounded-full'
  }
  return classes[industry] || 'bg-gray-100 text-gray-800 text-xs px-2 py-1 rounded-full'
}

// 生命周期
// 加载企业数据（与后端同步）
const loadCompanies = async () => {
  const params: any = {
    current: currentPage.value,
    size: itemsPerPage,
    name: searchQuery.value.trim() || undefined,
    companyNature: filters.value.companyType || undefined,
    industryType: filters.value.industry || undefined,
    allianceStatus: filters.value.allianceStatus || undefined,
    maskSensitive: !canViewFullSensitiveData.value // 根据用户权限决定是否脱敏
  }

  const pageData = await companyApi.getCompanies(params)
  const records = pageData.records || []
  companies.value = records.map((item: any) => {
    // Logo处理逻辑，使用正确的API文件访问路径
    let logoPath = ''
    if (item.logoUrl) {
      // 如果logoUrl存在
      if (item.logoUrl.startsWith('http://') || item.logoUrl.startsWith('https://')) {
        // 完整URL，直接使用
        logoPath = item.logoUrl
      } else {
        // 相对路径，使用/api/files/前缀访问后端上传的文件
        logoPath = `/api/files/${item.logoUrl}`
      }
    } else {
      // 如果logoUrl为空，使用默认Logo
      logoPath = '/images/logos/default-logo.svg'
    }
    
    // 调试日志
    console.log(`中资企业: ${item.name}, 原始logoUrl: ${item.logoUrl}, 处理后logoPath: ${logoPath}`)
    
    return {
      id: item.id,
      name: item.name,
      englishName: item.englishName,
      industry: item.industryType,
      description: item.description,
      location: item.city || '',
      address: item.address,
      website: item.website,
      employees: '', // 后台实体类中没有此字段，保持为空
      jobCount: item.hiringNum || 0, // 使用招聘人数作为职位数量
      allianceStatus: item.allianceStatus,
      companyType: item.companyNature,
      businessNeeds: '',
      businessScope: item.businessScope,
      intro: item.description,
      contactName: item.contactName || '',
      contactPosition: item.contactPosition || '',
      contactAddress: item.contactAddress || '',
      phone: item.contactPhone || '',
      email: item.contactEmail || '',
      jobTitle: item.jobTitles || '',
      salary: item.jobSalaries || '',
      jobDesc: item.jobDescriptions || '',
      jobReq: item.jobRequirements || '',
      otherReq: item.jobBenefits || '',
      hiringNum: item.hiringNum || '',
      trainingNeeds: item.trainingNeeds ? (typeof item.trainingNeeds === 'string' ? item.trainingNeeds.split('\n').filter(Boolean) : []) : [],
      otherNeeds: item.otherNeeds ? (typeof item.otherNeeds === 'string' ? item.otherNeeds.split('\n').filter(Boolean) : []) : [],
      logoUrl: item.logoUrl || '' // 保留原始logoUrl，由getCompanyLogo统一处理
    }
  })
  total.value = pageData.total || 0
}

// 权限检查方法
const canManageCompany = (company: Company) => {
  return authStore.user?.userType === 'china_company' && Number(authStore.user?.id) === Number(company.userId)
}

// 表单处理方法
const resetForm = () => {
  companyForm.value = {
    id: null,
    name: '',
    englishName: '',
    city: '',
    address: '',
    industry: '',
    nature: '',
    businessScope: '',
    website: '',
    allianceStatus: '',
    description: '',
    contactName: '',
    contactPhone: '',
    contactEmail: '',
    contactPosition: '',
    contactAddress: '',
    jobTitle: '',
    salary: '',
    hiringNum: '',
    jobBenefits: '',
    jobDesc: '',
    jobReq: '',
    trainingNeedsText: '',
    otherNeedsText: ''
  }
}

const closeAddEditModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  resetForm()
}

const editCompany = (company: any) => {
  console.log('=== 企业编辑调试开始 ===')
  console.log('原始企业数据:', JSON.stringify(company, null, 2))
  
  // 特别调试入盟状态字段
  const rawAllianceStatus = company.allianceStatus || company.alliance_status || ''
  console.log('🔍 入盟状态原始值:', rawAllianceStatus, '(类型:', typeof rawAllianceStatus, ')')
  const convertedAllianceStatus = getAllianceStatusText(rawAllianceStatus)
  console.log('🔄 入盟状态转换后:', convertedAllianceStatus)
  
  // 逐个字段调试映射过程
  const mappedData = {
    id: company.id,
    name: company.name || '',
    englishName: company.englishName || company.english_name || '',
    city: company.city || company.location || '',
    address: company.address || company.detailedAddress || company.detailed_address || '',
    industry: company.industryType || company.industry || '',
    nature: company.companyNature || company.nature || company.companyType || '',
    businessScope: company.businessScope || company.business_scope || '',
    website: company.website || '',
    allianceStatus: convertedAllianceStatus,
    description: company.description || company.intro || '',
    contactName: company.contactName || company.contact_name || '',
    contactPhone: company.contactPhone || company.phone || company.contact_phone || '',
    contactEmail: company.contactEmail || company.email || company.contact_email || '',
    contactPosition: company.contactPosition || company.contact_position || '',
    contactAddress: company.contactAddress || company.contact_address || '',
    jobTitle: company.jobTitles || company.jobTitle || company.job_title || '',
    salary: company.jobSalaries || company.salary || company.salaryRange || company.salary_range || '',
    hiringNum: company.hiringNum || company.hiring_num || company.recruitmentCount || '',
    jobBenefits: company.jobBenefits || company.job_benefits || '',
    jobDesc: company.jobDesc || company.job_desc || company.jobDescription || '',
    jobReq: company.jobReq || company.job_req || company.jobRequirements || '',
    trainingNeedsText: Array.isArray(company.trainingNeeds) ? company.trainingNeeds.join('\n') : (company.trainingNeeds || company.training_needs || ''),
    otherNeedsText: Array.isArray(company.otherNeeds) ? company.otherNeeds.join('\n') : (company.otherNeeds || company.other_needs || '')
  }
  
  console.log('映射后数据:', JSON.stringify(mappedData, null, 2))
  
  // 详细检查每个字段的映射情况
  Object.entries(mappedData).forEach(([key, value]) => {
    if (key !== 'id') {
      console.log(`字段 ${key}: "${value}" (来源: ${company[key] ? 'API直接字段' : '映射字段'})`)
    }
  })
  
  // 检查空字段
  const emptyFields = Object.entries(mappedData).filter(([key, value]) => !value && key !== 'id').map(([key]) => key)
  if (emptyFields.length > 0) {
    console.warn('空字段列表:', emptyFields)
  }
  
  console.log('设置表单数据前的companyForm:', JSON.stringify(companyForm.value, null, 2))
  
  companyForm.value = mappedData
  
  console.log('设置表单数据后的companyForm:', JSON.stringify(companyForm.value, null, 2))
  console.log('特别检查入盟状态字段:', companyForm.value.allianceStatus)
  console.log('=== 企业编辑调试结束 ===')
  
  showEditModal.value = true
}

const deleteCompany = async (company: Company) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除企业"${company.name}"吗？此操作不可撤销。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await companyApi.deleteCompany(company.id)
    ElMessage.success('删除成功')
    loadCompanies()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + (error.message || '未知错误'))
    }
  }
}

const submitCompanyForm = async () => {
  try {
    submitting.value = true
    
    const formData = {
      name: companyForm.value.name,
      englishName: companyForm.value.englishName,
      city: companyForm.value.city,
      address: companyForm.value.address,
      industryType: companyForm.value.industry,
      companyNature: companyForm.value.nature,
      businessScope: companyForm.value.businessScope,
      website: companyForm.value.website,
      allianceStatus: companyForm.value.allianceStatus,
      description: companyForm.value.description,
      contactName: companyForm.value.contactName,
      contactPhone: companyForm.value.contactPhone,
      contactEmail: companyForm.value.contactEmail,
      contactPosition: companyForm.value.contactPosition,
      contactAddress: companyForm.value.contactAddress,
      jobTitles: companyForm.value.jobTitle,
      jobSalaries: companyForm.value.salary,
      hiringNum: companyForm.value.hiringNum,
      jobBenefits: companyForm.value.jobBenefits,
      jobDesc: companyForm.value.jobDesc,
      jobReq: companyForm.value.jobReq,
      trainingNeeds: companyForm.value.trainingNeedsText.split('\n').filter(item => item.trim()),
      otherNeeds: companyForm.value.otherNeedsText.split('\n').filter(item => item.trim())
    }
    
    if (showAddModal.value) {
      await companyApi.createCompany(formData)
      ElMessage.success('添加成功')
    } else {
      await companyApi.updateCompany(companyForm.value.id!, formData)
      ElMessage.success('更新成功')
    }
    
    closeAddEditModal()
    loadCompanies()
  } catch (error: any) {
    ElMessage.error('提交失败：' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

// 工具函数
const getIndustryText = (industry: string) => {
  const map: Record<string, string> = {
    'construction': '建筑工程',
    'manufacturing': '制造业',
    'mining': '矿业能源',
    'technology': '科技信息',
    'finance': '金融服务',
    'trade': '贸易物流',
    'education': '教育培训',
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

const getCompanyNatureText = (nature: string) => {
  const map: Record<string, string> = {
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

const getAllianceStatusText = (status: string) => {
  console.log('getAllianceStatusText 输入值:', status)
  const statusMap: Record<string, string> = {
    'joined': '已入盟',
    'not_joined': '未入盟',
    'not-joined': '未入盟',
    'JOINED': '已入盟',
    'NOT_JOINED': '未入盟'
  }
  const result = statusMap[status] || status
  console.log('getAllianceStatusText 输出值:', result)
  return result
}

onMounted(async () => {
  // 加载系统配置
  await systemStore.loadSystemConfig()
  // 加载企业数据
  loadCompanies()
})
</script>

<style scoped>
/* 企业页面样式 */
.logo-container {
  background: white;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
}

.logo-image {
  width: 64px;
  height: 64px;
  object-fit: contain;
  border-radius: 8px;
  background: white;
  padding: 4px;
  display: block;
}

.logo-fallback {
  display: none;
  width: 64px;
  height: 64px;
  border-radius: 8px;
  background: white;
  padding: 4px;
}

.china-company-logo .logo-image {
  transition: transform 0.3s ease;
}

.china-company-logo:hover .logo-image {
  transform: scale(1.1);
}

.china-company-logo .logo-fallback {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .grid {
    grid-template-columns: 1fr;
  }
  
  .md\:grid-cols-2 {
    grid-template-columns: 1fr;
  }
  
  .lg\:grid-cols-3 {
    grid-template-columns: 1fr;
  }
  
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

/* 卡片悬停效果 */
.transition-transform {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.hover\:-translate-y-1:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

/* 按钮悬停效果 */
.transition-colors {
  transition: background-color 0.2s ease, color 0.2s ease;
}

/* 搜索框焦点效果 */
.focus\:ring-2:focus {
  outline: none;
  box-shadow: 0 0 0 2px rgba(34, 197, 94, 0.3);
}

/* 筛选器样式 */
select {
  appearance: none;
  -webkit-appearance: none;
  -moz-appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 0.5rem center;
  background-repeat: no-repeat;
  background-size: 1.5em 1.5em;
  padding-right: 2.5rem;
}

/* 分页按钮样式 */
.disabled\:opacity-50:disabled {
  opacity: 0.5;
}

.disabled\:cursor-not-allowed:disabled {
  cursor: not-allowed;
}

/* 模态框样式 */
.overflow-y-auto {
  scrollbar-width: thin;
  scrollbar-color: #cbd5e0 #f7fafc;
}

.overflow-y-auto::-webkit-scrollbar {
  width: 6px;
}

.overflow-y-auto::-webkit-scrollbar-track {
  background: #f7fafc;
  border-radius: 3px;
}

.overflow-y-auto::-webkit-scrollbar-thumb {
  background: #cbd5e0;
  border-radius: 3px;
}

.overflow-y-auto::-webkit-scrollbar-thumb:hover {
  background: #a0aec0;
}
</style>
