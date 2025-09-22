# 角色权限管理系统 - 架构设计文档

## 1. 整体架构设计

### 1.1 系统架构图

```mermaid
graph TB
    subgraph "前端层 (Vue 3)"
        A[角色管理页面] --> B[权限管理页面]
        B --> C[用户管理页面]
        C --> D[权限控制组件]
        D --> E[路由守卫]
    end
    
    subgraph "网关层"
        F[CORS配置] --> G[JWT过滤器]
        G --> H[权限拦截器]
    end
    
    subgraph "控制器层 (Spring MVC)"
        I[RoleController] --> J[PermissionController]
        J --> K[UserController]
        K --> L[AuthController]
    end
    
    subgraph "服务层 (Spring Service)"
        M[RoleService] --> N[PermissionService]
        N --> O[UserService]
        O --> P[AuthService]
        P --> Q[CacheService]
    end
    
    subgraph "数据访问层 (Spring Data JPA)"
        R[RoleRepository] --> S[PermissionRepository]
        S --> T[UserRepository]
        T --> U[UserRoleRepository]
        U --> V[RolePermissionRepository]
    end
    
    subgraph "数据存储层"
        W[(MySQL数据库)] --> X[(Redis缓存)]
    end
    
    A --> F
    H --> I
    L --> M
    Q --> R
    V --> W
    Q --> X
```

### 1.2 分层设计说明

#### 1.2.1 前端层 (Presentation Layer)
- **职责**：用户界面展示和交互处理
- **技术栈**：Vue 3 + Element Plus + Pinia
- **核心组件**：角色管理、权限管理、用户管理、权限控制

#### 1.2.2 网关层 (Gateway Layer)
- **职责**：请求过滤、认证授权、跨域处理
- **技术栈**：Spring Security + JWT
- **核心组件**：CORS配置、JWT过滤器、权限拦截器

#### 1.2.3 控制器层 (Controller Layer)
- **职责**：HTTP请求处理、参数验证、响应封装
- **技术栈**：Spring MVC + Swagger
- **核心组件**：各业务模块控制器

#### 1.2.4 服务层 (Service Layer)
- **职责**：业务逻辑处理、事务管理、缓存管理
- **技术栈**：Spring Service + Redis
- **核心组件**：各业务模块服务类

#### 1.2.5 数据访问层 (Repository Layer)
- **职责**：数据持久化、查询优化
- **技术栈**：Spring Data JPA + MySQL
- **核心组件**：各实体Repository接口

#### 1.2.6 数据存储层 (Storage Layer)
- **职责**：数据存储和缓存
- **技术栈**：MySQL + Redis
- **核心组件**：关系数据库、缓存数据库

## 2. 核心组件设计

### 2.1 数据模型设计

#### 2.1.1 实体关系图

```mermaid
erDiagram
    SYS_USER {
        bigint id PK
        varchar username
        varchar password
        varchar email
        varchar phone
        tinyint user_type
        tinyint status
        datetime create_time
        datetime update_time
    }
    
    SYS_ROLE {
        bigint id PK
        varchar role_name
        varchar role_code
        varchar description
        tinyint status
        datetime create_time
        datetime update_time
    }
    
    SYS_PERMISSION {
        bigint id PK
        varchar permission_name
        varchar permission_code
        tinyint permission_type
        bigint parent_id
        varchar path
        varchar component
        varchar icon
        int sort_order
        tinyint status
        datetime create_time
        datetime update_time
    }
    
    SYS_USER_ROLE {
        bigint id PK
        bigint user_id FK
        bigint role_id FK
        datetime create_time
    }
    
    SYS_ROLE_PERMISSION {
        bigint id PK
        bigint role_id FK
        bigint permission_id FK
        datetime create_time
    }
    
    SYS_USER ||--o{ SYS_USER_ROLE : "用户角色关联"
    SYS_ROLE ||--o{ SYS_USER_ROLE : "角色用户关联"
    SYS_ROLE ||--o{ SYS_ROLE_PERMISSION : "角色权限关联"
    SYS_PERMISSION ||--o{ SYS_ROLE_PERMISSION : "权限角色关联"
    SYS_PERMISSION ||--o{ SYS_PERMISSION : "权限层级关系"
```

