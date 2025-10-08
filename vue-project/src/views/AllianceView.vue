<template>
  <div class="alliance-page bg-gray-50 text-gray-800">
    <!-- 产教联盟页面内容 -->
    <main class="py-8">
      <!-- 页面标题区域 -->
      <section class="bg-gradient-to-r from-blue-600 to-purple-600 text-white py-12">
        <div class="container mx-auto px-4 text-center">
          <h1 class="text-3xl md:text-4xl font-bold mb-4 flex items-center justify-center">
            <i class="fa fa-handshake-o mr-4 text-4xl"></i>
            {{ allianceInfo.name }}
          </h1>
          <p class="text-xl text-blue-100 max-w-3xl mx-auto">
            {{ allianceInfo.description }}
          </p>
        </div>
      </section>

      <!-- 联盟简介 -->
      <section class="py-12 bg-white">
        <div class="container mx-auto px-4">
          <div class="max-w-4xl mx-auto">
            <div class="text-center mb-12">
              <h2 class="text-3xl font-bold text-gray-800 mb-4">联盟简介</h2>
              <div class="w-24 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto"></div>
            </div>
            
            <div class="prose prose-lg mx-auto text-gray-600">
              <div v-if="allianceInfo.description" class="text-lg leading-relaxed mb-6" v-html="formatDescription(allianceInfo.description)"></div>
              <template v-else>
                <p class="text-lg leading-relaxed mb-6">
                  {{ allianceInfo.name }}（{{ allianceInfo.englishName }}）成立于{{ allianceInfo.establishDate }}，
                  是由中国和印尼两国职业教育机构、企业、行业协会等共同发起成立的国际性合作组织。
                </p>
                <p class="text-lg leading-relaxed mb-6">
                  联盟致力于搭建中印尼职业教育合作平台，推动产教深度融合，促进两国在职业教育领域的
                  资源共享、师资交流、学生互换、课程共建、标准互认等方面的深度合作。
                </p>
                <p class="text-lg leading-relaxed">
                  通过联盟平台，我们将共同探索"一带一路"框架下的职业教育合作新模式，
                  为两国经济社会发展培养高素质技术技能人才，构建中印尼职业教育命运共同体。
                </p>
              </template>
              
              <!-- 联系信息 -->
              <div class="mt-12">
                <div class="text-center mb-8">
                  <h3 class="text-2xl font-bold text-gray-800 mb-4">联系我们</h3>
                  <div class="w-16 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto mb-4"></div>
                  <p class="text-gray-600 max-w-2xl mx-auto">
                    欢迎与我们联系，共同推进中印尼职业教育合作发展
                  </p>
                </div>
                
                <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                  <!-- 地址卡片 -->
                  <div class="bg-white rounded-2xl p-6 shadow-lg hover:shadow-xl transition-all duration-300 border border-gray-100 hover:border-blue-200 group">
                    <div class="text-center">
                      <div class="w-16 h-16 bg-gradient-to-br from-blue-500 to-blue-600 rounded-full flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform duration-300">
                        <i class="fas fa-map-marker-alt text-white text-xl"></i>
                      </div>
                      <h4 class="text-lg font-semibold text-gray-800 mb-3">联盟地址</h4>
                      <p class="text-gray-600 text-sm leading-relaxed">
                        {{ allianceInfo.contactInfo.address }}
                      </p>
                    </div>
                  </div>
                  
                  <!-- 电话卡片 -->
                  <div class="bg-white rounded-2xl p-6 shadow-lg hover:shadow-xl transition-all duration-300 border border-gray-100 hover:border-green-200 group">
                    <div class="text-center">
                      <div class="w-16 h-16 bg-gradient-to-br from-green-500 to-green-600 rounded-full flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform duration-300">
                        <i class="fas fa-phone text-white text-xl"></i>
                      </div>
                      <h4 class="text-lg font-semibold text-gray-800 mb-3">联系电话</h4>
                      <p class="text-gray-600 text-sm mb-2">办公电话</p>
                      <p class="text-lg font-semibold text-green-600">{{ allianceInfo.contactInfo.phone }}</p>
                      <p class="text-gray-500 text-xs mt-2">工作时间：9:00-18:00</p>
                    </div>
                  </div>
                  
                  <!-- 邮箱卡片 -->
                  <div class="bg-white rounded-2xl p-6 shadow-lg hover:shadow-xl transition-all duration-300 border border-gray-100 hover:border-purple-200 group">
                    <div class="text-center">
                      <div class="w-16 h-16 bg-gradient-to-br from-purple-500 to-purple-600 rounded-full flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform duration-300">
                        <i class="fas fa-envelope text-white text-xl"></i>
                      </div>
                      <h4 class="text-lg font-semibold text-gray-800 mb-3">电子邮箱</h4>
                      <p class="text-gray-600 text-sm mb-2">官方邮箱</p>
                      <p class="text-lg font-semibold text-purple-600 break-all">{{ allianceInfo.contactInfo.email }}</p>
                      <p class="text-gray-500 text-xs mt-2">24小时内回复</p>
                    </div>
                  </div>
                </div>
                

              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 地图区域将在后续重新实现 -->
      
      <!-- 印尼地图区域 -->
      <section class="map-section py-12 md:py-16 bg-gradient-to-br from-blue-50 to-indigo-50">
        <div class="container mx-auto px-4">
          <div class="text-center mb-12">
            <h2 class="text-2xl md:text-3xl lg:text-4xl font-bold text-gray-800 mb-4">印尼主要岛屿分布</h2>
            <p class="text-gray-600 max-w-3xl mx-auto leading-relaxed">
              探索印尼群岛的地理位置与教育资源分布，了解各岛屿的特色与合作机会。
              点击地图上的岛屿可查看详细信息。
            </p>
          </div>
          
          <div class="max-w-7xl mx-auto">
            <!-- 地图容器 -->
            <div class="bg-white rounded-2xl shadow-xl overflow-hidden border border-white/20">
              <!-- 地图区域 -->
              <div class="relative">
                <div 
                  id="indonesia-map" 
                  ref="mapContainer"
                  class="w-full h-96 md:h-[600px] bg-gradient-to-br from-blue-100 to-blue-200"
                  style="min-height: 400px;"
                >
                  <!-- 加载状态 -->
                  <div v-if="!indonesiaMap" class="absolute inset-0 flex items-center justify-center bg-gradient-to-br from-blue-100 to-blue-200">
                    <div class="text-center p-8">
                      <div class="animate-spin rounded-full h-16 w-16 border-4 border-blue-500 border-t-transparent mx-auto mb-6"></div>
                      <p class="text-blue-700 font-medium text-lg">正在加载互动地图...</p>
                      <p class="text-blue-600 text-sm mt-2">请稍后，地图即将展示</p>
                    </div>
                  </div>
                </div>
                
                <!-- 地图控制栏 -->
                <div class="absolute top-4 right-4 bg-white/90 backdrop-blur-sm rounded-lg p-3 shadow-lg z-10">
                  <div class="flex items-center space-x-2 text-sm text-gray-600">
                    <i class="fa fa-info-circle text-blue-500"></i>
                    <span>点击岛屿查看详情</span>
                  </div>
                </div>
              </div>
              
              <!-- 岛屿图例 -->
              <div class="p-6 bg-gray-50 border-t">
                <h3 class="text-lg font-semibold text-gray-800 mb-4 text-center">岛屿图例</h3>
                <div class="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-7 gap-3">
                  <div 
                    v-for="(island, key) in islandsData" 
                    :key="key"
                    class="flex items-center space-x-2 p-3 bg-white rounded-lg shadow-sm hover:shadow-md transition-all duration-300 cursor-pointer group"
                    @click="showIslandInfo(key)"
                  >
                    <div 
                      class="w-4 h-4 rounded-full flex-shrink-0 group-hover:scale-110 transition-transform"
                      :style="{ backgroundColor: island.color }"
                    ></div>
                    <div class="min-w-0">
                      <p class="text-sm font-medium text-gray-800 truncate">{{ island.name }}</p>
                      <p class="text-xs text-gray-500">{{ island.universities }}所高校</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 地图统计信息 -->
            <div class="mt-8 grid grid-cols-1 md:grid-cols-3 gap-6">
              <div class="bg-white rounded-xl p-6 shadow-lg text-center">
                <div class="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center mx-auto mb-4">
                  <i class="fa fa-university text-blue-600 text-xl"></i>
                </div>
                <h4 class="text-lg font-semibold text-gray-800 mb-2">高等院校</h4>
                <p class="text-3xl font-bold text-blue-600 mb-2">{{ getTotalUniversities() }}</p>
                <p class="text-sm text-gray-600">所印尼高校参与合作</p>
              </div>
              
              <div class="bg-white rounded-xl p-6 shadow-lg text-center">
                <div class="w-12 h-12 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                  <i class="fa fa-building text-green-600 text-xl"></i>
                </div>
                <h4 class="text-lg font-semibold text-gray-800 mb-2">企业机构</h4>
                <p class="text-3xl font-bold text-green-600 mb-2">{{ getTotalCompanies() }}</p>
                <p class="text-sm text-gray-600">家企业参与产教融合</p>
              </div>
              
              <div class="bg-white rounded-xl p-6 shadow-lg text-center">
                <div class="w-12 h-12 bg-purple-100 rounded-full flex items-center justify-center mx-auto mb-4">
                  <i class="fa fa-map text-purple-600 text-xl"></i>
                </div>
                <h4 class="text-lg font-semibold text-gray-800 mb-2">所覆盖岛屿</h4>
                <p class="text-3xl font-bold text-purple-600 mb-2">{{ Object.keys(islandsData).length }}</p>
                <p class="text-sm text-gray-600">个主要岛屿地区</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 联盟使命与愿景 -->
      <section class="py-12 bg-gray-50">
        <div class="container mx-auto px-4">
          <div class="text-center mb-12">
            <h2 class="text-3xl font-bold text-gray-800 mb-4">使命与愿景</h2>
            <div class="w-24 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto"></div>
          </div>
          
          <div class="grid grid-cols-1 md:grid-cols-2 gap-8 max-w-4xl mx-auto">
            <!-- 使命 -->
            <div class="bg-white rounded-xl p-8 shadow-sm text-center">
              <div class="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mx-auto mb-6">
                <i class="fa fa-bullseye text-blue-500 text-2xl"></i>
              </div>
              <h3 class="text-xl font-bold text-gray-800 mb-4">联盟使命</h3>
              <p class="text-gray-600 leading-relaxed">
                {{ allianceInfo.mission || '搭建中印尼职业教育合作桥梁，促进产教深度融合，培养适应两国经济社会发展需求的高素质技术技能人才，推动职业教育国际化发展，服务"一带一路"建设。' }}
              </p>
            </div>
            
            <!-- 愿景 -->
            <div class="bg-white rounded-xl p-8 shadow-sm text-center">
              <div class="w-16 h-16 bg-purple-100 rounded-full flex items-center justify-center mx-auto mb-6">
                <i class="fa fa-eye text-purple-500 text-2xl"></i>
              </div>
              <h3 class="text-xl font-bold text-gray-800 mb-4">联盟愿景</h3>
              <p class="text-gray-600 leading-relaxed">
                {{ allianceInfo.vision || '成为中印尼职业教育合作的引领者，构建产教融合的国际典范，打造具有全球影响力的职业教育合作平台，为两国职业教育现代化和国际化发展贡献力量。' }}
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- 联盟组织结构 -->
      <section class="py-12 bg-white">
        <div class="container mx-auto px-4">
          <div class="text-center mb-12">
            <h2 class="text-3xl font-bold text-gray-800 mb-4">联盟组织结构</h2>
            <div class="w-24 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto"></div>
          </div>
          
          <div class="max-w-5xl mx-auto">
            <!-- 组织架构图 -->
            <div class="bg-gray-50 rounded-xl p-8 mb-8">
              <div class="text-center mb-6">
                <h3 class="text-xl font-semibold text-gray-800 mb-2">组织架构</h3>
                <p class="text-gray-600">联盟采用理事会制，下设专业委员会和工作机构</p>
              </div>
              
              <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <!-- 理事会 -->
                <div class="text-center">
                  <div class="w-20 h-20 bg-blue-500 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-users text-white text-2xl"></i>
                  </div>
                  <h4 class="font-semibold text-gray-800 mb-2">理事会</h4>
                  <p class="text-sm text-gray-600">联盟最高决策机构</p>
                </div>
                
                <!-- 秘书处 -->
                <div class="text-center">
                  <div class="w-20 h-20 bg-green-500 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-cogs text-white text-2xl"></i>
                  </div>
                  <h4 class="font-semibold text-gray-800 mb-2">秘书处</h4>
                  <p class="text-sm text-gray-600">日常事务执行机构</p>
                </div>
                
                <!-- 专业委员会 -->
                <div class="text-center">
                  <div class="w-20 h-20 bg-purple-500 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-graduation-cap text-white text-2xl"></i>
                  </div>
                  <h4 class="font-semibold text-gray-800 mb-2">专业委员会</h4>
                  <p class="text-sm text-gray-600">专业领域咨询机构</p>
                </div>
              </div>
            </div>
            
            <!-- 详细结构说明 -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div class="bg-gray-50 rounded-xl p-6">
                <h4 class="font-semibold text-gray-800 mb-4 flex items-center">
                  <i class="fa fa-sitemap mr-2 text-blue-500"></i>
                  理事会构成
                </h4>
                <ul class="space-y-2 text-gray-600">
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>中方理事：中国职业院校代表、企业代表、行业协会代表</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>印尼方理事：印尼职业院校代表、企业代表、政府部门代表</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>国际理事：国际组织代表、第三方机构代表</span>
                  </li>
                </ul>
              </div>
              
              <div class="bg-gray-50 rounded-xl p-6">
                <h4 class="font-semibold text-gray-800 mb-4 flex items-center">
                  <i class="fa fa-tasks mr-2 text-green-500"></i>
                  工作机构
                </h4>
                <ul class="space-y-2 text-gray-600">
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>国际合作部：负责国际交流与合作事务</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>产教融合部：负责产教融合项目推进</span>
                  </li>
                  <li class="flex items-start">
                    <i class="fa fa-check-circle text-green-500 mr-2 mt-1"></i>
                    <span>标准建设部：负责标准制定与互认</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 联盟成员 -->
      <section class="py-12 bg-gray-50">
        <div class="container mx-auto px-4">
          <div class="text-center mb-12">
            <h2 class="text-3xl font-bold text-gray-800 mb-4">联盟成员</h2>
            <div class="w-24 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto"></div>
          </div>
          
          <div class="max-w-6xl mx-auto">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
              <!-- 中国高校成员 -->
              <router-link to="/china-universities" class="bg-white rounded-xl p-6 shadow-sm block hover:shadow transition" title="查看中国高校模块">
                <div class="text-center mb-6">
                  <div class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-university text-red-500 text-xl"></i>
                  </div>
                  <h3 class="text-xl font-bold text-gray-800">中国高校成员</h3>
                </div>
                <div class="flex items-center justify-center">
                  <span class="text-gray-700">数量：<span class="font-semibold">{{ memberCounts.chinaUniversities }}</span></span>
                </div>
              </router-link>

              <!-- 印尼高校成员 -->
              <router-link to="/indonesia-universities" class="bg-white rounded-xl p-6 shadow-sm block hover:shadow transition" title="查看印尼高校模块">
                <div class="text-center mb-6">
                  <div class="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-graduation-cap text-blue-500 text-xl"></i>
                  </div>
                  <h3 class="text-xl font-bold text-gray-800">印尼高校成员</h3>
                </div>
                <div class="flex items-center justify-center">
                  <span class="text-gray-700">数量：<span class="font-semibold">{{ memberCounts.indoUniversities }}</span></span>
                </div>
              </router-link>

              <!-- 中资企业成员 -->
              <router-link to="/china-companies" class="bg-white rounded-xl p-6 shadow-sm block hover:shadow transition" title="查看中资企业模块">
                <div class="text-center mb-6">
                  <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fa fa-building text-green-500 text-xl"></i>
                  </div>
                  <h3 class="text-xl font-bold text-gray-800">中资企业成员</h3>
                </div>
                <div class="flex items-center justify-center">
                  <span class="text-gray-700">数量：<span class="font-semibold">{{ memberCounts.chinaCompanies }}</span></span>
                </div>
              </router-link>
            </div>
          </div>
        </div>
      </section>

      <!-- 合作项目列表 -->
      <section class="py-12 bg-white">
        <div class="container mx-auto px-4">
          <div class="text-center mb-10">
            <h2 class="text-3xl font-bold text-gray-800 mb-4">合作项目</h2>
            <div class="w-24 h-1 bg-gradient-to-r from-blue-500 to-purple-500 mx-auto"></div>
          </div>
          <div class="max-w-5xl mx-auto">
            <!-- 项目列表 -->
            <div class="space-y-4">
              <div v-for="project in paginatedProjects" :key="project.id" class="bg-white rounded-lg shadow-sm border p-6">
                <div class="flex justify-between items-start mb-3">
                  <h4 class="text-lg font-semibold text-gray-800">{{ project.name }}</h4>
                  <span :class="getStatusClass(project.status)">{{ getStatusName(project.status) }}</span>
                </div>
                <p class="text-gray-600 mb-3">{{ project.description }}</p>
                <div class="text-sm text-gray-500 mb-3">
                  <span class="mr-4">📅 {{ getDateRange(project) }}</span>
                  <span>🏢 {{ project.participants }}</span>
                </div>
                <button @click="openProjectDetail(project)" class="text-blue-600 hover:text-blue-800 text-sm font-medium">查看详情 →</button>
              </div>
              
              <!-- 空状态 -->
              <div v-if="projects.length === 0" class="text-center py-12">
                <div class="text-gray-400 text-lg mb-2">📋</div>
                <p class="text-gray-500">暂无合作项目</p>
              </div>
            </div>
            
            <!-- 分页 -->
            <div v-if="projects.length > 0" class="flex justify-center items-center space-x-4 mt-8">
              <button @click="prevPage()" :disabled="currentPage <= 1" class="px-4 py-2 text-gray-600 hover:text-blue-600 disabled:opacity-50">
                ← 上一页
              </button>
              <span class="text-gray-600">第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
              <button @click="nextPage()" :disabled="currentPage >= totalPages" class="px-4 py-2 text-gray-600 hover:text-blue-600 disabled:opacity-50">
                下一页 →
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- 加入联盟 -->
      <section class="py-12 bg-gradient-to-r from-blue-600 to-purple-600 text-white">
        <div class="container mx-auto px-4 text-center">
          <h2 class="text-3xl font-bold mb-6">加入联盟</h2>
          <p class="text-xl text-blue-100 mb-8 max-w-3xl mx-auto">
            欢迎更多中印尼职业教育机构、企业、行业协会加入联盟，
            共同推动中印尼职业教育合作发展
          </p>
          
          <div class="flex justify-center">
            <button class="bg-white text-blue-600 hover:bg-gray-100 px-8 py-3 rounded-lg font-medium transition-colors">
              <i class="fa fa-handshake-o mr-2"></i>
              申请加入
            </button>
          </div>
        </div>
      </section>
    </main>

    <!-- 项目详情弹窗 -->
    <div v-if="showProjectDetail" class="fixed inset-0 bg-black bg-opacity-50 z-50">
      <div class="flex items-center justify-center min-h-screen p-4 pt-20 pb-4">
        <div class="bg-white rounded-lg max-w-3xl w-full max-h-[calc(100vh-6rem)] overflow-hidden shadow-xl">
          <div class="max-h-[calc(100vh-6rem)] overflow-y-auto scrollbar-thin scrollbar-thumb-gray-300 scrollbar-track-gray-100">
            <div class="p-6">
            <div class="flex justify-between items-start mb-4">
              <h3 class="text-xl font-bold text-gray-800">{{ selectedProject?.name || '项目名称' }}</h3>
              <button @click="closeProjectDetail()" class="text-gray-400 hover:text-gray-600">
                <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                </svg>
              </button>
            </div>
            
            <div v-if="selectedProject" class="space-y-4">
              <!-- 项目基本信息 -->
              <div class="bg-blue-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">项目基本信息</h4>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目名称</label>
                    <span class="text-gray-900">{{ selectedProject.projectName || selectedProject.name }}</span>
                  </div>
                  
                  <div v-if="selectedProject.projectCode">
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目编号</label>
                    <span class="text-gray-900">{{ selectedProject.projectCode }}</span>
                  </div>
                  
                  <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目类型</label>
                    <span class="text-gray-900">{{ getProjectTypeName(selectedProject.projectType || selectedProject.type) }}</span>
                  </div>
                  
                  <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目状态</label>
                    <span :class="getStatusClass(selectedProject.projectStatus || selectedProject.status)">{{ getStatusName(selectedProject.projectStatus || selectedProject.status) }}</span>
                  </div>
                  
                  <div v-if="selectedProject.priority">
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目优先级</label>
                    <span :class="getPriorityClass(selectedProject.priority)">{{ getPriorityText(selectedProject.priority) }}</span>
                  </div>
                  
                  <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">开始日期</label>
                    <span class="text-gray-900">{{ formatDate(selectedProject.startDate) }}</span>
                  </div>
                  
                  <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">结束日期</label>
                    <span class="text-gray-900">{{ formatDate(selectedProject.endDate) }}</span>
                  </div>
                  
                  <div v-if="selectedProject.progress !== undefined">
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目进度</label>
                    <div class="flex items-center space-x-2">
                      <div class="flex-1 bg-gray-200 rounded-full h-2">
                        <div class="bg-blue-500 h-2 rounded-full" :style="{ width: (selectedProject.progress || 0) + '%' }"></div>
                      </div>
                      <span class="text-sm text-gray-600">{{ selectedProject.progress || 0 }}%</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 项目财务信息 -->
              <div v-if="selectedProject.budget || selectedProject.actualCost" class="bg-green-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">财务信息</h4>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div v-if="selectedProject.budget">
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目预算</label>
                    <span class="text-gray-900">¥{{ formatBudget(selectedProject.budget) }}</span>
                  </div>
                  
                  <div v-if="selectedProject.actualCost">
                    <label class="block text-sm font-medium text-gray-700 mb-1">实际花费</label>
                    <span class="text-gray-900">¥{{ formatBudget(selectedProject.actualCost) }}</span>
                  </div>
                </div>
              </div>

              <!-- 组织机构信息 -->
              <div class="bg-purple-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">组织机构</h4>
                <div class="space-y-3">
                  <div v-if="selectedProject.leadOrganization">
                    <label class="block text-sm font-medium text-gray-700 mb-1">牵头单位</label>
                    <div class="text-gray-900 bg-white p-2 rounded">{{ selectedProject.leadOrganization }}</div>
                  </div>
                  
                  <div v-if="selectedProject.participatingOrganizations || selectedProject.participants">
                    <label class="block text-sm font-medium text-gray-700 mb-1">参与单位</label>
                    <div class="text-gray-900 bg-white p-3 rounded whitespace-pre-wrap">{{ selectedProject.participatingOrganizations || selectedProject.participants }}</div>
                  </div>
                </div>
              </div>

              <!-- 联系人信息 -->
              <div v-if="selectedProject.contactName || selectedProject.contactPhone || selectedProject.contactEmail" class="bg-yellow-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">联系人信息</h4>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div v-if="selectedProject.contactName">
                    <label class="block text-sm font-medium text-gray-700 mb-1">项目负责人</label>
                    <span class="text-gray-900">{{ selectedProject.contactName }}</span>
                  </div>
                  
                  <div v-if="selectedProject.contactPhone">
                    <label class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
                    <span class="text-gray-900">{{ selectedProject.contactPhone }}</span>
                  </div>
                  
                  <div v-if="selectedProject.contactEmail" class="md:col-span-2">
                    <label class="block text-sm font-medium text-gray-700 mb-1">联系邮箱</label>
                    <span class="text-gray-900">{{ selectedProject.contactEmail }}</span>
                  </div>
                </div>
              </div>

              <!-- 项目详细信息 -->
              <div v-if="selectedProject.objectives || selectedProject.description || selectedProject.achievements" class="bg-gray-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">项目详细信息</h4>
                <div class="space-y-4">
                  <div v-if="selectedProject.objectives">
                    <label class="block text-sm font-medium text-gray-700 mb-2">项目目标</label>
                    <div class="text-gray-900 leading-relaxed bg-white p-4 rounded border whitespace-pre-wrap">{{ selectedProject.objectives }}</div>
                  </div>
                  
                  <div v-if="selectedProject.description">
                    <label class="block text-sm font-medium text-gray-700 mb-2">项目描述</label>
                    <div class="text-gray-900 leading-relaxed bg-white p-4 rounded border whitespace-pre-wrap">{{ selectedProject.description }}</div>
                  </div>
                  
                  <div v-if="selectedProject.achievements">
                    <label class="block text-sm font-medium text-gray-700 mb-2">项目成果</label>
                    <div class="text-gray-900 leading-relaxed bg-white p-4 rounded border whitespace-pre-wrap">{{ selectedProject.achievements }}</div>
                  </div>
                </div>
              </div>
              
              <!-- 项目附件部分 -->
              <div v-if="selectedProject.attachmentUrl || (selectedProject.attachments && selectedProject.attachments.length > 0)" class="bg-orange-50 p-4 rounded-lg mb-4">
                <h4 class="text-lg font-semibold text-gray-800 mb-2">项目附件</h4>
                
                <!-- 单个附件URL -->
                <div v-if="selectedProject.attachmentUrl" class="mb-3">
                  <div class="flex items-center justify-between bg-white p-3 rounded border">
                    <div class="flex items-center space-x-2">
                      <i class="fa fa-file-o text-gray-500"></i>
                      <span class="text-gray-900">项目附件</span>
                    </div>
                    <div class="flex space-x-2">
                      <a :href="selectedProject.attachmentUrl" target="_blank" class="text-blue-600 hover:text-blue-800 text-sm">查看</a>
                      <a :href="selectedProject.attachmentUrl" download class="text-green-600 hover:text-green-800 text-sm">下载</a>
                    </div>
                  </div>
                </div>
                
                <!-- 多个附件列表 -->
                <div v-if="selectedProject.attachments && selectedProject.attachments.length > 0" class="space-y-2">
                  <div v-for="(attachment, index) in selectedProject.attachments" :key="index" class="flex items-center justify-between bg-white p-3 rounded border">
                    <div class="flex items-center space-x-2">
                      <i class="fa fa-file-o text-gray-500"></i>
                      <span class="text-gray-900">{{ attachment.name }}</span>
                      <span class="text-sm text-gray-500">({{ getFileTypeLabel(attachment.type) }})</span>
                    </div>
                    <div class="flex space-x-2">
                      <button @click="previewAttachment(attachment)" class="text-blue-600 hover:text-blue-800 text-sm">预览</button>
                      <button @click="downloadAttachment(attachment)" class="text-green-600 hover:text-green-800 text-sm">下载</button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 岛屿信息模态框 -->
    <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 z-[9999] flex items-center justify-center p-4">
      <div class="bg-white rounded-lg max-w-md w-full max-h-[90vh] overflow-y-auto relative shadow-2xl">
        <!-- 指向岛屿的角部箭头 -->
        <div 
          v-if="selectedIsland" 
          class="absolute w-0 h-0 border-8 border-transparent"
          :class="{
            'border-b-white -top-4 left-4': getArrowDirection(getCurrentIslandKey()) === 'bottom-left',
            'border-b-white -top-4 right-4': getArrowDirection(getCurrentIslandKey()) === 'bottom-right',
            'border-t-white -bottom-4 left-4': getArrowDirection(getCurrentIslandKey()) === 'top-left',
            'border-t-white -bottom-4 right-4': getArrowDirection(getCurrentIslandKey()) === 'top-right',
            'border-r-white -left-4 top-4': getArrowDirection(getCurrentIslandKey()) === 'left-top',
            'border-r-white -left-4 bottom-4': getArrowDirection(getCurrentIslandKey()) === 'left-bottom',
            'border-l-white -right-4 top-4': getArrowDirection(getCurrentIslandKey()) === 'right-top',
            'border-l-white -right-4 bottom-4': getArrowDirection(getCurrentIslandKey()) === 'right-bottom'
          }"
        ></div>
        
        <div class="p-6">
          <div class="flex justify-between items-start mb-4">
            <h3 class="text-xl font-bold text-gray-800">{{ selectedIsland?.name || '岛屿信息' }}</h3>
            <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
              </svg>
            </button>
          </div>
          
          <div v-if="selectedIsland" class="space-y-4">
            <div class="flex items-center space-x-3">
              <div 
                class="w-6 h-6 rounded-full" 
                :style="{ backgroundColor: selectedIsland.color }"
              ></div>
              <span class="text-gray-600">{{ selectedIsland.name }}</span>
            </div>
            
            <div class="grid grid-cols-2 gap-4">
              <div class="bg-blue-50 rounded-lg p-4 text-center">
                <div class="text-2xl font-bold text-blue-600">{{ selectedIsland.universities }}</div>
                <div class="text-sm text-gray-600">高等院校</div>
              </div>
              
              <div class="bg-green-50 rounded-lg p-4 text-center">
                <div class="text-2xl font-bold text-green-600">{{ selectedIsland.companies }}</div>
                <div class="text-sm text-gray-600">合作企业</div>
              </div>
            </div>
            
            <div>
              <h4 class="font-medium text-gray-800 mb-2">岛屿介绍</h4>
              <p class="text-gray-600 text-sm leading-relaxed">{{ selectedIsland.description }}</p>
            </div>
            
            <div class="flex space-x-3 pt-2">
              <button 
                @click="closeModal"
                class="flex-1 bg-gray-100 hover:bg-gray-200 text-gray-800 py-2 px-4 rounded-lg transition"
              >
                关闭
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  
</template>

