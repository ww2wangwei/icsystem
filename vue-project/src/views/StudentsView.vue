<template>
  <div class="students">

    
    <!-- 页面标题区域 -->
    <section class="bg-gradient-to-r from-purple-600 to-violet-600 text-white py-8 mb-10">
      <div class="container mx-auto px-4">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
          <div>
            <div class="flex items-center mb-2">
              <i class="fa fa-users text-2xl mr-3"></i>
              <h1 class="text-2xl md:text-3xl font-bold">在华留学生</h1>
            </div>
            <p class="text-white/90">优质在华留学生人才库</p>
          </div>
          <div class="mt-4 md:mt-0 w-full md:w-auto">
            <div class="relative">
              <input 
                type="text" 
                v-model="searchQuery"
                placeholder="搜索学生..." 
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

    <section class="container mx-auto px-4 py-8">
      <!-- 简历提交入口 -->
      <div v-if="canSubmitResume" class="bg-white rounded-xl shadow-sm border border-gray-100 p-5 mb-8">
        <div class="flex flex-col md:flex-row md:items-center md:justify-between">
          <div class="mb-4 md:mb-0">
            <h2 class="text-lg font-semibold text-gray-800 mb-1">提交/上传简历</h2>
            <p class="text-gray-600 text-sm">填写个人信息并上传简历，提升被印尼中资企业发现的机会</p>
          </div>
          <div class="flex items-center gap-3">
            <button 
              @click="openResumeModal" 
              class="bg-purple-600 hover:bg-purple-700 text-white px-4 py-2 rounded-lg transition-colors btn-hover" 
              title="打开简历提交窗口"
            >
              <i class="fa fa-upload mr-2"></i>{{ resumeStatus.status ? '查看/编辑简历' : '提交简历' }}
            </button>
          </div>
        </div>
        
        <!-- 简历状态快速显示 -->
        <div v-if="resumeStatus.status" class="mt-4 pt-4 border-t border-gray-100">
          <div class="flex items-center justify-between">
            <div class="flex items-center">
              <div class="w-2 h-2 rounded-full mr-2" :class="{
                'bg-green-500': resumeStatus.status === 'approved',
                'bg-yellow-500': resumeStatus.status === 'pending',
                'bg-red-500': resumeStatus.status === 'rejected'
              }"></div>
              <span class="text-sm font-medium" :class="{
                'text-green-700': resumeStatus.status === 'approved',
                'text-yellow-700': resumeStatus.status === 'pending',
                'text-red-700': resumeStatus.status === 'rejected'
              }">
                {{ 
                  resumeStatus.status === 'approved' ? '简历已通过审核' : 
                  resumeStatus.status === 'pending' ? '简历审核中' : 
                  resumeStatus.status === 'rejected' ? '简历需要修改' : ''
                }}
              </span>
            </div>
            <span v-if="resumeStatus.reviewedAt" class="text-xs text-gray-500">
              {{ new Date(resumeStatus.reviewedAt).toLocaleDateString() }}
            </span>
          </div>
          <div v-if="resumeStatus.reviewNotes" class="mt-2 text-xs text-gray-600 bg-gray-50 p-2 rounded">
            <strong>审核意见：</strong>{{ resumeStatus.reviewNotes }}
          </div>
        </div>
      </div>

      <!-- 分类筛选器 -->
      <div class="filter-container">
        <div class="flex flex-wrap gap-3 mb-6">
          <!-- 学历层次筛选 -->
          <select 
            v-model="filters.educationLevel"
            class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-300 filter-select" 
            aria-label="学历层次筛选"
          >
            <option value="">学历层次</option>
            <option value="bachelor">本科</option>
            <option value="master">硕士</option>
            <option value="phd">博士</option>
            <option value="other">其他</option>
          </select>

          <!-- 中文水平筛选 -->
          <select 
            v-model="filters.chineseLevel"
            class="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-300 filter-select" 
            aria-label="中文水平筛选"
          >
            <option value="">中文水平</option>
            <option value="beginner">初级</option>
            <option value="intermediate">中级</option>
            <option value="advanced">高级</option>
            <option value="native">母语水平</option>
          </select>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p>正在加载学生数据...</p>
      </div>

      <!-- 错误提示 -->
      <div v-else-if="error" class="error-container">
        <p class="error-message">{{ error }}</p>
        <button @click="loadStudents" class="retry-button">重试</button>
      </div>

      <!-- 学生列表 -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="student in paginatedStudents" 
          :key="student.id"
          class="bg-white rounded-lg shadow-sm overflow-hidden hover:shadow-md transition-shadow border border-gray-100 student-card"
        >
          <div class="p-5">
            <div class="flex justify-between items-start mb-3">
              <h3 class="text-xl font-bold text-gray-800">{{ student.name }}</h3>
              <span class="bg-green-100 text-green-600 text-xs font-semibold px-2 py-1 rounded">已通过</span>
            </div>
            <p class="text-gray-600 mb-2">{{ student.major }}{{ student.school ? ` · ${student.school}` : '' }}</p>
            <p class="text-gray-500 text-sm mb-1">
              <i class="fa fa-graduation-cap mr-1"></i> 
              {{ student.educationLevel }}{{ student.graduationYear ? ` · ${student.graduationYear}年毕业` : '' }}
            </p>
            <div class="flex justify-between items-center pt-3 border-t border-gray-100">
              <div class="text-gray-600 text-sm bg-purple-50 px-3 py-2 rounded-md max-w-[75%] truncate">
                {{ student.skills || '—' }}
              </div>
              <button 
                @click="openStudentDetail(student.id)"
                class="bg-white border border-purple-200 text-purple-600 px-4 py-2 rounded-lg hover:bg-purple-50 transition-colors text-sm btn-hover" 
                title="查看详情"
              >
                <i class="fa fa-eye mr-1"></i>查看详情
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="filteredStudents.length === 0" class="empty-state">
        <i class="fa fa-users"></i>
        <p class="text-lg font-medium mb-2">暂无符合条件的学生</p>
        <p class="text-sm">请尝试调整筛选条件或搜索关键词</p>
      </div>

      <!-- 分页控件 -->
      <div v-if="filteredStudents.length > itemsPerPage" class="mt-10 flex justify-center">
        <nav class="pagination-nav">
          <div class="flex items-center space-x-1">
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
                  ? 'bg-purple-500 text-white' 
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
          </div>
        </nav>
      </div>
    </section>

    <!-- 简历提交弹窗 -->
    <div 
      v-if="showResumeModal" 
      class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center"
      @click="closeResumeModal"
    >
      <div 
        class="bg-white rounded-xl w-11/12 max-w-4xl shadow-xl max-h-[90vh] overflow-y-auto"
        @click.stop
      >
        <div class="flex items-center justify-between p-4 border-b sticky top-0 bg-white">
          <h3 class="text-lg font-semibold text-gray-800">提交简历</h3>
          <button 
            @click="closeResumeModal"
            class="text-gray-500 hover:text-gray-700 text-2xl leading-none" 
            title="关闭"
          >
            &times;
          </button>
        </div>
        
        <!-- 简历状态显示 -->
        <div v-if="resumeStatus.status" class="px-5 pt-4">
          <div class="p-3 rounded-lg border" :class="{
            'bg-green-50 border-green-200': resumeStatus.status === 'approved',
            'bg-yellow-50 border-yellow-200': resumeStatus.status === 'pending',
            'bg-red-50 border-red-200': resumeStatus.status === 'rejected'
          }">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="w-3 h-3 rounded-full mr-2" :class="{
                  'bg-green-500': resumeStatus.status === 'approved',
                  'bg-yellow-500': resumeStatus.status === 'pending',
                  'bg-red-500': resumeStatus.status === 'rejected'
                }"></div>
                <span class="font-medium" :class="{
                  'text-green-800': resumeStatus.status === 'approved',
                  'text-yellow-800': resumeStatus.status === 'pending',
                  'text-red-800': resumeStatus.status === 'rejected'
                }">
                  简历状态：{{ 
                    resumeStatus.status === 'approved' ? '审核通过' : 
                    resumeStatus.status === 'pending' ? '待审核' : 
                    resumeStatus.status === 'rejected' ? '审核未通过' : '未知状态'
                  }}
                </span>
              </div>
              <span v-if="resumeStatus.reviewedAt" class="text-sm" :class="{
                'text-green-600': resumeStatus.status === 'approved',
                'text-yellow-600': resumeStatus.status === 'pending',
                'text-red-600': resumeStatus.status === 'rejected'
              }">
                {{ new Date(resumeStatus.reviewedAt).toLocaleDateString() }}
              </span>
            </div>
            <div v-if="resumeStatus.reviewNotes" class="mt-2 text-sm" :class="{
              'text-green-700': resumeStatus.status === 'approved',
              'text-yellow-700': resumeStatus.status === 'pending',
              'text-red-700': resumeStatus.status === 'rejected'
            }">
              <strong>审核意见：</strong>{{ resumeStatus.reviewNotes }}
            </div>
          </div>
        </div>
        <form @submit.prevent="submitResume" class="p-5 space-y-4">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label for="res-name" class="block text-sm font-medium text-gray-700 mb-1">
                姓名 <span class="text-red-500">*</span>
              </label>
              <input 
                type="text" 
                id="res-name" 
                v-model="resumeForm.name"
                @blur="validateSingleField('name')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.name ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入姓名"
              >
              <p v-if="formErrors.name" class="mt-1 text-sm text-red-600">{{ formErrors.name }}</p>
            </div>
            <div>
              <label for="res-gender" class="block text-sm font-medium text-gray-700 mb-1">
                性别 <span class="text-red-500">*</span>
              </label>
              <select 
                id="res-gender" 
                v-model="resumeForm.gender"
                @change="validateSingleField('gender')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.gender ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                aria-label="性别选择"
              >
                <option value="">请选择性别</option>
                <option value="male">男</option>
                <option value="female">女</option>
              </select>
              <p v-if="formErrors.gender" class="mt-1 text-sm text-red-600">{{ formErrors.gender }}</p>
            </div>
            <div>
              <label for="res-nationality" class="block text-sm font-medium text-gray-700 mb-1">
                国籍 <span class="text-red-500">*</span>
              </label>
              <input 
                type="text" 
                id="res-nationality" 
                v-model="resumeForm.nationality"
                @blur="validateSingleField('nationality')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.nationality ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入国籍"
              >
              <p v-if="formErrors.nationality" class="mt-1 text-sm text-red-600">{{ formErrors.nationality }}</p>
            </div>
            <div>
              <label for="res-email" class="block text-sm font-medium text-gray-700 mb-1">
                邮箱 <span class="text-red-500">*</span>
              </label>
              <input 
                type="email" 
                id="res-email" 
                v-model="resumeForm.email"
                @blur="validateSingleField('email')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.email ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入邮箱"
              >
              <p v-if="formErrors.email" class="mt-1 text-sm text-red-600">{{ formErrors.email }}</p>
            </div>
            <div>
              <label for="res-phone" class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
              <input 
                type="tel" 
                id="res-phone" 
                v-model="resumeForm.phone"
                @blur="validateSingleField('phone')"
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.phone ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="如：+62-21-12345678"
              >
              <p v-if="formErrors.phone" class="mt-1 text-sm text-red-600">{{ formErrors.phone }}</p>
            </div>
            <div>
              <label for="res-school" class="block text-sm font-medium text-gray-700 mb-1">
                所在学校 <span class="text-red-500">*</span>
              </label>
              <input 
                type="text" 
                id="res-school" 
                v-model="resumeForm.school"
                @blur="validateSingleField('school')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.school ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入所在学校"
              >
              <p v-if="formErrors.school" class="mt-1 text-sm text-red-600">{{ formErrors.school }}</p>
            </div>
            <div>
              <label for="res-major" class="block text-sm font-medium text-gray-700 mb-1">
                专业 <span class="text-red-500">*</span>
              </label>
              <input 
                type="text" 
                id="res-major" 
                v-model="resumeForm.major"
                @blur="validateSingleField('major')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.major ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入专业"
              >
              <p v-if="formErrors.major" class="mt-1 text-sm text-red-600">{{ formErrors.major }}</p>
            </div>
            <div>
              <label for="res-educationLevel" class="block text-sm font-medium text-gray-700 mb-1">
                学历层次 <span class="text-red-500">*</span>
              </label>
              <select 
                id="res-educationLevel" 
                v-model="resumeForm.educationLevel"
                @change="validateSingleField('educationLevel')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.educationLevel ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                aria-label="学历层次选择"
              >
                <option value="">请选择</option>
                <option value="bachelor">本科</option>
                <option value="master">硕士</option>
                <option value="phd">博士</option>
                <option value="other">其他</option>
              </select>
              <p v-if="formErrors.educationLevel" class="mt-1 text-sm text-red-600">{{ formErrors.educationLevel }}</p>
            </div>
            <div>
              <label for="res-enrollment-year" class="block text-sm font-medium text-gray-700 mb-1">
                入学年份 <span class="text-red-500">*</span>
              </label>
              <input 
                type="number" 
                id="res-enrollment-year" 
                v-model="resumeForm.enrollmentYear"
                @blur="validateSingleField('enrollmentYear')"
                min="2000" 
                max="2100" 
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.enrollmentYear ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入入学年份"
              >
              <p v-if="formErrors.enrollmentYear" class="mt-1 text-sm text-red-600">{{ formErrors.enrollmentYear }}</p>
            </div>
            <div>
              <label for="res-graduation-year" class="block text-sm font-medium text-gray-700 mb-1">
                毕业年份 <span class="text-red-500">*</span>
              </label>
              <input 
                type="number" 
                id="res-graduation-year" 
                v-model="resumeForm.graduationYear"
                @blur="validateSingleField('graduationYear')"
                min="2000" 
                max="2100" 
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.graduationYear ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="请输入毕业年份"
              >
              <p v-if="formErrors.graduationYear" class="mt-1 text-sm text-red-600">{{ formErrors.graduationYear }}</p>
            </div>
            <div>
              <label for="res-chinese-level" class="block text-sm font-medium text-gray-700 mb-1">中文水平</label>
              <select 
                id="res-chinese-level" 
                v-model="resumeForm.chineseLevel"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-300" 
                aria-label="中文水平选择"
              >
                <option value="">请选择</option>
                <option value="beginner">初级</option>
                <option value="intermediate">中级</option>
                <option value="advanced">高级</option>
                <option value="native">母语水平</option>
              </select>
            </div>
            <div>
              <label for="res-expected-salary" class="block text-sm font-medium text-gray-700 mb-1">
                期望薪资 <span class="text-red-500">*</span>
              </label>
              <input 
                type="text" 
                id="res-expected-salary" 
                v-model="resumeForm.expectedSalary"
                @blur="validateSingleField('expectedSalary')"
                required 
                :class="[
                  'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                  formErrors.expectedSalary ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
                ]" 
                placeholder="例如：8,000-12,000 USD/年"
              >
              <p v-if="formErrors.expectedSalary" class="mt-1 text-sm text-red-600">{{ formErrors.expectedSalary }}</p>
            </div>
          </div>
          <div class="md:col-span-2">
            <label for="res-skills" class="block text-sm font-medium text-gray-700 mb-1">
              技能特长 <span class="text-red-500">*</span>
            </label>
            <textarea 
              id="res-skills" 
              v-model="resumeForm.skills"
              @blur="validateSingleField('skills')"
              rows="3" 
              required 
              :class="[
                'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                formErrors.skills ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
              ]" 
              placeholder="请详细描述您的技能特长，如：Java开发、项目管理、数据分析等"
            ></textarea>
            <p v-if="formErrors.skills" class="mt-1 text-sm text-red-600">{{ formErrors.skills }}</p>
          </div>
          <div class="md:col-span-2">
            <label for="res-career-goal" class="block text-sm font-medium text-gray-700 mb-1">
              求职意向 <span class="text-red-500">*</span>
            </label>
            <textarea 
              id="res-career-goal" 
              v-model="resumeForm.careerGoal"
              @blur="validateSingleField('careerGoal')"
              rows="3" 
              required 
              :class="[
                'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2',
                formErrors.careerGoal ? 'border-red-500 focus:ring-red-300' : 'border-gray-300 focus:ring-purple-300'
              ]" 
              placeholder="请详细描述您的求职意向，如：技术开发、管理岗位、研究岗位等"
            ></textarea>
            <p v-if="formErrors.careerGoal" class="mt-1 text-sm text-red-600">{{ formErrors.careerGoal }}</p>
          </div>
          <div>
            <label for="res-file" class="block text-sm font-medium text-gray-700 mb-1">
              简历附件
            </label>
            
            <!-- 已有文件显示 -->
            <div v-if="existingResumeFile" class="mb-3 p-3 bg-blue-50 border border-blue-200 rounded-lg">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <svg class="w-5 h-5 text-blue-600 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
                  </svg>
                  <span class="text-sm text-blue-800">当前简历：{{ existingResumeFile.fileName }}</span>
                </div>
                <a 
                  :href="existingResumeFile.fileUrl" 
                  target="_blank" 
                  class="text-sm text-blue-600 hover:text-blue-800 underline"
                >
                  查看文件
                </a>
              </div>
              <p class="text-xs text-blue-600 mt-1">如需更换简历，请重新选择文件</p>
            </div>
            
            <input 
              type="file" 
              id="res-file" 
              @change="handleFileUpload"
              accept=".pdf,.doc,.docx" 
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-300" 
              aria-label="上传简历文件"
            >
            <p class="text-xs text-gray-500 mt-1">支持 PDF、DOC、DOCX 格式，文件大小不超过 10MB（可选）</p>
          </div>
          <div v-if="submitMessage" :class="[
            'p-4 rounded-lg border-l-4 shadow-sm',
            submitMessage.type === 'success' 
              ? 'bg-green-50 text-green-800 border-green-400' 
              : 'bg-red-50 text-red-800 border-red-400'
          ]">
            <div class="flex items-start">
              <div :class="[
                'flex-shrink-0 w-5 h-5 rounded-full flex items-center justify-center mr-3 mt-0.5',
                submitMessage.type === 'success' ? 'bg-green-400' : 'bg-red-400'
              ]">
                <i :class="[
                  'text-white text-xs',
                  submitMessage.type === 'success' ? 'fa fa-check' : 'fa fa-times'
                ]"></i>
              </div>
              <div class="flex-1">
                <div class="whitespace-pre-line text-sm leading-relaxed">
                  {{ submitMessage.text }}
                </div>
              </div>
            </div>
          </div>
          <div class="flex justify-end gap-3 pt-4 border-t">
            <button 
              type="button" 
              @click="closeResumeModal"
              class="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50"
            >
              取消
            </button>
            <button 
              type="submit" 
              :disabled="isSubmitting"
              class="px-4 py-2 bg-purple-600 text-white rounded-lg hover:bg-purple-700 disabled:opacity-50"
            >
              {{ isSubmitting ? '提交中...' : '提交简历' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 简历详情弹窗 -->
    <div 
      v-if="showDetailModal" 
      class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center"
      @click="closeDetailModal"
    >
      <div 
        class="bg-white rounded-xl w-11/12 max-w-2xl shadow-xl"
        @click.stop
      >
        <div class="flex items-center justify-between p-4 border-b">
          <h3 class="text-lg font-semibold text-gray-800">简历详情</h3>
          <button 
            @click="closeDetailModal"
            class="text-gray-500 hover:text-gray-700 text-2xl leading-none" 
            title="关闭"
          >
            &times;
          </button>
        </div>
        <div class="p-5 space-y-3 text-gray-700">
          <div v-if="selectedStudent" class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div><span class="font-medium">姓名：</span>{{ selectedStudent.name || '' }}</div>
            <div><span class="font-medium">性别：</span>{{ selectedStudent.gender || '—' }}</div>
            <div><span class="font-medium">国籍：</span>{{ selectedStudent.nationality || '—' }}</div>
            <div><span class="font-medium">所在学校：</span>{{ selectedStudent.school || '' }}</div>
            <div><span class="font-medium">专业：</span>{{ selectedStudent.major || '' }}</div>
            <div><span class="font-medium">学历层次：</span>{{ selectedStudent.educationLevel || '' }}</div>
            <div><span class="font-medium">入学年份：</span>{{ selectedStudent.enrollmentYear || '—' }}</div>
            <div><span class="font-medium">毕业年份：</span>{{ selectedStudent.graduationYear || '—' }}</div>
            <div><span class="font-medium">中文水平：</span>{{ selectedStudent.chineseLevel || '—' }}</div>
            <div><span class="font-medium">邮箱：</span>{{ selectedStudent.email || '—' }}</div>
            <div><span class="font-medium">电话：</span>{{ selectedStudent.phone || '—' }}</div>
            <div class="md:col-span-2">
              <span class="font-medium">技能特长：</span>
              <div class="mt-1 text-gray-600">{{ selectedStudent.skills || '—' }}</div>
            </div>
            <div class="md:col-span-2">
              <span class="font-medium">求职意向：</span>
              <div class="mt-1 text-gray-600">{{ selectedStudent.careerGoal || '—' }}</div>
            </div>
            <div class="md:col-span-2">
              <span class="font-medium">期望薪资：</span>
              <div class="mt-1 text-gray-600">{{ selectedStudent.expectedSalary || '—' }}</div>
            </div>
          </div>
          <div v-else class="text-gray-500">未找到该简历详情</div>
        </div>
        <div class="flex justify-end gap-3 p-4 border-t">
          <button 
            @click="closeDetailModal"
            class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
          >
            确定
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Header from '@/components/Header.vue'

import { useAuthStore } from '@/stores/auth'
import { publicStudentApi } from '@/api/modules/student'
import studentApi from '@/api/modules/student'

// 学生接口定义
interface Student {
  id: string
  name: string
  gender?: string
  nationality?: string
  email?: string
  phone?: string
  school: string
  major: string
  educationLevel: string
  enrollmentYear?: number
  graduationYear?: number
  chineseLevel?: string
  expectedSalary?: string
  skills?: string
  careerGoal?: string
  status: 'approved' | 'pending' | 'rejected'
}

// 简历表单接口
interface ResumeForm {
  name: string
  gender: string
  nationality: string
  email: string
  phone: string
  school: string
  major: string
  educationLevel: string
  enrollmentYear: number | null
  graduationYear: number | null
  chineseLevel: string
  expectedSalary: string
  skills: string
  careerGoal: string
  resumeFile: File | null
}

// 响应式数据
const searchQuery = ref('')
const currentPage = ref(1)
const itemsPerPage = ref(6)
const showResumeModal = ref(false)
const showDetailModal = ref(false)
const selectedStudent = ref<Student | null>(null)
const isSubmitting = ref(false)
const submitMessage = ref<{type: 'success' | 'error', text: string} | null>(null)
const loading = ref(false)
const error = ref('')

// 表单验证错误
const formErrors = ref<{[key: string]: string}>({})

// 已有简历文件信息
const existingResumeFile = ref<{fileName: string, fileUrl: string} | null>(null)

// 简历状态信息
const resumeStatus = ref<{
  status: 'pending' | 'approved' | 'rejected' | null
  reviewNotes?: string
  reviewedAt?: string
}>({ status: null })

// 权限控制
const authStore = useAuthStore()
const canSubmitResume = computed(() => {
  return authStore.user?.userType === 'student'
})

// 筛选器
const filters = ref({
  educationLevel: '',
  chineseLevel: ''
})

// 简历表单数据
const resumeForm = ref<ResumeForm>({
  name: '',
  gender: '',
  nationality: '',
  email: '',
  phone: '',
  school: '',
  major: '',
  educationLevel: '',
  enrollmentYear: null,
  graduationYear: null,
  chineseLevel: '',
  expectedSalary: '',
  skills: '',
  careerGoal: '',
  resumeFile: null
})

// 学生数据
const students = ref<Student[]>([])
const totalStudents = ref(0)

// 计算属性
const filteredStudents = computed(() => {
  let result = students.value.filter(student => student.status === 'approved')
  
  // 搜索过滤
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase().trim()
    result = result.filter(student => 
      student.name.toLowerCase().includes(query) ||
      student.school.toLowerCase().includes(query) ||
      student.major.toLowerCase().includes(query) ||
      (student.nationality && student.nationality.toLowerCase().includes(query)) ||
      (student.skills && student.skills.toLowerCase().includes(query))
    )
  }
  
  // 学历层次过滤
  if (filters.value.educationLevel) {
    result = result.filter(student => student.educationLevel === filters.value.educationLevel)
  }
  
  // 中文水平过滤
  if (filters.value.chineseLevel) {
    result = result.filter(student => student.chineseLevel === filters.value.chineseLevel)
  }
  
  return result
})

const totalPages = computed(() => {
  return Math.ceil(filteredStudents.value.length / itemsPerPage.value)
})

const paginatedStudents = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredStudents.value.slice(start, end)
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

const goToPage = (page: number | string) => {
  if (typeof page === 'number' && page >= 1 && page <= totalPages.value) {
    currentPage.value = page
  }
}

const openResumeModal = async () => {
  showResumeModal.value = true
  resetResumeForm()
  
  // 检查用户是否已登录
  if (!authStore.isLoggedIn || authStore.user?.userType !== 'student') {
    // 如果未登录，直接显示空表单
    return
  }
  
  // 尝试加载现有简历信息
  try {
    const response = await studentApi.getMyProfile()
    if (response.code === 200 && response.data) {
      const profile = response.data
      resumeForm.value = {
        name: profile.name || '',
        gender: profile.gender || '',
        nationality: profile.nationality || '',
        email: profile.email || '',
        phone: profile.phone || '',
        school: profile.school || '',
        major: profile.major || '',
        educationLevel: profile.educationLevel || '',
        enrollmentYear: profile.enrollmentYear || null,
        graduationYear: profile.graduationYear || null,
        chineseLevel: profile.chineseLevel || '',
        expectedSalary: profile.expectedSalary || '',
        skills: profile.skills || '',
        careerGoal: profile.careerGoal || '',
        resumeFile: null // 文件不预填充
      }
      
      // 处理已有简历文件
      if (profile.resumeUrl) {
        const fileName = profile.resumeUrl.split('/').pop() || '简历文件'
        existingResumeFile.value = {
          fileName: fileName,
          fileUrl: `http://localhost:8080/files/${profile.resumeUrl}`
        }
      } else {
        existingResumeFile.value = null
      }
      
      // 处理简历状态
      resumeStatus.value = {
        status: profile.status || null,
        reviewNotes: profile.reviewNotes || '',
        reviewedAt: profile.reviewedAt || ''
      }
    }
  } catch (error) {
    // 如果获取失败（比如还没有简历），保持空表单
    console.log('未找到现有简历，使用空表单')
    existingResumeFile.value = null
  }
}

const openStudentDetail = (studentId: string) => {
  const student = students.value.find(s => s.id === studentId)
  if (student) {
    selectedStudent.value = student
    showDetailModal.value = true
  }
}

const closeResumeModal = () => {
  showResumeModal.value = false
  // 清除提示消息，为下次打开弹窗做准备
  submitMessage.value = null
  resetResumeForm()
}

const closeDetailModal = () => {
  showDetailModal.value = false
  selectedStudent.value = null
}

const handleFileUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    const file = target.files[0]
    const maxSize = 10 * 1024 * 1024 // 10MB
    
    if (file.size > maxSize) {
      submitMessage.value = {
        type: 'error',
        text: '文件大小不能超过10MB'
      }
      target.value = ''
      return
    }
    
    const allowedTypes = ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document']
    if (!allowedTypes.includes(file.type)) {
      submitMessage.value = {
        type: 'error',
        text: '只支持PDF、DOC、DOCX格式的文件'
      }
      target.value = ''
      return
    }
    
    resumeForm.value.resumeFile = file
    submitMessage.value = null
  }
}

