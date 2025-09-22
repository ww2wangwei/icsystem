# 客服管理系统 - 架构设计文档

## 🏗️ 整体架构图

```mermaid
graph TB
    subgraph "前端层 (Frontend Layer)"
        A1[客服工作台<br/>ServiceWorkbench.vue]
        A2[聊天窗口<br/>ServiceChatWindow.vue]
        A3[历史记录<br/>UserHistoryModal.vue]
        A4[状态管理<br/>ServiceStore.ts]
    end

    subgraph "API网关层 (API Gateway Layer)"
        B1[客服状态API<br/>/api/admin/service/status]
        B2[会话管理API<br/>/api/admin/service/sessions]
        B3[消息API<br/>/api/admin/service/messages]
        B4[历史记录API<br/>/api/admin/service/history]
    end

    subgraph "业务逻辑层 (Business Logic Layer)"
        C1[客服状态服务<br/>ServiceStatusService]
        C2[会话分配服务<br/>SessionAssignmentService]
        C3[消息处理服务<br/>MessageHandlerService]
        C4[历史记录服务<br/>HistoryService]
    end

    subgraph "WebSocket通信层 (WebSocket Layer)"
        D1[WebSocket管理器<br/>WebSocketManager]
        D2[消息路由器<br/>MessageRouter]
        D3[客服通知器<br/>ServiceNotifier]
    end

    subgraph "数据访问层 (Data Access Layer)"
        E1[客服状态DAO<br/>ServiceStatusMapper]
        E2[会话分配DAO<br/>SessionAssignmentMapper]
        E3[消息DAO<br/>ChatMessageMapper]
        E4[会话DAO<br/>ChatSessionMapper]
    end

    subgraph "数据存储层 (Data Storage Layer)"
        F1[(service_status<br/>客服状态表)]
        F2[(chat_session_assignment<br/>会话分配表)]
        F3[(chat_messages<br/>消息表)]
        F4[(chat_sessions<br/>会话表)]
    end

    A1 --> B1
    A1 --> B2
    A2 --> B3
    A3 --> B4
    A4 --> D1

    B1 --> C1
    B2 --> C2
    B3 --> C3
    B4 --> C4

    C1 --> E1
    C2 --> E2
    C3 --> E3
    C4 --> E4

    C1 --> D3
    C2 --> D2
    C3 --> D1

    E1 --> F1
    E2 --> F2
    E3 --> F3
    E4 --> F4
```

## 📊 分层设计

### 1. 前端表现层 (Presentation Layer)

#### 1.1 核心组件
- **ServiceWorkbench.vue**: 客服工作台主界面
- **ServiceChatWindow.vue**: 实时聊天窗口
- **UserHistoryModal.vue**: 用户历史记录弹窗
- **ServiceStatusToggle.vue**: 客服状态切换组件

#### 1.2 状态管理
- **ServiceStore.ts**: 客服相关状态管理
  - 客服在线状态
  - 待处理会话列表
  - 当前会话信息
  - 实时消息缓存

#### 1.3 路由配置
```typescript
// 在现有后台管理路由中添加
{
  path: '/admin/service',
  name: 'ServiceWorkbench',
  component: () => import('@/views/admin/ServiceWorkbench.vue'),
  meta: { requiresAuth: true, role: 'admin' }
}
```

### 2. API接口层 (API Layer)

#### 2.1 客服状态管理接口
```java
@RestController
@RequestMapping("/api/admin/service")
public class ServiceStatusController {
    // 设置客服状态
    @PostMapping("/status")
    // 获取客服状态
    @GetMapping("/status")
    // 获取在线客服列表
    @GetMapping("/online-list")
}
```

#### 2.2 会话管理接口
```java
@RestController
@RequestMapping("/api/admin/service")
public class SessionManagementController {
    // 获取待处理会话
    @GetMapping("/pending-sessions")
    // 接取会话
    @PostMapping("/take-session")
    // 结束会话
    @PostMapping("/complete-session")
    // 获取我的会话
    @GetMapping("/my-sessions")
}
```

#### 2.3 消息处理接口
```java
@RestController
@RequestMapping("/api/admin/service")
public class MessageController {
    // 发送消息
    @PostMapping("/send-message")
    // 获取会话消息
    @GetMapping("/session/{sessionId}/messages")
    // 获取用户历史
    @GetMapping("/user/{userId}/history")
}
```

### 3. 业务逻辑层 (Business Logic Layer)