<style scoped>


/* 图钉样式 */
:deep(.island-pin) {
  z-index: 1001;
}

:deep(.pin-container) {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

:deep(.pin-icon) {
  position: relative;
  z-index: 2;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
  transition: all 0.3s ease;
  cursor: pointer;
}

:deep(.pin-icon:hover) {
  transform: scale(1.2);
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.4));
}

:deep(.pin-shadow) {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 8px;
  height: 8px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 50%;
  z-index: 1;
}

/* 地图容器样式 */
.map-container {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* 地图交互效果增强 */
:deep(.leaflet-interactive) {
  cursor: pointer;
  transition: all 0.3s ease;
}

:deep(.leaflet-interactive:hover) {
  filter: brightness(1.2);
}

/* 模态框角部箭头样式 */
.modal-arrow {
  position: absolute;
  width: 0;
  height: 0;
  border: 8px solid transparent;
  transition: all 0.3s ease;
}

/* 底部箭头 */
.modal-arrow.bottom-left {
  border-bottom-color: white;
  top: -16px;
  left: 16px;
}

.modal-arrow.bottom-right {
  border-bottom-color: white;
  top: -16px;
  right: 16px;
}

/* 顶部箭头 */
.modal-arrow.top-left {
  border-top-color: white;
  bottom: -16px;
  left: 16px;
}

.modal-arrow.top-right {
  border-top-color: white;
  bottom: -16px;
  right: 16px;
}

/* 左侧箭头 */
.modal-arrow.left-top {
  border-right-color: white;
  left: -16px;
  top: 16px;
}

.modal-arrow.left-bottom {
  border-right-color: white;
  left: -16px;
  bottom: 16px;
}

/* 右侧箭头 */
.modal-arrow.right-top {
  border-left-color: white;
  right: -16px;
  top: 16px;
}

.modal-arrow.right-bottom {
  border-left-color: white;
  right: -16px;
  bottom: 16px;
}
</style>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import publicApi from '@/api/modules/public'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

// 修复Leaflet默认图标路径问题
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png'
})
// 地图相关导入将在后续重新添加