#### 2.1.2 实体类设计

**User实体类**
```java
@Entity
@Table(name = "sys_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Enumerated(EnumType.STRING)
    private UserType userType;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "sys_user_role",
               joinColumns = @JoinColumn(name = "user_id"),
               inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();
    
    // 其他字段和方法...
}
```

**Role实体类**
```java
@Entity
@Table(name = "sys_role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String roleName;
    
    @Column(unique = true, nullable = false)
    private String roleCode;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "sys_role_permission",
               joinColumns = @JoinColumn(name = "role_id"),
               inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions = new HashSet<>();
    
    // 其他字段和方法...
}
```

**Permission实体类**
```java
@Entity
@Table(name = "sys_permission")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String permissionName;
    
    @Column(unique = true, nullable = false)
    private String permissionCode;
    
    @Enumerated(EnumType.ORDINAL)
    private PermissionType permissionType;
    
    private Long parentId = 0L;
    
    @OneToMany(mappedBy = "parentId", fetch = FetchType.LAZY)
    private List<Permission> children = new ArrayList<>();
    
    // 其他字段和方法...
}
```

### 2.2 服务层设计

#### 2.2.1 服务接口设计

```mermaid
classDiagram
    class RoleService {
        +List~Role~ findAll()
        +Page~Role~ findByPage(Pageable pageable)
        +Role findById(Long id)
        +Role save(Role role)
        +void deleteById(Long id)
        +void assignPermissions(Long roleId, List~Long~ permissionIds)
        +List~Permission~ getRolePermissions(Long roleId)
    }
    
    class PermissionService {
        +List~Permission~ findAll()
        +List~Permission~ findByType(PermissionType type)
        +Permission findById(Long id)
        +Permission save(Permission permission)
        +void deleteById(Long id)
        +List~Permission~ buildPermissionTree()
        +List~Permission~ getUserPermissions(Long userId)
    }
    
    class UserService {
        +User findByUsername(String username)
        +User save(User user)
        +void assignRoles(Long userId, List~Long~ roleIds)
        +List~Role~ getUserRoles(Long userId)
        +List~Permission~ getUserPermissions(Long userId)
        +boolean hasPermission(Long userId, String permissionCode)
    }
    
    class CacheService {
        +void cacheUserPermissions(Long userId, List~Permission~ permissions)
        +List~Permission~ getUserPermissionsFromCache(Long userId)
        +void evictUserPermissions(Long userId)
        +void evictAllUserPermissions()
    }
    
    RoleService --> PermissionService
    UserService --> RoleService
    UserService --> PermissionService
    UserService --> CacheService
```

#### 2.2.2 权限验证流程

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant Filter as JWT过滤器
    participant Security as Spring Security
    participant Service as 权限服务
    participant Cache as Redis缓存
    participant DB as 数据库
    
    Client->>Filter: 发送请求(带JWT Token)
    Filter->>Filter: 解析JWT Token
    Filter->>Security: 设置认证信息
    Security->>Service: 检查用户权限
    Service->>Cache: 查询缓存中的权限
    
    alt 缓存命中
        Cache-->>Service: 返回权限列表
    else 缓存未命中
        Service->>DB: 查询数据库权限
        DB-->>Service: 返回权限数据
        Service->>Cache: 缓存权限信息
    end
    
    Service-->>Security: 返回权限验证结果
    Security-->>Filter: 权限验证通过/失败
    Filter-->>Client: 返回响应结果
