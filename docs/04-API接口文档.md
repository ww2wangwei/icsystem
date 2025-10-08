# 中印尼国际产教融合信息平台 API 接口文档

> 索引来源说明：本页面已整合原 `docs/13-api/01-API文档索引.md` 的导航与使用指南内容，后续以此文档为唯一入口统一维护。

## 📖 文档导航

本API文档已按功能模块重新组织，便于快速查找和使用。

### 🔗 快速导航

| 模块 | 文档链接 | 描述 |
|------|----------|------|
| **基础信息** | [👆 当前页面](#基础信息) | API基础配置、通用规范、错误码 |
| **认证接口** | [👆 当前页面](#认证接口) | 登录、注册、权限验证 |
| **权限管理** | [👆 当前页面](#权限配置管理接口) | 权限配置、用户权限查询 |
| **中国高校** | [API-中国高校.md](./API-中国高校.md) | 中国高校管理相关接口 |
| **印尼高校** | [API-印尼高校.md](./API-印尼高校.md) | 印尼高校管理相关接口 |
| **中资企业** | [API-中资企业.md](./API-中资企业.md) | 中资企业管理相关接口 |
| **留学生管理** | [API-留学生管理.md](./API-留学生管理.md) | 留学生信息管理相关接口 |
| **产教联盟** | [API-产教联盟.md](./API-产教联盟.md) | 联盟、成员、项目管理接口 |
| **新闻管理** | [API-新闻管理.md](./API-新闻管理.md) | 新闻发布、分类管理接口 |
| **系统管理** | [API-系统管理.md](./API-系统管理.md) | 用户管理、系统配置接口 |
| **文件上传** | [API-文件上传.md](./API-文件上传.md) | 文件上传、下载相关接口 |

### 📚 使用指南

1. 环境配置：查看 [基础信息](#基础信息) 了解环境地址和通用规范
2. 身份认证：查看 [认证接口](#认证接口) 获取访问令牌
3. 权限验证：查看 [权限配置管理接口](#权限配置管理接口) 了解权限控制机制
4. 业务接口：根据需要查看对应的业务模块文档

### 🔍 查找技巧

- 按功能查找：使用上方导航表格快速定位功能模块
- 按关键词搜索：使用 Ctrl+F 在文档中搜索关键词
- 按HTTP方法筛选：各模块文档按 GET、POST、PUT、DELETE 分类

### 📖 文档约定

- ✅ 完整：文档内容完整，可直接使用
- 🔄 待拆分：内容在主文档中，计划拆分为独立模块
- 🚧 开发中：接口正在开发，文档可能不完整
- ❌ 已废弃：接口已废弃，不建议使用

---

## 企业管理接口

### 获取用户拥有的企业列表

**接口地址：** `GET /api/companies/owned-by-user`

**接口描述：** 根据owner_user_id查询当前用户拥有的企业列表，返回完整的企业信息用于表单回填

**请求头：**
```http
Authorization: Bearer {token}
Content-Type: application/json
```

**请求参数：** 无

**响应示例：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 16,
      "createTime": "2025-09-22T11:57:58",
      "updateTime": "2025-09-22T11:57:58",
      "createBy": 13,
      "updateBy": null,
      "isDeleted": 0,
      "name": "企业名称",
      "englishName": "Company English Name",
      "description": "企业描述",
      "logoUrl": "企业Logo URL",
      "website": "http://www.company.com",
      "companyNature": "state-owned",
      "industryType": "CONSTRUCTION",
      "city": "所在城市",
      "address": "详细地址",
      "businessScope": "经营范围",
      "contactPhone": "13971425652",
      "contactEmail": "contact@company.com",
      "contactName": "联系人姓名",
      "contactPosition": "联系人职位",
      "contactAddress": "联系人地址",
      "jobTitles": "岗位名称",
      "jobSalaries": "薪资待遇",
      "trainingNeeds": "培训需求",
      "otherNeeds": "其他需求",
      "allianceStatus": "not_joined",
      "ownerUserId": 13
    }
  ]
}
```

**字段说明：**

| 字段名 | 类型 | 描述 | 备注 |
|--------|------|------|------|
| `id` | Long | 企业ID | 主键 |
| `createTime` | String | 创建时间 | ISO 8601格式 |
| `updateTime` | String | 更新时间 | ISO 8601格式 |
| `createBy` | Long | 创建者ID | - |
| `updateBy` | Long | 更新者ID | 可为null |
| `isDeleted` | Integer | 删除标记 | 0-未删除，1-已删除 |
| `name` | String | 企业名称 | 必填 |
| `englishName` | String | 英文名称 | 可选 |
| `description` | String | 企业描述 | 可选 |
| `logoUrl` | String | Logo URL | 可选 |
| `website` | String | 官网地址 | 可选 |
| `companyNature` | String | 企业性质 | 枚举值：state-owned, private, foreign, joint-venture |
| `industryType` | String | 行业类型 | 枚举值：CONSTRUCTION, MANUFACTURING, IT, EDUCATION等 |
| `city` | String | 所在城市 | 可选 |
| `address` | String | 详细地址 | 可选 |
| `businessScope` | String | 经营范围 | 可选 |
| `contactPhone` | String | 联系电话 | **敏感信息，完整返回** |
| `contactEmail` | String | 联系邮箱 | **敏感信息，完整返回** |
| `contactName` | String | 联系人姓名 | **敏感信息，完整返回** |
| `contactPosition` | String | 联系人职位 | 可选 |
| `contactAddress` | String | 联系人地址 | **敏感信息，完整返回** |
| `jobTitles` | String | 岗位名称 | 可选 |
| `jobSalaries` | String | 薪资待遇 | 可选 |
| `trainingNeeds` | String | 培训需求 | 可选 |
| `otherNeeds` | String | 其他需求 | 可选 |
| `allianceStatus` | String | 联盟状态 | 枚举值：not_joined, pending, joined |
| `ownerUserId` | Long | 所有者用户ID | 关联用户表 |

**重要说明：**
- 此接口返回企业的**完整信息**，包括所有敏感字段（联系电话、邮箱、联系人姓名、地址等）
- 接口已设置 `maskSensitive=false`，确保敏感信息不被脱敏处理
- 仅返回当前登录用户拥有的企业（通过 `ownerUserId` 过滤）
- 适用于企业信息编辑、表单回填等需要完整数据的场景

**错误响应：**
```json
{
  "code": 401,
  "message": "访问此资源需要完全身份验证",
  "data": null
}
```

---

## 基础信息

### 环境配置

| 环境 | 基础URL | 描述 |
|------|---------|------|
| **生产环境** | `https://api.indochina-platform.com/api/v1` | 正式生产环境 |
| **测试环境** | `https://test-api.indochina-platform.com/api/v1` | 测试环境 |
| **开发环境** | `http://localhost:8080/api/v1` | 本地开发环境 |

### 通用规范

#### 请求头

所有API请求需要包含以下HTTP头：

```http
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}  # 需要认证的接口
```

#### 响应格式

所有API响应均为JSON格式，基本结构如下：

```json
{
  "code": 200,           // 状态码，200表示成功
  "message": "success",  // 响应消息
  "data": {              // 响应数据，失败时可能为null
    // 具体数据
  }
}
```

#### 分页参数

支持分页的接口使用以下查询参数：

| 参数 | 类型 | 默认值 | 描述 |
|------|------|--------|------|
| `page` | int | 1 | 页码，从1开始 |
| `size` | int | 10 | 每页记录数 |
| `sort` | string | - | 排序字段，格式：`字段名,排序方式` |

**分页响应格式：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [],           // 数据列表
    "totalElements": 100,    // 总记录数
    "totalPages": 10,        // 总页数
    "size": 10,              // 每页记录数
    "number": 1,             // 当前页码
    "first": true,           // 是否为第一页
    "last": false,           // 是否为最后一页
    "empty": false           // 是否为空
  }
}
```

#### 错误码

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式和必填项 |
| 401 | 未授权 | 检查token是否有效 |
| 403 | 权限不足 | 检查用户权限 |
| 404 | 资源不存在 | 检查请求路径和资源ID |
| 500 | 服务器内部错误 | 联系技术支持 |

---

## 权限系统设计说明

### 权限控制模式

本平台采用基于用户类型的简化权限控制模式，结合权限配置表实现灵活的权限管理：

1. **用户类型权限**：通过用户类型（user_type）控制基础权限
2. **数据权限**：通过owner_user_id字段控制数据归属关系
3. **配置权限**：通过sys_permission_config表实现灵活权限配置

### 数据权限规则

- **前台用户**：只能管理自己创建或拥有的数据（owner_user_id = 当前用户ID）
- **管理员**：可以管理所有数据（除系统管理外）
- **超级管理员**：拥有所有权限

### 敏感信息处理

- **联系信息脱敏**：前台用户看到的联系信息显示为***
- **权限验证**：只有管理员和数据拥有者能看到完整联系信息
- **二维码提示**：点击***显示二维码获取联系方式

#### 脱敏规则实现

```javascript
// 前端脱敏显示逻辑
function formatSensitiveInfo(value, hasPermission) {
  if (hasPermission || !value) {
    return value;
  }
  return '***';
}

// API响应示例（脱敏后）
{
  "contactName": "***",
  "contactPhone": "***", 
  "contactEmail": "***",
  "qrCodeAvailable": true  // 标识是否可获取二维码
}
```

---

## 认证接口

### 登录

- **URL**: `/auth/login`
- **方法**: POST
- **描述**: 用户登录接口
- **请求参数**:

```json
{
  "username": "admin",
  "password": "password",
  "userType": "admin" // 可选值: super_admin, admin, china_university, indonesia_university, china_company, student
}
```

- **响应示例**:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "userId": 1,
    "username": "admin",
    "userType": "admin",
    "permissions": [
      "api_news_list",
      "api_news_detail",
      "api_news_create",
      "api_news_update"
      // 更多权限...
    ]
  }
}
```

### 注册

- **URL**: `/auth/register`
- **方法**: POST
- **描述**: 用户注册接口
- **请求参数**:

```json
{
  "username": "newuser",
  "password": "password",
  "email": "user@example.com",
  "userType": "student", // 可选值: china_university, indonesia_university, china_company, student
  "realName": "张三",
  "phone": "13800138000"
}
```

- **响应示例**:

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 10,
    "username": "newuser",
    "userType": "student"
  }
}
```

### 获取当前用户信息

- **URL**: `/auth/info`
- **方法**: GET
- **描述**: 获取当前登录用户信息
- **请求头**: 需要包含有效的Authorization头
- **响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "admin",
    "userType": "admin",
    "realName": "管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "avatar": "/static/images/avatar/default.png",
    "lastLoginTime": "2025-08-25T10:30:45",
    "permissions": [
      "api_news_list",
      "api_news_detail",
      "api_news_create",
      "api_news_update"
      // 更多权限...
    ]
  }
}
```

