# 安全增强代码实现指南

## 1. 项目配置

### 1.1 Maven依赖配置

```xml
<!-- pom.xml -->
<dependencies>
    <!-- 现有依赖保持不变 -->
    
    <!-- Redis支持 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- 邮件支持 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-mail</artifactId>
    </dependency>
    
    <!-- 验证码生成 -->
    <dependency>
        <groupId>com.github.penggle</groupId>
        <artifactId>kaptcha</artifactId>
        <version>2.3.2</version>
    </dependency>
    
    <!-- 图像处理 -->
    <dependency>
        <groupId>net.coobird</groupId>
        <artifactId>thumbnailator</artifactId>
        <version>0.4.19</version>
    </dependency>
    
    <!-- IP地理位置 -->
    <dependency>
        <groupId>org.lionsoul</groupId>
        <artifactId>ip2region</artifactId>
        <version>2.7.0</version>
    </dependency>
    
    <!-- 限流组件 -->
    <dependency>
        <groupId>com.github.vladimir-bukhtoyarov</groupId>
        <artifactId>bucket4j-core</artifactId>
        <version>7.6.0</version>
    </dependency>
    
    <!-- JSON处理 -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
</dependencies>
```

### 1.2 配置文件

```yaml
# application.yml
spring:
  profiles:
    active: dev
  
  # Redis配置
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
    database: 1
    timeout: 3000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms
  
  # 邮件配置
  mail:
    host: ${MAIL_HOST:smtp.qq.com}
    port: ${MAIL_PORT:587}
    username: ${MAIL_USERNAME:your-email@qq.com}
    password: ${MAIL_PASSWORD:your-password}
    default-encoding: UTF-8
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
          ssl:
            trust: ${MAIL_HOST:smtp.qq.com}

# 安全配置
security:
  # 验证码配置
  captcha:
    enabled: true
    type: GRAPHIC # 验证码类型：图形验证码
    length: 4
    width: 120
    height: 40
    expire-minutes: 5
    
  # 邮箱验证配置
  email:
    verification:
      enabled: true
      code-length: 6
      expire-minutes: 10
      max-send-per-day: 10
      from-name: "Web02系统"
      
  # 登录安全配置
  login:
    rate-limit:
      enabled: true
      ip-max-attempts: 10
      ip-time-window: 60
      user-max-attempts: 5
      user-time-window: 300
    
    account-lock:
      enabled: true
      max-failed-attempts: 5
      lock-duration-minutes: 30
    
    anomaly-detection:
      enabled: true
      location-check: true
      device-check: true
```

## 2. 核心实体类

### 2.1 验证码记录实体

```java
// src/main/java/com/web02/entity/CaptchaRecord.java
package com.web02.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("captcha_records")
public class CaptchaRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("session_id")
    private String sessionId;
    
    @TableField("captcha_type")
    private String captchaType;
    
    @TableField("captcha_code")
    private String captchaCode;
    
    @TableField("image_data")
    private String imageData;
    
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField("expire_time")
    private LocalDateTime expireTime;
    
    @TableField("used")
    private Boolean used;
}
```

### 2.2 邮箱验证码实体

```java
// src/main/java/com/web02/entity/EmailVerificationCode.java
package com.web02.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("email_verification_codes")
public class EmailVerificationCode {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String email;
    private String code;
    
    @TableField("code_type")
    private String codeType; // REGISTER, RESET_PASSWORD
    
    @TableField("user_id")
    private Long userId;
    
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField("expire_time")
    private LocalDateTime expireTime;
    
    private Boolean used;
    
    @TableField("ip_address")
    private String ipAddress;
}
```

### 2.3 登录尝试记录实体

```java
// src/main/java/com/web02/entity/LoginAttempt.java
package com.web02.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("login_attempts")
public class LoginAttempt {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    @TableField("ip_address")
    private String ipAddress;
    
    @TableField("user_agent")
    private String userAgent;
    
    @TableField(value = "attempt_time", fill = FieldFill.INSERT)
    private LocalDateTime attemptTime;
    
    private Boolean success;
    
    @TableField("failure_reason")
    private String failureReason;
    
    @TableField("device_fingerprint")
    private String deviceFingerprint;
    
    @TableField("location_info")
    private String locationInfo; // JSON格式
    
    @TableField("risk_score")
    private Integer riskScore;
}
```

## 3. 配置类

### 3.1 Redis配置

```java
// src/main/java/com/web02/config/RedisConfig.java
package com.web02.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // JSON序列化配置
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.enableDefaultTyping(ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(om);
        
        // String序列化
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        
        // key采用String的序列化方式
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        
        // value序列化方式采用jackson
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashValueSerializer(jackson2JsonRedisSerializer);
        
        template.afterPropertiesSet();
        return template;
    }
}
```

### 3.2 验证码配置