```

### 2.3 前端组件设计

#### 2.3.1 组件架构图

```mermaid
graph TD
    A[App.vue] --> B[Layout组件]
    B --> C[Header组件]
    B --> D[Sidebar组件]
    B --> E[Main组件]
    
    E --> F[角色管理页面]
    E --> G[权限管理页面]
    E --> H[用户管理页面]
    
    F --> I[角色列表组件]
    F --> J[角色表单组件]
    F --> K[权限分配组件]
    
    G --> L[权限树组件]
    G --> M[权限表单组件]
    
    H --> N[用户列表组件]
    H --> O[用户表单组件]
    H --> P[角色分配组件]
    
    K --> Q[权限选择器]
    L --> Q
    P --> R[角色选择器]
```

#### 2.3.2 状态管理设计

```javascript
// stores/auth.js - 认证状态管理
export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    token: null,
    permissions: [],
    roles: []
  }),
  
  getters: {
    isAuthenticated: (state) => !!state.token,
    hasPermission: (state) => (permissionCode) => {
      return state.permissions.some(p => p.code === permissionCode)
    },
    hasRole: (state) => (roleCode) => {
      return state.roles.some(r => r.code === roleCode)
    }
  },
  
  actions: {
    async login(credentials) {
      // 登录逻辑
    },
    async loadUserPermissions() {
      // 加载用户权限
    },
    logout() {
      // 登出逻辑
    }
  }
})

// stores/role.js - 角色管理状态
export const useRoleStore = defineStore('role', {
  state: () => ({
    roles: [],
    currentRole: null,
    permissions: []
  }),
  
  actions: {
    async fetchRoles() {
      // 获取角色列表
    },
    async saveRole(role) {
      // 保存角色
    },
    async assignPermissions(roleId, permissionIds) {
      // 分配权限
    }
  }
})
```

## 3. 接口契约定义

### 3.1 REST API设计

#### 3.1.1 角色管理接口

```yaml
# 角色管理API
paths:
  /api/roles:
    get:
      summary: 获取角色列表
      parameters:
        - name: page
          in: query
          type: integer
        - name: size
          in: query
          type: integer
      responses:
        200:
          description: 成功
          schema:
            $ref: '#/definitions/PageResult'
    
    post:
      summary: 创建角色
      parameters:
        - name: role
          in: body
          schema:
            $ref: '#/definitions/RoleRequest'
      responses:
        201:
          description: 创建成功
  
  /api/roles/{id}:
    get:
      summary: 获取角色详情
      parameters:
        - name: id
          in: path
          type: integer
          required: true
      responses:
        200:
          description: 成功
          schema:
            $ref: '#/definitions/Role'
    
    put:
      summary: 更新角色
      parameters:
        - name: id
          in: path
          type: integer
          required: true
        - name: role
          in: body
          schema:
            $ref: '#/definitions/RoleRequest'
      responses:
        200:
          description: 更新成功
    
    delete:
      summary: 删除角色
      parameters:
        - name: id
          in: path
          type: integer
          required: true
      responses:
        204:
          description: 删除成功
  
  /api/roles/{id}/permissions:
    get:
      summary: 获取角色权限
      parameters:
        - name: id
          in: path
          type: integer
          required: true
      responses:
        200:
          description: 成功
          schema:
            type: array
            items:
              $ref: '#/definitions/Permission'
    
    put:
      summary: 分配角色权限
      parameters:
        - name: id
          in: path
          type: integer
          required: true
        - name: permissionIds
          in: body
          schema:
            type: array
            items:
              type: integer
      responses:
        200:
          description: 分配成功
```

#### 3.1.2 权限管理接口

```yaml
# 权限管理API
paths:
  /api/permissions:
    get:
      summary: 获取权限列表
      parameters:
        - name: type
          in: query
          type: string
          enum: [MENU, BUTTON, API]
      responses:
        200:
          description: 成功
          schema:
            type: array
            items:
              $ref: '#/definitions/Permission'
  
  /api/permissions/tree:
    get:
      summary: 获取权限树
      responses:
        200:
          description: 成功
          schema:
            type: array
            items:
              $ref: '#/definitions/PermissionTree'
  
  /api/permissions/user/{userId}:
    get:
      summary: 获取用户权限
      parameters:
        - name: userId
          in: path
          type: integer
          required: true
      responses:
        200:
          description: 成功
          schema:
            type: array
            items:
              $ref: '#/definitions/Permission'
