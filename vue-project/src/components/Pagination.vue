<template>
  <div class="pagination">
    <button 
      @click="$emit('page-change', currentPage - 1)" 
      :disabled="currentPage === 1"
      class="btn-prev"
      title="上一页"
    >
      <i class="fas fa-chevron-left"></i>
    </button>
    
    <template v-for="page in visiblePages" :key="page">
      <button 
        v-if="page !== '...'"
        @click="$emit('page-change', page)"
        :class="['page', { active: page === currentPage }]"
      >
        {{ page }}
      </button>
      <span v-else class="page-ellipsis">...</span>
    </template>
    
    <button 
      @click="$emit('page-change', currentPage + 1)" 
      :disabled="currentPage === totalPages"
      class="btn-next"
      title="下一页"
    >
      <i class="fas fa-chevron-right"></i>
    </button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

/**
 * 分页组件的属性定义
 */
const props = defineProps({
  /**
   * 当前页码
   */
  currentPage: {
    type: Number,
    required: true,
    default: 1
  },
  /**
   * 总页数
   */
  totalPages: {
    type: Number,
    required: true,
    default: 1
  },
  /**
   * 显示的页码按钮数量
   */
  maxVisiblePages: {
    type: Number,
    default: 5
  }
})

/**
 * 组件事件定义
 */
const emit = defineEmits(['page-change'])

/**
 * 计算可见的页码列表
 * @returns {Array} 可见页码数组，包含省略号标识
 */
const visiblePages = computed(() => {
  const pages = []
  const { currentPage, totalPages, maxVisiblePages } = props
  
  if (totalPages <= maxVisiblePages) {
    // 总页数小于等于最大显示页数，显示所有页码
    for (let i = 1; i <= totalPages; i++) {
      pages.push(i)
    }
  } else {
    // 总页数大于最大显示页数，需要计算显示范围
    const halfVisible = Math.floor(maxVisiblePages / 2)
    let startPage = Math.max(1, currentPage - halfVisible)
    let endPage = Math.min(totalPages, currentPage + halfVisible)
    
    // 调整显示范围，确保显示足够的页码
    if (endPage - startPage + 1 < maxVisiblePages) {
      if (startPage === 1) {
        endPage = Math.min(totalPages, startPage + maxVisiblePages - 1)
      } else {
        startPage = Math.max(1, endPage - maxVisiblePages + 1)
      }
    }
    
    // 添加第一页和省略号
    if (startPage > 1) {
      pages.push(1)
      if (startPage > 2) {
        pages.push('...')
      }
    }
    
    // 添加中间页码
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i)
    }
    
    // 添加省略号和最后一页
    if (endPage < totalPages) {
      if (endPage < totalPages - 1) {
        pages.push('...')
      }
      pages.push(totalPages)
    }
  }
  
  return pages
})
</script>

<style scoped>
/* 分页样式 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  gap: 5px;
}

.btn-prev,
.btn-next {
  background: #f8f9fa;
  color: #6c757d;
  border: 1px solid #dee2e6;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-prev:hover,
.btn-next:hover {
  background: #e9ecef;
  color: #495057;
}

.btn-prev:disabled,
.btn-next:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-prev:disabled:hover,
.btn-next:disabled:hover {
  background: #f8f9fa;
  color: #6c757d;
}

.page {
  background: #f8f9fa;
  color: #6c757d;
  border: 1px solid #dee2e6;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  min-width: 40px;
  text-align: center;
}

.page:hover {
  background: #e9ecef;
  color: #495057;
}

.page.active {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.page.active:hover {
  background: #0056b3;
  border-color: #0056b3;
}

.page-ellipsis {
  padding: 8px 4px;
  color: #6c757d;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .pagination {
    padding: 15px 10px;
    gap: 3px;
  }
  
  .btn-prev,
  .btn-next,
  .page {
    padding: 6px 8px;
    font-size: 12px;
    min-width: 32px;
  }
  
  .page-ellipsis {
    padding: 6px 2px;
    font-size: 12px;
  }
}
</style>