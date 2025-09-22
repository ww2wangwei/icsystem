<template>
  <div class="rich-text-editor">
    <QuillEditor
      ref="quillRef"
      v-model:content="content"
      :options="editorOptions"
      content-type="html"
      @update:content="handleContentChange"
      @ready="onEditorReady"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

// 定义组件属性
interface Props {
  modelValue?: string
  placeholder?: string
  readonly?: boolean
  height?: string
}

// 定义事件
interface Emits {
  (e: 'update:modelValue', value: string): void
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  placeholder: '请输入内容...',
  readonly: false,
  height: '300px'
})

const emit = defineEmits<Emits>()

// 编辑器引用
const quillRef = ref()
const content = ref(props.modelValue)

// 编辑器配置选项
const editorOptions = {
  theme: 'snow',
  placeholder: props.placeholder,
  readOnly: props.readonly,
  modules: {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],        // 字体样式
      ['blockquote', 'code-block'],                     // 引用和代码块
      [{ 'header': 1 }, { 'header': 2 }],              // 标题
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],    // 列表
      [{ 'script': 'sub'}, { 'script': 'super' }],     // 上标/下标
      [{ 'indent': '-1'}, { 'indent': '+1' }],         // 缩进
      [{ 'direction': 'rtl' }],                        // 文本方向
      [{ 'size': ['small', false, 'large', 'huge'] }], // 字体大小
      [{ 'header': [1, 2, 3, 4, 5, 6, false] }],       // 标题级别
      [{ 'color': [] }, { 'background': [] }],          // 字体颜色和背景色
      [{ 'font': [] }],                                 // 字体
      [{ 'align': [] }],                                // 对齐方式
      ['clean'],                                        // 清除格式
      ['link', 'image']                                 // 链接和图片
    ]
  }
}

// 处理内容变化
const handleContentChange = (newContent: string) => {
  emit('update:modelValue', newContent)
}

// 监听外部传入的值变化
watch(() => props.modelValue, (newValue) => {
  if (newValue !== content.value) {
    content.value = newValue
  }
})

// 编辑器准备就绪
const onEditorReady = () => {
  console.log('富文本编辑器已准备就绪')
}

// 获取编辑器实例的方法
const getQuill = () => {
  return quillRef.value?.getQuill()
}

// 设置内容的方法
const setContent = (newContent: string) => {
  content.value = newContent
}

// 获取纯文本内容
const getText = () => {
  const quill = getQuill()
  return quill ? quill.getText() : ''
}

// 暴露方法给父组件
defineExpose({
  getQuill,
  setContent,
  getText
})
</script>

<style scoped>
.rich-text-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.rich-text-editor :deep(.ql-editor) {
  min-height: v-bind(height);
  font-size: 14px;
  line-height: 1.6;
}

.rich-text-editor :deep(.ql-toolbar) {
  border-bottom: 1px solid #dcdfe6;
  background-color: #fafafa;
}

.rich-text-editor :deep(.ql-container) {
  border: none;
}

/* 自定义工具栏样式 */
.rich-text-editor :deep(.ql-toolbar .ql-picker-label) {
  color: #606266;
}

.rich-text-editor :deep(.ql-toolbar .ql-picker-options) {
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.rich-text-editor :deep(.ql-toolbar button) {
  color: #606266;
}

.rich-text-editor :deep(.ql-toolbar button:hover) {
  color: #409eff;
}

.rich-text-editor :deep(.ql-toolbar button.ql-active) {
  color: #409eff;
}

/* 编辑器焦点样式 */
.rich-text-editor:focus-within {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 只读模式样式 */
.rich-text-editor.readonly {
  background-color: #f5f7fa;
}

.rich-text-editor.readonly :deep(.ql-toolbar) {
  display: none;
}
</style>