// 联盟基本信息
const allianceInfo = ref({
  name: '中印尼职业教育产教联盟',
  englishName: 'China-Indonesia Vocational Education Industry-Education Alliance',
  description: '中印尼职业教育产教联盟（China-Indonesia Vocational Education Industry-Education Alliance）成立于2023年，是由中国和印尼两国职业教育机构、企业、行业协会等共同发起成立的国际性合作组织。',
  establishDate: '2023年',
  contactInfo: {
    address: '湖北省武汉市洪山区花山街道花城大道软件新城2期b13栋',
    phone: '+027 12345678',
    email: 'contact@example.com'
  }
})

// 加载状态
const loading = ref(false)

// 地图相关变量
const mapContainer = ref()
let indonesiaMap = null
const showModal = ref(false)
const selectedIsland = ref(null)

// 印尼岛屿数据 - 按规范使用颂色配置
const islandsData = {
  sumatra: {
    name: '苏门答腊岛',
    coordinates: [
      [-5.5, 95.0], [-5.8, 96.5], [-6.2, 97.8], [-6.5, 99.2], [-6.8, 100.5], 
      [-7.0, 101.8], [-7.2, 103.0], [-7.0, 104.2], [-6.8, 105.3], [-6.5, 106.2],
      [-6.0, 106.8], [-5.5, 107.0], [-5.0, 106.8], [-4.5, 106.5], [-4.0, 106.0],
      [-3.5, 105.5], [-3.0, 105.0], [-2.5, 104.5], [-2.0, 104.0], [-1.5, 103.5],
      [-1.0, 103.0], [-0.5, 102.5], [0.0, 102.0], [0.5, 101.5], [1.0, 101.0],
      [1.5, 100.5], [2.0, 100.0], [2.5, 99.5], [3.0, 99.0], [3.5, 98.5],
      [4.0, 98.0], [4.5, 97.5], [5.0, 97.0], [5.5, 96.5], [6.0, 96.0],
      [6.0, 95.5], [5.8, 95.2], [5.5, 95.0]
    ],
    color: '#ef4444', // 红色
    universities: 15,
    companies: 8,
    description: '印尼第二大岛屿，拥有丰富的石油、天然气和农业资源。在能源开发和农业技术方面与中国合作潜力巨大。'
  },
  java: {
    name: '爪哇岛',
    coordinates: [
      [-8.5, 105.5], [-8.3, 106.2], [-8.1, 107.0], [-7.9, 107.8], [-7.7, 108.5],
      [-7.5, 109.2], [-7.3, 109.8], [-7.1, 110.5], [-6.9, 111.2], [-6.7, 111.8],
      [-6.5, 112.5], [-6.3, 113.2], [-6.1, 113.8], [-5.9, 114.5], [-6.0, 114.5],
      [-6.2, 113.8], [-6.4, 113.2], [-6.6, 112.5], [-6.8, 111.8], [-7.0, 111.2],
      [-7.2, 110.5], [-7.4, 109.8], [-7.6, 109.2], [-7.8, 108.5], [-8.0, 107.8],
      [-8.2, 107.0], [-8.4, 106.2], [-8.5, 105.5]
    ],
    color: '#10b981', // 青绿色
    universities: 32,
    companies: 25,
    description: '印尼的经济和教育中心，集中了最优质的教育资源和产业集群。与中国在职业教育领域合作密切。'
  },
  kalimantan: {
    name: '加里曼丹岛',
    coordinates: [
      [-4.5, 108.5], [-4.0, 109.5], [-3.5, 110.5], [-3.0, 111.5], [-2.5, 112.5],
      [-2.0, 113.5], [-1.5, 114.5], [-1.0, 115.5], [-0.5, 116.5], [0.0, 117.5],
      [0.5, 118.5], [1.0, 119.0], [1.5, 118.8], [2.0, 118.5], [2.5, 118.2],
      [3.0, 117.8], [3.5, 117.5], [4.0, 117.2], [4.5, 116.8], [5.0, 116.5],
      [5.5, 116.2], [6.0, 115.8], [6.5, 115.5], [7.0, 115.2], [7.0, 114.5],
      [6.8, 113.8], [6.5, 113.0], [6.2, 112.2], [5.8, 111.5], [5.5, 110.8],
      [5.2, 110.0], [4.8, 109.2], [4.5, 108.5]
    ],
    color: '#3b82f6', // 蓝色
    universities: 12,
    companies: 6,
    description: '世界第三大岛屿，矿产资源丰富。新首都建设带来巨大发展机遇，在绿色建筑和环保技术方面合作前景广阔。'
  },
  sulawesi: {
    name: '苏拉威西岛',
    coordinates: [
      [-6.0, 118.0], [-5.5, 118.8], [-5.0, 119.5], [-4.5, 120.2], [-4.0, 120.8],
      [-3.5, 121.5], [-3.0, 122.2], [-2.5, 122.8], [-2.0, 123.5], [-1.5, 124.2],
      [-1.0, 124.8], [-0.5, 125.0], [0.0, 124.8], [0.5, 124.5], [1.0, 124.2],
      [1.5, 123.8], [2.0, 123.5], [2.0, 122.8], [1.8, 122.0], [1.5, 121.2],
      [1.2, 120.5], [0.8, 119.8], [0.5, 119.0], [0.2, 118.2], [-0.2, 117.5],
      [-0.5, 116.8], [-1.0, 116.0], [-1.5, 115.2], [-2.0, 114.5], [-2.5, 113.8],
      [-3.0, 113.0], [-3.5, 112.2], [-4.0, 111.5], [-4.5, 110.8], [-5.0, 110.0],
      [-5.5, 109.2], [-6.0, 108.5], [-6.0, 118.0]
    ],
    color: '#22c55e', // 绿色
    universities: 8,
    companies: 4,
    description: 'K字形岛屿，海洋资源丰富。在海洋经济、生态旅游和农产品加工方面与中国有良好合作基础。'
  },
  papua: {
    name: '巴布亚岛',
    coordinates: [
      [-9.0, 130.0], [-8.5, 131.2], [-8.0, 132.5], [-7.5, 133.8], [-7.0, 135.0],
      [-6.5, 136.2], [-6.0, 137.5], [-5.5, 138.8], [-5.0, 140.0], [-4.5, 141.0],
      [-4.0, 140.8], [-3.5, 140.5], [-3.0, 140.2], [-2.5, 139.8], [-2.0, 139.5],
      [-1.5, 139.2], [-1.0, 138.8], [-1.0, 138.0], [-1.2, 137.2], [-1.5, 136.5],
      [-1.8, 135.8], [-2.0, 135.0], [-2.2, 134.2], [-2.5, 133.5], [-2.8, 132.8],
      [-3.0, 132.0], [-3.2, 131.2], [-3.5, 130.5], [-3.8, 129.8], [-4.0, 129.0],
      [-4.2, 128.2], [-4.5, 127.5], [-4.8, 126.8], [-5.0, 126.0], [-5.2, 125.2],
      [-5.5, 124.5], [-5.8, 123.8], [-6.0, 123.0], [-6.2, 122.2], [-6.5, 121.5],
      [-6.8, 120.8], [-7.0, 120.0], [-7.2, 119.2], [-7.5, 118.5], [-7.8, 117.8],
      [-8.0, 117.0], [-8.2, 116.2], [-8.5, 115.5], [-8.8, 114.8], [-9.0, 114.0],
      [-9.0, 113.0], [-9.0, 112.0], [-9.0, 111.0], [-9.0, 130.0]
    ],
    color: '#eab308', // 黄色
    universities: 3,
    companies: 2,
    description: '世界第二大岛屿的西半部，生物多样性极丰富。在矿业技术、生态保护和基础设施建设方面合作潜力巨大。'
  },
  bali: {
    name: '巴厘岛',
    coordinates: [
      [-8.8, 115.0], [-8.7, 115.2], [-8.6, 115.4], [-8.5, 115.6], [-8.4, 115.7],
      [-8.3, 115.6], [-8.2, 115.4], [-8.1, 115.2], [-8.1, 115.0], [-8.2, 114.8],
      [-8.3, 114.6], [-8.4, 114.4], [-8.5, 114.2], [-8.6, 114.0], [-8.7, 114.2],
      [-8.8, 114.4], [-8.8, 114.6], [-8.8, 114.8], [-8.8, 115.0]
    ],
    color: '#ec4899', // 粉色
    universities: 4,
    companies: 3,
    description: '著名的旅游岛屿，文化底蕴深厚。在旅游管理、文化交流和艺术教育方面与中国有广阔合作空间。'
  },
  lombok: {
    name: '龙目岛',
    coordinates: [
      [-8.9, 116.0], [-8.8, 116.2], [-8.7, 116.4], [-8.6, 116.6], [-8.5, 116.8],
      [-8.4, 116.9], [-8.3, 116.8], [-8.2, 116.6], [-8.1, 116.4], [-8.1, 116.2],
      [-8.1, 116.0], [-8.2, 115.8], [-8.3, 115.6], [-8.4, 115.4], [-8.5, 115.2],
      [-8.6, 115.0], [-8.7, 115.2], [-8.8, 115.4], [-8.9, 115.6], [-8.9, 115.8],
      [-8.9, 116.0]
    ],
    color: '#84cc16', // 浅绿色
    universities: 2,
    companies: 1,
    description: '新兴旅游岛屿，自然景观壮丽。在生态旅游、水产养殖和环境保护技术方面具有合作潜力。'
  }
}

