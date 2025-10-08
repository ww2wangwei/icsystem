# 中印尼国际产教融合信息平台 - 整体部署方案

> 统一入口说明：本文件已升级为“统一部署文档”，整合并统一《DEPLOYMENT_云服务器部署方案》和《DEPLOYMENT_Docker容器化部署方案》的关键内容与流程。请优先以本文件作为部署的唯一入口；如需云厂商差异化指引或容器化一键部署流程，参见本文中的“云服务器部署要点”和“Docker容器化部署要点”导航。后续将逐步下线原两份独立文档。

## 云服务器部署要点（统一导航）
- 推荐在主流云厂商（阿里云、腾讯云、华为云、AWS）使用托管型数据库（RDS）与Redis，降低运维成本与风险；统一放行端口：80/443（HTTP/HTTPS）、22（SSH）、8080（后端服务）并配置健康检查路径（如 /health 或 /actuator/health）。
- 网络与安全：创建VPC与子网，绑定安全组规则（HTTP/HTTPS/SSH），为负载均衡（如 SLB、ELB）配置监听器与后端服务器组，API层建议使用7层代理并开启WebSocket升级支持。
- 资源与规格：生产环境建议将前端（Nginx+静态资源）、后端（Spring Boot）、数据库（MySQL 8.0）、缓存（Redis）分离部署；开发/测试可采用一体化实例；按应用规模选择4核8GB及以上规格，数据库与后端适当提升至更高规格。
- 自动化：云CLI或控制台创建资源后，仍以本统一文档的“环境初始化、后端/前端部署、Nginx与SSL、监控与日志、备份策略”等章节为主流程；云脚本仅作为资源创建的补充手段。

## Docker容器化部署要点（统一导航）
- 推荐在 docker-deployment/ 目录统一使用 docker-compose.yml + docker-compose.prod.yml 管理后端、前端、MySQL、Redis 与 Nginx；通过 .env / .env.prod 管理敏感变量（JWT、数据库密码、Redis密码等）。
- 后端镜像：基于 openjdk:17-jre-slim，健康检查指向 /api/actuator/health；前端镜像：基于 node:20-alpine 构建 + nginx:alpine 运行，Nginx中开启SPA路由与静态资源缓存。
- 生产配置：使用挂载卷持久化日志与上传目录；限制资源（CPU/内存）、设置重启策略；前置反向代理中开启WebSocket升级与超时配置。
- 运维脚本：使用 scripts/deploy.sh 完成镜像构建、启动/停止、状态检查、日志查看与备份；启动后进行健康检查（后端API与前端）。

## 项目概览

### 系统架构
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   微信小程序     │    │   Vue3 前端     │    │  Spring Boot    │
│   (miniprogram) │    │  (vue-project)  │    │    后端服务      │
│                 │    │                 │    │ (springboot-    │
│  - 用户端应用    │    │  - 管理后台     │    │   backend)      │
│  - 微信生态     │    │  - Web界面      │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   MySQL 数据库   │
                    │                 │
                    │  - 业务数据     │
                    │  - 用户信息     │
                    │  - 聊天记录     │
                    └─────────────────┘
```

### 技术栈总览
- **前端管理系统**: Vue 3 + TypeScript + Element Plus + Vite
- **后端服务**: Spring Boot 3.1.5 + Java 17 + MyBatis Plus
- **微信小程序**: 原生小程序开发
- **数据库**: MySQL 8.0
- **实时通信**: WebSocket + STOMP
- **认证授权**: JWT + Spring Security

## 一、环境准备

### 1.1 服务器环境要求

#### 生产服务器配置建议
- **CPU**: 4核心以上
- **内存**: 8GB以上
- **存储**: 100GB SSD
- **操作系统**: Ubuntu 20.04 LTS / CentOS 8
- **网络**: 公网IP，支持HTTPS

#### 软件环境要求
```bash
# Java运行环境
Java 17 (OpenJDK或Oracle JDK)

# Node.js环境
Node.js 20.19.0+ (用于前端构建)

# 数据库
MySQL 8.0+

# Web服务器
Nginx 1.20+

# 进程管理
PM2 (Node.js应用)
Systemd (Java应用)

