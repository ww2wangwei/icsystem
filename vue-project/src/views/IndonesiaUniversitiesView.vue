<template>
  <div class="bg-gray-50 text-gray-800">
    <!-- 页面标题区域  -->
    <section class="bg-gradient-to-r from-orange-500 to-red-500 text-white py-8 mb-10">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
          <div>
            <div class="flex items-center mb-2">
              <i class="fa fa-university text-2xl mr-3"></i>
              <h1 class="text-2xl md:text-3xl font-bold">印尼高校 ID</h1>
            </div>
            <p class="text-white/90">探索印尼优质高等教育资源</p>
          </div>
          <div class="mt-4 md:mt-0 w-full md:w-auto flex flex-col md:flex-row gap-3">
            <!-- 搜索框 -->
            <div class="relative">
              <input 
                type="text" 
                v-model="searchQuery"
                placeholder="搜索学校..." 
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
    <section class="container mx-auto px-4 mb-6">
      <div class="flex flex-wrap gap-3">
        <!-- 学校性质筛选 -->
        <select 
          v-model="filters.schoolType"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="学校性质筛选"
        >
          <option value="">学校性质</option>
          <option value="national-undergraduate">国立本科</option>
          <option value="private-undergraduate">私立本科</option>
          <option value="national-polytechnic">国立理工</option>
          <option value="private-polytechnic">私立理工</option>
        </select>
        
        <!-- 合作需求筛选 -->
        <select 
          v-model="filters.cooperationNeeds"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="合作需求筛选"
        >
          <option value="">合作需求</option>
          <option value="overseas-training">海外实训室共建</option>
          <option value="joint-training">人才联合培养</option>
          <option value="international-competition">联合国际竞赛</option>
          <option value="faculty-exchange">师资交流互访</option>
          <option value="short-term-skills">学生短期技能提升</option>
          <option value="comprehensive-project">综合项目共建</option>
          <option value="other">其他</option>
        </select>
        
        <!-- 地理位置筛选 -->
        <select 
          v-model="filters.location"
          @change="applyFilters"
          class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-300" 
          aria-label="地理位置筛选"
        >
          <option value="">地理位置</option>
          <option value="java">爪哇岛</option>
          <option value="sumatra">苏门答腊岛</option>
          <option value="kalimantan">加里曼丹岛</option>
          <option value="sulawesi">苏拉威西岛</option>
          <option value="papua">巴布亚岛</option>
          <option value="bali">巴厘岛</option>
          <option value="maluku">马鲁古群岛</option>
          <option value="nusa-tenggara">努沙登加拉群岛</option>
          <option value="other">其他岛屿</option>
        </select>
      </div>
    </section>

    <!-- 高校列表区域 -->
    <section class="container mx-auto px-4">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center items-center py-20">
        <div class="text-center">
          <i class="fa fa-spinner fa-spin text-3xl text-blue-500 mb-4"></i>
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
          class="bg-white rounded-xl shadow-sm overflow-hidden transition-transform hover:-translate-y-1 duration-300"
        >
          <div class="p-6">
            <!-- Logo展示区域 -->
            <div class="flex justify-center mb-4">
              <div class="w-20 h-20 flex items-center justify-center logo-container indonesia-university-logo">
                <img 
                  :src="getUniversityLogo(university) + '?t=' + Date.now()"
                  :alt="university.name + 'Logo'" 
                  class="w-16 h-16 object-contain logo-image" 
                  @error="handleImageError"
                  @load="handleImageLoad"
                  crossorigin="anonymous"
                >
                <div 
                  class="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center text-blue-600 font-bold text-lg logo-fallback hidden"
                >
                  <i class="fa fa-university text-2xl"></i>
                </div>
              </div>
            </div>
            <div class="text-center mb-4">
              <h3 class="text-lg font-semibold text-gray-800">{{ university.name }}</h3>
              <p class="text-gray-500 text-sm">{{ university.englishName }}</p>
              <div class="mt-2">
                <span 
                  :class="[
                    'inline-block text-xs px-2 py-0.5 rounded-full',
                    university.allianceStatus === 'joined' 
                      ? 'bg-green-100 text-green-700' 
                      : 'bg-gray-100 text-gray-700'
                  ]"
                >
                  {{ university.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
                </span>
              </div>
            </div>
            <p class="text-gray-600 text-sm mb-4">{{ university.description }}</p>
            <div class="grid grid-cols-2 gap-3 text-sm text-gray-600">
              <div class="flex items-center">
                <i class="fa fa-map-marker text-gray-400 mr-2"></i> 
                {{ getLocationLabel(university.location) }}
              </div>
              <div class="flex items-center">
                <i class="fa fa-building text-gray-400 mr-2"></i> 
                学校性质：{{ getSchoolTypeLabel(university.schoolType) }}
              </div>
              <div class="flex items-center">
                <i class="fa fa-tag text-gray-400 mr-2"></i> 
                合作需求：{{ getCooperationNeedsLabel(university.cooperationNeeds) }}
              </div>
            </div>
            <div class="mt-4 flex justify-between items-center">
              <button 
                @click="showUniversityDetail(university)"
                class="text-blue-500 hover:text-blue-600 font-medium text-sm"
              >
                查看详情 <i class="fa fa-arrow-right ml-1"></i>
              </button>
              <!-- 管理按钮 - 只有印尼高校用户且是数据拥有者可见 -->
              <div v-if="canManageSchool(university)" class="flex gap-2">
                <button 
                  @click="editSchool(university)"
                  class="text-green-500 hover:text-green-600 text-sm p-1"
                  title="编辑"
                >
                  <i class="fa fa-edit"></i>
                </button>
                <button 
                  @click="deleteSchool(university)"
                  class="text-red-500 hover:text-red-600 text-sm p-1"
                  title="删除"
                >
                  <i class="fa fa-trash"></i>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页控件 -->
      <div v-if="!loading && filteredUniversities.length > 0">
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
                ? 'bg-blue-500 text-white' 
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
      </div>
    </section>

    <!-- 高校详情模态框 -->
    <div 
      v-if="showModal" 
      class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center"
      @click="closeModal"
    >
      <div 
        class="bg-white rounded-2xl shadow-2xl w-full max-w-6xl max-h-screen overflow-y-auto"
        @click.stop
      >
        <div class="p-6 md:p-8">
          <div class="flex justify-between items-start md:items-center mb-6">
            <div>
              <h3 class="text-2xl md:text-3xl font-bold text-gray-800">{{ selectedUniversity?.name }}</h3>
              <p class="text-gray-500 mt-1 text-sm md:text-base">{{ selectedUniversity?.englishName }}</p>
              <span 
                :class="[
                  'ml-3 text-xs px-2 py-0.5 rounded-full align-middle',
                  selectedUniversity?.allianceStatus === 'joined' 
                    ? 'bg-green-100 text-green-700' 
                    : 'bg-gray-100 text-gray-700'
                ]"
              >
                {{ selectedUniversity?.allianceStatus === 'joined' ? '已入盟' : '未入盟' }}
              </span>
            </div>
            <button 
              @click="closeModal"
              class="text-gray-500 hover:text-gray-700" 
              title="关闭模态框"
            >
              <i class="fa fa-times text-xl"></i>
            </button>
          </div>
          
          <div class="mb-6">
            <img 
              :src="getMainPhoto(selectedUniversity)"
              :alt="selectedUniversity?.name" 
              class="w-full h-72 md:h-80 object-cover rounded-xl mb-4 md:mb-6 shadow"
            >
            <!-- 照片画廊 -->
            <div 
              v-if="selectedUniversity?.photos && selectedUniversity.photos.length > 0"
              class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-6"
            >
              <button 
                v-for="(photo, index) in selectedUniversity.photos"
                :key="index"
                @click="setMainPhoto(photo)"
                class="border border-gray-200 rounded-lg overflow-hidden block"
                title="预览图片"
              >
                <img 
                  :src="photo" 
                  :alt="'photo-' + index" 
                  class="w-full h-24 md:h-28 object-cover"
                >
              </button>
            </div>
            
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <!-- 学校简介 -->
              <div class="bg-gray-50 rounded-lg p-5 border border-gray-200">
                <h4 class="text-lg font-semibold text-gray-700 mb-2 flex items-center">
                  <i class="fa fa-info-circle mr-2 text-blue-500"></i>学校简介
                </h4>
                <p class="text-gray-600">{{ selectedUniversity?.description || '暂无数据' }}</p>
              </div>
              
              <!-- 基本信息 -->
              <div class="bg-gray-50 rounded-lg p-5 border border-gray-200">
                <h4 class="text-lg font-semibold text-gray-700 mb-2 flex items-center">
                  <i class="fa fa-list-ul mr-2 text-blue-500"></i>基本信息
                </h4>
                <ul class="text-gray-600 space-y-2">
                  <li class="flex items-start">
                    <i class="fa fa-font mt-1 mr-2 text-gray-400"></i> 
                    <span>英文名称: {{ selectedUniversity?.englishName || '暂无数据' }}</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-map-marker mt-1 mr-2 text-gray-400"></i> 
                    <span>地理位置: {{ selectedUniversity?.location ? getLocationLabel(selectedUniversity.location) : '暂无数据' }}</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-location-arrow mt-1 mr-2 text-gray-400"></i> 
                    <span>详细地址: {{ selectedUniversity?.address || '暂无数据' }}</span>
                  </li>
                  <li class="flex items-start">
                     <i class="fa fa-building mt-1 mr-2 text-gray-400"></i> 
                     <span>学校性质: {{ selectedUniversity?.schoolType ? getSchoolNatureLabel(selectedUniversity.schoolType) : '暂无数据' }}</span>
                   </li>
                  <li class="flex items-start">
                    <i class="fa fa-handshake-o mt-1 mr-2 text-gray-400"></i> 
                    <span>入盟状态: 
                      <span v-if="selectedUniversity?.allianceStatus" :class="selectedUniversity.allianceStatus === 'joined' ? 'text-green-600' : 'text-orange-600'">
                        {{ getAllianceStatusLabel(selectedUniversity.allianceStatus) }}
                      </span>
                      <span v-else class="text-gray-400">暂无数据</span>
                    </span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-globe mt-1 mr-2 text-gray-400"></i> 
                    <span>官方网站: 
                      <a v-if="selectedUniversity?.website" 
                        :href="selectedUniversity.website" 
                        class="text-blue-500 hover:underline" 
                        target="_blank" 
                        rel="noopener"
                      >
                        {{ selectedUniversity.website }}
                      </a>
                      <span v-else class="text-gray-400">暂无数据</span>
                    </span>
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- 合作需求 -->
          <div class="mb-6 bg-gray-50 rounded-lg p-5 border border-gray-200">
            <h4 class="text-lg font-semibold text-gray-700 mb-2 flex items-center">
              <i class="fa fa-handshake-o mr-2 text-blue-500"></i>合作需求
            </h4>
            <div class="text-gray-700 bg-green-50 border border-green-100 rounded-lg p-4">
              <div v-if="selectedUniversity?.cooperationNeeds">
                <div class="font-medium">{{ getCooperationNeedsLabel(selectedUniversity.cooperationNeeds) }}</div>
                <div v-if="selectedUniversity.cooperationNeedsDetail" class="mt-2 text-gray-600">
                  需求详情：{{ selectedUniversity.cooperationNeedsDetail }}
                </div>
              </div>
              <div v-else class="text-gray-400">暂无数据</div>
            </div>
          </div>

          <!-- 联系信息 -->
          <div class="mb-6 bg-gray-50 rounded-lg p-5 border border-gray-200">
            <h4 class="text-lg font-semibold text-gray-700 mb-4 flex items-center">
              <i class="fa fa-address-book mr-2 text-blue-500"></i>联系信息
            </h4>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <h5 class="text-sm font-medium text-gray-700 mb-2">主要联系人</h5>
                <div class="space-y-2">
                  <div v-if="selectedUniversity?.contact?.name" class="flex items-center">
                    <i class="fa fa-user mr-2 text-gray-400"></i>
                    <span class="font-medium cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('联系人姓名')">***</span>
                  </div>
                  <div v-if="selectedUniversity?.contact?.position" class="flex items-center">
                    <i class="fa fa-briefcase mr-2 text-gray-400"></i>
                    <span>{{ selectedUniversity.contact.position }}</span>
                  </div>
                  <div v-if="selectedUniversity?.contact?.email" class="flex items-center">
                    <i class="fa fa-envelope mr-2 text-gray-400"></i>
                    <span class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('邮箱')">***</span>
                  </div>
                  <div v-if="!selectedUniversity?.contact?.name && !selectedUniversity?.contact?.position && !selectedUniversity?.contact?.email" class="text-gray-400">
                    暂无联系人信息
                  </div>
                </div>
              </div>
              <div>
                <h5 class="text-sm font-medium text-gray-700 mb-2">联系方式</h5>
                <div class="space-y-2">
                  <div v-if="selectedUniversity?.contact?.phone" class="flex items-center">
                    <i class="fa fa-phone mr-2 text-gray-400"></i>
                    <span class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('电话')">***</span>
                  </div>
                  <div v-if="selectedUniversity?.contact?.mobile" class="flex items-center">
                    <i class="fa fa-mobile mr-2 text-gray-400"></i>
                    <span class="cursor-pointer text-blue-500 hover:text-blue-600" @click="showQRCodeModal('手机')">***</span>
                  </div>
                  <div v-if="selectedUniversity?.contact?.fax" class="flex items-center">
                    <i class="fa fa-fax mr-2 text-gray-400"></i>
                    <span>{{ selectedUniversity.contact.fax }}</span>
                  </div>
                  <div v-if="!selectedUniversity?.contact?.phone && !selectedUniversity?.contact?.mobile && !selectedUniversity?.contact?.fax" class="text-gray-400">
                    暂无联系方式
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="border-t pt-4 flex justify-end">
            <button 
              @click="closeModal"
              class="bg-gray-200 hover:bg-gray-300 text-gray-800 px-4 py-2 rounded-lg transition-colors"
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
      class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center"
      @click="closeAddEditModal"
    >
      <div 
        class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl max-h-screen overflow-y-auto"
        @click.stop
      >
        <div class="p-6 md:p-8">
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
                <label class="block text-sm font-medium text-gray-700 mb-2">学校名称 *</label>
                <input 
                  v-model="schoolForm.name"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                  placeholder="请输入学校名称"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">英文名称 *</label>
                <input 
                  v-model="schoolForm.englishName"
                  type="text" 
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                  placeholder="请输入英文名称"
                >
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">地理位置 *</label>
                <select 
                  v-model="schoolForm.location"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                >
                  <option value="">请选择地理位置</option>
                  <option value="java">爪哇岛</option>
                  <option value="sumatra">苏门答腊岛</option>
                  <option value="kalimantan">加里曼丹岛</option>
                  <option value="sulawesi">苏拉威西岛</option>
                  <option value="papua">巴布亚岛</option>
                  <option value="bali">巴厘岛</option>
                  <option value="maluku">马鲁古群岛</option>
                  <option value="nusa-tenggara">努沙登加拉群岛</option>
                  <option value="other">其他岛屿</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">学校性质 *</label>
                <select 
                  v-model="schoolForm.schoolNature"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                >
                  <option value="">请选择学校性质</option>
                  <option value="national_undergraduate">国立本科</option>
                  <option value="private_undergraduate">私立本科</option>
                  <option value="national_polytechnic">国立理工</option>
                  <option value="private_polytechnic">私立理工</option>
                </select>
              </div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">详细地址</label>
              <input 
                v-model="schoolForm.address"
                type="text" 
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                placeholder="请输入详细地址"
              >
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">学校简介</label>
              <textarea 
                v-model="schoolForm.description"
                rows="4"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                placeholder="请输入学校简介..."
              ></textarea>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">官方网站</label>
                <input 
                  v-model="schoolForm.website"
                  type="url" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                  placeholder="https://"
                >
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">入盟状态</label>
                <select 
                  v-model="schoolForm.allianceStatus"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                >
                  <option value="not_joined">未入盟</option>
                  <option value="joined">已入盟</option>
                </select>
              </div>
            </div>

            <!-- 合作需求 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-800 mb-4">合作需求</h4>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">合作需求类型 *</label>
                  <select 
                    v-model="schoolForm.cooperationNeeds"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                  >
                    <option value="">请选择合作需求</option>
                    <option value="overseas_training_room">海外实训室共建</option>
                    <option value="talent_training">人才联合培养</option>
                    <option value="international_competition">联合国际竞赛</option>
                    <option value="faculty_exchange">师资交流互访</option>
                    <option value="short_term_skills">学生短期技能提升</option>
                    <option value="comprehensive_project">综合项目共建</option>
                    <option value="other">其他</option>
                  </select>
                </div>
              </div>
              <div class="mt-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">合作需求详情</label>
                <textarea 
                  v-model="schoolForm.cooperationNeedsDetail"
                  rows="3"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-500"
                  placeholder="请详细描述合作需求..."
                ></textarea>
              </div>
            </div>

            <!-- 联系信息 -->
            <div class="border-t pt-6">
              <h4 class="text-lg font-semibold text-gray-800 mb-4">联系信息</h4>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系人姓名</label>
                  <input 
                    v-model="schoolForm.contactName"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="请输入联系人姓名"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">职位</label>
                  <input 
                    v-model="schoolForm.contactPosition"
                    type="text" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="请输入职位"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">联系电话</label>
                  <input 
                    v-model="schoolForm.contactPhone"
                    type="tel" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="请输入联系电话"
                  >
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">邮箱地址</label>
                  <input 
                    v-model="schoolForm.contactEmail"
                    type="email" 
                    class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="请输入邮箱地址"
                  >
                </div>
              </div>
              <div class="mt-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">联系地址</label>
                <input 
                  v-model="schoolForm.contactAddress"
                  type="text" 
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="请输入联系地址"
                >
              </div>
            </div>

            <!-- 提交按钮 -->
            <div class="border-t pt-6 flex justify-end gap-4">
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
                class="px-6 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600 transition-colors disabled:opacity-50"
              >
                {{ submitting ? '提交中...' : '保存' }}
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
import Header from '@/components/Header.vue'
import { indonesiaSchoolApi, type IndonesiaSchoolData } from '@/api/modules/school'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useSystemStore } from '@/stores/system'

