# 注册邮箱验证实现 - 共识文档

## 明确需求描述

### 核心功能需求
在现有用户注册流程中集成邮箱验证功能，确保用户提供的邮箱地址真实有效。用户在注册时必须通过邮箱验证码验证后才能完成注册。

### 具体功能点
1. **邮箱验证码发送**: 用户输入邮箱后，点击发送验证码，系统向该邮箱发送6位数字验证码
2. **验证码验证**: 用户输入收到的验证码，系统验证正确性
3. **注册流程集成**: 验证通过后才允许完成用户注册
4. **状态管理**: 记录用户邮箱验证状态
5. **安全控制**: 防止恶意发送和暴力破解

## 技术实现方案

### 系统架构设计
```
前端 (Vue3 + Element Plus)
├── 注册表单组件 (LoginModal.vue)
├── 邮箱验证组件 (EmailVerification.vue)
└── API调用 (auth.ts)

后端 (Spring Boot)
├── 控制器层
│   ├── AuthController (扩展注册接口)
│   └── EmailController (新增邮箱验证接口)
├── 服务层
│   ├── EmailVerificationService (邮箱验证服务)
│   ├── MailService (邮件发送服务)
│   └── UserService (扩展用户服务)
├── 数据层
│   ├── User (扩展用户实体)
│   ├── EmailVerificationCode (验证码实体)
│   └── 相关Mapper接口
└── 配置层
    ├── MailConfig (邮件配置)
    └── RedisConfig (缓存配置)

数据存储
├── MySQL (用户数据、验证码记录)
└── Redis (验证码缓存、频率限制)
```

### 技术栈确认
- **前端框架**: Vue 3.3+ + TypeScript 4.9+
- **UI组件库**: Element Plus 2.4+
- **后端框架**: Spring Boot 2.7+
- **数据库**: MySQL 8.0+
- **缓存**: Redis 6.0+
- **邮件服务**: Spring Boot Mail + SMTP
- **ORM框架**: MyBatis Plus 3.5+

### 接口设计规范

#### 发送验证码接口
```
POST /api/email/send-register-code
Content-Type: application/json

请求体:
{
  "email": "user@example.com"
}

响应体:
{
  "code": 200,
  "message": "验证码已发送",
  "data": {
    "expireTime": 300,
    "canResendTime": 60
  }
}
```

#### 验证验证码接口
```
POST /api/email/verify-register-code
Content-Type: application/json

请求体:
{
  "email": "user@example.com",
  "code": "123456"
}

响应体:
{
  "code": 200,
  "message": "验证成功",
  "data": {
    "verified": true,
    "token": "email_verify_token_xxx"
  }
}
```

#### 注册接口扩展
```
POST /api/auth/register
Content-Type: application/json

请求体:
{
  "username": "testuser",
  "password": "password123",
  "confirmPassword": "password123",
  "email": "user@example.com",
  "phone": "13800138000",
  "userType": 4,
  "emailVerifyToken": "email_verify_token_xxx"
}
```

## 数据库设计

### 用户表扩展
```sql
ALTER TABLE `sys_user` 
ADD COLUMN `email_verified` tinyint(1) DEFAULT '0' COMMENT '邮箱是否验证',
ADD COLUMN `email_verified_time` datetime DEFAULT NULL COMMENT '邮箱验证时间';
```