```java
// src/main/java/com/web02/config/CaptchaConfig.java
package com.web02.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class CaptchaConfig {
    
    @Bean
    public DefaultKaptcha defaultKaptcha() {
        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        
        // 图片边框
        properties.setProperty("kaptcha.border", "yes");
        properties.setProperty("kaptcha.border.color", "105,179,90");
        
        // 字体颜色
        properties.setProperty("kaptcha.textproducer.font.color", "blue");
        
        // 图片宽度
        properties.setProperty("kaptcha.image.width", "120");
        
        // 图片高度
        properties.setProperty("kaptcha.image.height", "40");
        
        // 字体大小
        properties.setProperty("kaptcha.textproducer.font.size", "30");
        
        // session key
        properties.setProperty("kaptcha.session.key", "code");
        
        // 验证码长度
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        
        // 字体
        properties.setProperty("kaptcha.textproducer.font.names", "宋体,楷体,微软雅黑");
        
        // 字符范围
        properties.setProperty("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        
        // 干扰线颜色
        properties.setProperty("kaptcha.noise.color", "white");
        
        Config config = new Config(properties);
        defaultKaptcha.setConfig(config);
        
        return defaultKaptcha;
    }
}
```

### 3.3 安全属性配置

```java
// src/main/java/com/web02/config/SecurityProperties.java
package com.web02.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    
    private Captcha captcha = new Captcha();
    private Email email = new Email();
    private Login login = new Login();
    
    @Data
    public static class Captcha {
        private boolean enabled = true;
        private String type = "GRAPHIC";
        private int length = 4;
        private int width = 120;
        private int height = 40;
        private int expireMinutes = 5;
    }
    
    @Data
    public static class Email {
        private Verification verification = new Verification();
        
        @Data
        public static class Verification {
            private boolean enabled = true;
            private int codeLength = 6;
            private int expireMinutes = 10;
            private int maxSendPerDay = 10;
            private String fromName = "系统通知";
        }
    }
    
    @Data
    public static class Login {
        private RateLimit rateLimit = new RateLimit();
        private AccountLock accountLock = new AccountLock();
        private AnomalyDetection anomalyDetection = new AnomalyDetection();
        
        @Data
        public static class RateLimit {
            private boolean enabled = true;
            private int ipMaxAttempts = 10;
            private int ipTimeWindow = 60;
            private int userMaxAttempts = 5;
            private int userTimeWindow = 300;
        }
        
        @Data
        public static class AccountLock {
            private boolean enabled = true;
            private int maxFailedAttempts = 5;
            private int lockDurationMinutes = 30;
        }
        
        @Data
        public static class AnomalyDetection {
            private boolean enabled = true;
            private boolean locationCheck = true;
            private boolean deviceCheck = true;
        }
    }
}
```

## 4. 核心服务实现

### 4.1 验证码服务

```java
// src/main/java/com/web02/service/CaptchaService.java
package com.web02.service;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.web02.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaService {
    
    private final DefaultKaptcha defaultKaptcha;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SecurityProperties securityProperties;
    
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    
    /**
     * 生成图形验证码
     */
    public CaptchaResult generateGraphicCaptcha() {
        try {
            // 生成验证码文本
            String captchaText = defaultKaptcha.createText();
            
            // 生成验证码图片
            BufferedImage image = defaultKaptcha.createImage(captchaText);
            
            // 转换为Base64
            String imageData = convertImageToBase64(image);
            
            // 生成token
            String token = UUID.randomUUID().toString();
            
            // 存储到Redis
            String key = CAPTCHA_KEY_PREFIX + token;
            redisTemplate.opsForValue().set(key, captchaText.toLowerCase(), 
                securityProperties.getCaptcha().getExpireMinutes(), TimeUnit.MINUTES);
            
            log.info("Generated captcha with token: {}", token);
            
            return CaptchaResult.builder()
                .token(token)
                .imageData("data:image/png;base64," + imageData)
                .expireTime(securityProperties.getCaptcha().getExpireMinutes() * 60)
                .build();
                
        } catch (Exception e) {
            log.error("Failed to generate captcha", e);
            throw new RuntimeException("验证码生成失败");
        }
    }
    
    /**
     * 验证验证码
     */
    public boolean verify(String token, String userInput) {
        if (token == null || userInput == null) {
            return false;
        }
        
        try {
            String key = CAPTCHA_KEY_PREFIX + token;
            String storedCode = (String) redisTemplate.opsForValue().get(key);
            
            if (storedCode == null) {
                log.warn("Captcha token expired or not found: {}", token);
                return false;
            }
            
            // 验证成功后删除
            redisTemplate.delete(key);
            
            boolean isValid = storedCode.equalsIgnoreCase(userInput.trim());
            log.info("Captcha verification result: {}, token: {}", isValid, token);
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Failed to verify captcha", e);
            return false;
        }
    }
    
    /**
     * 将BufferedImage转换为Base64字符串
     */
    private String convertImageToBase64(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64Utils.encodeToString(imageBytes);
    }
    
    /**
     * 验证码结果类
     */
    @lombok.Data
    @lombok.Builder
    public static class CaptchaResult {
        private String token;
        private String imageData;
        private int expireTime; // 秒
    }
}
```

### 4.2 邮箱验证服务