```

### 3.2 数据传输对象(DTO)设计

```java
// 角色请求DTO
public class RoleRequest {
    @NotBlank(message = "角色名称不能为空")
    private String roleName;
    
    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "^[A-Z_]+$", message = "角色编码只能包含大写字母和下划线")
    private String roleCode;
    
    private String description;
    
    @Valid
    private List<Long> permissionIds;
    
    // getter/setter...
}

// 角色响应DTO
public class RoleResponse {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<PermissionResponse> permissions;
    
    // getter/setter...
}

// 权限响应DTO
public class PermissionResponse {
    private Long id;
    private String permissionName;
    private String permissionCode;
    private PermissionType permissionType;
    private Long parentId;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;
    private List<PermissionResponse> children;
    
    // getter/setter...
}
```

## 4. 数据流向图

### 4.1 用户登录权限加载流程

```mermaid
flowchart TD
    A[用户登录] --> B[验证用户名密码]
    B --> C{验证成功?}
    C -->|否| D[返回登录失败]
    C -->|是| E[查询用户角色]
    E --> F[查询角色权限]
    F --> G[生成JWT Token]
    G --> H[缓存用户权限]
    H --> I[返回登录成功]
    I --> J[前端存储Token]
    J --> K[加载用户菜单]
    K --> L[初始化权限控制]
```

### 4.2 权限验证流程

```mermaid
flowchart TD
    A[接收请求] --> B[解析JWT Token]
    B --> C{Token有效?}
    C -->|否| D[返回401未授权]
    C -->|是| E[获取用户权限]
    E --> F{缓存存在?}
    F -->|是| G[从缓存获取]
    F -->|否| H[从数据库查询]
    H --> I[更新缓存]
    I --> G
    G --> J[验证接口权限]
    J --> K{权限通过?}
    K -->|否| L[返回403禁止访问]
    K -->|是| M[执行业务逻辑]
    M --> N[返回响应结果]
```

## 5. 异常处理策略

### 5.1 异常分类和处理

```java
// 全局异常处理器
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // 权限异常处理
    @ExceptionHandler(AccessDeniedException.class)
    public R<Void> handleAccessDenied(AccessDeniedException e) {
        log.warn("访问被拒绝: {}", e.getMessage());
        return R.failed(ResultCode.FORBIDDEN, "没有访问权限");
    }
    
    // 认证异常处理
    @ExceptionHandler(AuthenticationException.class)
    public R<Void> handleAuthentication(AuthenticationException e) {
        log.warn("认证失败: {}", e.getMessage());
        return R.failed(ResultCode.UNAUTHORIZED, "认证失败");
    }
    
    // 角色不存在异常
    @ExceptionHandler(RoleNotFoundException.class)
    public R<Void> handleRoleNotFound(RoleNotFoundException e) {
        log.warn("角色不存在: {}", e.getMessage());
        return R.failed(ResultCode.NOT_FOUND, "角色不存在");
    }
    
    // 权限不存在异常
    @ExceptionHandler(PermissionNotFoundException.class)
    public R<Void> handlePermissionNotFound(PermissionNotFoundException e) {
        log.warn("权限不存在: {}", e.getMessage());
        return R.failed(ResultCode.NOT_FOUND, "权限不存在");
    }
    
    // 数据验证异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return R.failed(ResultCode.BAD_REQUEST, message);
    }
}
```

### 5.2 前端错误处理

```javascript
// axios响应拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    const { status, data } = error.response || {}
    
    switch (status) {
      case 401:
        // 未授权，跳转登录页
        ElMessage.error('登录已过期，请重新登录')
        router.push('/login')
        break
      case 403:
        // 权限不足
        ElMessage.error(data?.message || '权限不足')
        break
      case 404:
        // 资源不存在
        ElMessage.error(data?.message || '请求的资源不存在')
        break
      case 500:
        // 服务器错误
        ElMessage.error('服务器内部错误')
        break
      default:
        ElMessage.error(data?.message || '请求失败')
    }
    
    return Promise.reject(error)
  }
)
```

## 6. 性能优化策略

### 6.1 数据库优化

```sql
-- 创建必要的索引
CREATE INDEX idx_user_username ON sys_user(username);
CREATE INDEX idx_user_status ON sys_user(status);
CREATE INDEX idx_role_code ON sys_role(role_code);
CREATE INDEX idx_role_status ON sys_role(status);
CREATE INDEX idx_permission_code ON sys_permission(permission_code);
CREATE INDEX idx_permission_parent ON sys_permission(parent_id);
CREATE INDEX idx_permission_type ON sys_permission(permission_type);
CREATE INDEX idx_user_role_user ON sys_user_role(user_id);
CREATE INDEX idx_user_role_role ON sys_user_role(role_id);
CREATE INDEX idx_role_permission_role ON sys_role_permission(role_id);
CREATE INDEX idx_role_permission_permission ON sys_role_permission(permission_id);
```

### 6.2 缓存策略

```java
// 权限缓存配置
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30)) // 缓存30分钟
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJackson2JsonRedisSerializer()));
        
        return RedisCacheManager.builder(factory)
            .cacheDefaults(config)
            .build();
    }
}