### 修改密码

- **URL**: `/auth/password`
- **方法**: PUT
- **描述**: 修改当前用户密码
- **请求头**: 需要包含有效的Authorization头
- **请求参数**:

```json
{
  "oldPassword": "oldpassword",
  "newPassword": "newpassword"
}
```

- **响应示例**:

```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

### 退出登录

- **URL**: `/auth/logout`
- **方法**: POST
- **描述**: 用户退出登录
- **请求头**: 需要包含有效的Authorization头
- **响应示例**:

```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

---

## 权限配置管理接口

### 获取权限配置列表

- **URL**: `/permissions/config`
- **方法**: GET
- **描述**: 获取权限配置列表
- **权限要求**: `api_permissions_list`
- **请求参数**:
  - `userType`: 用户类型筛选
  - `resourceType`: 资源类型筛选
  - `isActive`: 是否启用筛选
- **响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "userType": "admin",
      "resourceType": "news",
      "permissions": {
        "read": true,
        "write": true,
        "delete": true,
        "manage": false
      },
      "description": "管理员可管理新闻",
      "isActive": true,
      "createTime": "2025-01-01T00:00:00"
    }
    // 更多配置...
  ]
}
```

### 更新权限配置

- **URL**: `/permissions/config/{id}`
- **方法**: PUT
- **描述**: 更新权限配置
- **权限要求**: `api_permissions_update`
- **路径参数**:
  - `id`: 配置ID
- **请求参数**:

```json
{
  "permissions": {
    "read": true,
    "write": true,
    "delete": false,
    "manage": false
  },
  "description": "更新后的权限描述",
  "isActive": true
}
```

### 获取用户权限

- **URL**: `/permissions/user/{userId}`
- **方法**: GET
- **描述**: 获取指定用户的实际权限
- **权限要求**: `api_permissions_user`
- **路径参数**:
  - `userId`: 用户ID
- **响应示例**:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "userType": "admin",
    "permissions": {
      "news": {
        "read": true,
        "write": true,
        "delete": true,
        "manage": false
      },
      "china_school": {
        "read": true,
        "write": true,
        "delete": true,
        "manage": false
      }
      // 更多资源权限...
    }
  }
}
```

---

## 📚 相关文档

- [数据库设计文档](./数据库设计细节文档.md) - 了解数据表结构和关系
- [权限系统设计文档](./权限系统设计文档.md) - 深入了解权限控制机制
- [技术方案文档](./技术方案文档%20.md) - 查看整体技术架构

---

**文档版本**: v2.0  
**最后更新**: 2025-01-28  
**维护状态**: 活跃维护中