# 容器化(可选)
Docker 20.10+
Docker Compose 2.0+
```

### 1.2 域名和SSL证书

#### 域名规划
```
主域名: indochina-platform.com
├── api.indochina-platform.com     # 后端API服务
├── admin.indochina-platform.com   # 管理后台
├── www.indochina-platform.com     # 官网(可选)
└── ws.indochina-platform.com      # WebSocket服务
```

#### SSL证书配置
- 使用Let's Encrypt免费证书或购买商业证书
- 配置自动续期
- 支持HTTP/2

## 二、数据库部署

### 2.1 MySQL安装配置

#### Ubuntu/Debian系统
```bash
# 安装MySQL
sudo apt update
sudo apt install mysql-server-8.0

# 安全配置
sudo mysql_secure_installation

# 启动服务
sudo systemctl start mysql
sudo systemctl enable mysql
```

#### 配置优化 (/etc/mysql/mysql.conf.d/mysqld.cnf)
```ini
[mysqld]
# 基础配置
port = 3306
bind-address = 127.0.0.1

# 字符集配置
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# 性能优化
innodb_buffer_pool_size = 4G  # 设置为内存的70%
max_connections = 200
innodb_log_file_size = 256M
innodb_flush_log_at_trx_commit = 2

# 慢查询日志
slow_query_log = 1
slow_query_log_file = /var/log/mysql/slow.log
long_query_time = 2

# 二进制日志
log-bin = mysql-bin
binlog_format = ROW
expire_logs_days = 7
```

### 2.2 数据库初始化

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE industry_education CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建专用用户
CREATE USER 'indochina_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT ALL PRIVILEGES ON industry_education.* TO 'indochina_user'@'localhost';
FLUSH PRIVILEGES;

# 导入数据
mysql -u indochina_user -p industry_education < /path/to/sql/industry_education.sql
mysql -u indochina_user -p industry_education < /path/to/sql/customer_service_tables.sql
```

### 2.3 数据库备份策略

```bash
# 创建备份脚本 /opt/scripts/mysql_backup.sh
#!/bin/bash
BACKUP_DIR="/opt/backups/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
DB_NAME="industry_education"
DB_USER="indochina_user"
DB_PASS="your_password"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 执行备份
mysqldump -u$DB_USER -p$DB_PASS --single-transaction --routines --triggers $DB_NAME > $BACKUP_DIR/backup_$DATE.sql

# 压缩备份文件
gzip $BACKUP_DIR/backup_$DATE.sql

# 删除7天前的备份
find $BACKUP_DIR -name "backup_*.sql.gz" -mtime +7 -delete

# 设置定时任务
# crontab -e
# 0 2 * * * /opt/scripts/mysql_backup.sh
```

## 三、后端服务部署

### 3.1 Java环境配置

```bash
# 安装OpenJDK 17
sudo apt install openjdk-17-jdk

# 配置JAVA_HOME
echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$PATH:$JAVA_HOME/bin' >> ~/.bashrc
source ~/.bashrc

# 验证安装
java -version
```

### 3.2 应用配置

#### 生产环境配置文件 (application-prod.yml)
```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  profiles:
    active: prod
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/industry_education?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:indochina_user}
    password: ${DB_PASSWORD:your_password}
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50
      idle-timeout: 300000
      max-lifetime: 1800000
      connection-timeout: 30000

# JWT配置
jwt:
  secret: ${JWT_SECRET:your-production-jwt-secret-key}
  expiration: 86400000

# 日志配置
logging:
  level:
    root: warn
    com.indochina.platform: info
  file:
    name: /opt/logs/indochina-platform.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
```

### 3.3 构建和部署

```bash
# 创建部署目录
sudo mkdir -p /opt/indochina-platform
sudo mkdir -p /opt/logs
sudo chown -R $USER:$USER /opt/indochina-platform /opt/logs

# 构建应用
cd /path/to/springboot-backend
./mvnw clean package -Pprod

# 复制JAR文件
cp target/platform-0.0.1-SNAPSHOT.jar /opt/indochina-platform/app.jar

# 创建启动脚本
cat > /opt/indochina-platform/start.sh << 'EOF'
#!/bin/bash
cd /opt/indochina-platform

# 设置环境变量
export JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
export DB_USERNAME="indochina_user"
export DB_PASSWORD="your_password"
export JWT_SECRET="your-production-jwt-secret-key"

# 启动应用
java $JAVA_OPTS -jar app.jar --spring.profiles.active=prod
EOF

chmod +x /opt/indochina-platform/start.sh
```

### 3.4 系统服务配置

