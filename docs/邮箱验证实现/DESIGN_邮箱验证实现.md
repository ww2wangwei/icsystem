# 注册邮箱验证实现 - 架构设计文档

## 整体架构图

```mermaid
graph TB
    subgraph "前端层 (Vue3 + Element Plus)"
        A[注册页面] --> B[邮箱验证组件]
        B --> C[API调用模块]
    end
    
    subgraph "网关层"
        D[Spring Security]
        E[CORS配置]
        F[请求限流]
    end
    
    subgraph "控制器层"
        G[AuthController]
        H[EmailController]
    end
    
    subgraph "服务层"
        I[EmailVerificationService]
        J[MailService]
        K[UserService]
        L[RedisService]
    end
    
    subgraph "数据层"
        M[UserMapper]
        N[EmailVerificationMapper]
    end
    
    subgraph "存储层"
        O[(MySQL)]
        P[(Redis)]
        Q[SMTP服务器]
    end
    
    C --> D
    D --> G
    D --> H
    G --> K
    H --> I
    I --> J
    I --> L
    I --> M
    I --> N
    J --> Q
    L --> P
    M --> O
    N --> O
```

## 分层设计

### 1. 前端表现层

#### 1.1 组件架构
```
src/components/
├── LoginModal.vue (现有组件扩展)
│   ├── 注册表单
│   ├── 邮箱验证集成
│   └── 表单验证逻辑
└── EmailVerification.vue (新增组件)
    ├── 邮箱输入框
    ├── 发送验证码按钮
    ├── 验证码输入框
    ├── 倒计时显示
    └── 状态管理
```

#### 1.2 状态管理
```typescript
// 邮箱验证状态
interface EmailVerificationState {
  email: string
  code: string
  sending: boolean
  verifying: boolean
  verified: boolean
  countdown: number
  error: string
  verifyToken: string
}
```

### 2. 网关层

#### 2.1 安全配置
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    // 邮箱验证接口无需认证
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
            .antMatchers("/api/email/send-register-code").permitAll()
            .antMatchers("/api/email/verify-register-code").permitAll()
            .antMatchers("/api/auth/register").permitAll();
    }
}
```

#### 2.2 请求限流配置
```java
@Component
public class RateLimitFilter {
    
    // IP级别限流
    @RateLimiter(name = "email-send-ip", fallbackMethod = "ipLimitFallback")
    public void checkIpLimit(String ipAddress) {
        // IP限流检查：1小时10次
    }
    
    // 邮箱级别限流
    @RateLimiter(name = "email-send-email", fallbackMethod = "emailLimitFallback")
    public void checkEmailLimit(String email) {
        // 邮箱限流检查：1分钟1次
    }
}
```

### 3. 控制器层

#### 3.1 邮箱验证控制器
```java
@RestController
@RequestMapping("/api/email")
@Validated
public class EmailController {
    
    @Autowired
    private EmailVerificationService emailVerificationService;
    
    /**
     * 发送注册验证码
     */
    @PostMapping("/send-register-code")
    public R<EmailSendResponse> sendRegisterCode(
            @Valid @RequestBody EmailSendRequest request,
            HttpServletRequest httpRequest) {
        
        String ipAddress = getClientIP(httpRequest);
        EmailSendResponse response = emailVerificationService
            .sendRegisterCode(request.getEmail(), ipAddress);
        
        return R.success(response);
    }
    
    /**
     * 验证注册验证码
     */
    @PostMapping("/verify-register-code")
    public R<EmailVerifyResponse> verifyRegisterCode(
            @Valid @RequestBody EmailVerifyRequest request) {
        
        EmailVerifyResponse response = emailVerificationService
            .verifyRegisterCode(request.getEmail(), request.getCode());
        
        return R.success(response);
    }
}
```

#### 3.2 认证控制器扩展
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    /**
     * 用户注册 (扩展邮箱验证)
     */
    @PostMapping("/register")
    public R<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        
        // 1. 验证邮箱验证令牌
        if (!emailVerificationService.validateEmailToken(
                request.getEmail(), request.getEmailVerifyToken())) {
            return R.failed("邮箱验证已过期，请重新验证");
        }
        
        // 2. 执行注册逻辑
        RegisterResponse response = userService.register(request);
        
        return R.success(response);
    }
}
```