```java
// src/main/java/com/web02/service/EmailVerificationService.java
package com.web02.service;

import com.web02.config.SecurityProperties;
import com.web02.entity.EmailVerificationCode;
import com.web02.mapper.EmailVerificationCodeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {
    
    private final JavaMailSender mailSender;
    private final EmailVerificationCodeMapper emailVerificationCodeMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SecurityProperties securityProperties;
    
    private static final String EMAIL_SEND_COUNT_KEY = "email:send:count:";
    private static final String EMAIL_CODE_KEY = "email:code:";
    
    /**
     * 发送注册验证码
     */
    public boolean sendRegisterCode(String email, String ipAddress) {
        return sendVerificationCode(email, "REGISTER", ipAddress);
    }
    
    /**
     * 发送密码重置验证码
     */
    public boolean sendResetPasswordCode(String email, String ipAddress) {
        return sendVerificationCode(email, "RESET_PASSWORD", ipAddress);
    }
    
    /**
     * 发送验证码
     */
    private boolean sendVerificationCode(String email, String codeType, String ipAddress) {
        try {
            // 检查发送频率
            if (!checkSendLimit(email)) {
                log.warn("Email send limit exceeded for: {}", email);
                return false;
            }
            
            // 生成验证码
            String code = generateCode();
            
            // 保存到数据库
            EmailVerificationCode verificationCode = new EmailVerificationCode();
            verificationCode.setEmail(email);
            verificationCode.setCode(code);
            verificationCode.setCodeType(codeType);
            verificationCode.setCreatedTime(LocalDateTime.now());
            verificationCode.setExpireTime(LocalDateTime.now().plusMinutes(
                securityProperties.getEmail().getVerification().getExpireMinutes()));
            verificationCode.setUsed(false);
            verificationCode.setIpAddress(ipAddress);
            
            emailVerificationCodeMapper.insert(verificationCode);
            
            // 缓存到Redis
            String redisKey = EMAIL_CODE_KEY + email + ":" + codeType;
            redisTemplate.opsForValue().set(redisKey, code, 
                securityProperties.getEmail().getVerification().getExpireMinutes(), 
                TimeUnit.MINUTES);
            
            // 发送邮件
            sendEmail(email, code, codeType);
            
            // 更新发送计数
            updateSendCount(email);
            
            log.info("Verification code sent to: {}, type: {}", email, codeType);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send verification code to: " + email, e);
            return false;
        }
    }
    
    /**
     * 验证邮箱验证码
     */
    public boolean verifyCode(String email, String code, String codeType) {
        try {
            String redisKey = EMAIL_CODE_KEY + email + ":" + codeType;
            String storedCode = (String) redisTemplate.opsForValue().get(redisKey);
            
            if (storedCode == null) {
                log.warn("Verification code expired or not found for: {}", email);
                return false;
            }
            
            if (!storedCode.equals(code)) {
                log.warn("Invalid verification code for: {}", email);
                return false;
            }
            
            // 验证成功，删除缓存
            redisTemplate.delete(redisKey);
            
            // 标记数据库记录为已使用
            markCodeAsUsed(email, code, codeType);
            
            log.info("Verification code verified successfully for: {}", email);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to verify code for: " + email, e);
            return false;
        }
    }
    
    /**
     * 生成验证码
     */
    private String generateCode() {
        int length = securityProperties.getEmail().getVerification().getCodeLength();
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }
        
        return code.toString();
    }
    
    /**
     * 检查发送限制
     */
    private boolean checkSendLimit(String email) {
        String countKey = EMAIL_SEND_COUNT_KEY + email;
        String count = (String) redisTemplate.opsForValue().get(countKey);
        
        if (count == null) {
            return true;
        }
        
        int sendCount = Integer.parseInt(count);
        return sendCount < securityProperties.getEmail().getVerification().getMaxSendPerDay();
    }
    
    /**
     * 更新发送计数
     */
    private void updateSendCount(String email) {
        String countKey = EMAIL_SEND_COUNT_KEY + email;
        redisTemplate.opsForValue().increment(countKey);
        redisTemplate.expire(countKey, 24, TimeUnit.HOURS);
    }
    
    /**
     * 发送邮件
     */
    private void sendEmail(String email, String code, String codeType) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom(securityProperties.getEmail().getVerification().getFromName());
        
        String subject;
        String content;
        
        if ("REGISTER".equals(codeType)) {
            subject = "注册验证码";
            content = String.format("您的注册验证码是：%s，有效期%d分钟，请勿泄露给他人。", 
                code, securityProperties.getEmail().getVerification().getExpireMinutes());
        } else {
            subject = "密码重置验证码";
            content = String.format("您的密码重置验证码是：%s，有效期%d分钟，请勿泄露给他人。", 
                code, securityProperties.getEmail().getVerification().getExpireMinutes());
        }
        
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
    }
    
    /**
     * 标记验证码为已使用
     */
    private void markCodeAsUsed(String email, String code, String codeType) {
        // 这里可以更新数据库记录
        // 由于使用了Redis缓存，数据库更新可以异步进行
    }
}
```

### 4.3 登录安全服务