const submitResume = async () => {
  if (isSubmitting.value) return
  
  // 检查用户是否已登录
  if (!authStore.isLoggedIn || authStore.user?.userType !== 'student') {
    submitMessage.value = {
      type: 'error',
      text: '请先登录学生账户后再提交简历'
    }
    return
  }
  
  // 表单验证
  if (!validateForm()) {
    submitMessage.value = {
      type: 'error',
      text: '请检查并修正表单中的错误信息'
    }
    return
  }
  
  // 简历附件不是必选项，允许不上传文件
  // 如果用户既没有选择新文件，也没有已有文件，则不设置resumeUrl
  
  isSubmitting.value = true
  submitMessage.value = null
  
  try {
    // 处理简历文件
    let resumeUrl = ''
    if (resumeForm.value.resumeFile) {
      // 用户选择了新文件，上传新文件
      const uploadResponse = await studentApi.uploadResumeFile(resumeForm.value.resumeFile)
      if (uploadResponse.code === 200) {
        resumeUrl = uploadResponse.data.filePath
      } else {
        throw new Error(uploadResponse.message || '文件上传失败')
      }
    } else if (existingResumeFile.value) {
      // 用户没有选择新文件，使用已有文件
      resumeUrl = existingResumeFile.value.fileUrl.replace('http://localhost:8080/files/', '')
    }
    // 如果既没有新文件也没有已有文件，resumeUrl保持为空字符串
    
    // 枚举值转换：中文转英文
    const genderMap: {[key: string]: string} = {
      '男': 'male',
      '女': 'female'
    }
    
    const educationLevelMap: {[key: string]: string} = {
      '本科': 'bachelor',
      '硕士': 'master', 
      '博士': 'phd',
      '专科': 'other'
    }
    
    // 准备提交数据
    const submitData = {
      name: resumeForm.value.name,
      gender: genderMap[resumeForm.value.gender] || resumeForm.value.gender,
      nationality: resumeForm.value.nationality,
      email: resumeForm.value.email,
      phone: resumeForm.value.phone,
      school: resumeForm.value.school,
      major: resumeForm.value.major,
      educationLevel: educationLevelMap[resumeForm.value.educationLevel] || resumeForm.value.educationLevel,
      enrollmentYear: resumeForm.value.enrollmentYear,
      graduationYear: resumeForm.value.graduationYear,
      chineseLevel: resumeForm.value.chineseLevel,
      expectedSalary: resumeForm.value.expectedSalary,
      skills: resumeForm.value.skills,
      careerGoal: resumeForm.value.careerGoal,
      resumeUrl: resumeUrl, // 添加简历文件URL
      status: 'pending' // 默认状态为待审核
    }
    
    // 调用API提交简历
    const response = await studentApi.updateMyProfile(submitData)
    
    if (response && response.code === 200) {
      submitMessage.value = {
        type: 'success',
        text: '🎉 简历提交成功！\n\n✅ 您的简历已成功提交到系统\n📋 审核状态：待审核\n⏰ 预计审核时间：3-5个工作日\n📧 审核结果将通过邮件通知您\n\n感谢您的耐心等待！'
      }
      
      // 重置表单（但不清除提示消息）
      resetResumeFormWithoutMessage()
      
      // 5秒后关闭弹窗（延长时间让用户看清提示）
      setTimeout(() => {
        closeResumeModal()
      }, 5000)
    } else {
      throw new Error(response?.message || '提交失败')
    }
    
  } catch (error: any) {
    console.error('提交简历失败:', error)
    let errorMessage = '提交失败，请稍后重试。'
    
    // 根据错误类型提供更具体的错误信息
    if (error.message?.includes('文件上传')) {
      errorMessage = '文件上传失败，请检查文件格式和大小后重试。'
    } else if (error.message?.includes('413')) {
      errorMessage = '文件大小超过限制（最大10MB）'
    } else if (error.message?.includes('415')) {
      errorMessage = '不支持的文件格式，请上传PDF、DOC或DOCX文件'
    } else if (error.message) {
      errorMessage = error.message
    }
    
    submitMessage.value = {
      type: 'error',
      text: errorMessage
    }
  } finally {
    isSubmitting.value = false
  }
}

