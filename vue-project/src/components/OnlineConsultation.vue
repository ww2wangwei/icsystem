<template>
  <div class="online-consultation">
    <!-- 咨询按钮 -->
    <div 
      v-if="!isOpen" 
      class="consultation-btn" 
      @click="toggleChat"
      :class="{ 'pulse': hasNewMessage }"
    >
      <i class="icon-chat"></i>
      <span class="btn-text">在线咨询</span>
      <div v-if="unreadCount > 0" class="unread-badge">{{ unreadCount }}</div>
    </div>

    <!-- 聊天窗口 -->
    <div v-if="isOpen" class="chat-window">
      <!-- 聊天头部 -->
      <div class="chat-header">
        <div class="header-info">
          <div class="avatar">
            <img src="@/assets/icons/service-avatar.svg" alt="客服" />
          </div>
          <div class="info">
            <div class="name">在线客服</div>
            <div class="status" :class="{ 'online': isOnline }">
              {{ isOnline ? '在线' : '离线' }}
            </div>
          </div>
        </div>
        <div class="header-actions">
          <button class="minimize-btn" @click="minimizeChat">
            <i class="icon-minimize"></i>
          </button>
          <button class="close-btn" @click="closeChat">
            <i class="icon-close"></i>
          </button>
        </div>
      </div>

      <!-- 聊天内容区域 -->
      <div class="chat-content" ref="chatContent">
        <div class="welcome-message" v-if="messages.length === 0">
          <div class="welcome-text">
            <h4>欢迎使用在线咨询服务</h4>
            <p>我们的客服人员将为您提供专业的帮助</p>
          </div>
          <div class="quick-questions">
            <div class="quick-title">常见问题：</div>
            <div 
              v-for="question in quickQuestions" 
              :key="question.id"
              class="quick-item"
              @click="sendQuickQuestion(question.text)"
            >
              {{ question.text }}
            </div>
          </div>
        </div>

        <div class="messages-container">
          <div 
            v-for="message in messages" 
            :key="message.id"
            class="message-item"
            :class="{ 'user-message': message.isUser, 'service-message': !message.isUser }"
          >
            <div class="message-avatar">
                <img v-if="!message.isUser" 
                     src="@/assets/icons/service-avatar.svg" 
                     alt="客服" 
                     class="avatar-img">
                <img v-else 
                     src="@/assets/icons/user-avatar.svg" 
                     alt="用户" 
                     class="avatar-img">
            </div>
            <div class="message-content">
              <div class="message-bubble">
                <div class="message-text">{{ message.text }}</div>
                <div class="message-time">{{ formatTime(message.timestamp) }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 正在输入提示 -->
        <div v-if="isTyping" class="typing-indicator">
          <div class="typing-avatar">
            <img src="@/assets/icons/service-avatar.svg" alt="客服" />
          </div>
          <div class="typing-content">
            <div class="typing-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input">
        <div class="input-toolbar">
          <button class="toolbar-btn" @click="showEmojiPicker = !showEmojiPicker">
            <i class="icon-emoji"></i>
          </button>
          <button class="toolbar-btn" @click="selectFile">
            <i class="icon-attachment"></i>
          </button>
          <input 
            type="file" 
            ref="fileInput" 
            @change="handleFileSelect" 
            style="display: none"
            accept="image/*,.pdf,.doc,.docx"
          />
        </div>
        
        <div class="input-area">
          <textarea
            v-model="inputMessage"
            @keydown="handleKeyDown"
            @input="handleInput"
            placeholder="请输入您的问题..."
            rows="1"
            ref="messageInput"
          ></textarea>
          <button 
            class="send-btn" 
            @click="sendMessage"
            :disabled="!inputMessage.trim()"
          >
            <i class="icon-send"></i>
          </button>
        </div>

        <!-- 表情选择器 -->
        <div v-if="showEmojiPicker" class="emoji-picker">
          <div 
            v-for="emoji in emojis" 
            :key="emoji"
            class="emoji-item"
            @click="insertEmoji(emoji)"
          >
            {{ emoji }}
          </div>
        </div>
      </div>
    </div>

    <!-- 最小化状态 -->
    <div v-if="isMinimized" class="minimized-chat" @click="restoreChat">
      <div class="minimized-content">
        <img src="@/assets/icons/service-avatar.svg" alt="客服" />
        <span>在线咨询</span>
        <div v-if="unreadCount > 0" class="unread-badge">{{ unreadCount }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  createChatSession, 
  sendMessage as sendApiMessage, 
  getChatHistory, 
  endChatSession,
  uploadChatFile,
  getServiceStatus,
  type ChatMessage as ApiChatMessage,
  type ChatSession
} from '@/api/modules/consultation'
import { WebSocketManager, WebSocketStatus } from '@/utils/websocket'

// 响应式数据
const isOpen = ref(false)
const isMinimized = ref(false)
const isOnline = ref(false)
const isTyping = ref(false)
const hasNewMessage = ref(false)
const unreadCount = ref(0)
const inputMessage = ref('')
const showEmojiPicker = ref(false)
const isConnecting = ref(false)
const connectionStatus = ref<WebSocketStatus>(WebSocketStatus.DISCONNECTED)

// 会话相关
const currentSession = ref<ChatSession | null>(null)
const wsManager = ref<WebSocketManager | null>(null)

// 引用
const chatContent = ref<HTMLElement>()
const messageInput = ref<HTMLTextAreaElement>()
const fileInput = ref<HTMLInputElement>()

// 初始化聊天会话
const initializeChatSession = async () => {
  try {
    isConnecting.value = true
    
    // 检查客服在线状态
    try {
      const serviceStatus = await getServiceStatus()
      isOnline.value = serviceStatus.isOnline
    } catch (error) {
      console.error('获取客服状态失败:', error)
      // 如果 API 不可用，使用模拟模式
      isOnline.value = false
      addErrorMessage('无法连接到客服系统，将使用离线模式')
      return
    }
    
    // 创建新会话
    const userName = '访客' + Math.random().toString(36).substr(2, 6)
    currentSession.value = await createChatSession(userName)
    
    // 建立 WebSocket 连接
    if (currentSession.value) {
      await initializeWebSocket(currentSession.value.id)
      
      // 加载历史消息
      await loadChatHistory()
      
      // 发送欢迎消息
      if (messages.value.length === 0) {
        addWelcomeMessage()
      }
    }
  } catch (error) {
    console.error('初始化聊天会话失败:', error)
    addErrorMessage('连接客服失败，请稍后重试或联系我们的客服热线：400-123-4567')
    // 启用模拟模式
    enableSimulationMode()
  } finally {
    isConnecting.value = false
  }
}

/**
 * 启用模拟模式（当后端不可用时）
 */
const enableSimulationMode = () => {
  isOnline.value = true
  currentSession.value = {
    id: 'simulation-' + Date.now(),
    userName: '访客',
    status: 'connected',
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString()
  }
  addWelcomeMessage()
}

/**
 * 初始化 WebSocket 连接
 */
const initializeWebSocket = async (sessionId: string) => {
  try {
    wsManager.value = new WebSocketManager(sessionId)
    
    // 设置事件回调
    wsManager.value.onMessage((message: ApiChatMessage) => {
      const newMessage: Message = {
        id: message.id,
        text: message.content,
        isUser: false,
        timestamp: new Date(message.timestamp),
        type: message.type
      }
      
      messages.value.push(newMessage)
      
      if (!isOpen.value) {
        unreadCount.value++
        hasNewMessage.value = true
      }
      
      nextTick(() => {
        scrollToBottom()
      })
    })
    
    wsManager.value.onTyping((typing: boolean) => {
      isTyping.value = typing
    })
    
    wsManager.value.onStatusChange((status: WebSocketStatus) => {
      connectionStatus.value = status
    })
    
    wsManager.value.onServiceStatus((online: boolean) => {
      isOnline.value = online
    })
    
    // 连接 WebSocket
    await wsManager.value.connect()
  } catch (error) {
    console.error('WebSocket 连接失败:', error)
    // WebSocket 连接失败时仍可使用 HTTP API
  }
}

/**
 * 加载聊天历史
 */
const loadChatHistory = async () => {
  if (!currentSession.value) return
  
  try {
    const history = await getChatHistory(currentSession.value.id)
    
    // 转换消息格式
    const historyMessages: Message[] = history.messages.map((msg: ApiChatMessage) => ({
      id: msg.id,
      text: msg.content,
      isUser: msg.sender === 'user',
      timestamp: new Date(msg.timestamp),
      type: msg.type
    }))
    
    messages.value = historyMessages
    
    nextTick(() => {
      scrollToBottom()
    })
  } catch (error) {
    console.error('加载聊天历史失败:', error)
  }
}

/**
 * 添加欢迎消息
 */
const addWelcomeMessage = () => {
  const welcomeMessage: Message = {
    id: 'welcome-' + Date.now(),
    text: isOnline.value 
      ? '您好！欢迎使用在线咨询服务，我是您的专属客服，有什么可以帮助您的吗？' 
      : '您好！当前客服暂时离线，请留下您的问题，我们会尽快回复您。',
    isUser: false,
    timestamp: new Date(),
    type: 'welcome'
  }
  
  messages.value.push(welcomeMessage)
}

/**
 * 添加错误消息
 */
const addErrorMessage = (text: string) => {
  const errorMessage: Message = {
    id: 'error-' + Date.now(),
    text,
    isUser: false,
    timestamp: new Date(),
    type: 'error'
  }
  
  messages.value.push(errorMessage)
}

// 消息接口
interface Message {
  id: string
  text: string
  isUser: boolean
  timestamp: Date
  type?: 'text' | 'image' | 'file' | 'welcome' | 'error'
  fileUrl?: string
  fileName?: string
  status?: 'sending' | 'sent' | 'delivered' | 'read' | 'failed'
}

// 消息列表
const messages = ref<Message[]>([])

// 快捷问题
const quickQuestions = [
  { id: 1, text: '如何注册账号？' },
  { id: 2, text: '忘记密码怎么办？' },
  { id: 3, text: '如何联系客服？' },
  { id: 4, text: '产品使用问题' }
]

// 表情列表
const emojis = ['😊', '😂', '😍', '🤔', '😢', '😡', '👍', '👎', '❤️', '🎉']

/**
 * 切换聊天窗口显示状态
 */
const toggleChat = async () => {
  if (!isOpen.value) {
    // 打开聊天窗口
    isOpen.value = true
    unreadCount.value = 0
    hasNewMessage.value = false
    
    // 如果没有会话，创建新会话
    if (!currentSession.value) {
      await initializeChatSession()
    }
    
    nextTick(() => {
      scrollToBottom()
      messageInput.value?.focus()
    })
  } else {
    // 关闭聊天窗口
    isOpen.value = false
  }
}

/**
 * 最小化聊天窗口
 */
const minimizeChat = () => {
  isOpen.value = false
  isMinimized.value = true
}

/**
 * 恢复聊天窗口
 */
const restoreChat = () => {
  isMinimized.value = false
  isOpen.value = true
  unreadCount.value = 0
  nextTick(() => {
    scrollToBottom()
    messageInput.value?.focus()
  })
}

/**
 * 关闭聊天窗口
 */
const closeChat = () => {
  isOpen.value = false
  isMinimized.value = false
}

/**
 * 结束会话
 */
const endSession = async () => {
  if (!currentSession.value) return
  
  try {
    await endChatSession(currentSession.value.id)
    
    // 断开 WebSocket 连接
    if (wsManager.value) {
      wsManager.value.disconnect()
      wsManager.value = null
    }
    
    // 清理会话数据
    currentSession.value = null
    messages.value = []
    
    // 关闭聊天窗口
    closeChat()
  } catch (error) {
    console.error('结束会话失败:', error)
  }
}

/**
 * 发送消息
 */
const sendMessage = async () => {
  if (!inputMessage.value.trim() || !currentSession.value) return

  const messageText = inputMessage.value.trim()
  const tempId = Date.now().toString()
  
  // 添加用户消息到界面
  const userMessage: Message = {
    id: tempId,
    text: messageText,
    isUser: true,
    timestamp: new Date(),
    status: 'sending'
  }

  messages.value.push(userMessage)
  inputMessage.value = ''
  
  nextTick(() => {
    scrollToBottom()
  })

  try {
    // 通过 WebSocket 发送消息
    if (wsManager.value && connectionStatus.value === WebSocketStatus.CONNECTED) {
      wsManager.value.sendMessage(messageText)
      // 更新消息状态为已发送
      const msgIndex = messages.value.findIndex(m => m.id === tempId)
      if (msgIndex !== -1) {
        messages.value[msgIndex].status = 'sent'
      }
    } else {
      // 如果 WebSocket 未连接，使用 API 发送
      await sendApiMessage(currentSession.value.id, messageText)
      const msgIndex = messages.value.findIndex(m => m.id === tempId)
      if (msgIndex !== -1) {
        messages.value[msgIndex].status = 'sent'
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    // 更新消息状态为发送失败
    const msgIndex = messages.value.findIndex(m => m.id === tempId)
    if (msgIndex !== -1) {
      messages.value[msgIndex].status = 'failed'
    }
  }
}

/**
 * 发送快捷问题
 */
const sendQuickQuestion = (question: string) => {
  inputMessage.value = question
  sendMessage()
}

/**
 * 模拟客服回复
 */
const simulateServiceReply = (userMessage: string) => {
  isTyping.value = true
  
  setTimeout(() => {
    isTyping.value = false
    
    let replyText = '感谢您的咨询，我们的客服人员会尽快为您处理。'
    
    // 根据用户消息内容提供不同回复
    if (userMessage.includes('注册')) {
      replyText = '注册账号很简单，请点击页面右上角的"注册"按钮，填写相关信息即可完成注册。'
    } else if (userMessage.includes('密码')) {
      replyText = '如果忘记密码，请在登录页面点击"忘记密码"，输入您的邮箱或手机号，我们会发送重置链接给您。'
    } else if (userMessage.includes('联系')) {
      replyText = '您可以通过以下方式联系我们：\n1. 在线咨询（当前方式）\n2. 客服热线：400-123-4567\n3. 邮箱：service@example.com'
    }

    const serviceMessage: Message = {
      id: Date.now().toString(),
      text: replyText,
      isUser: false,
      timestamp: new Date()
    }

    messages.value.push(serviceMessage)
    
    if (!isOpen.value) {
      unreadCount.value++
      hasNewMessage.value = true
    }
    
    nextTick(() => {
      scrollToBottom()
    })
  }, 1000 + Math.random() * 2000) // 1-3秒随机延迟
}

/**
 * 处理键盘事件
 */
const handleKeyDown = (event: KeyboardEvent) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    sendMessage()
  }
}

/**
 * 处理输入事件（自动调整高度）
 */
const handleInput = () => {
  if (messageInput.value) {
    messageInput.value.style.height = 'auto'
    messageInput.value.style.height = messageInput.value.scrollHeight + 'px'
  }
}

/**
 * 选择文件
 */
const selectFile = () => {
  fileInput.value?.click()
}

/**
 * 处理文件选择
 */
const handleFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  
  if (file) {
    // 这里可以实现文件上传逻辑
    const message: Message = {
      id: Date.now().toString(),
      text: `发送了文件：${file.name}`,
      isUser: true,
      timestamp: new Date(),
      type: 'file',
      fileName: file.name
    }
    
    messages.value.push(message)
    nextTick(() => {
      scrollToBottom()
    })
    
    // 清空文件输入
    target.value = ''
  }
}