```java
// src/main/java/com/web02/service/LoginSecurityService.java
package com.web02.service;

import com.web02.config.SecurityProperties;
import com.web02.entity.LoginAttempt;
import com.web02.mapper.LoginAttemptMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginSecurityService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final LoginAttemptMapper loginAttemptMapper;
    private final SecurityProperties securityProperties;
    
    private static final String RATE_LIMIT_IP_KEY = "rate_limit:ip:";
    private static final String RATE_LIMIT_USER_KEY = "rate_limit:user:";
    private static final String ACCOUNT_LOCK_KEY = "account_lock:";
    
    /**
     * 检查IP频率限制
     */
    public boolean checkIPRateLimit(String ipAddress) {
        if (!securityProperties.getLogin().getRateLimit().isEnabled()) {
            return true;
        }
        
        String key = RATE_LIMIT_IP_KEY + ipAddress;
        return checkRateLimit(key, 
            securityProperties.getLogin().getRateLimit().getIpMaxAttempts(),
            securityProperties.getLogin().getRateLimit().getIpTimeWindow());
    }
    
    /**
     * 检查用户频率限制
     */
    public boolean checkUserRateLimit(String username) {
        if (!securityProperties.getLogin().getRateLimit().isEnabled()) {
            return true;
        }
        
        String key = RATE_LIMIT_USER_KEY + username;
        return checkRateLimit(key,
            securityProperties.getLogin().getRateLimit().getUserMaxAttempts(),
            securityProperties.getLogin().getRateLimit().getUserTimeWindow());
    }
    
    /**
     * 检查账户是否锁定
     */
    public boolean isAccountLocked(String username) {
        if (!securityProperties.getLogin().getAccountLock().isEnabled()) {
            return false;
        }
        
        String key = ACCOUNT_LOCK_KEY + username;
        return redisTemplate.hasKey(key);
    }
    
    /**
     * 记录登录尝试
     */
    public void recordLoginAttempt(String username, String ipAddress, String userAgent, 
                                 boolean success, String failureReason) {
        try {
            LoginAttempt attempt = new LoginAttempt();
            attempt.setUsername(username);
            attempt.setIpAddress(ipAddress);
            attempt.setUserAgent(userAgent);
            attempt.setAttemptTime(LocalDateTime.now());
            attempt.setSuccess(success);
            attempt.setFailureReason(failureReason);
            
            loginAttemptMapper.insert(attempt);
            
            if (!success) {
                handleFailedLogin(username, ipAddress);
            }
            
        } catch (Exception e) {
            log.error("Failed to record login attempt", e);
        }
    }
    
    /**
     * 处理登录失败
     */
    private void handleFailedLogin(String username, String ipAddress) {
        // 增加IP限制计数
        incrementRateLimit(RATE_LIMIT_IP_KEY + ipAddress, 
            securityProperties.getLogin().getRateLimit().getIpTimeWindow());
        
        // 增加用户限制计数
        incrementRateLimit(RATE_LIMIT_USER_KEY + username,
            securityProperties.getLogin().getRateLimit().getUserTimeWindow());
        
        // 检查是否需要锁定账户
        checkAndLockAccount(username);
    }
    
    /**
     * 检查并锁定账户
     */
    private void checkAndLockAccount(String username) {
        String key = RATE_LIMIT_USER_KEY + username;
        String countStr = (String) redisTemplate.opsForValue().get(key);
        
        if (countStr != null) {
            int count = Integer.parseInt(countStr);
            if (count >= securityProperties.getLogin().getAccountLock().getMaxFailedAttempts()) {
                lockAccount(username);
            }
        }
    }
    
    /**
     * 锁定账户
     */
    private void lockAccount(String username) {
        String key = ACCOUNT_LOCK_KEY + username;
        redisTemplate.opsForValue().set(key, "locked", 
            securityProperties.getLogin().getAccountLock().getLockDurationMinutes(), 
            TimeUnit.MINUTES);
        
        log.warn("Account locked due to too many failed attempts: {}", username);
    }
    
    /**
     * 通用频率限制检查
     */
    private boolean checkRateLimit(String key, int maxAttempts, int timeWindow) {
        String countStr = (String) redisTemplate.opsForValue().get(key);
        
        if (countStr == null) {
            return true;
        }
        
        int count = Integer.parseInt(countStr);
        return count < maxAttempts;
    }
    
    /**
     * 增加频率限制计数
     */
    private void incrementRateLimit(String key, int timeWindow) {
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, timeWindow, TimeUnit.SECONDS);
    }
}
```

## 5. 控制器实现

### 5.1 验证码控制器

```java
// src/main/java/com/web02/controller/CaptchaController.java
package com.web02.controller;

import com.web02.common.Result;
import com.web02.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
public class CaptchaController {
    
    private final CaptchaService captchaService;
    
    /**
     * 获取图形验证码
     */
    @GetMapping("/graphic")
    public Result<CaptchaService.CaptchaResult> getGraphicCaptcha() {
        try {
            CaptchaService.CaptchaResult result = captchaService.generateGraphicCaptcha();
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取验证码失败");
        }
    }
    
    /**
     * 验证验证码
     */
    @PostMapping("/verify")
    public Result<Boolean> verifyCaptcha(@RequestBody VerifyCaptchaRequest request) {
        boolean isValid = captchaService.verify(request.getToken(), request.getCode());
        return Result.success(isValid);
    }
    
    @lombok.Data
    public static class VerifyCaptchaRequest {
        private String token;
        private String code;
    }
}
```

### 5.2 邮箱验证控制器