const resetResumeForm = () => {
  resumeForm.value = {
    name: '',
    gender: '',
    nationality: '',
    email: '',
    phone: '',
    school: '',
    major: '',
    educationLevel: '',
    enrollmentYear: null,
    graduationYear: null,
    chineseLevel: '',
    expectedSalary: '',
    skills: '',
    careerGoal: '',
    resumeFile: null
  }
  
  // 清空文件输入框
  const fileInput = document.getElementById('res-file') as HTMLInputElement
  if (fileInput) {
    fileInput.value = ''
  }
  
  // 重置状态信息
  existingResumeFile.value = null
  resumeStatus.value = { status: null }
  
  submitMessage.value = null
  // 清除表单验证错误
  formErrors.value = {}
}

// 重置表单但不清除提示消息
const resetResumeFormWithoutMessage = () => {
  resumeForm.value = {
    name: '',
    gender: '',
    nationality: '',
    email: '',
    phone: '',
    school: '',
    major: '',
    educationLevel: '',
    enrollmentYear: null,
    graduationYear: null,
    chineseLevel: '',
    expectedSalary: '',
    skills: '',
    careerGoal: '',
    resumeFile: null
  }
  
  // 清空文件输入框
  const fileInput = document.getElementById('res-file') as HTMLInputElement
  if (fileInput) {
    fileInput.value = ''
  }
  
  // 重置状态信息
  existingResumeFile.value = null
  resumeStatus.value = { status: null }
  
  // 不清除 submitMessage，保留成功提示
  // 清除表单验证错误
  formErrors.value = {}
}