#### 3.1 客服状态服务
```java
@Service
public class ServiceStatusService {
    // 设置客服状态
    public void setServiceStatus(Long adminId, ServiceStatus status)
    // 获取在线客服列表
    public List<ServiceStatusVO> getOnlineServices()
    // 检查客服是否在线
    public boolean isServiceOnline(Long adminId)
    // 更新最后活跃时间
    public void updateLastActiveTime(Long adminId)
}
```

#### 3.2 会话分配服务
```java
@Service
public class SessionAssignmentService {
    // 创建待处理会话
    public void createPendingSession(Long sessionId)
    // 分配会话给客服
    public boolean assignSession(Long sessionId, Long adminId)
    // 获取待处理会话列表
    public List<PendingSessionVO> getPendingSessions()
    // 获取客服的会话列表
    public List<AssignedSessionVO> getAdminSessions(Long adminId)
    // 完成会话
    public void completeSession(Long sessionId, Long adminId)
}
```

#### 3.3 消息处理服务
```java
@Service
public class MessageHandlerService {
    // 发送客服消息
    public void sendServiceMessage(SendMessageRequest request)
    // 获取会话消息列表
    public List<ChatMessageVO> getSessionMessages(Long sessionId)
    // 获取用户历史记录
    public UserHistoryVO getUserHistory(Long userId)
}
```

### 4. WebSocket通信层

#### 4.1 消息类型定义
```typescript
// 客服状态变更消息
interface ServiceStatusMessage {
  type: 'SERVICE_STATUS_CHANGE'
  data: {
    adminId: number
    status: 'online' | 'offline'
    timestamp: string
  }
}

// 新会话通知消息
interface NewSessionMessage {
  type: 'NEW_SESSION_PENDING'
  data: {
    sessionId: number
    userInfo: UserInfo
    timestamp: string
  }
}

// 会话分配消息
interface SessionAssignedMessage {
  type: 'SESSION_ASSIGNED'
  data: {
    sessionId: number
    adminId: number
    userInfo: UserInfo
    timestamp: string
  }
}
```

#### 4.2 WebSocket处理器扩展
```java
@Component
public class ServiceWebSocketHandler extends TextWebSocketHandler {
    // 处理客服状态变更
    private void handleServiceStatusChange(WebSocketSession session, ServiceStatusMessage message)
    // 广播新会话通知
    private void broadcastNewSession(NewSessionMessage message)
    // 通知会话分配
    private void notifySessionAssigned(SessionAssignedMessage message)
}
```

### 5. 数据访问层 (Data Access Layer)

#### 5.1 客服状态数据访问
```java
@Mapper
public interface ServiceStatusMapper {
    void insertOrUpdateStatus(ServiceStatus status);
    ServiceStatus selectByAdminId(Long adminId);
    List<ServiceStatus> selectOnlineServices();
    void updateLastActiveTime(Long adminId, LocalDateTime time);
}
```

#### 5.2 会话分配数据访问
```java
@Mapper
public interface SessionAssignmentMapper {
    void insertAssignment(SessionAssignment assignment);
    SessionAssignment selectBySessionId(Long sessionId);
    List<SessionAssignment> selectPendingSessions();
    List<SessionAssignment> selectByAdminId(Long adminId);
    void updateStatus(Long sessionId, AssignmentStatus status);
}
```

## 🔄 模块依赖关系图

```mermaid
graph LR
    subgraph "前端模块"
        FE1[ServiceWorkbench]
        FE2[ServiceChatWindow]
        FE3[UserHistoryModal]
        FE4[ServiceStore]
    end

    subgraph "后端服务模块"
        BE1[ServiceStatusService]
        BE2[SessionAssignmentService]
        BE3[MessageHandlerService]
        BE4[WebSocketHandler]
    end

    subgraph "数据访问模块"
        DA1[ServiceStatusMapper]
        DA2[SessionAssignmentMapper]
        DA3[ChatMessageMapper]
    end

    subgraph "现有系统模块"
        EX1[AdminAuthService]
        EX2[ChatSessionService]
        EX3[WebSocketManager]
    end

    FE1 --> BE1
    FE1 --> BE2
    FE2 --> BE3
    FE2 --> BE4
    FE3 --> BE3
    FE4 --> BE4

    BE1 --> DA1
    BE2 --> DA2
    BE3 --> DA3
    BE4 --> EX3

    BE1 --> EX1
    BE2 --> EX1
    BE3 --> EX1
    BE2 --> EX2
    BE3 --> EX2
```

## 📋 接口契约定义

### 1. 客服状态管理接口