// 岛屿数据将在后续重新定义

// 响应式数据
const memberCounts = ref({
  chinaUniversities: 32,
  indoUniversities: 26,
  chinaCompanies: 18
})

const projects = ref([])
const currentPage = ref(1)
const pageSize = 5
const showProjectDetail = ref(false)
const selectedProject = ref(null)

// 计算属性
const totalPages = computed(() => {
  return Math.max(1, Math.ceil(projects.value.length / pageSize))
})

const paginatedProjects = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return projects.value.slice(start, end)
})

/**
 * 获取联盟基本信息
 */
const fetchAllianceInfo = async () => {
  try {
    loading.value = true
    console.log('开始获取联盟信息...')
    const data = await publicApi.getAllianceInfo()
    console.log('API返回的联盟数据:', data)
    if (data) {
      console.log('更新联盟信息，API数据:', {
        name: data.name,
        englishName: data.englishName,
        description: data.description,
        establishedDate: data.establishedDate,
        mission: data.mission,
        vision: data.vision
      })
      // 更新联盟基本信息 - 完全使用API返回的数据，忽略编码问题
      if (data.name) allianceInfo.value.name = data.name
      if (data.englishName) allianceInfo.value.englishName = data.englishName
      if (data.description) allianceInfo.value.description = data.description
      if (data.establishedDate) allianceInfo.value.establishDate = new Date(data.establishedDate).getFullYear() + '年'
      if (data.mission) allianceInfo.value.mission = data.mission
      if (data.vision) allianceInfo.value.vision = data.vision
      if (data.contactAddress) allianceInfo.value.contactInfo.address = data.contactAddress
      if (data.contactPhone) allianceInfo.value.contactInfo.phone = data.contactPhone
      if (data.contactEmail) allianceInfo.value.contactInfo.email = data.contactEmail
      
      console.log('联盟信息更新后的值:', {
        name: allianceInfo.value.name,
        englishName: allianceInfo.value.englishName,
        contactAddress: allianceInfo.value.contactInfo.address,
        contactPhone: allianceInfo.value.contactInfo.phone,
        contactEmail: allianceInfo.value.contactInfo.email
      })
      console.log('联盟信息更新完成:', allianceInfo.value)
    } else {
      console.warn('API返回的数据为空')
    }
  } catch (error) {
    console.error('获取联盟信息失败:', error)
    // 保持默认数据，不显示错误消息
  } finally {
    loading.value = false
  }
}