// 表单验证函数
const validateField = (field: string, value: any): string => {
  switch (field) {
    case 'name':
      if (!value || value.trim() === '') return '姓名不能为空'
      if (value.length < 2) return '姓名至少需要2个字符'
      if (value.length > 50) return '姓名不能超过50个字符'
      return ''
    
    case 'gender':
      if (!value) return '请选择性别'
      return ''
    
    case 'nationality':
      if (!value || value.trim() === '') return '国籍不能为空'
      if (value.length > 50) return '国籍不能超过50个字符'
      return ''
    
    case 'email':
      if (!value || value.trim() === '') return '邮箱不能为空'
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(value)) return '请输入有效的邮箱地址'
      return ''
    
    case 'phone':
      if (value && value.trim() !== '') {
        const phoneRegex = /^[+]?[0-9\s\-()]{10,20}$/
        if (!phoneRegex.test(value)) return '请输入有效的电话号码'
      }
      return ''
    
    case 'school':
      if (!value || value.trim() === '') return '学校不能为空'
      if (value.length > 100) return '学校名称不能超过100个字符'
      return ''
    
    case 'major':
      if (!value || value.trim() === '') return '专业不能为空'
      if (value.length > 100) return '专业名称不能超过100个字符'
      return ''
    
    case 'educationLevel':
      if (!value) return '请选择学历层次'
      return ''
    
    case 'enrollmentYear':
      if (!value) return '入学年份不能为空'
      const currentYear = new Date().getFullYear()
      if (value < 2000 || value > currentYear + 5) return `入学年份应在2000-${currentYear + 5}之间`
      return ''
    
    case 'graduationYear':
      if (!value) return '毕业年份不能为空'
      const currentYear2 = new Date().getFullYear()
      if (value < 2000 || value > currentYear2 + 10) return `毕业年份应在2000-${currentYear2 + 10}之间`
      if (resumeForm.value.enrollmentYear && value <= resumeForm.value.enrollmentYear) {
        return '毕业年份应晚于入学年份'
      }
      return ''
    
    case 'expectedSalary':
      if (!value || value.trim() === '') return '期望薪资不能为空'
      if (value.length > 100) return '期望薪资描述不能超过100个字符'
      return ''
    
    case 'skills':
      if (!value || value.trim() === '') return '技能特长不能为空'
      if (value.length < 10) return '技能特长描述至少需要10个字符'
      if (value.length > 1000) return '技能特长描述不能超过1000个字符'
      return ''
    
    case 'careerGoal':
      if (!value || value.trim() === '') return '求职意向不能为空'
      if (value.length < 10) return '求职意向描述至少需要10个字符'
      if (value.length > 1000) return '求职意向描述不能超过1000个字符'
      return ''
    
    default:
      return ''
  }
}

