# 安全增强方案 - 待办事项清单

## 🔧 必须配置的环境变量

### 1. Redis配置
```bash
# 在 .env 文件中添加
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password  # 强烈建议设置密码
```

### 2. 邮件服务配置
```bash
# 在 .env 文件中添加
MAIL_HOST=smtp.qq.com              # 根据邮件服务商修改
MAIL_PORT=587
MAIL_USERNAME=your-email@qq.com    # 替换为实际邮箱
MAIL_PASSWORD=your-auth-code       # 替换为邮箱授权码（非登录密码）
```

**📋 邮箱授权码获取步骤：**
- QQ邮箱：设置 → 账户 → POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV服务 → 开启SMTP服务
- 163邮箱：设置 → POP3/SMTP/IMAP → 开启SMTP服务
- Gmail：需要开启两步验证后生成应用专用密码

### 3. 数据库配置
```bash
# 在 .env 文件中添加（如果还没有）
DB_HOST=localhost
DB_PORT=3306
DB_NAME=web02
DB_USERNAME=root
DB_PASSWORD=your_db_password
```

## 📦 需要安装的依赖

### 1. Maven依赖
在 `pom.xml` 中添加以下依赖：
```xml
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
```

### 2. Redis服务
**Windows安装：**
```bash
# 下载Redis for Windows
# https://github.com/microsoftarchive/redis/releases
# 或使用Docker
docker run -d --name redis -p 6379:6379 redis:latest
```

**启动Redis：**
```bash
# Windows
redis-server.exe

# Docker
docker start redis
```

## 🗄️ 数据库迁移

### 1. 执行SQL脚本
创建文件 `sql/security_tables.sql`，内容见 `CODE_代码实现指南.md` 第9节，然后执行：

```bash
# 方式1：使用MySQL命令行
mysql -u root -p web02 < sql/security_tables.sql

# 方式2：使用MySQL Workbench
# 打开sql/security_tables.sql文件并执行

# 方式3：使用Navicat等工具
# 导入并执行SQL脚本
```

### 2. 验证表创建
```sql
-- 检查表是否创建成功
SHOW TABLES LIKE '%captcha%';
SHOW TABLES LIKE '%email_verification%';
SHOW TABLES LIKE '%login_attempts%';
SHOW TABLES LIKE '%user_security%';
```

## 📝 需要创建的文件

### 1. 后端Java文件
按照 `CODE_代码实现指南.md` 创建以下文件：

**实体类：**
- `src/main/java/com/web02/entity/CaptchaRecord.java`
- `src/main/java/com/web02/entity/EmailVerificationCode.java`
- `src/main/java/com/web02/entity/LoginAttempt.java`

**配置类：**
- `src/main/java/com/web02/config/RedisConfig.java`
- `src/main/java/com/web02/config/CaptchaConfig.java`
- `src/main/java/com/web02/config/SecurityProperties.java`

**服务类：**
- `src/main/java/com/web02/service/CaptchaService.java`
- `src/main/java/com/web02/service/EmailVerificationService.java`
- `src/main/java/com/web02/service/LoginSecurityService.java`

**控制器：**
- `src/main/java/com/web02/controller/CaptchaController.java`
- `src/main/java/com/web02/controller/EmailVerificationController.java`
- 修改现有的 `src/main/java/com/web02/controller/AuthController.java`

**Mapper接口：**
- `src/main/java/com/web02/mapper/EmailVerificationCodeMapper.java`
- `src/main/java/com/web02/mapper/LoginAttemptMapper.java`

### 2. 前端Vue文件
**组件：**
- `src/components/Security/CaptchaComponent.vue`
- `src/components/Security/EmailVerification.vue`
- `src/components/Security/SecurityAlert.vue`

**页面：**
- 修改现有的 `src/views/Login.vue`
- 修改现有的 `src/views/Register.vue`

**API文件：**
- `src/api/security.js`
- 修改现有的 `src/api/auth.js`

### 3. 配置文件更新
更新 `src/main/resources/application.yml`，添加安全相关配置（见代码实现指南）

## 🧪 测试验证

### 1. 单元测试
创建测试文件：
- `src/test/java/com/web02/service/CaptchaServiceTest.java`
- `src/test/java/com/web02/service/EmailVerificationServiceTest.java`
- `src/test/java/com/web02/service/LoginSecurityServiceTest.java`

### 2. 功能测试清单
- [ ] 验证码生成和显示
- [ ] 验证码验证功能
- [ ] 邮箱验证码发送
- [ ] 邮箱验证码验证
- [ ] 登录频率限制
- [ ] 账户锁定机制
- [ ] 异常登录检测

### 3. 性能测试
- [ ] 验证码生成性能
- [ ] 邮件发送性能
- [ ] Redis缓存性能
- [ ] 数据库查询性能

## 🚀 部署准备

### 1. 生产环境配置
创建 `application-prod.yml`：
```yaml
spring:
  redis:
    host: ${REDIS_HOST}
    port: ${REDIS_PORT}
    password: ${REDIS_PASSWORD}
  mail:
    host: ${MAIL_HOST}
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}

security:
  captcha:
    enabled: true
  email:
    verification:
      enabled: true
  login:
    rate-limit:
      enabled: true
    account-lock:
      enabled: true
```

### 2. 日志配置
创建或更新 `src/main/resources/logback-spring.xml`（见代码实现指南）

### 3. 监控配置
- [ ] 配置应用监控
- [ ] 配置Redis监控
- [ ] 配置邮件发送监控
- [ ] 配置安全事件告警

## 🔍 需要关注的问题

### 1. 安全问题
- [ ] 确保Redis设置了密码
- [ ] 确保邮箱授权码安全存储
- [ ] 确保HTTPS在生产环境启用
- [ ] 定期更新依赖版本

### 2. 性能问题
- [ ] 监控Redis内存使用
- [ ] 监控邮件发送队列
- [ ] 定期清理过期数据
- [ ] 优化数据库查询

### 3. 用户体验问题
- [ ] 验证码清晰度
- [ ] 邮件发送速度
- [ ] 错误提示友好性
- [ ] 移动端适配

## 📞 技术支持

### 1. 常见问题解决
参考 `CODE_代码实现指南.md` 第15节

### 2. 日志查看
```bash
# 查看应用日志
tail -f logs/application.log

# 查看安全日志
tail -f logs/security.log

# 查看Redis日志
tail -f /var/log/redis/redis-server.log
```

### 3. 性能监控
```bash
# 查看Redis状态
redis-cli info

# 查看数据库连接
SHOW PROCESSLIST;

# 查看应用内存使用
jstat -gc <pid>
```

## ✅ 完成检查清单

### 环境配置
- [ ] Redis服务已安装并启动
- [ ] 邮件服务配置已完成
- [ ] 环境变量已设置
- [ ] 数据库表已创建

### 代码实现
- [ ] 后端Java代码已实现
- [ ] 前端Vue组件已创建
- [ ] API接口已实现
- [ ] 配置文件已更新

### 测试验证
- [ ] 单元测试通过
- [ ] 功能测试通过
- [ ] 性能测试通过
- [ ] 安全测试通过

### 部署上线
- [ ] 生产环境配置完成
- [ ] 监控告警配置完成
- [ ] 备份策略制定完成
- [ ] 运维文档编写完成

---

**重要提醒：**
1. 请按照优先级顺序完成待办事项
2. 每完成一项请在清单中打勾
3. 遇到问题请参考相关文档或寻求技术支持
4. 生产环境部署前请务必完成所有测试验证