### 4. 服务层

#### 4.1 邮箱验证服务
```java
@Service
@Transactional
public class EmailVerificationService {
    
    @Autowired
    private MailService mailService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private EmailVerificationMapper emailVerificationMapper;
    
    /**
     * 发送注册验证码
     */
    public EmailSendResponse sendRegisterCode(String email, String ipAddress) {
        // 1. 检查发送频率限制
        checkSendLimit(email, ipAddress);
        
        // 2. 检查邮箱是否已注册 (唯一性验证)
        checkEmailNotRegistered(email);
        
        // 3. 生成验证码
        String code = generateVerificationCode();
        
        // 4. 存储到Redis (5分钟过期)
        String redisKey = buildRedisKey(email, "REGISTER");
        redisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);
        
        // 5. 记录到数据库
        saveVerificationRecord(email, code, "REGISTER", ipAddress);
        
        // 6. 异步发送邮件
        mailService.sendVerificationCodeAsync(email, code);
        
        // 7. 更新发送计数
        updateSendCount(email, ipAddress);
        
        return EmailSendResponse.builder()
            .sent(true)
            .expireTime(300)
            .canResendTime(60)
            .build();
    }
    
    /**
     * 验证注册验证码
     */
    public EmailVerifyResponse verifyRegisterCode(String email, String code) {
        // 1. 从Redis获取验证码
        String redisKey = buildRedisKey(email, "REGISTER");
        String storedCode = (String) redisTemplate.opsForValue().get(redisKey);
        
        if (storedCode == null) {
            throw new BusinessException("验证码已过期，请重新发送");
        }
        
        if (!storedCode.equals(code)) {
            // 记录验证失败
            recordVerifyFailure(email, code);
            throw new BusinessException("验证码错误");
        }
        
        // 2. 验证成功，删除Redis中的验证码
        redisTemplate.delete(redisKey);
        
        // 3. 标记数据库记录为已使用
        markCodeAsUsed(email, code, "REGISTER");
        
        // 4. 生成邮箱验证令牌 (30分钟有效)
        String verifyToken = generateEmailVerifyToken(email);
        String tokenKey = buildTokenKey(email);
        redisTemplate.opsForValue().set(tokenKey, verifyToken, 30, TimeUnit.MINUTES);
        
        return EmailVerifyResponse.builder()
            .verified(true)
            .verifyToken(verifyToken)
            .build();
    }
}
```

#### 4.2 邮件发送服务
```java
@Service
public class MailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    /**
     * 异步发送验证码邮件
     */
    @Async("mailExecutor")
    public CompletableFuture<Boolean> sendVerificationCodeAsync(String toEmail, String code) {
        try {
            // 1. 构建邮件内容
            Context context = new Context();
            context.setVariable("verifyCode", code);
            context.setVariable("expireMinutes", 5);
            
            String htmlContent = templateEngine.process("email/register-verify", context);
            
            // 2. 创建邮件消息
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, "教育平台");
            helper.setTo(toEmail);
            helper.setSubject("【教育平台】邮箱验证码");
            helper.setText(htmlContent, true);
            
            // 3. 发送邮件
            mailSender.send(message);
            
            log.info("Verification email sent successfully to: {}", toEmail);
            return CompletableFuture.completedFuture(true);
            
        } catch (Exception e) {
            log.error("Failed to send verification email to: " + toEmail, e);
            return CompletableFuture.completedFuture(false);
        }
    }
}
```

### 5. 数据层

#### 5.1 实体设计
```java
@Data
@TableName("email_verification_codes")
public class EmailVerificationCode {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("email")
    private String email;
    
    @TableField("code")
    private String code;
    
    @TableField("code_type")
    private String codeType;
    
    @TableField("ip_address")
    private String ipAddress;
    
    @TableField("created_time")
    private LocalDateTime createdTime;
    
    @TableField("expire_time")
    private LocalDateTime expireTime;
    
    @TableField("used")
    private Boolean used;
    
    @TableField("used_time")
    private LocalDateTime usedTime;
}
```