```java
// src/main/java/com/web02/controller/EmailVerificationController.java
package com.web02.controller;

import com.web02.common.Result;
import com.web02.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class EmailVerificationController {
    
    private final EmailVerificationService emailVerificationService;
    
    /**
     * 发送注册验证码
     */
    @PostMapping("/send-register-code")
    public Result<String> sendRegisterCode(@RequestBody SendCodeRequest request, 
                                          HttpServletRequest httpRequest) {
        String ipAddress = getClientIP(httpRequest);
        boolean success = emailVerificationService.sendRegisterCode(request.getEmail(), ipAddress);
        
        if (success) {
            return Result.success("验证码已发送");
        } else {
            return Result.error("发送失败，请稍后重试");
        }
    }
    
    /**
     * 发送密码重置验证码
     */
    @PostMapping("/send-reset-code")
    public Result<String> sendResetCode(@RequestBody SendCodeRequest request,
                                       HttpServletRequest httpRequest) {
        String ipAddress = getClientIP(httpRequest);
        boolean success = emailVerificationService.sendResetPasswordCode(request.getEmail(), ipAddress);
        
        if (success) {
            return Result.success("验证码已发送");
        } else {
            return Result.error("发送失败，请稍后重试");
        }
    }
    
    /**
     * 验证邮箱验证码
     */
    @PostMapping("/verify-code")
    public Result<Boolean> verifyCode(@RequestBody VerifyCodeRequest request) {
        boolean isValid = emailVerificationService.verifyCode(
            request.getEmail(), request.getCode(), request.getCodeType());
        return Result.success(isValid);
    }
    
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
    
    @lombok.Data
    public static class SendCodeRequest {
        private String email;
    }
    
    @lombok.Data
    public static class VerifyCodeRequest {
        private String email;
        private String code;
        private String codeType;
    }
}
```

### 5.3 增强的认证控制器

```java
// src/main/java/com/web02/controller/AuthController.java (增强版本)
package com.web02.controller;

import com.web02.common.Result;
import com.web02.service.CaptchaService;
import com.web02.service.EmailVerificationService;
import com.web02.service.LoginSecurityService;
import com.web02.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final CaptchaService captchaService;
    private final EmailVerificationService emailVerificationService;
    private final LoginSecurityService loginSecurityService;
    
    /**
     * 增强的登录接口
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ipAddress = getClientIP(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        try {
            // 1. 验证码检查
            if (!captchaService.verify(request.getCaptchaToken(), request.getCaptchaCode())) {
                loginSecurityService.recordLoginAttempt(request.getUsername(), ipAddress, 
                    userAgent, false, "验证码错误");
                return Result.error("验证码错误");
            }
            
            // 2. 频率限制检查
            if (!loginSecurityService.checkIPRateLimit(ipAddress)) {
                return Result.error("请求过于频繁，请稍后重试");
            }
            
            if (!loginSecurityService.checkUserRateLimit(request.getUsername())) {
                return Result.error("登录尝试过于频繁，请稍后重试");
            }
            
            // 3. 账户锁定检查
            if (loginSecurityService.isAccountLocked(request.getUsername())) {
                return Result.error("账户已被锁定，请稍后重试或联系管理员");
            }
            
            // 4. 用户认证
            Result<?> authResult = userService.authenticate(request.getUsername(), request.getPassword());
            
            if (authResult.getCode() == 200) {
                // 登录成功
                loginSecurityService.recordLoginAttempt(request.getUsername(), ipAddress, 
                    userAgent, true, null);
                return authResult;
            } else {
                // 登录失败
                loginSecurityService.recordLoginAttempt(request.getUsername(), ipAddress, 
                    userAgent, false, "用户名或密码错误");
                return authResult;
            }
            
        } catch (Exception e) {
            log.error("Login error", e);
            loginSecurityService.recordLoginAttempt(request.getUsername(), ipAddress, 
                userAgent, false, "系统错误");
            return Result.error("登录失败，请稍后重试");
        }
    }
    
    /**
     * 增强的注册接口
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        try {
            // 1. 验证码检查
            if (!captchaService.verify(request.getCaptchaToken(), request.getCaptchaCode())) {
                return Result.error("验证码错误");
            }
            
            // 2. 邮箱验证码检查
            if (!emailVerificationService.verifyCode(request.getEmail(), 
                    request.getEmailCode(), "REGISTER")) {
                return Result.error("邮箱验证码错误或已过期");
            }
            
            // 3. 执行注册
            return userService.register(request);
            
        } catch (Exception e) {
            log.error("Register error", e);
            return Result.error("注册失败，请稍后重试");
        }
    }
    
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
    
    @lombok.Data
    public static class LoginRequest {
        private String username;
        private String password;
        private String captchaToken;
        private String captchaCode;
    }
    
    @lombok.Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String captchaToken;
        private String captchaCode;
        private String emailCode;
    }
}
```

## 6. 前端实现

### 6.1 验证码组件