// 定义大学数据接口
interface University {
  id: number
  name: string
  englishName: string
  description: string
  location: string
  address?: string
  schoolType: string
  website?: string
  allianceStatus: 'joined' | 'not-joined'
  cooperationNeeds: string
  cooperationNeedsDetail?: string
  faculties?: string
  majors?: string[]
  cooperationMajors?: string[]
  photos?: string[]
  userId?: number
  contact?: {
    name: string
    position: string
    phone: string
    email: string
    address: string
    mobile?: string
    fax?: string
  }
  logoUrl?: string
}

// 用户认证store
const authStore = useAuthStore()
// 系统配置store
const systemStore = useSystemStore()

// 响应式数据
const searchQuery = ref('')
const showModal = ref(false)
const selectedUniversity = ref<University | null>(null)
const currentPage = ref(1)
const itemsPerPage = 9
const mainPhoto = ref('')
const loading = ref(false)

// 二维码模态框相关
const showQRModal = ref(false)
const qrModalTitle = ref('')

// 编辑模态框相关
const showAddModal = ref(false)
const showEditModal = ref(false)
const submitting = ref(false)

// 表单数据
const schoolForm = ref({
  id: 0,
  name: '',
  englishName: '',
  description: '',
  location: '',
  address: '',
  schoolNature: '',
  website: '',
  allianceStatus: 'not_joined',
  cooperationNeeds: '',
  cooperationNeedsDetail: '',
  contactName: '',
  contactPosition: '',
  contactPhone: '',
  contactEmail: '',
  contactAddress: ''
})