### 邮箱验证码表
```sql
CREATE TABLE `email_verification_codes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(100) NOT NULL COMMENT '邮箱地址',
  `code` varchar(10) NOT NULL COMMENT '验证码',
  `code_type` varchar(20) NOT NULL DEFAULT 'REGISTER' COMMENT '验证码类型',
  `ip_address` varchar(45) DEFAULT NULL COMMENT '发送IP',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已使用',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`),
  KEY `idx_email_type` (`email`, `code_type`),
  KEY `idx_expire_time` (`expire_time`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码表';
```

## 业务流程设计

### 注册流程时序图
```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant R as Redis
    participant M as MySQL
    participant E as 邮件服务
    
    U->>F: 填写注册信息
    U->>F: 点击"发送验证码"
    F->>B: POST /api/email/send-register-code
    B->>R: 检查发送频率限制
    B->>M: 检查邮箱是否已注册
    B->>B: 生成6位验证码
    B->>R: 存储验证码(5分钟过期)
    B->>M: 记录发送历史
    B->>E: 异步发送邮件
    B->>F: 返回发送成功
    F->>U: 显示"验证码已发送"
    
    U->>F: 输入验证码
    F->>B: POST /api/email/verify-register-code
    B->>R: 验证验证码
    B->>M: 标记验证码已使用
    B->>B: 生成邮箱验证令牌
    B->>F: 返回验证成功+令牌
    F->>U: 显示验证成功
    
    U->>F: 点击"注册"
    F->>B: POST /api/auth/register (包含邮箱验证令牌)
    B->>B: 验证邮箱验证令牌
    B->>M: 创建用户(email_verified=1)
    B->>F: 返回注册成功
    F->>U: 跳转到登录页面
```

## 安全策略

### 验证码安全
- **生成算法**: 使用SecureRandom生成6位数字验证码
- **存储方式**: Redis存储，5分钟自动过期
- **使用限制**: 验证码只能使用一次，使用后立即删除
- **防暴力破解**: 同一邮箱连续5次验证失败后锁定10分钟

### 发送频率限制
- **同一邮箱**: 60秒内只能发送1次，24小时内最多20次
- **同一IP**: 1小时内最多发送10次，24小时内最多50次
- **全局限制**: 系统每分钟最多发送100封邮件

### 邮件内容安全
- 邮件模板不包含系统敏感信息
- 验证码明文显示，但邮件中包含安全提示
- 邮件包含有效期和安全警告

## 异常处理策略

### 邮件发送失败
- 记录发送失败日志
- 返回用户友好的错误信息
- 支持重试机制(最多3次)
- 失败后不消耗发送次数限制

### 验证码过期
- 用户输入过期验证码时提示重新发送
- 自动清理过期的验证码记录
- 提供倒计时显示剩余有效时间

### 网络异常
- 前端请求超时处理(30秒)
- 后端服务降级处理
- 缓存服务不可用时的降级方案

## 用户体验设计

### 前端交互
- 邮箱输入框实时验证格式
- 发送按钮倒计时显示(60秒)
- 验证码输入框自动聚焦
- 验证成功后自动启用注册按钮
- 加载状态和错误提示清晰明确

### 邮件模板
```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>邮箱验证码</title>
</head>
<body>
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2>【教育平台】邮箱验证码</h2>
        <p>您好，</p>
        <p>您正在注册教育平台账户，验证码为：</p>
        <div style="font-size: 24px; font-weight: bold; color: #007bff; padding: 10px; background: #f8f9fa; text-align: center; margin: 20px 0;">
            {{verifyCode}}
        </div>
        <p>验证码有效期为5分钟，请及时使用。</p>
        <p>如果这不是您的操作，请忽略此邮件。</p>
        <hr>
        <p style="color: #666; font-size: 12px;">此邮件由系统自动发送，请勿回复。</p>
    </div>
</body>
</html>
```

## 性能要求

### 响应时间
- 发送验证码接口: < 500ms
- 验证验证码接口: < 200ms
- 邮件发送: 异步处理，不影响接口响应

### 并发能力
- 支持100个并发验证码发送请求
- 支持500个并发验证码验证请求
- Redis缓存命中率 > 95%

### 可用性
- 邮件发送成功率 > 95%
- 系统可用性 > 99.9%
- 验证码验证准确率 100%

## 监控和日志

### 关键指标监控
- 邮件发送成功率
- 验证码验证成功率
- 接口响应时间
- 发送频率限制触发次数
- 异常错误统计

### 日志记录
- 验证码发送记录(脱敏)
- 验证码验证记录
- 异常错误日志
- 安全事件日志(频繁发送、暴力破解等)

## 部署和配置

### 环境配置
```yaml
# application.yml
spring:
  mail:
    host: smtp.163.com
    port: 587
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

# 邮箱验证配置
email:
  verification:
    code-length: 6
    expire-minutes: 5
    send-limit:
      per-email-per-minute: 1
      per-email-per-day: 20
      per-ip-per-hour: 10
      per-ip-per-day: 50
    template:
      subject: "【教育平台】邮箱验证码"
      from-name: "教育平台"
```

### 数据库初始化
- 执行用户表结构扩展SQL
- 执行邮箱验证码表创建SQL
- 创建必要的索引
- 配置数据库连接池

## 测试策略

### 单元测试
- 验证码生成算法测试
- 邮件发送服务测试
- 频率限制逻辑测试
- 验证码验证逻辑测试

### 集成测试
- 完整注册流程测试
- 异常场景测试
- 并发测试
- 性能测试

### 用户验收测试
- 正常注册流程测试
- 各种异常情况测试
- 用户体验测试
- 兼容性测试

## 验收标准

### 功能验收
✅ 用户可以在注册页面发送邮箱验证码  
✅ 验证码邮件能够正常发送和接收  
✅ 用户输入正确验证码可以通过验证  
✅ 验证通过后可以完成注册  
✅ 验证码过期和使用限制正常工作  
✅ 发送频率限制有效防止滥用  

### 技术验收
✅ 所有接口返回统一格式响应  
✅ 数据库操作事务完整性  
✅ Redis缓存正常工作  
✅ 异常处理完整覆盖  
✅ 日志记录完整准确  
✅ 安全策略有效实施  

### 性能验收
✅ 接口响应时间满足要求  
✅ 并发处理能力达标  
✅ 邮件发送成功率 > 95%  
✅ 系统资源使用合理  

---

**文档状态**: 已完成需求共识确认  
**技术方案**: 已明确并可执行  
**验收标准**: 已明确并可测试  
**下一步**: 进入架构设计阶段  
**创建时间**: 2025-01-09  
**更新时间**: 2025-01-09