/**
 * 插入表情
 */
const insertEmoji = (emoji: string) => {
  inputMessage.value += emoji
  showEmojiPicker.value = false
  messageInput.value?.focus()
}

/**
 * 滚动到底部
 */
const scrollToBottom = () => {
  if (chatContent.value) {
    chatContent.value.scrollTop = chatContent.value.scrollHeight
  }
}

/**
 * 格式化时间
 */
const formatTime = (date: Date) => {
  return date.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 监听点击外部关闭表情选择器
const handleClickOutside = (event: Event) => {
  const target = event.target as HTMLElement
  if (!target.closest('.emoji-picker') && !target.closest('.toolbar-btn')) {
    showEmojiPicker.value = false
  }
}

/**
 * 处理来自Footer的打开咨询事件
 */
const handleOpenConsultation = () => {
  isOpen.value = true
  isMinimized.value = false
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  window.addEventListener('openConsultation', handleOpenConsultation)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('openConsultation', handleOpenConsultation)
})
</script>

<style scoped>
.online-consultation {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 1000;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 咨询按钮样式 */
.consultation-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 12px 20px;
  border-radius: 25px;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  position: relative;
}

.consultation-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
}

.consultation-btn.pulse {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); }
  50% { box-shadow: 0 4px 25px rgba(102, 126, 234, 0.8); }
  100% { box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); }
}