/**
 * 获取成员数量统计
 */
const fetchMemberStats = async () => {
  try {
    console.log('开始加载联盟成员统计数据...')
    const data = await publicApi.getAllianceMemberStats()
    console.log('联盟成员API响应:', data)
    if (data) {
      // 根据后端返回的数据结构进行映射
      const typeStats = data.typeStats || {}
      console.log('联盟成员typeStats:', typeStats)
      memberCounts.value = {
        chinaUniversities: typeStats.china_university || memberCounts.value.chinaUniversities,
        indoUniversities: typeStats.indonesia_university || memberCounts.value.indoUniversities,
        chinaCompanies: typeStats.china_company || memberCounts.value.chinaCompanies
      }
      console.log('联盟成员统计数据更新:', memberCounts.value)
    }
  } catch (error) {
    console.error('获取联盟成员统计失败:', error)
    // 保持默认数据
  }
}

/**
 * 获取合作项目列表
 */
const fetchProjects = async () => {
  try {
    const response = await publicApi.getAllianceProjects({
      current: currentPage.value,
      size: pageSize
    })
    console.log('API返回数据:', response)
    
    // 确保API返回了有效数据
    if (response && Array.isArray(response.records)) {
      console.log('处理API数据，项目数量:', response.records.length)
      projects.value = response.records.map(project => ({
        id: project.id,
        name: project.projectName || project.name || '未命名项目',
        type: project.projectType || project.type || 'other',
        typeName: getProjectTypeName(project.projectType || project.type),
        startDate: project.startDate,
        endDate: project.endDate,
        status: project.projectStatus || project.status || 'planning',
        statusName: getStatusName(project.projectStatus || project.status),
        participants: project.participatingOrganizations || project.leadOrganization || project.participants || '',
        description: project.description || project.objectives || '',
        progress: project.progress || 0
      }))
      totalPages.value = Math.ceil((response.total || response.records.length || 0) / pageSize)
      console.log('成功加载', projects.value.length, '个项目')
      return // 成功处理数据，直接返回
    } else {
      console.warn('API返回数据格式异常:', response)
    }
  } catch (error) {
    console.error('API调用失败:', error)
  }
  
  // 只有在API调用失败或返回无效数据时才使用备选数据
  console.log('使用备选数据')
  loadProjects()
}