```bash
# 创建systemd服务文件
sudo tee /etc/systemd/system/indochina-platform.service << 'EOF'
[Unit]
Description=Indochina Platform Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=ubuntu
WorkingDirectory=/opt/indochina-platform
ExecStart=/opt/indochina-platform/start.sh
Restart=always
RestartSec=10

# 环境变量
Environment=JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
Environment=DB_USERNAME=indochina_user
Environment=DB_PASSWORD=your_password
Environment=JWT_SECRET=your-production-jwt-secret-key

# 日志配置
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

# 启用并启动服务
sudo systemctl daemon-reload
sudo systemctl enable indochina-platform
sudo systemctl start indochina-platform

# 检查状态
sudo systemctl status indochina-platform
```

## 四、前端部署

### 4.1 Node.js环境配置

```bash
# 安装Node.js 20
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt-get install -y nodejs

# 验证安装
node --version
npm --version

# 安装PM2
sudo npm install -g pm2
```

### 4.2 前端构建

```bash
# 进入前端项目目录
cd /path/to/vue-project

# 安装依赖
npm install

# 生产环境构建
npm run build

# 创建部署目录
sudo mkdir -p /var/www/indochina-admin
sudo chown -R $USER:$USER /var/www/indochina-admin

# 复制构建文件
cp -r dist/* /var/www/indochina-admin/
```

### 4.3 Nginx配置

```bash
# 安装Nginx
sudo apt install nginx

# 创建站点配置
sudo tee /etc/nginx/sites-available/indochina-platform << 'EOF'
# 管理后台配置
server {
    listen 80;
    server_name admin.indochina-platform.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name admin.indochina-platform.com;

    # SSL证书配置
    ssl_certificate /etc/letsencrypt/live/admin.indochina-platform.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/admin.indochina-platform.com/privkey.pem;
    
    # SSL安全配置
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512:ECDHE-RSA-AES256-GCM-SHA384:DHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;

    # 前端静态文件
    root /var/www/indochina-admin;
    index index.html;

    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/javascript application/xml+rss application/json;

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # SPA路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "no-referrer-when-downgrade" always;
    add_header Content-Security-Policy "default-src 'self' http: https: data: blob: 'unsafe-inline'" always;
}

# API代理配置
server {
    listen 80;
    server_name api.indochina-platform.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.indochina-platform.com;

    # SSL证书配置
    ssl_certificate /etc/letsencrypt/live/api.indochina-platform.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api.indochina-platform.com/privkey.pem;
    
    # SSL安全配置(同上)
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512:ECDHE-RSA-AES256-GCM-SHA384:DHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;

    # API代理
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超时配置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # 文件上传大小限制
    client_max_body_size 50M;
}
EOF

# 启用站点
sudo ln -s /etc/nginx/sites-available/indochina-platform /etc/nginx/sites-enabled/

# 测试配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

## 五、微信小程序部署

### 5.1 小程序配置更新

#### 更新API地址 (miniprogram/api/config.js)
```javascript
// 生产环境配置
const config = {
  // API基础地址
  baseURL: 'https://api.indochina-platform.com/api',
  
  // WebSocket地址
  wsURL: 'wss://api.indochina-platform.com/ws/consultation',
  
  // 文件上传配置
  uploadURL: 'https://api.indochina-platform.com/api/upload',
  maxFileSize: 10 * 1024 * 1024, // 10MB
  
  // 小程序配置
  appName: '中印尼产教融合平台',
  version: '1.0.0'
};

module.exports = config;
```

### 5.2 微信公众平台配置

#### 服务器域名配置
```
request合法域名:
https://api.indochina-platform.com

uploadFile合法域名:
https://api.indochina-platform.com

downloadFile合法域名:
https://api.indochina-platform.com

socket合法域名:
wss://api.indochina-platform.com
```

#### 业务域名配置(如需要)
```
https://admin.indochina-platform.com
```

### 5.3 小程序发布流程

```bash
# 1. 代码检查清单
□ API地址已更新为生产环境
□ 调试模式已关闭
□ 测试代码已清理
□ 图片资源已优化
□ 功能测试已通过

# 2. 微信开发者工具操作
# - 打开项目
# - 点击"上传"按钮
# - 填写版本信息: v1.0.0
# - 上传代码

# 3. 微信公众平台操作
# - 登录 mp.weixin.qq.com
# - 进入"版本管理"
# - 提交审核
# - 等待审核通过
# - 发布上线
```

## 六、SSL证书配置

### 6.1 Let's Encrypt证书申请

```bash
# 安装Certbot
sudo apt install certbot python3-certbot-nginx

# 申请证书
sudo certbot --nginx -d api.indochina-platform.com
sudo certbot --nginx -d admin.indochina-platform.com