#### 5.2 Mapper接口
```java
@Mapper
public interface EmailVerificationMapper extends BaseMapper<EmailVerificationCode> {
    
    /**
     * 查找未使用的有效验证码
     */
    @Select("SELECT * FROM email_verification_codes " +
            "WHERE email = #{email} AND code_type = #{codeType} " +
            "AND used = 0 AND expire_time > NOW() " +
            "ORDER BY created_time DESC LIMIT 1")
    EmailVerificationCode findValidCode(@Param("email") String email, 
                                       @Param("codeType") String codeType);
    
    /**
     * 标记验证码为已使用
     */
    @Update("UPDATE email_verification_codes " +
            "SET used = 1, used_time = NOW() " +
            "WHERE email = #{email} AND code = #{code} AND code_type = #{codeType}")
    int markCodeAsUsed(@Param("email") String email, 
                       @Param("code") String code, 
                       @Param("codeType") String codeType);
    
    /**
     * 统计邮箱今日发送次数
     */
    @Select("SELECT COUNT(*) FROM email_verification_codes " +
            "WHERE email = #{email} AND code_type = #{codeType} " +
            "AND created_time >= CURDATE()")
    int countTodaySendByEmail(@Param("email") String email, 
                             @Param("codeType") String codeType);
    
    /**
     * 统计IP今日发送次数
     */
    @Select("SELECT COUNT(*) FROM email_verification_codes " +
            "WHERE ip_address = #{ipAddress} " +
            "AND created_time >= CURDATE()")
    int countTodaySendByIp(@Param("ipAddress") String ipAddress);
}
```

## 核心组件设计

### 1. 验证码生成器
```java
@Component
public class VerificationCodeGenerator {
    
    private static final String DIGITS = "0123456789";
    private final SecureRandom random = new SecureRandom();
    
    /**
     * 生成6位数字验证码
     */
    public String generateCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        return code.toString();
    }
    
    /**
     * 生成邮箱验证令牌
     */
    public String generateEmailVerifyToken(String email) {
        String data = email + ":" + System.currentTimeMillis();
        return Base64.getEncoder().encodeToString(
            DigestUtils.sha256(data.getBytes()));
    }
}
```

### 2. 频率限制器
```java
@Component
public class EmailSendLimiter {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String EMAIL_LIMIT_KEY = "email:limit:";
    private static final String IP_LIMIT_KEY = "ip:limit:";
    
    /**
     * 检查邮箱发送限制
     */
    public void checkEmailLimit(String email) {
        String key = EMAIL_LIMIT_KEY + email;
        
        // 检查1分钟内是否已发送
        String minuteKey = key + ":minute:" + (System.currentTimeMillis() / 60000);
        if (redisTemplate.hasKey(minuteKey)) {
            throw new BusinessException("发送过于频繁，请稍后再试");
        }
        
        // 检查今日发送次数
        String dayKey = key + ":day:" + LocalDate.now().toString();
        Integer todayCount = (Integer) redisTemplate.opsForValue().get(dayKey);
        if (todayCount != null && todayCount >= 20) {
            throw new BusinessException("今日发送次数已达上限");
        }
    }
    
    /**
     * 更新发送计数
     */
    public void updateSendCount(String email, String ipAddress) {
        String emailKey = EMAIL_LIMIT_KEY + email;
        String ipKey = IP_LIMIT_KEY + ipAddress;
        
        // 更新分钟级限制
        String minuteKey = emailKey + ":minute:" + (System.currentTimeMillis() / 60000);
        redisTemplate.opsForValue().set(minuteKey, 1, 1, TimeUnit.MINUTES);
        
        // 更新日级计数
        String dayKey = emailKey + ":day:" + LocalDate.now().toString();
        redisTemplate.opsForValue().increment(dayKey);
        redisTemplate.expire(dayKey, 1, TimeUnit.DAYS);
        
        // 更新IP限制
        String ipHourKey = ipKey + ":hour:" + (System.currentTimeMillis() / 3600000);
        redisTemplate.opsForValue().increment(ipHourKey);
        redisTemplate.expire(ipHourKey, 1, TimeUnit.HOURS);
    }
}
```