// 权限服务缓存
@Service
public class PermissionServiceImpl implements PermissionService {
    
    @Cacheable(value = "user_permissions", key = "#userId")
    public List<Permission> getUserPermissions(Long userId) {
        // 查询用户权限逻辑
    }
    
    @CacheEvict(value = "user_permissions", key = "#userId")
    public void evictUserPermissions(Long userId) {
        // 清除用户权限缓存
    }
    
    @CacheEvict(value = "user_permissions", allEntries = true)
    public void evictAllUserPermissions() {
        // 清除所有用户权限缓存
    }
}
```

## 7. 安全设计

### 7.1 权限验证注解

```java
// 权限验证注解
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    String value(); // 权限编码
    String message() default "权限不足"; // 错误消息
}

// 权限验证切面
@Aspect
@Component
public class PermissionAspect {
    
    @Autowired
    private PermissionService permissionService;
    
    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, 
                                 RequirePermission requirePermission) throws Throwable {
        
        // 获取当前用户
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AuthenticationException("用户未登录");
        }
        
        // 检查权限
        String permissionCode = requirePermission.value();
        boolean hasPermission = permissionService.hasPermission(userId, permissionCode);
        
        if (!hasPermission) {
            throw new AccessDeniedException(requirePermission.message());
        }
        
        return joinPoint.proceed();
    }
}
```

### 7.2 数据权限控制

```java
// 数据权限注解
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataPermission {
    String entity(); // 实体类名
    String field() default "createBy"; // 权限字段
    DataScope scope() default DataScope.SELF; // 数据范围
}

// 数据范围枚举
public enum DataScope {
    ALL,     // 全部数据
    DEPT,    // 部门数据
    SELF     // 个人数据
}

// 数据权限切面
@Aspect
@Component
public class DataPermissionAspect {
    
    @Around("@annotation(dataPermission)")
    public Object checkDataPermission(ProceedingJoinPoint joinPoint, 
                                     DataPermission dataPermission) throws Throwable {
        
        // 获取当前用户信息
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        
        // 根据用户类型和数据范围添加查询条件
        if (dataPermission.scope() == DataScope.SELF) {
            // 添加个人数据过滤条件
            addSelfDataFilter(currentUser.getId());
        } else if (dataPermission.scope() == DataScope.DEPT) {
            // 添加部门数据过滤条件
            addDeptDataFilter(currentUser.getDeptId());
        }
        
        return joinPoint.proceed();
    }
}
```

---

**文档版本**：v1.0  
**创建时间**：2024-01-13  
**最后更新**：2024-01-13  
**状态**：设计完成  
**下一步**：开始原子化任务拆分