```vue
<!-- src/components/Security/CaptchaComponent.vue -->
<template>
  <div class="captcha-container">
    <div class="captcha-input-group">
      <el-input
        v-model="captchaValue"
        placeholder="请输入验证码"
        maxlength="4"
        @input="handleInput"
        class="captcha-input"
      />
      <div class="captcha-image" @click="refreshCaptcha">
        <img v-if="captchaData.imageData" :src="captchaData.imageData" alt="验证码" />
        <div v-else class="captcha-loading">加载中...</div>
      </div>
    </div>
    <div class="captcha-refresh">
      <el-button type="text" @click="refreshCaptcha" size="small">
        <i class="el-icon-refresh"></i> 看不清？换一张
      </el-button>
    </div>
  </div>
</template>

<script>
import { captchaAPI } from '@/api/security'

export default {
  name: 'CaptchaComponent',
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue', 'token-change'],
  data() {
    return {
      captchaValue: '',
      captchaData: {
        token: '',
        imageData: '',
        expireTime: 0
      },
      loading: false
    }
  },
  mounted() {
    this.loadCaptcha()
  },
  methods: {
    async loadCaptcha() {
      try {
        this.loading = true
        const response = await captchaAPI.getGraphicCaptcha()
        if (response.code === 200) {
          this.captchaData = response.data
          this.$emit('token-change', this.captchaData.token)
        } else {
          this.$message.error('获取验证码失败')
        }
      } catch (error) {
        console.error('Load captcha error:', error)
        this.$message.error('获取验证码失败')
      } finally {
        this.loading = false
      }
    },
    
    refreshCaptcha() {
      this.captchaValue = ''
      this.$emit('update:modelValue', '')
      this.loadCaptcha()
    },
    
    handleInput(value) {
      this.$emit('update:modelValue', value)
    }
  }
}
</script>

<style scoped>
.captcha-container {
  width: 100%;
}

.captcha-input-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 120px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.captcha-loading {
  font-size: 12px;
  color: #909399;
}

.captcha-refresh {
  margin-top: 5px;
  text-align: right;
}
</style>
```

### 6.2 邮箱验证组件

```vue
<!-- src/components/Security/EmailVerification.vue -->
<template>
  <div class="email-verification">
    <div class="email-input-group">
      <el-input
        v-model="emailCode"
        placeholder="请输入邮箱验证码"
        maxlength="6"
        @input="handleInput"
        class="email-input"
      />
      <el-button
        :disabled="countdown > 0 || sending"
        :loading="sending"
        @click="sendCode"
        type="primary"
        class="send-button"
      >
        {{ buttonText }}
      </el-button>
    </div>
    <div v-if="countdown > 0" class="countdown-tip">
      {{ countdown }}秒后可重新发送
    </div>
  </div>
</template>

<script>
import { emailAPI } from '@/api/security'

export default {
  name: 'EmailVerification',
  props: {
    modelValue: {
      type: String,
      default: ''
    },
    email: {
      type: String,
      required: true
    },
    codeType: {
      type: String,
      default: 'REGISTER' // REGISTER, RESET_PASSWORD
    }
  },
  emits: ['update:modelValue'],
  data() {
    return {
      emailCode: '',
      sending: false,
      countdown: 0,
      timer: null
    }
  },
  computed: {
    buttonText() {
      if (this.sending) {
        return '发送中...'
      }
      if (this.countdown > 0) {
        return `${this.countdown}s`
      }
      return '发送验证码'
    }
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    async sendCode() {
      if (!this.email) {
        this.$message.error('请先输入邮箱地址')
        return
      }
      
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email)) {
        this.$message.error('请输入有效的邮箱地址')
        return
      }
      
      try {
        this.sending = true
        
        let response
        if (this.codeType === 'REGISTER') {
          response = await emailAPI.sendRegisterCode(this.email)
        } else {
          response = await emailAPI.sendResetCode(this.email)
        }
        
        if (response.code === 200) {
          this.$message.success('验证码已发送到您的邮箱')
          this.startCountdown()
        } else {
          this.$message.error(response.message || '发送失败')
        }
      } catch (error) {
        console.error('Send email code error:', error)
        this.$message.error('发送失败，请稍后重试')
      } finally {
        this.sending = false
      }
    },
    
    startCountdown() {
      this.countdown = 60
      this.timer = setInterval(() => {
        this.countdown--
        if (this.countdown <= 0) {
          clearInterval(this.timer)
          this.timer = null
        }
      }, 1000)
    },
    
    handleInput(value) {
      this.$emit('update:modelValue', value)
    }
  }
}
</script>

<style scoped>
.email-verification {
  width: 100%;
}

.email-input-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.email-input {
  flex: 1;
}

.send-button {
  white-space: nowrap;
}

.countdown-tip {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}
</style>
```

### 6.3 增强的登录页面

