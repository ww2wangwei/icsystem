# 前台用户个人资料和账号设置功能 - 系统架构设计

## 🏗️ 整体架构图

```mermaid
graph TB
    subgraph "前端层"
        A[用户中心入口] --> B[个人资料页面]
        A --> C[账号设置页面]
        B --> D[个人信息编辑]
        B --> E[头像上传]
        C --> F[密码修改]
        C --> G[联系方式管理]
        C --> H[安全信息查看]
    end
    
    subgraph "API层"
        I[用户信息API]
        J[文件上传API]
        K[密码修改API]
        L[安全日志API]
    end
    
    subgraph "服务层"
        M[UserService]
        N[FileService]
        O[SecurityService]
    end
    
    subgraph "数据层"
        P[sys_user表]
        Q[文件存储]
        R[操作日志表]
    end
    
    B --> I
    C --> I
    E --> J
    F --> K
    H --> L
    
    I --> M
    J --> N
    K --> M
    L --> O
    
    M --> P
    N --> Q
    O --> R
```

## 📱 前端架构设计

### 路由配置
```typescript
// src/router/index.ts 中添加用户中心路由
{
  path: '/user-center',
  name: 'user-center',
  component: () => import('../views/user/UserCenter.vue'),
  meta: { 
    requiresAuth: true,
    title: '用户中心'
  },
  children: [
    {
      path: 'profile',
      name: 'user-profile',
      component: () => import('../views/user/UserProfile.vue'),
      meta: { title: '个人资料' }
    },
    {
      path: 'account-settings',
      name: 'user-account-settings', 
      component: () => import('../views/user/UserAccountSettings.vue'),
      meta: { title: '账号设置' }
    }
  ]
}
```

### 组件层次结构
```
src/views/user/
├── UserCenter.vue              # 用户中心主页面
├── UserProfile.vue             # 个人资料页面
├── UserAccountSettings.vue     # 账号设置页面
└── components/
    ├── ProfileForm.vue         # 个人资料表单组件
    ├── AvatarUpload.vue        # 头像上传组件
    ├── PasswordChange.vue      # 密码修改组件
    ├── ContactInfo.vue         # 联系方式管理组件
    └── SecurityInfo.vue        # 安全信息展示组件
```

### 状态管理设计
```typescript
// src/stores/userProfile.ts
export const useUserProfileStore = defineStore('userProfile', () => {
  const profile = ref<UserProfile | null>(null)
  const loading = ref(false)
  
  // 获取用户资料
  const fetchProfile = async () => {
    loading.value = true
    try {
      const response = await api.user.getProfile()
      profile.value = response.data
    } finally {
      loading.value = false
    }
  }
  
  // 更新用户资料
  const updateProfile = async (data: Partial<UserProfile>) => {
    const response = await api.user.updateProfile(data)
    profile.value = { ...profile.value, ...response.data }
    return response
  }
  
  return {
    profile,
    loading,
    fetchProfile,
    updateProfile
  }
})
```

## 🔌 API接口设计

### 用户资料相关接口

#### 1. 获取用户资料
```http
GET /api/user/profile
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "user123",
    "realName": "张三",
    "email": "user@example.com",
    "phone": "13800138000",
    "avatarUrl": "/uploads/avatar/user123.jpg",
    "userType": "china_university",
    "status": 1,
    "lastLoginTime": "2024-01-15T10:30:00",
    "lastLoginIp": "192.168.1.100"
  }
}
```

#### 2. 更新用户资料
```http
PUT /api/user/profile
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "realName": "李四",
  "email": "newuser@example.com",
  "phone": "13900139000"
}

Response:
{
  "code": 200,
  "message": "资料更新成功",
  "data": {
    // 更新后的用户信息
  }
}
```

#### 3. 头像上传
```http
POST /api/user/avatar
Authorization: Bearer {token}
Content-Type: multipart/form-data

Request:
- file: 头像文件 (支持jpg, png, gif格式，最大2MB)

Response:
{
  "code": 200,
  "message": "头像上传成功",
  "data": {
    "avatarUrl": "/uploads/avatar/user123_1642234567.jpg"
  }
}
```

#### 4. 修改密码
```http
PUT /api/user/password
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "oldPassword": "oldpass123",
  "newPassword": "newpass456"
}

Response:
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

#### 5. 获取安全信息
```http
GET /api/user/security-info
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "lastLoginTime": "2024-01-15T10:30:00",
    "lastLoginIp": "192.168.1.100",
    "loginHistory": [
      {
        "loginTime": "2024-01-15T10:30:00",
        "loginIp": "192.168.1.100",
        "userAgent": "Mozilla/5.0...",
        "location": "北京市"
      }
    ]
  }
}
```

## 🛠️ 后端服务设计

### Controller层扩展
```java
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户资料管理", description = "前台用户个人资料和账号设置相关接口")
public class UserProfileController {
    
    @GetMapping("/profile")
    @Operation(summary = "获取用户资料")
    public R<UserProfileVO> getProfile() {
        // 获取当前登录用户资料
    }
    
    @PutMapping("/profile")
    @Operation(summary = "更新用户资料")
    public R<UserProfileVO> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        // 更新用户资料
    }
    
    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    public R<AvatarUploadResponse> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 头像上传处理
    }
    
    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // 密码修改处理
    }
    
    @GetMapping("/security-info")
    @Operation(summary = "获取安全信息")
    public R<SecurityInfoVO> getSecurityInfo() {
        // 获取用户安全信息
    }
}
```

### Service层设计
```java
@Service
public class UserProfileService {
    