// 加载合作项目（备选数据）
function loadProjects() {
  console.warn('正在使用备选数据，这表明API调用可能失败')
  try {
    // 首先尝试从localStorage获取之前保存的数据
    let projectData = JSON.parse(localStorage.getItem('admin_alliance_projects') || 'null')
    
    // 如果localStorage中没有数据，使用默认测试数据（但不保存到localStorage）
    if (!Array.isArray(projectData) || projectData.length === 0) {
      console.log('使用默认测试数据')
      projectData = [
        {
          id: 1001,
          name: '中印尼职业教育师资能力提升项目',
          type: 'training',
          typeName: '培训项目',
          startDate: '2025-03-01',
          endDate: '2025-06-30',
          status: 'active',
          statusName: '进行中',
          participants: '深圳职业技术学院、万隆理工学院、华为印尼公司',
          description: '围绕AI与网络技术方向，开展10门课程的联合师资培训与认证。'
        },
        {
          id: 1002,
          name: '职业教育课程共建与标准互认研究',
          type: 'research',
          typeName: '研究项目',
          startDate: '2025-01-15',
          endDate: '2025-12-31',
          status: 'planning',
          statusName: '规划中',
          participants: '中国教育国际交流协会、印尼职业教育协会',
          description: '共建专业群课程体系与评价标准，推进中印尼职业教育标准互认试点。'
        },
        {
          id: 1003,
          name: '新能源汽车方向学生联合实习项目',
          type: 'internship',
          typeName: '实习项目',
          startDate: '2025-07-01',
          endDate: '2025-09-30',
          status: 'planning',
          statusName: '规划中',
          participants: '比亚迪印尼公司、上海交通职业技术学院',
          description: '面向电驱、电池与整车调试岗位，开展暑期企业联合实习与岗位实践。'
        }
      ]
      // 注意：不再自动保存默认数据到localStorage，避免覆盖真实数据
    }
    
    // 按开始日期倒序排序
    projectData.sort((a, b) => {
      const dateA = a.startDate ? new Date(a.startDate).getTime() : 0
      const dateB = b.startDate ? new Date(b.startDate).getTime() : 0
      return dateB - dateA
    })
    
    projects.value = projectData
    console.log('备选数据加载完成，项目数量:', projectData.length)
  } catch (error) {
    console.error('加载备选数据失败:', error)
    projects.value = []
  }
}