.btn-text {
  font-size: 14px;
  font-weight: 500;
}

.unread-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #ff4757;
  color: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

/* 聊天窗口样式 */
.chat-window {
  width: 350px;
  height: 500px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 聊天头部 */
.chat-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.info .name {
  font-weight: 600;
  font-size: 14px;
}

.info .status {
  font-size: 12px;
  opacity: 0.8;
}

.status.online::before {
  content: '●';
  color: #2ed573;
  margin-right: 4px;
}

.header-actions {
  display: flex;
  gap: 5px;
}

.minimize-btn, .close-btn {
  background: none;
  border: none;
  color: white;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: background 0.2s;
}

.minimize-btn:hover, .close-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 聊天内容区域 */
.chat-content {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  background: #f8f9fa;
}

.welcome-message {
  text-align: center;
  margin-bottom: 20px;
}

.welcome-text h4 {
  color: #333;
  margin: 0 0 8px 0;
  font-size: 16px;
}

.welcome-text p {
  color: #666;
  margin: 0;
  font-size: 14px;
}

.quick-questions {
  margin-top: 20px;
}

.quick-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.quick-item {
  background: white;
  border: 1px solid #e1e8ed;
  border-radius: 20px;
  padding: 8px 15px;
  margin: 5px 0;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.quick-item:hover {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

/* 消息样式 */
.message-item {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;
}

.user-message {
  flex-direction: row-reverse;
}

.message-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.message-content {
  margin: 0 10px;
  max-width: 70%;
}

.message-bubble {
  background: white;
  border-radius: 18px;
  padding: 10px 15px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.user-message .message-bubble {
  background: #667eea;
  color: white;
}

.message-text {
  font-size: 14px;
  line-height: 1.4;
  white-space: pre-wrap;
}

.message-time {
  font-size: 11px;
  opacity: 0.7;
  margin-top: 5px;
}

/* 正在输入指示器 */
.typing-indicator {
  display: flex;
  align-items: flex-start;
  margin-bottom: 15px;
}

.typing-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.typing-content {
  margin-left: 10px;
}

.typing-dots {
  background: white;
  border-radius: 18px;
  padding: 15px;
  display: flex;
  gap: 4px;
}

.typing-dots span {
  width: 6px;
  height: 6px;
  background: #999;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% { opacity: 0.3; }
  30% { opacity: 1; }
}

/* 输入区域 */
.chat-input {
  border-top: 1px solid #e1e8ed;
  background: white;
  position: relative;
}

.input-toolbar {
  padding: 10px 15px 0;
  display: flex;
  gap: 10px;
}

.toolbar-btn {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: background 0.2s;
}

.toolbar-btn:hover {
  background: #f0f0f0;
}

.input-area {
  display: flex;
  align-items: flex-end;
  padding: 10px 15px;
  gap: 10px;
}

.input-area textarea {
  flex: 1;
  border: 1px solid #e1e8ed;
  border-radius: 20px;
  padding: 10px 15px;
  resize: none;
  font-size: 14px;
  line-height: 1.4;
  max-height: 100px;
  outline: none;
  font-family: inherit;
}

.input-area textarea:focus {
  border-color: #667eea;
}

.send-btn {
  background: #667eea;
  color: white;
  border: none;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: #5a6fd8;
}

.send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

/* 表情选择器 */
.emoji-picker {
  position: absolute;
  bottom: 100%;
  left: 15px;
  background: white;
  border: 1px solid #e1e8ed;
  border-radius: 8px;
  padding: 10px;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 5px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.emoji-item {
  padding: 8px;
  cursor: pointer;
  border-radius: 4px;
  text-align: center;
  font-size: 18px;
  transition: background 0.2s;
}

.emoji-item:hover {
  background: #f0f0f0;
}

/* 最小化状态 */
.minimized-chat {
  background: white;
  border: 1px solid #e1e8ed;
  border-radius: 25px;
  padding: 10px 15px;
  cursor: pointer;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 8px;
  position: relative;
}

.minimized-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.minimized-content img {
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.minimized-content span {
  font-size: 14px;
  color: #333;
}

/* 图标样式 */
.icon-chat::before { content: '💬'; }
.icon-minimize::before { content: '−'; }
.icon-close::before { content: '×'; }
.icon-emoji::before { content: '😊'; }
.icon-attachment::before { content: '📎'; }
.icon-send::before { content: '➤'; }

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-window {
    width: 300px;
    height: 450px;
  }
  
  .online-consultation {
    bottom: 15px;
    right: 15px;
  }
}

/* 滚动条样式 */
.chat-content::-webkit-scrollbar {
  width: 4px;
}

.chat-content::-webkit-scrollbar-track {
  background: transparent;
}

.chat-content::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 2px;
}

.chat-content::-webkit-scrollbar-thumb:hover {
  background: #999;
}
</style>