    /**
     * 获取用户资料
     */
    public UserProfileVO getUserProfile(Long userId) {
        User user = userService.getById(userId);
        return convertToVO(user);
    }
    
    /**
     * 更新用户资料
     */
    @Transactional
    public UserProfileVO updateUserProfile(Long userId, UpdateProfileRequest request) {
        // 验证权限：只能修改自己的资料
        User user = userService.getById(userId);
        
        // 验证邮箱唯一性
        if (StringUtils.hasText(request.getEmail())) {
            validateEmailUnique(request.getEmail(), userId);
        }
        
        // 验证手机号唯一性
        if (StringUtils.hasText(request.getPhone())) {
            validatePhoneUnique(request.getPhone(), userId);
        }
        
        // 更新用户信息
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        
        userService.updateById(user);
        return convertToVO(user);
    }
    
    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userService.getById(userId);
        
        // 验证原密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateById(user);
        
        // 记录操作日志
        logSecurityOperation(userId, "PASSWORD_CHANGE", "用户修改密码");
    }
}
```

### 文件上传服务
```java
@Service
public class FileUploadService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.max-size}")
    private long maxFileSize;
    
    /**
     * 上传头像
     */
    public String uploadAvatar(MultipartFile file, Long userId) {
        // 验证文件类型
        validateImageFile(file);
        
        // 验证文件大小
        if (file.getSize() > maxFileSize) {
            throw new BusinessException("文件大小超过限制");
        }
        
        // 生成文件名
        String fileName = generateAvatarFileName(userId, file.getOriginalFilename());
        
        // 保存文件
        String filePath = saveFile(file, fileName);
        
        // 更新用户头像URL
        User user = userService.getById(userId);
        user.setAvatarUrl(filePath);
        userService.updateById(user);
        
        return filePath;
    }
}
```

## 🔒 安全设计

### 权限控制
1. **身份验证**: 所有接口都需要JWT token验证
2. **权限验证**: 用户只能访问和修改自己的数据
3. **数据验证**: 服务端验证所有输入数据

### 数据安全
1. **密码安全**: 使用BCrypt加密存储
2. **文件安全**: 限制上传文件类型和大小
3. **SQL注入防护**: 使用MyBatis Plus的参数绑定

### 操作日志
```java
@Entity
@Table(name = "user_operation_log")
public class UserOperationLog {
    private Long id;
    private Long userId;
    private String operation;
    private String description;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createTime;
}
```

## 📊 数据流设计

### 个人资料更新流程
```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant A as API
    participant S as Service
    participant D as Database
    
    U->>F: 编辑个人资料
    F->>F: 表单验证
    F->>A: PUT /api/user/profile
    A->>A: JWT验证
    A->>S: updateUserProfile()
    S->>S: 数据验证
    S->>D: 更新用户信息
    D-->>S: 更新结果
    S-->>A: 返回更新后数据
    A-->>F: 响应结果
    F->>F: 更新本地状态
    F-->>U: 显示成功提示
```

### 头像上传流程
```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant A as API
    participant S as FileService
    participant FS as 文件系统
    participant D as Database
    
    U->>F: 选择头像文件
    F->>F: 文件预览
    F->>A: POST /api/user/avatar
    A->>S: uploadAvatar()
    S->>S: 文件验证
    S->>FS: 保存文件
    FS-->>S: 文件路径
    S->>D: 更新用户头像URL
    D-->>S: 更新结果
    S-->>A: 返回头像URL
    A-->>F: 响应结果
    F->>F: 更新头像显示
    F-->>U: 显示上传成功
```

## 🎨 UI/UX设计要点

### 页面布局
1. **用户中心主页**: 侧边栏导航 + 内容区域
2. **个人资料页**: 表单布局，分组显示不同类型信息
3. **账号设置页**: 选项卡布局，分类管理不同设置

### 交互设计
1. **表单验证**: 实时验证，友好的错误提示
2. **文件上传**: 拖拽上传，进度显示，预览功能
3. **操作反馈**: 成功/失败提示，加载状态显示

### 响应式设计
1. **桌面端**: 侧边栏 + 内容区域布局
2. **移动端**: 底部导航 + 全屏内容布局
3. **适配断点**: 768px, 1024px, 1200px

## 🔧 技术实现细节

### 前端技术栈
- **Vue 3**: 组合式API
- **TypeScript**: 类型安全
- **Element Plus**: UI组件库
- **Pinia**: 状态管理
- **Vue Router**: 路由管理

### 后端技术栈
- **Spring Boot**: 应用框架
- **Spring Security**: 安全框架
- **MyBatis Plus**: ORM框架
- **JWT**: 身份验证
- **Hibernate Validator**: 数据验证

### 文件存储
- **本地存储**: 开发环境使用
- **云存储**: 生产环境可扩展至OSS/COS
- **CDN加速**: 静态资源加速访问

## 📈 性能优化

### 前端优化
1. **组件懒加载**: 路由级别的代码分割
2. **图片优化**: 头像压缩，WebP格式支持
3. **缓存策略**: 用户信息本地缓存

### 后端优化
1. **数据库索引**: 用户查询相关字段添加索引
2. **缓存机制**: Redis缓存用户信息
3. **文件处理**: 异步处理大文件上传

## 🧪 测试策略

### 单元测试
- Service层业务逻辑测试
- 工具类方法测试
- 数据验证逻辑测试

### 集成测试
- API接口测试
- 数据库操作测试
- 文件上传功能测试

### E2E测试
- 用户操作流程测试
- 权限控制测试
- 跨浏览器兼容性测试