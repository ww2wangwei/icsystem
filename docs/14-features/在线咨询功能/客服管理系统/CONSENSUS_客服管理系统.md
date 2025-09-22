# 客服管理系统 - 共识文档

## 📋 需求描述

### 核心需求
基于现有管理员权限系统，为在线咨询功能添加客服管理能力，使管理员能够作为客服处理用户咨询。

### 功能范围
1. **客服状态管理**: 管理员可手动设置在线/离线状态
2. **会话分配机制**: 先到先得，在线管理员主动接取待处理会话
3. **客服工作台**: 在后台管理系统中新增客服工作台模块
4. **历史记录查看**: 客服可查看用户的历史聊天记录
5. **会话管理**: 客服可处理当前会话，发送消息，结束会话

## 🎯 验收标准

### 功能验收
- [ ] 管理员可在后台设置客服在线/离线状态
- [ ] 在线管理员可在客服工作台看到待处理会话列表
- [ ] 管理员可主动接取待处理会话，避免重复分配
- [ ] 客服可在工作台中与用户实时聊天
- [ ] 客服可查看当前用户的历史聊天记录
- [ ] 客服可主动结束会话
- [ ] 用户端显示客服已接入状态

### 技术验收
- [ ] 复用现有WebSocket连接和消息系统
- [ ] 复用现有用户权限和认证系统
- [ ] 数据库表结构支持客服状态和会话分配
- [ ] API接口完整，支持所有客服操作
- [ ] 前端组件集成到现有后台管理系统

### 质量验收
- [ ] 代码符合项目现有规范
- [ ] 所有功能通过测试
- [ ] 与现有系统无冲突
- [ ] 性能满足要求（支持并发会话）

## 🏗️ 技术实现方案

### 1. 数据库设计

#### 1.1 客服状态表 (service_status)
```sql
CREATE TABLE service_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL COMMENT '管理员ID',
    status ENUM('online', 'offline') DEFAULT 'offline' COMMENT '客服状态',
    last_active_time DATETIME COMMENT '最后活跃时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_admin_id (admin_id)
);
```

#### 1.2 会话分配表 (chat_session_assignment)
```sql
CREATE TABLE chat_session_assignment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT NOT NULL COMMENT '会话ID',
    admin_id BIGINT COMMENT '分配的管理员ID',
    status ENUM('pending', 'assigned', 'completed') DEFAULT 'pending' COMMENT '分配状态',
    assigned_time DATETIME COMMENT '分配时间',
    completed_time DATETIME COMMENT '完成时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_session_id (session_id)
);
```

### 2. 后端API设计

#### 2.1 客服状态管理
- `POST /api/admin/service/status` - 设置客服状态
- `GET /api/admin/service/status` - 获取当前客服状态
- `GET /api/admin/service/online-list` - 获取在线客服列表

#### 2.2 会话管理
- `GET /api/admin/service/pending-sessions` - 获取待处理会话列表
- `POST /api/admin/service/take-session` - 接取会话
- `POST /api/admin/service/complete-session` - 结束会话
- `GET /api/admin/service/my-sessions` - 获取我的会话列表

#### 2.3 消息和历史记录
- `GET /api/admin/service/session/{sessionId}/messages` - 获取会话消息
- `GET /api/admin/service/user/{userId}/history` - 获取用户历史记录
- `POST /api/admin/service/send-message` - 发送消息

### 3. 前端组件设计

#### 3.1 客服工作台主页面 (ServiceWorkbench.vue)
- 客服状态切换开关
- 待处理会话列表
- 我的会话列表
- 实时消息通知

#### 3.2 聊天窗口组件 (ServiceChatWindow.vue)
- 消息显示区域
- 消息输入框
- 历史记录查看按钮
- 结束会话按钮

#### 3.3 用户历史记录组件 (UserHistoryModal.vue)
- 历史会话列表
- 历史消息查看
- 用户基本信息

### 4. WebSocket消息扩展

#### 4.1 新增消息类型
```javascript
// 客服状态变更
{
  type: 'SERVICE_STATUS_CHANGE',
  data: {
    adminId: 1,
    status: 'online',
    timestamp: '2024-01-01T10:00:00Z'
  }
}

// 会话分配通知
{
  type: 'SESSION_ASSIGNED',
  data: {
    sessionId: 123,
    adminId: 1,
    userInfo: {...},
    timestamp: '2024-01-01T10:00:00Z'
  }
}

// 新会话通知
{
  type: 'NEW_SESSION_PENDING',
  data: {
    sessionId: 123,
    userInfo: {...},
    timestamp: '2024-01-01T10:00:00Z'
  }
}
```

## 🔒 技术约束

### 系统集成约束
1. **权限系统**: 必须基于现有admin用户权限，不创建新的用户体系
2. **数据库**: 使用现有MySQL数据库，新增表必须符合现有命名规范
3. **WebSocket**: 复用现有WebSocket连接，扩展消息类型
4. **前端框架**: 使用Vue 3 + TypeScript，集成到现有后台管理系统
5. **API规范**: 遵循现有RESTful API设计规范

### 性能约束
1. **并发支持**: 支持至少10个并发客服会话
2. **响应时间**: API响应时间不超过500ms
3. **消息延迟**: WebSocket消息延迟不超过100ms

### 安全约束
1. **权限验证**: 所有客服操作必须验证管理员权限
2. **数据隔离**: 客服只能查看被分配的会话
3. **敏感信息**: 不在前端存储敏感的用户信息

## 📝 任务边界

### 包含内容
- 客服状态管理功能
- 会话分配和接取机制
- 客服工作台界面
- 历史记录查看功能
- 基础的会话管理功能
- 必要的数据库表和API接口

### 不包含内容
- 客服绩效统计和报表
- 复杂的会话路由规则
- 客服培训和知识库
- 多媒体消息支持（图片、文件等）
- 客服评价和满意度调查
- 自动回复和机器人功能

## ✅ 最终确认

### 关键决策确认
- [x] 会话分配方式：先到先得，管理员主动接取
- [x] 客服状态管理：手动设置在线/离线状态
- [x] 历史记录：客服可查看用户历史聊天记录
- [x] 工作台位置：集成到现有后台管理系统

### 技术方案确认
- [x] 复用现有权限系统和WebSocket连接
- [x] 新增必要的数据库表支持客服功能
- [x] 在现有后台管理系统中新增客服工作台模块
- [x] 保持与现有系统的一致性和兼容性

### 验收标准确认
- [x] 功能完整性：支持完整的客服工作流程
- [x] 技术兼容性：与现有系统无冲突
- [x] 性能要求：满足基本的并发和响应时间要求
- [x] 安全要求：符合现有系统的安全标准

---

**文档状态**: ✅ 已确认  
**创建时间**: 2024-01-10  
**确认人**: 系统架构师  
**下一步**: 进入架构设计阶段