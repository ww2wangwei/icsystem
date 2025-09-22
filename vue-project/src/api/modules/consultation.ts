import request from '../request'

// 客服对话相关接口

/**
 * 消息接口定义
 */
export interface ChatMessage {
  id: string
  sessionId: string
  content: string
  type: 'text' | 'image' | 'file'
  sender: 'user' | 'service'
  timestamp: string
  status: 'sending' | 'sent' | 'delivered' | 'read'
  fileUrl?: string
  fileName?: string
}

/**
 * 会话接口定义
 */
export interface ChatSession {
  id: string
  userId?: string
  userName: string
  userAvatar?: string
  status: 'waiting' | 'connected' | 'ended'
  serviceId?: string
  serviceName?: string
  createdAt: string
  updatedAt: string
  lastMessage?: string
}

/**
 * 创建新的咨询会话
 * @param userName 用户名称
 * @param userInfo 用户信息
 * @returns 会话信息
 */
export const createChatSession = (userName: string, userInfo?: any) => {
  return request.post<ChatSession>('/consultation/session/create', {
    userName,
    userInfo
  })
}

/**
 * 发送消息
 * @param sessionId 会话ID
 * @param content 消息内容
 * @param type 消息类型
 * @param fileUrl 文件URL（可选）
 * @param fileName 文件名（可选）
 * @returns 消息信息
 */
export const sendMessage = (
  sessionId: string, 
  content: string, 
  type: 'text' | 'image' | 'file' = 'text',
  fileUrl?: string,
  fileName?: string
) => {
  return request.post<ChatMessage>('/consultation/message/send', {
    sessionId,
    content,
    type,
    fileUrl,
    fileName
  })
}

/**
 * 获取会话消息历史
 * @param sessionId 会话ID
 * @param page 页码
 * @param size 每页大小
 * @returns 消息列表
 */
export const getChatHistory = (sessionId: string, page: number = 1, size: number = 50) => {
  return request.get<{
    messages: ChatMessage[]
    total: number
    hasMore: boolean
  }>('/consultation/message/history', {
    sessionId,
    page,
    size
  })
}

/**
 * 结束会话
 * @param sessionId 会话ID
 * @returns 操作结果
 */
export const endChatSession = (sessionId: string) => {
  return request.post('/consultation/session/end', {
    sessionId
  })
}

/**
 * 上传文件
 * @param file 文件对象
 * @param sessionId 会话ID
 * @returns 文件信息
 */
export const uploadChatFile = (file: File, sessionId: string) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('sessionId', sessionId)
  
  return request.post<{
    fileUrl: string
    fileName: string
    fileSize: number
  }>('/consultation/file/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取在线客服状态
 * @returns 客服状态信息
 */
export const getServiceStatus = () => {
  return request.get<{
    isOnline: boolean
    availableServices: number
    averageWaitTime: number
  }>('/consultation/service/status')
}