// 获取项目类型名称
function getProjectTypeName(type) {
  const typeMap = {
    'training': '培训项目',
    'research': '研究项目',
    'internship': '实习项目',
    'exchange': '交流项目'
  }
  return typeMap[type] || type || ''
}

// 获取状态名称
function getStatusName(status) {
  const statusMap = {
    'active': '进行中',
    'planning': '规划中',
    'finished': '已完成'
  }
  return statusMap[status] || status || ''
}

// 获取状态样式类
function getStatusClass(status) {
  const classMap = {
    'active': 'text-xs px-2 py-1 rounded bg-green-100 text-green-700',
    'planning': 'text-xs px-2 py-1 rounded bg-yellow-100 text-yellow-700',
    'finished': 'text-xs px-2 py-1 rounded bg-gray-100 text-gray-700'
  }
  return classMap[status] || 'text-xs px-2 py-1 rounded bg-gray-100 text-gray-700'
}

// 获取日期范围
function getDateRange(project) {
  const dates = [project.startDate, project.endDate].filter(Boolean)
  return dates.join(' ~ ')
}

// 分页方法
function prevPage() {
  if (currentPage.value > 1) {
    currentPage.value--
    fetchProjects()
  }
}

function nextPage() {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    fetchProjects()
  }
}

// 项目详情弹窗
function openProjectDetail(project) {
  selectedProject.value = project
  showProjectDetail.value = true
}

function closeProjectDetail() {
  showProjectDetail.value = false
  selectedProject.value = null
}

// 格式化描述文本
function formatDescription(description) {
  if (!description) return ''
  // 将换行符转换为HTML段落
  return description.split('\n').filter(p => p.trim()).map(p => `<p class="text-lg leading-relaxed mb-6">${p.trim()}</p>`).join('')
}

// 格式化日期
function formatDate(dateStr) {
  if (!dateStr) return '暂无'
  try {
    const date = new Date(dateStr)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    })
  } catch (error) {
    return dateStr
  }
}

