import type { ChatMessage } from '@/api/modules/consultation'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'

/**
 * WebSocket 连接状态
 */
export enum WebSocketStatus {
  CONNECTING = 'connecting',
  CONNECTED = 'connected',
  DISCONNECTED = 'disconnected',
  ERROR = 'error'
}

/**
 * WebSocket 消息类型
 */
export enum MessageType {
  CHAT_MESSAGE = 'chat_message',
  SERVICE_REPLY = 'service_reply',
  TYPING_START = 'typing_start',
  TYPING_END = 'typing_end',
  SESSION_STATUS = 'session_status',
  SERVICE_STATUS = 'service_status'
}

/**
 * WebSocket 消息接口
 */
export interface WebSocketMessage {
  type: MessageType
  data: unknown
  timestamp: number
}

/**
 * WebSocket 连接管理器
 */
export class WebSocketManager {
  private client: Client | null = null
  private url: string
  private sessionId: string
  private reconnectAttempts = 0
  private maxReconnectAttempts = 5
  private reconnectInterval = 3000
  private status: WebSocketStatus = WebSocketStatus.DISCONNECTED
  
  // 事件回调
  private onMessageCallback?: (message: ChatMessage) => void
  private onTypingCallback?: (isTyping: boolean) => void
  private onStatusChangeCallback?: (status: WebSocketStatus) => void
  private onServiceStatusCallback?: (isOnline: boolean) => void

  constructor(sessionId: string) {
    this.sessionId = sessionId
    // 根据环境变量构建 WebSocket URL
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    
    this.url = apiBaseUrl.replace('/api', '') + '/api/ws/consultation'
  }

  /**
   * 连接 WebSocket
   */
  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        // 尝试连接 WebSocket STOMP
        
        this.client = new Client({
          webSocketFactory: () => new SockJS(this.url),
          debug: (str) => {
            // STOMP Debug
          },
          reconnectDelay: this.reconnectInterval,
          heartbeatIncoming: 4000,
          heartbeatOutgoing: 4000,
        })
        
        this.status = WebSocketStatus.CONNECTING
        this.onStatusChangeCallback?.(this.status)

        this.client.onConnect = (frame) => {
          // WebSocket STOMP 连接已建立
          this.status = WebSocketStatus.CONNECTED
          this.onStatusChangeCallback?.(this.status)
          this.reconnectAttempts = 0
          
          // 订阅消息
          this.client?.subscribe(`/topic/consultation/${this.sessionId}`, (message) => {
            try {
              const messageBody: WebSocketMessage = JSON.parse(message.body)
              this.handleMessage(messageBody)
            } catch (error) {
              console.error('解析 WebSocket 消息失败:', error)
            }
          })
          
          // 发送连接消息
          this.client?.publish({
            destination: `/app/consultation/${this.sessionId}/connect`,
            body: JSON.stringify({ type: 'connect' })
          })
          
          resolve()
        }

        this.client.onDisconnect = (frame) => {
          // WebSocket STOMP连接已关闭
          this.status = WebSocketStatus.DISCONNECTED
          this.onStatusChangeCallback?.(this.status)
          
          // 如果不是主动关闭且重试次数未达上限，尝试重连
          if (this.reconnectAttempts < this.maxReconnectAttempts) {
            this.reconnect()
          }
        }

        this.client.onStompError = (frame) => {
          console.error('WebSocket STOMP连接错误:', frame)
          this.status = WebSocketStatus.ERROR
          this.onStatusChangeCallback?.(this.status)
          reject(new Error(frame.headers['message']))
        }
        
        this.client.activate()
      } catch (error) {
        reject(error)
      }
    })
  }

  /**
   * 断开连接
   */
  disconnect() {
    if (this.client) {
      this.client.deactivate()
      this.client = null
    }
    this.status = WebSocketStatus.DISCONNECTED
    this.reconnectAttempts = 0
    // WebSocket STOMP连接已断开
  }

  /**
   * 发送消息
   */
  sendMessage(content: string, type: 'text' | 'image' | 'file' = 'text', fileUrl?: string, fileName?: string) {
    if (this.status !== WebSocketStatus.CONNECTED) {
      throw new Error('WebSocket 未连接')
    }

    const message: WebSocketMessage = {
      type: MessageType.CHAT_MESSAGE,
      data: {
        sessionId: this.sessionId,
        content,
        type,
        fileUrl,
        fileName,
        sender: 'user'
      },
      timestamp: Date.now()
    }

    this.client?.publish({
      destination: `/app/consultation/${this.sessionId}/message`,
      body: JSON.stringify(message)
    })
    // 发送消息
  }

  /**
   * 发送正在输入状态
   */
  sendTypingStatus(isTyping: boolean) {
    if (this.status !== WebSocketStatus.CONNECTED) return

    const message: WebSocketMessage = {
      type: isTyping ? MessageType.TYPING_START : MessageType.TYPING_END,
      data: {
        sessionId: this.sessionId,
        sender: 'user'
      },
      timestamp: Date.now()
    }

    this.client?.publish({
      destination: `/app/consultation/${this.sessionId}/typing`,
      body: JSON.stringify(message)
    })
  }

  /**
   * 处理接收到的消息
   */
  private handleMessage(message: WebSocketMessage) {
    switch (message.type) {
      case MessageType.SERVICE_REPLY:
        this.onMessageCallback?.(message.data as ChatMessage)
        break
      
      case MessageType.TYPING_START:
        this.onTypingCallback?.(true)
        break
      
      case MessageType.TYPING_END:
        this.onTypingCallback?.(false)
        break
      
      case MessageType.SERVICE_STATUS:
        const serviceData = message.data as { isOnline: boolean }
        this.onServiceStatusCallback?.(serviceData.isOnline)
        break
      
      default:
        // 收到未知类型消息
    }
  }

  /**
   * 重连
   */
  private reconnect() {
    this.reconnectAttempts++
    // 尝试重连 WebSocket
    
    setTimeout(() => {
      this.connect().catch(error => {
        console.error('重连失败:', error)
      })
    }, this.reconnectInterval)
  }

  // STOMP协议自带心跳机制，无需手动实现

  /**
   * 设置事件回调
   */
  onMessage(callback: (message: ChatMessage) => void) {
    this.onMessageCallback = callback
  }

  onTyping(callback: (isTyping: boolean) => void) {
    this.onTypingCallback = callback
  }

  onStatusChange(callback: (status: WebSocketStatus) => void) {
    this.onStatusChangeCallback = callback
  }

  onServiceStatus(callback: (isOnline: boolean) => void) {
    this.onServiceStatusCallback = callback
  }

  /**
   * 获取连接状态
   */
  getStatus(): WebSocketStatus {
    return this.status
  }
}