// 筛选器
const filters = ref({
  schoolType: '',
  cooperationNeeds: '',
  location: ''
})

// 印尼高校数据
const universities = ref<University[]>([])

// 获取高校数据
const fetchUniversities = async () => {
  try {
    loading.value = true
    const response = await indonesiaSchoolApi.getSchoolPage({
      current: 1,
      size: 1000, // 获取所有数据
      name: '',
      schoolNature: '',
      cooperationNeeds: '',
      location: '',
      maskSensitive: true
    })
    
    if (response && response.records) {
      // 将API数据转换为组件需要的格式
      universities.value = response.records.map((item: IndonesiaSchoolData) => {
        // Logo处理逻辑，参考中国高校实现
        let logoPath = ''
        if (item.logoUrl) {
          // 如果logoUrl存在
          if (item.logoUrl.startsWith('http://') || item.logoUrl.startsWith('https://')) {
            // 完整URL，直接使用
            logoPath = item.logoUrl
          } else {
            // 相对路径，添加/前缀
            logoPath = item.logoUrl.startsWith('/') ? item.logoUrl : `/${item.logoUrl}`
          }
        } else {
          // 如果logoUrl为空，使用默认Logo
          logoPath = '/images/universities/default-logo.svg'
        }
        
        // 调试日志
        console.log(`印尼高校: ${item.name}, 原始logoUrl: ${item.logoUrl}, 处理后logoPath: ${logoPath}`)
        
        return {
          id: Number(item.id) || 0,
          name: item.name,
          englishName: item.englishName || item.name,
          description: item.description || '暂无描述',
          location: item.location || 'java',
          address: item.address || '',
          schoolType: item.schoolNature || 'national-undergraduate',
          website: item.website || '',
          allianceStatus: item.allianceStatus === 'joined' ? 'joined' : 'not-joined',
          cooperationNeeds: item.cooperationNeeds || 'other',
          cooperationNeedsDetail: item.cooperationNeedsDetail || '',
          faculties: '',
          majors: [],
          cooperationMajors: [],
          photos: [],
          logoUrl: logoPath, // 使用处理后的logoPath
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
  } finally {
    loading.value = false
  }
}

// 计算属性
const filteredUniversities = computed(() => {
  let result = universities.value

  // 搜索过滤
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(uni => 
      uni.name.toLowerCase().includes(query) ||
      uni.englishName.toLowerCase().includes(query) ||
      uni.description.toLowerCase().includes(query)
    )
  }

  // 学校性质过滤
  if (filters.value.schoolType) {
    result = result.filter(uni => uni.schoolType === filters.value.schoolType)
  }

  // 合作需求过滤
  if (filters.value.cooperationNeeds) {
    result = result.filter(uni => uni.cooperationNeeds === filters.value.cooperationNeeds)
  }

  // 地理位置过滤
  if (filters.value.location) {
    result = result.filter(uni => uni.location === filters.value.location)
  }

  return result
})

const totalPages = computed(() => Math.ceil(filteredUniversities.value.length / itemsPerPage))

const paginatedUniversities = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage
  const end = start + itemsPerPage
  return filteredUniversities.value.slice(start, end)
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
}

const applyFilters = () => {
  currentPage.value = 1
}

const goToPage = (page: number | string) => {
  if (typeof page === 'number' && page >= 1 && page <= totalPages.value) {
    currentPage.value = page
  }
}

const showUniversityDetail = (university: University) => {
  selectedUniversity.value = university
  mainPhoto.value = getMainPhoto(university)
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  selectedUniversity.value = null
  mainPhoto.value = ''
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

const getUniversityLogo = (university: University) => {
  // 直接使用已经在fetchUniversities中处理过的logoUrl
  return university.logoUrl || '/images/universities/default-logo.svg'
}

const getUniversityInitials = (name: string) => {
  return name.split(' ').map(word => word[0]).join('').toUpperCase().slice(0, 2)
}

const getMainPhoto = (university: University | null) => {
  if (!university) return ''
  if (mainPhoto.value) return mainPhoto.value
  if (university.photos && university.photos.length > 0) {
    return university.photos[0]
  }
  return `/images/universities/${university.id}-main.jpg`
}

const setMainPhoto = (photo: string) => {
  mainPhoto.value = photo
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
const getSchoolTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    'national-undergraduate': '国立本科',
    'private-undergraduate': '私立本科',
    'national-polytechnic': '国立理工',
    'private-polytechnic': '私立理工'
  }
  return labels[type] || type
}

const getSchoolNatureLabel = (nature: string) => {
  const labels: Record<string, string> = {
    'national_undergraduate': '国立本科',
    'private_undergraduate': '私立本科',
    'national_polytechnic': '国立理工',
    'private_polytechnic': '私立理工'
  }
  return labels[nature] || nature
}

const getCooperationNeedsLabel = (needs: string) => {
  const labels: Record<string, string> = {
    'overseas_training_room': '海外实训室共建',
    'talent_training': '人才联合培养',
    'international_competition': '联合国际竞赛',
    'faculty_exchange': '师资交流互访',
    'short_term_skills': '学生短期技能提升',
    'comprehensive_project': '综合项目共建',
    'other': '其他'
  }
  return labels[needs] || needs
}

const getLocationLabel = (location: string) => {
  const labels: Record<string, string> = {
    'java': '爪哇岛',
    'sumatra': '苏门答腊岛',
    'kalimantan': '加里曼丹岛',
    'sulawesi': '苏拉威西岛',
    'papua': '巴布亚岛',
    'bali': '巴厘岛',
    'maluku': '马鲁古群岛',
    'nusa-tenggara': '努沙登加拉群岛',
    'other': '其他岛屿'
  }
  return labels[location] || location
}

const getAllianceStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    'not_joined': '未入盟',
    'joined': '已入盟'
  }
  return labels[status] || status
}