## 接口契约定义

### 1. 请求响应模型
```java
// 发送验证码请求
@Data
public class EmailSendRequest {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
}

// 发送验证码响应
@Data
@Builder
public class EmailSendResponse {
    private Boolean sent;
    private Integer expireTime;    // 过期时间(秒)
    private Integer canResendTime; // 可重发时间(秒)
}

// 验证验证码请求
@Data
public class EmailVerifyRequest {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "验证码格式不正确")
    private String code;
}

// 验证验证码响应
@Data
@Builder
public class EmailVerifyResponse {
    private Boolean verified;
    private String verifyToken;
}

// 注册请求扩展
@Data
public class RegisterRequest {
    // ... 现有字段
    
    @NotBlank(message = "邮箱验证令牌不能为空")
    private String emailVerifyToken;
}
```

## 数据流向图

```mermaid
flowchart TD
    A[用户输入邮箱] --> B[前端验证格式]
    B --> C[调用发送验证码API]
    C --> D[后端检查频率限制]
    D --> E[生成6位验证码]
    E --> F[存储到Redis缓存]
    F --> G[记录到MySQL]
    G --> H[异步发送邮件]
    H --> I[返回发送成功]
    
    J[用户输入验证码] --> K[调用验证API]
    K --> L[从Redis获取验证码]
    L --> M{验证码是否正确?}
    M -->|是| N[删除Redis缓存]
    M -->|否| O[记录验证失败]
    N --> P[标记数据库已使用]
    P --> Q[生成邮箱验证令牌]
    Q --> R[存储令牌到Redis]
    R --> S[返回验证成功]
    
    T[用户提交注册] --> U[验证邮箱令牌]
    U --> V[创建用户账户]
    V --> W[标记邮箱已验证]
    W --> X[返回注册成功]
```

## 异常处理策略

### 1. 异常分类
```java
// 业务异常
public class EmailVerificationException extends BusinessException {
    public static final String EMAIL_ALREADY_REGISTERED = "邮箱已被注册";
    public static final String SEND_TOO_FREQUENT = "发送过于频繁";
    public static final String CODE_EXPIRED = "验证码已过期";
    public static final String CODE_INVALID = "验证码错误";
    public static final String TOKEN_INVALID = "验证令牌无效";
}

// 系统异常
public class EmailSystemException extends SystemException {
    public static final String MAIL_SEND_FAILED = "邮件发送失败";
    public static final String REDIS_UNAVAILABLE = "缓存服务不可用";
    public static final String DATABASE_ERROR = "数据库操作失败";
}
```

### 2. 全局异常处理
```java
@RestControllerAdvice
public class EmailExceptionHandler {
    
    @ExceptionHandler(EmailVerificationException.class)
    public R<Void> handleEmailVerificationException(EmailVerificationException e) {
        log.warn("Email verification error: {}", e.getMessage());
        return R.failed(e.getMessage());
    }
    
    @ExceptionHandler(EmailSystemException.class)
    public R<Void> handleEmailSystemException(EmailSystemException e) {
        log.error("Email system error: {}", e.getMessage(), e);
        return R.error("系统繁忙，请稍后重试");
    }
}
```

## 配置管理

### 1. 邮件配置
```java
@Configuration
@EnableAsync
public class MailConfig {
    
    @Bean("mailExecutor")
    public TaskExecutor mailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("mail-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
```

### 2. Redis配置
```java
@Configuration
public class RedisConfig {
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // 设置序列化器
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }
}
```

---

**文档状态**: 已完成架构设计  
**设计原则**: 高内聚、低耦合、可扩展  
**技术选型**: 基于现有技术栈，最小化改动  
**下一步**: 进入任务原子化阶段  
**创建时间**: 2025-01-09  
**更新时间**: 2025-01-09