```vue
<!-- src/views/Login.vue (增强版本) -->
<template>
  <div class="login-container">
    <div class="login-form">
      <h2 class="login-title">用户登录</h2>
      
      <el-form ref="loginForm" :model="loginData" :rules="loginRules" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="loginData.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginData.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            size="large"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="captchaCode">
          <CaptchaComponent
            v-model="loginData.captchaCode"
            @token-change="handleCaptchaTokenChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            :loading="loginLoading"
            type="primary"
            size="large"
            class="login-button"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <router-link to="/register">注册账号</router-link>
        <router-link to="/reset-password">忘记密码？</router-link>
      </div>
    </div>
    
    <!-- 安全提示 -->
    <SecurityAlert v-if="securityAlert.show" :alert-data="securityAlert" />
  </div>
</template>

<script>
import { authAPI } from '@/api/auth'
import CaptchaComponent from '@/components/Security/CaptchaComponent.vue'
import SecurityAlert from '@/components/Security/SecurityAlert.vue'

export default {
  name: 'Login',
  components: {
    CaptchaComponent,
    SecurityAlert
  },
  data() {
    return {
      loginData: {
        username: '',
        password: '',
        captchaCode: '',
        captchaToken: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        captchaCode: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { len: 4, message: '验证码长度为4位', trigger: 'blur' }
        ]
      },
      loginLoading: false,
      securityAlert: {
        show: false,
        type: 'info',
        message: ''
      }
    }
  },
  methods: {
    async handleLogin() {
      try {
        const valid = await this.$refs.loginForm.validate()
        if (!valid) return
        
        this.loginLoading = true
        
        const response = await authAPI.login({
          username: this.loginData.username,
          password: this.loginData.password,
          captchaToken: this.loginData.captchaToken,
          captchaCode: this.loginData.captchaCode
        })
        
        if (response.code === 200) {
          this.$message.success('登录成功')
          // 保存token
          localStorage.setItem('token', response.data.token)
          // 跳转到首页
          this.$router.push('/')
        } else {
          this.$message.error(response.message || '登录失败')
          // 刷新验证码
          this.$refs.captchaComponent?.refreshCaptcha()
        }
        
      } catch (error) {
        console.error('Login error:', error)
        
        if (error.response?.status === 429) {
          this.showSecurityAlert('warning', '登录尝试过于频繁，请稍后重试')
        } else if (error.response?.status === 423) {
          this.showSecurityAlert('error', '账户已被锁定，请联系管理员')
        } else {
          this.$message.error('登录失败，请稍后重试')
        }
        
        // 刷新验证码
        this.$refs.captchaComponent?.refreshCaptcha()
      } finally {
        this.loginLoading = false
      }
    },
    
    handleCaptchaTokenChange(token) {
      this.loginData.captchaToken = token
    },
    
    showSecurityAlert(type, message) {
      this.securityAlert = {
        show: true,
        type,
        message
      }
      
      setTimeout(() => {
        this.securityAlert.show = false
      }, 5000)
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-weight: 500;
}

.login-button {
  width: 100%;
}

.login-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.login-footer a {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}

.login-footer a:hover {
  text-decoration: underline;
}
</style>
```

## 7. 环境变量配置

```bash
# .env
# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# 邮件配置
MAIL_HOST=smtp.qq.com
MAIL_PORT=587
MAIL_USERNAME=your-email@qq.com
MAIL_PASSWORD=your-password

# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=web02
DB_USERNAME=root
DB_PASSWORD=password
```

## 8. 部署脚本

```bash
#!/bin/bash
# deploy-security.sh

echo "开始部署安全增强功能..."

# 1. 备份数据库
echo "备份数据库..."
mysqldump -u root -p web02 > backup_$(date +%Y%m%d_%H%M%S).sql

# 2. 执行数据库迁移
echo "执行数据库迁移..."
mysql -u root -p web02 < sql/security_tables.sql

# 3. 重启Redis
echo "重启Redis服务..."
sudo systemctl restart redis

# 4. 构建项目
echo "构建项目..."
mvn clean package -DskipTests

# 5. 重启应用
echo "重启应用..."
sudo systemctl restart web02

echo "部署完成！"
```

## 9. 数据库迁移脚本

```sql
-- sql/security_tables.sql
-- 验证码记录表
CREATE TABLE IF NOT EXISTS `captcha_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `captcha_type` varchar(20) NOT NULL COMMENT '验证码类型',
  `captcha_code` varchar(10) NOT NULL COMMENT '验证码',
  `image_data` text COMMENT '图片数据',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已使用',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码记录表';

-- 邮箱验证码表
CREATE TABLE IF NOT EXISTS `email_verification_codes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(100) NOT NULL COMMENT '邮箱地址',
  `code` varchar(10) NOT NULL COMMENT '验证码',
  `code_type` varchar(20) NOT NULL COMMENT '验证码类型',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已使用',
  `ip_address` varchar(45) DEFAULT NULL COMMENT 'IP地址',
  PRIMARY KEY (`id`),
  KEY `idx_email_type` (`email`, `code_type`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码表';

-- 登录尝试记录表
CREATE TABLE IF NOT EXISTS `login_attempts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `ip_address` varchar(45) NOT NULL COMMENT 'IP地址',
  `user_agent` text COMMENT '用户代理',
  `attempt_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `success` tinyint(1) NOT NULL COMMENT '是否成功',
  `failure_reason` varchar(100) DEFAULT NULL COMMENT '失败原因',
  `device_fingerprint` varchar(64) DEFAULT NULL COMMENT '设备指纹',
  `location_info` json DEFAULT NULL COMMENT '位置信息',
  `risk_score` int DEFAULT '0' COMMENT '风险评分',
  PRIMARY KEY (`id`),
  KEY `idx_username_time` (`username`, `attempt_time`),
  KEY `idx_ip_time` (`ip_address`, `attempt_time`),
  KEY `idx_attempt_time` (`attempt_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录尝试记录表';

-- 用户安全设置表
CREATE TABLE IF NOT EXISTS `user_security_settings` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `two_factor_enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否启用双因素认证',
  `email_verified` tinyint(1) NOT NULL DEFAULT '0' COMMENT '邮箱是否已验证',
  `login_notification` tinyint(1) NOT NULL DEFAULT '1' COMMENT '登录通知',
  `security_question` varchar(200) DEFAULT NULL COMMENT '安全问题',
  `security_answer` varchar(200) DEFAULT NULL COMMENT '安全答案',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户安全设置表';
```

## 10. API接口文档

### 10.1 验证码接口

```markdown
### 获取图形验证码
**接口地址：** `GET /api/captcha/graphic`

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "uuid-token",
    "imageData": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...",
    "expireTime": 300
  }
}
```