// 权限检查方法
const canManageSchool = (university: University) => {
  // 检查是否是数据拥有者，只有创建该高校数据的用户才能管理
  return authStore.isLoggedIn && authStore.user?.userType === 'indonesia_university' && Number(authStore.user?.id) === Number(university.userId)
}

// 表单处理方法
const resetForm = () => {
  schoolForm.value = {
    id: 0,
    name: '',
    englishName: '',
    description: '',
    location: '',
    address: '',
    schoolNature: '',
    website: '',
    allianceStatus: 'not_joined',
    cooperationNeeds: '',
    cooperationNeedsDetail: '',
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

const editSchool = (university: University) => {
  // 填充表单数据
  schoolForm.value = {
    id: university.id || 0,
    name: university.name,
    englishName: university.englishName || '',
    description: university.description || '',
    location: university.location || '',
    address: university.address || '',
    schoolNature: university.schoolType || '',
    website: university.website || '',
    allianceStatus: university.allianceStatus === 'joined' ? 'joined' : 'not_joined',
    cooperationNeeds: university.cooperationNeeds || '',
    cooperationNeedsDetail: university.cooperationNeedsDetail || '',
    contactName: university.contact?.name || '',
    contactPosition: university.contact?.position || '',
    contactPhone: university.contact?.phone || '',
    contactEmail: university.contact?.email || '',
    contactAddress: university.contact?.address || ''
  }
  showEditModal.value = true
}

const deleteSchool = async (university: University) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除高校「${university.name}」吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    // 调用删除API
    await indonesiaSchoolApi.deleteSchool(university.id)
    ElMessage.success('删除成功')
    await fetchUniversities()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const submitSchoolForm = async () => {
  try {
    submitting.value = true
    
    const formData = {
      id: schoolForm.value.id,
      name: schoolForm.value.name,
      englishName: schoolForm.value.englishName,
      description: schoolForm.value.description,
      location: schoolForm.value.location,
      address: schoolForm.value.address,
      schoolNature: schoolForm.value.schoolNature,
      website: schoolForm.value.website,
      allianceStatus: schoolForm.value.allianceStatus,
      cooperationNeeds: schoolForm.value.cooperationNeeds,
      cooperationNeedsDetail: schoolForm.value.cooperationNeedsDetail,
      contactName: schoolForm.value.contactName,
      contactPosition: schoolForm.value.contactPosition,
      contactPhone: schoolForm.value.contactPhone,
      contactEmail: schoolForm.value.contactEmail,
      contactAddress: schoolForm.value.contactAddress
    }
    
    if (showEditModal.value) {
      // 编辑
      await indonesiaSchoolApi.updateSchool(schoolForm.value.id, formData)
      ElMessage.success('更新成功')
    } else {
      // 添加
      await indonesiaSchoolApi.createSchool(formData)
      ElMessage.success('添加成功')
    }
    
    closeAddEditModal()
    await fetchUniversities()
  } catch (error: any) {
    console.error('提交失败:', error)
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

// 生命周期
onMounted(async () => {
  // 加载系统配置
  await systemStore.loadSystemConfig()
  // 加载高校数据
  fetchUniversities()
})
</script>

<style scoped>
/* 印尼高校页面样式 */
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

.indonesia-university-logo .logo-image {
  transition: transform 0.3s ease;
}

.indonesia-university-logo:hover .logo-image {
  transform: scale(1.1);
}

.indonesia-university-logo .logo-fallback {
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

/* 模态框滚动条样式 */
.max-h-screen::-webkit-scrollbar {
  width: 6px;
}

.max-h-screen::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.max-h-screen::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.max-h-screen::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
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

/* 标签样式 */
.rounded-full {
  border-radius: 9999px;
}

/* 渐变背景 */
.bg-gradient-to-r {
  background-image: linear-gradient(to right, var(--tw-gradient-stops));
}

.from-blue-600 {
  --tw-gradient-from: #2563eb;
  --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to, rgba(37, 99, 235, 0));
}

.to-purple-600 {
  --tw-gradient-to: #9333ea;
}

/* 背景模糊效果 */
.backdrop-blur-sm {
  backdrop-filter: blur(4px);
}

/* 文本透明度 */
.text-white\/90 {
  color: rgba(255, 255, 255, 0.9);
}

/* 黑色背景透明度 */
.bg-black\/50 {
  background-color: rgba(0, 0, 0, 0.5);
}
</style>