# 设置自动续期
sudo crontab -e
# 添加以下行:
0 12 * * * /usr/bin/certbot renew --quiet
```

### 6.2 证书验证

```bash
# 检查证书状态
sudo certbot certificates

# 测试续期
sudo certbot renew --dry-run
```

## 七、监控和日志

### 7.1 系统监控

```bash
# 安装监控工具
sudo apt install htop iotop nethogs

# 创建监控脚本 /opt/scripts/monitor.sh
#!/bin/bash
LOG_FILE="/opt/logs/system-monitor.log"
DATE=$(date '+%Y-%m-%d %H:%M:%S')

# 系统负载
LOAD=$(uptime | awk '{print $10,$11,$12}')
echo "[$DATE] Load Average: $LOAD" >> $LOG_FILE

# 内存使用
MEM=$(free -m | awk 'NR==2{printf "%.2f%%", $3*100/$2}')
echo "[$DATE] Memory Usage: $MEM" >> $LOG_FILE

# 磁盘使用
DISK=$(df -h | awk '$NF=="/"{printf "%s", $5}')
echo "[$DATE] Disk Usage: $DISK" >> $LOG_FILE

# 服务状态检查
if systemctl is-active --quiet indochina-platform; then
    echo "[$DATE] Backend Service: Running" >> $LOG_FILE
else
    echo "[$DATE] Backend Service: Stopped" >> $LOG_FILE
    # 发送告警邮件或短信
fi

# 设置定时任务
# crontab -e
# */5 * * * * /opt/scripts/monitor.sh
```

### 7.2 日志管理

```bash
# 配置logrotate
sudo tee /etc/logrotate.d/indochina-platform << 'EOF'
/opt/logs/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 ubuntu ubuntu
    postrotate
        systemctl reload indochina-platform
    endscript
}
EOF
```

## 八、安全配置

### 8.1 防火墙配置

```bash
# 启用UFW防火墙
sudo ufw enable

# 允许SSH
sudo ufw allow ssh

# 允许HTTP/HTTPS
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# 允许MySQL(仅本地)
sudo ufw allow from 127.0.0.1 to any port 3306

# 查看状态
sudo ufw status
```

### 8.2 SSH安全配置

```bash
# 编辑SSH配置
sudo nano /etc/ssh/sshd_config

# 修改以下配置
Port 22
PermitRootLogin no
PasswordAuthentication no
PubkeyAuthentication yes
MaxAuthTries 3
ClientAliveInterval 300
ClientAliveCountMax 2

# 重启SSH服务
sudo systemctl restart ssh
```

## 九、备份策略

### 9.1 完整备份脚本

```bash
# 创建备份脚本 /opt/scripts/full_backup.sh
#!/bin/bash
BACKUP_ROOT="/opt/backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="$BACKUP_ROOT/$DATE"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 数据库备份
mysqldump -u indochina_user -p'your_password' --single-transaction industry_education > $BACKUP_DIR/database.sql

# 应用文件备份
cp -r /opt/indochina-platform $BACKUP_DIR/
cp -r /var/www/indochina-admin $BACKUP_DIR/

# 配置文件备份
cp -r /etc/nginx/sites-available $BACKUP_DIR/
cp /etc/systemd/system/indochina-platform.service $BACKUP_DIR/

# 压缩备份
tar -czf $BACKUP_ROOT/backup_$DATE.tar.gz -C $BACKUP_ROOT $DATE
rm -rf $BACKUP_DIR

# 上传到云存储(可选)
# aws s3 cp $BACKUP_ROOT/backup_$DATE.tar.gz s3://your-backup-bucket/

# 清理旧备份(保留7天)
find $BACKUP_ROOT -name "backup_*.tar.gz" -mtime +7 -delete

echo "Backup completed: backup_$DATE.tar.gz"
```

## 十、部署检查清单

### 10.1 部署前检查
```
□ 服务器环境已准备
□ 域名DNS已配置
□ SSL证书已申请
□ 数据库已安装配置
□ Java环境已安装
□ Node.js环境已安装
□ Nginx已安装配置
□ 防火墙已配置
□ 监控脚本已部署
□ 备份策略已配置
```

### 10.2 部署后验证
```
□ 后端API服务正常启动
□ 前端页面可正常访问
□ 数据库连接正常
□ WebSocket连接正常
□ SSL证书有效
□ 小程序功能正常
□ 文件上传功能正常
□ 用户认证功能正常
□ 在线咨询功能正常
□ 系统监控正常
□ 日志记录正常
□ 备份功能正常
```

## 十一、运维管理

### 11.1 常用运维命令

```bash
# 服务管理
sudo systemctl status indochina-platform    # 查看后端服务状态
sudo systemctl restart indochina-platform   # 重启后端服务
sudo systemctl restart nginx                # 重启Nginx
sudo systemctl restart mysql                # 重启MySQL