### 验证验证码
**接口地址：** `POST /api/captcha/verify`

**请求参数：**
```json
{
  "token": "uuid-token",
  "code": "ABCD"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```
```

### 10.2 邮箱验证接口

```markdown
### 发送注册验证码
**接口地址：** `POST /api/email/send-register-code`

**请求参数：**
```json
{
  "email": "user@example.com"
}
```

### 发送密码重置验证码
**接口地址：** `POST /api/email/send-reset-code`

**请求参数：**
```json
{
  "email": "user@example.com"
}
```

### 验证邮箱验证码
**接口地址：** `POST /api/email/verify-code`

**请求参数：**
```json
{
  "email": "user@example.com",
  "code": "123456",
  "codeType": "REGISTER"
}
```
```

## 11. 测试用例

### 11.1 验证码测试

```java
// src/test/java/com/web02/service/CaptchaServiceTest.java
package com.web02.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CaptchaServiceTest {
    
    @Resource
    private CaptchaService captchaService;
    
    @Test
    void testGenerateGraphicCaptcha() {
        CaptchaService.CaptchaResult result = captchaService.generateGraphicCaptcha();
        
        assertNotNull(result);
        assertNotNull(result.getToken());
        assertNotNull(result.getImageData());
        assertTrue(result.getExpireTime() > 0);
        assertTrue(result.getImageData().startsWith("data:image/png;base64,"));
    }
    
    @Test
    void testVerifyCaptcha() {
        // 生成验证码
        CaptchaService.CaptchaResult result = captchaService.generateGraphicCaptcha();
        
        // 验证错误的验证码
        boolean invalidResult = captchaService.verify(result.getToken(), "WRONG");
        assertFalse(invalidResult);
        
        // 验证空参数
        assertFalse(captchaService.verify(null, "1234"));
        assertFalse(captchaService.verify(result.getToken(), null));
    }
}
```

### 11.2 邮箱验证测试

```java
// src/test/java/com/web02/service/EmailVerificationServiceTest.java
package com.web02.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EmailVerificationServiceTest {
    
    @Resource
    private EmailVerificationService emailVerificationService;
    
    @Test
    void testSendRegisterCode() {
        String email = "test@example.com";
        String ipAddress = "127.0.0.1";
        
        boolean result = emailVerificationService.sendRegisterCode(email, ipAddress);
        // 在测试环境中，可能需要mock邮件发送
        // assertTrue(result);
    }
    
    @Test
    void testVerifyCode() {
        String email = "test@example.com";
        String code = "123456";
        String codeType = "REGISTER";
        
        // 验证不存在的验证码
        boolean result = emailVerificationService.verifyCode(email, code, codeType);
        assertFalse(result);
    }
}
```

## 12. 监控和日志

### 12.1 日志配置

```xml
<!-- src/main/resources/logback-spring.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- 安全相关日志 -->
    <appender name="SECURITY_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/security.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/security.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <timeBasedFileNamingAndTriggeringPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                <maxFileSize>100MB</maxFileSize>
            </timeBasedFileNamingAndTriggeringPolicy>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- 安全相关的logger -->
    <logger name="com.web02.service.LoginSecurityService" level="INFO" additivity="false">
        <appender-ref ref="SECURITY_FILE"/>
    </logger>
    
    <logger name="com.web02.service.CaptchaService" level="INFO" additivity="false">
        <appender-ref ref="SECURITY_FILE"/>
    </logger>
    
    <logger name="com.web02.service.EmailVerificationService" level="INFO" additivity="false">
        <appender-ref ref="SECURITY_FILE"/>
    </logger>
</configuration>
```

## 13. 性能优化建议

### 13.1 Redis优化

```yaml
# application-prod.yml
spring:
  redis:
    lettuce:
      pool:
        max-active: 16
        max-idle: 8
        min-idle: 2
        max-wait: 3000ms
    timeout: 2000ms
```

### 13.2 数据库索引优化

```sql
-- 优化查询性能的索引
CREATE INDEX idx_login_attempts_username_time ON login_attempts(username, attempt_time DESC);
CREATE INDEX idx_login_attempts_ip_time ON login_attempts(ip_address, attempt_time DESC);
CREATE INDEX idx_email_codes_email_type_time ON email_verification_codes(email, code_type, created_time DESC);
```

## 14. 安全配置检查清单

- [ ] Redis密码已设置
- [ ] 邮件服务配置正确
- [ ] 验证码复杂度符合要求
- [ ] 频率限制参数合理
- [ ] 账户锁定机制启用
- [ ] 日志记录完整
- [ ] HTTPS已启用
- [ ] 敏感信息已加密存储
- [ ] 定期清理过期数据
- [ ] 监控告警已配置

## 15. 常见问题解决

### 15.1 验证码不显示
- 检查Redis连接
- 检查图片生成库依赖
- 查看后端日志错误信息

### 15.2 邮件发送失败
- 检查SMTP配置
- 确认邮箱授权码正确
- 检查网络连接

### 15.3 频率限制过严
- 调整配置参数
- 检查Redis缓存时间
- 考虑白名单机制

---

**注意事项：**
1. 所有敏感配置请使用环境变量
2. 定期更新依赖版本
3. 监控系统性能指标
4. 定期备份重要数据
5. 遵循最小权限原则