// 验证单个字段并更新错误状态
const validateSingleField = (field: string) => {
  const value = resumeForm.value[field as keyof ResumeForm]
  const error = validateField(field, value)
  if (error) {
    formErrors.value[field] = error
  } else {
    delete formErrors.value[field]
  }
}

// 验证整个表单
const validateForm = (): boolean => {
  const errors: {[key: string]: string} = {}
  
  // 验证所有必填字段
  const requiredFields = [
    'name', 'gender', 'nationality', 'email', 'school', 'major', 
    'educationLevel', 'enrollmentYear', 'graduationYear', 'expectedSalary', 
    'skills', 'careerGoal'
  ]
  
  requiredFields.forEach(field => {
    const value = resumeForm.value[field as keyof ResumeForm]
    const error = validateField(field, value)
    if (error) {
      errors[field] = error
    }
  })
  
  // 验证可选字段（如果有值的话）
  if (resumeForm.value.phone) {
    const phoneError = validateField('phone', resumeForm.value.phone)
    if (phoneError) {
      errors.phone = phoneError
    }
  }
  
  formErrors.value = errors
  return Object.keys(errors).length === 0
}

// 监听搜索和筛选变化，重置到第一页
const resetToFirstPage = () => {
  currentPage.value = 1
}

// 数据加载函数
const loadStudents = async () => {
  try {
    loading.value = true
    error.value = ''
    const response = await publicStudentApi.getStudentPage({
      current: 1,
      size: 1000, // 获取所有数据用于前端筛选
      status: 'approved',
      maskSensitive: true
    }) as any
    students.value = response.records || []
    totalStudents.value = response.total || 0
  } catch (err) {
    console.error('加载学生数据失败:', err)
    error.value = '加载数据失败，请刷新页面重试'
  } finally {
    loading.value = false
  }
}