#### 1.1 设置客服状态
```http
POST /api/admin/service/status
Content-Type: application/json
Authorization: Bearer {token}

{
  "status": "online" // online | offline
}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "adminId": 1,
    "status": "online",
    "lastActiveTime": "2024-01-10T10:00:00Z"
  }
}
```

#### 1.2 获取在线客服列表
```http
GET /api/admin/service/online-list
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "adminId": 1,
      "adminName": "管理员1",
      "status": "online",
      "lastActiveTime": "2024-01-10T10:00:00Z",
      "currentSessions": 2
    }
  ]
}
```

### 2. 会话管理接口

#### 2.1 获取待处理会话
```http
GET /api/admin/service/pending-sessions
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "sessionId": 123,
      "userId": 456,
      "userName": "用户1",
      "userAvatar": "avatar.jpg",
      "createdTime": "2024-01-10T10:00:00Z",
      "waitingTime": 300, // 等待时间(秒)
      "lastMessage": "需要咨询问题"
    }
  ]
}
```

#### 2.2 接取会话
```http
POST /api/admin/service/take-session
Content-Type: application/json
Authorization: Bearer {token}

{
  "sessionId": 123
}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "sessionId": 123,
    "assignedTime": "2024-01-10T10:05:00Z",
    "userInfo": {
      "userId": 456,
      "userName": "用户1",
      "userAvatar": "avatar.jpg"
    }
  }
}
```

### 3. 消息处理接口

#### 3.1 发送消息
```http
POST /api/admin/service/send-message
Content-Type: application/json
Authorization: Bearer {token}

{
  "sessionId": 123,
  "content": "您好，我是客服，有什么可以帮助您的？",
  "messageType": "text"
}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "messageId": 789,
    "sessionId": 123,
    "sendTime": "2024-01-10T10:06:00Z"
  }
}
```

#### 3.2 获取用户历史记录
```http
GET /api/admin/service/user/456/history?page=1&size=10
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "userInfo": {
      "userId": 456,
      "userName": "用户1",
      "userAvatar": "avatar.jpg",
      "registerTime": "2024-01-01T00:00:00Z"
    },
    "sessions": [
      {
        "sessionId": 100,
        "startTime": "2024-01-05T14:00:00Z",
        "endTime": "2024-01-05T14:30:00Z",
        "adminName": "客服1",
        "messageCount": 15,
        "lastMessage": "问题已解决，谢谢"
      }
    ],
    "totalSessions": 5,
    "totalMessages": 50
  }
}
```

## 🔄 数据流向图

```mermaid
sequenceDiagram
    participant U as 用户
    participant WS as WebSocket服务
    participant SA as 会话分配服务
    participant SS as 客服状态服务
    participant A as 客服管理员
    participant DB as 数据库

    Note over U,DB: 用户发起咨询流程
    U->>WS: 发起咨询请求
    WS->>SA: 创建新会话
    SA->>DB: 插入会话记录
    SA->>SS: 获取在线客服列表
    SS->>DB: 查询在线客服
    SS-->>SA: 返回在线客服
    SA->>WS: 广播新会话通知
    WS->>A: 通知在线客服

    Note over U,DB: 客服接取会话流程
    A->>SA: 接取会话请求
    SA->>DB: 更新会话分配
    SA->>WS: 发送分配成功通知
    WS->>U: 通知客服已接入
    WS->>A: 确认接取成功

    Note over U,DB: 实时聊天流程
    A->>WS: 发送消息
    WS->>DB: 保存消息
    WS->>U: 转发消息给用户
    U->>WS: 回复消息
    WS->>DB: 保存消息
    WS->>A: 转发消息给客服
```

## ⚠️ 异常处理策略

### 1. 会话分配冲突处理
- **问题**: 多个客服同时接取同一会话
- **解决**: 数据库唯一约束 + 乐观锁机制
- **降级**: 提示"会话已被其他客服接取"

### 2. 客服离线处理
- **问题**: 客服处理会话中途离线
- **解决**: 心跳检测 + 自动释放会话
- **降级**: 会话重新进入待处理队列

### 3. WebSocket连接异常
- **问题**: 网络中断导致消息丢失
- **解决**: 消息确认机制 + 重连重发
- **降级**: 轮询API获取最新消息

### 4. 数据库连接异常
- **问题**: 数据库不可用
- **解决**: 连接池重试 + 缓存机制
- **降级**: 只读模式，暂停新会话分配

---

**文档状态**: ✅ 设计完成  
**创建时间**: 2024-01-10  
**设计人**: 系统架构师  
**下一步**: 进入原子化任务拆分阶段