// 格式化预算金额
function formatBudget(amount) {
  if (!amount) return '0'
  return Number(amount).toLocaleString('zh-CN')
}

// 获取优先级文本
function getPriorityText(priority) {
  const priorityMap = {
    'high': '高优先级',
    'medium': '中优先级',
    'low': '低优先级'
  }
  return priorityMap[priority] || priority || '未设置'
}

// 获取优先级样式类
function getPriorityClass(priority) {
  const classMap = {
    'high': 'text-xs px-2 py-1 rounded bg-red-100 text-red-700',
    'medium': 'text-xs px-2 py-1 rounded bg-yellow-100 text-yellow-700',
    'low': 'text-xs px-2 py-1 rounded bg-green-100 text-green-700'
  }
  return classMap[priority] || 'text-xs px-2 py-1 rounded bg-gray-100 text-gray-700'
}

// 获取文件类型标签
function getFileTypeLabel(type) {
  const typeMap = {
    'pdf': 'PDF文档',
    'doc': 'Word文档',
    'docx': 'Word文档',
    'xls': 'Excel表格',
    'xlsx': 'Excel表格',
    'ppt': 'PPT演示',
    'pptx': 'PPT演示',
    'txt': '文本文件',
    'jpg': '图片',
    'jpeg': '图片',
    'png': '图片',
    'gif': '图片'
  }
  return typeMap[type?.toLowerCase()] || '未知类型'
}

// 预览附件
function previewAttachment(attachment) {
  if (attachment.url) {
    window.open(attachment.url, '_blank')
  } else {
    console.warn('附件预览URL不存在')
  }
}

// 下载附件
function downloadAttachment(attachment) {
  if (attachment.url) {
    const link = document.createElement('a')
    link.href = attachment.url
    link.download = attachment.name || 'attachment'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  } else {
    console.warn('附件下载URL不存在')
  }
}

// 组件挂载时初始化数据
    onMounted(async () => {
      // 获取联盟基本信息
      await fetchAllianceInfo()
      
      // 获取成员统计信息
      await fetchMemberStats()
      
      // 获取项目列表
      await fetchProjects()
      
      // 初始化地图
      await nextTick()
      setTimeout(() => {
        initIndonesiaMap()
      }, 300)
    })

    // 组件卸载时清理地图实例
    onUnmounted(() => {
      if (indonesiaMap) {
        indonesiaMap.remove()
        indonesiaMap = null
      }
    })

    // 初始化印尼地图
    const initIndonesiaMap = async () => {
      try {
        const mapElement = mapContainer.value
        if (!mapElement) {
          console.error('地图容器元素未找到')
          return
        }

        // 创建地图实例
        indonesiaMap = L.map(mapElement, {
          center: [-2.5, 118.0], // 印尼中心点
          zoom: 5,
          minZoom: 4,
          maxZoom: 8,
          zoomControl: true,
          attributionControl: false // 隐藏属性信息
        })

        // 添加底图图层 - 使用高德地图瓦片服务（国内可用）
        const tileLayer = L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=7&x={x}&y={y}&z={z}', {
          attribution: '© 高德地图',
          maxZoom: 19,
          tileSize: 256,
          subdomains: '1234'
        })
        tileLayer.addTo(indonesiaMap)

        // 等待地图准备就绪后添加岛屿
        indonesiaMap.whenReady(() => {
          addIslandPolygons()
        })

        console.log('地图初始化成功')
      } catch (error) {
        console.error('地图初始化失败:', error)
      }
    }

    // 添加岛屿图钉
    const addIslandPolygons = () => {
      if (!indonesiaMap) return

      Object.entries(islandsData).forEach(([key, island]) => {
        // 计算岛屿中心点
        const center = calculateIslandCenter(island.coordinates)
        
        // 添加图钉标记
        const pinMarker = L.marker(center, {
          icon: L.divIcon({
            className: 'island-pin',
            html: `
              <div class="pin-container">
                <div class="pin-icon" style="color: ${island.color}">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
                  </svg>
                </div>
                <div class="pin-shadow"></div>
              </div>
            `,
            iconSize: [24, 24],
            iconAnchor: [12, 24]
          })
        }).addTo(indonesiaMap)

        // 图钉点击事件
        pinMarker.on('click', () => {
          showIslandInfo(key)
        })
      })
    }

    // 计算岛屿中心点 - 基于边界框计算更准确的几何中心
    const calculateIslandCenter = (coordinates) => {
      // 找到经纬度的边界值
      let minLat = Infinity, maxLat = -Infinity
      let minLng = Infinity, maxLng = -Infinity
      
      coordinates.forEach(coord => {
        const lat = coord[0]
        const lng = coord[1]
        
        minLat = Math.min(minLat, lat)
        maxLat = Math.max(maxLat, lat)
        minLng = Math.min(minLng, lng)
        maxLng = Math.max(maxLng, lng)
      })
      
      // 计算边界框的中心点
      const centerLat = (minLat + maxLat) / 2
      const centerLng = (minLng + maxLng) / 2
      
      return [centerLat, centerLng]
    }

    // 计算箭头方向（指向岛屿）
    const getArrowDirection = (islandKey) => {
      const island = islandsData[islandKey]
      if (!island) return 'bottom-right'
      
      const center = calculateIslandCenter(island.coordinates)
      const mapCenter = [-2.5, 118.0] // 地图中心点
      
      const latDiff = center[0] - mapCenter[0]
      const lngDiff = center[1] - mapCenter[1]
      
      // 根据岛屿相对于地图中心的位置确定箭头方向（角部）
      if (latDiff > 0 && lngDiff > 0) {
        return 'bottom-right' // 岛屿在地图中心右下方
      } else if (latDiff > 0 && lngDiff < 0) {
        return 'bottom-left' // 岛屿在地图中心左下方
      } else if (latDiff < 0 && lngDiff > 0) {
        return 'top-right' // 岛屿在地图中心右上方
      } else if (latDiff < 0 && lngDiff < 0) {
        return 'top-left' // 岛屿在地图中心左上方
      } else if (latDiff > 0) {
        return 'bottom-left' // 岛屿在地图中心正下方
      } else if (latDiff < 0) {
        return 'top-left' // 岛屿在地图中心正上方
      } else if (lngDiff > 0) {
        return 'right-top' // 岛屿在地图中心正右方
      } else {
        return 'left-top' // 岛屿在地图中心正左方
      }
    }

    // 获取当前选中的岛屿键值
    const getCurrentIslandKey = () => {
      if (!selectedIsland.value) return null
      return Object.keys(islandsData).find(key => islandsData[key].name === selectedIsland.value.name)
    }

    // 显示岛屿信息
    const showIslandInfo = (islandKey) => {
      const island = islandsData[islandKey]
      if (island) {
        selectedIsland.value = island
        showModal.value = true
      }
    }

    // 关闭模态框
    const closeModal = () => {
      showModal.value = false
      selectedIsland.value = null
    }

    // 获取总高校数
    const getTotalUniversities = () => {
      return Object.values(islandsData).reduce((total, island) => total + island.universities, 0)
    }

    // 获取总企业数
    const getTotalCompanies = () => {
      return Object.values(islandsData).reduce((total, island) => total + island.companies, 0)
    }
</script>