# 日志查看
sudo journalctl -u indochina-platform -f    # 查看后端服务日志
sudo tail -f /opt/logs/indochina-platform.log  # 查看应用日志
sudo tail -f /var/log/nginx/access.log      # 查看Nginx访问日志
sudo tail -f /var/log/nginx/error.log       # 查看Nginx错误日志

# 性能监控
htop                                        # 系统资源监控
iotop                                       # 磁盘IO监控
nethogs                                     # 网络流量监控

# 数据库管理
mysql -u indochina_user -p                  # 连接数据库
SHOW PROCESSLIST;                           # 查看数据库连接
SHOW STATUS LIKE 'Threads_connected';       # 查看连接数
```

### 11.2 故障排除

#### 后端服务无法启动
```bash
# 检查Java版本
java -version

# 检查端口占用
sudo netstat -tlnp | grep :8080

# 检查配置文件
cat /opt/indochina-platform/application-prod.yml

# 查看详细错误日志
sudo journalctl -u indochina-platform --no-pager
```

#### 数据库连接失败
```bash
# 检查MySQL服务状态
sudo systemctl status mysql

# 测试数据库连接
mysql -u indochina_user -p -h localhost

# 检查数据库配置
sudo cat /etc/mysql/mysql.conf.d/mysqld.cnf
```

#### 前端页面无法访问
```bash
# 检查Nginx状态
sudo systemctl status nginx

# 测试Nginx配置
sudo nginx -t

# 检查SSL证书
sudo certbot certificates

# 查看Nginx错误日志
sudo tail -f /var/log/nginx/error.log
```

## 十二、性能优化

### 12.1 数据库优化

```sql
-- 创建必要的索引
CREATE INDEX idx_chat_sessions_user_id ON chat_sessions(user_id);
CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);
CREATE INDEX idx_chat_messages_created_at ON chat_messages(created_at);

-- 定期优化表
OPTIMIZE TABLE chat_sessions;
OPTIMIZE TABLE chat_messages;

-- 分析表统计信息
ANALYZE TABLE chat_sessions;
ANALYZE TABLE chat_messages;
```

### 12.2 应用优化

```yaml
# JVM优化参数
JAVA_OPTS: >
  -Xms2g -Xmx4g
  -XX:+UseG1GC
  -XX:MaxGCPauseMillis=200
  -XX:+UnlockExperimentalVMOptions
  -XX:+UseJVMCICompiler
  -XX:+PrintGCDetails
  -XX:+PrintGCTimeStamps
  -Xloggc:/opt/logs/gc.log
```

### 12.3 Nginx优化

```nginx
# 性能优化配置
worker_processes auto;
worker_connections 1024;

# 缓存配置
proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=api_cache:10m max_size=1g inactive=60m use_temp_path=off;

# 启用缓存
location /api/public/ {
    proxy_cache api_cache;
    proxy_cache_valid 200 302 10m;
    proxy_cache_valid 404 1m;
    proxy_pass http://127.0.0.1:8080;
}
```

## 十三、扩展部署(高可用)

### 13.1 负载均衡配置

```nginx
# 上游服务器配置
upstream backend_servers {
    server 127.0.0.1:8080 weight=1 max_fails=3 fail_timeout=30s;
    server 127.0.0.1:8081 weight=1 max_fails=3 fail_timeout=30s;
    keepalive 32;
}

server {
    location / {
        proxy_pass http://backend_servers;
        proxy_next_upstream error timeout invalid_header http_500 http_502 http_503 http_504;
    }
}
```

### 13.2 数据库主从配置

```ini
# 主库配置 (master)
[mysqld]
server-id = 1
log-bin = mysql-bin
binlog-format = ROW

# 从库配置 (slave)
[mysqld]
server-id = 2
relay-log = mysql-relay-bin
read-only = 1
```

---

## 联系信息

**技术支持**: tech-support@indochina-platform.com  
**运维团队**: ops@indochina-platform.com  
**紧急联系**: +86-xxx-xxxx-xxxx  

**文档版本**: v1.0  
**更新日期**: 2025-01-27  
**维护人员**: 系统架构师

---

*本部署方案涵盖了从开发环境到生产环境的完整部署流程，包括安全配置、监控告警、备份恢复等运维要素。请根据实际环境调整相关配置参数。*