// 生命周期
onMounted(() => {
  loadStudents()
})
</script>

<style scoped>
/* 搜索框样式 */
.search-box {
  transition: all 0.3s ease;
}

.search-box:focus {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.15);
}

/* 筛选器样式 */
.filter-container {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  padding: 1rem;
  margin-bottom: 1.5rem;
}

.filter-select {
  transition: all 0.3s ease;
  background-color: white;
}

.filter-select:focus {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.15);
}

/* 学生卡片样式 */
.student-card {
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #ffffff 0%, #fefefe 100%);
}

.student-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  border-color: #e5e7eb;
}

/* 按钮悬停效果 */
.btn-hover {
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.btn-hover:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-hover:active {
  transform: translateY(0);
}

/* 分页样式 */
.pagination-nav {
  background: white;
  border-radius: 12px;
  padding: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.pagination-btn {
  transition: all 0.3s ease;
  min-width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pagination-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #6b7280;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 16px;
  margin: 2rem 0;
}

.empty-state i {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

/* 表单样式增强 */
input:focus,
select:focus,
textarea:focus {
  border-color: #a855f7;
  box-shadow: 0 0 0 3px rgba(168, 85, 247, 0.1);
}

/* 文件上传样式 */
input[type="file"] {
  padding: 0.75rem;
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  background-color: #f9fafb;
  transition: all 0.3s ease;
}

input[type="file"]:hover {
  border-color: #a855f7;
  background-color: #faf5ff;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .student-card {
    margin-bottom: 1rem;
  }
  
  .filter-container {
    padding: 0.75rem;
  }
  
  .pagination-btn {
    min-width: 36px;
    height: 36px;
    font-size: 0.875rem;
  }
}

@media (max-width: 640px) {
  .empty-state {
    padding: 3rem 1rem;
  }
  
  .empty-state i {
    font-size: 3rem;
  }
}

/* 加载状态 */
.loading {
  opacity: 0.6;
  pointer-events: none;
}

/* 成功/错误消息样式 */
.message-success {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  border-left: 4px solid #10b981;
}

.message-error {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-left: 4px solid #ef4444;
}

/* 技能标签样式 */
.skill-tag {
  background: linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%);
  color: #7c3aed;
  border: 1px solid #c4b5fd;
}

/* 状态标签 */
.status-approved {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  color: #065f46;
  border: 1px solid #6ee7b7;
}

.status-pending {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #92400e;
  border: 1px solid #f59e0b;
}

.status-rejected {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #991b1b;
  border: 1px solid #f87171;
}

/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.student-card {
  animation: fadeInUp 0.5s ease-out;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  text-align: center;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f4f6;
  border-top: 4px solid #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误提示样式 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  text-align: center;
}

.error-message {
  color: #dc2626;
  font-size: 1.1rem;
  margin-bottom: 1rem;
}

.retry-button {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 0.5rem;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.2s;
}

.retry-button:hover {
  background: #2563eb;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>