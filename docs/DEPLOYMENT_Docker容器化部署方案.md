# Docker容器化部署方案

> 迁移与统一入口提示：本文件内容已并入《DEPLOYMENT_整体部署方案》，请以统一部署文档为唯一入口进行部署与运维；本文件仅保留历史参考，后续将下线。统一入口：docs/DEPLOYMENT_整体部署方案.md。

## 概述

本文档提供基于Docker和Docker Compose的容器化部署方案，实现一键部署、环境隔离和便捷的扩展管理。

## 项目结构

```
docker-deployment/
├── docker-compose.yml          # 主编排文件
├── docker-compose.prod.yml     # 生产环境配置
├── .env                        # 环境变量配置
├── nginx/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── ssl/                    # SSL证书目录
├── backend/
│   ├── Dockerfile
│   └── application-docker.yml
├── frontend/
│   ├── Dockerfile
│   └── .env.production
├── mysql/
│   ├── Dockerfile
│   ├── my.cnf
│   └── init/
│       ├── 01-init.sql
│       └── 02-data.sql
└── scripts/
    ├── deploy.sh
    ├── backup.sh
    └── monitor.sh
```

## 一、Dockerfile配置

### 1.1 后端服务 Dockerfile

```dockerfile
# backend/Dockerfile
FROM openjdk:17-jre-slim

# 设置工作目录
WORKDIR /app

# 创建应用用户
RUN groupadd -r appuser && useradd -r -g appuser appuser

# 安装必要的工具
RUN apt-get update && apt-get install -y \
    curl \
    && rm -rf /var/lib/apt/lists/*

# 复制JAR文件
COPY target/platform-*.jar app.jar

# 复制配置文件
COPY application-docker.yml /app/

# 创建日志目录
RUN mkdir -p /app/logs && chown -R appuser:appuser /app

# 切换到应用用户
USER appuser

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# 暴露端口
EXPOSE 8080

# JVM优化参数
ENV JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Djava.security.egd=file:/dev/./urandom"

# 启动命令
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.profiles.active=docker"]
```

### 1.2 前端服务 Dockerfile

```dockerfile
# frontend/Dockerfile
# 构建阶段
FROM node:20-alpine AS builder

WORKDIR /app

# 复制package文件
COPY package*.json ./

# 安装依赖
RUN npm ci --only=production

# 复制源代码
COPY . .

# 构建应用
RUN npm run build

# 生产阶段
FROM nginx:alpine

# 安装必要工具
RUN apk add --no-cache curl

# 复制构建文件
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制Nginx配置
COPY nginx.conf /etc/nginx/nginx.conf

# 创建日志目录
RUN mkdir -p /var/log/nginx

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD curl -f http://localhost || exit 1

# 暴露端口
EXPOSE 80 443

# 启动命令
CMD ["nginx", "-g", "daemon off;"]
```

### 1.3 Nginx配置

```nginx
# nginx/nginx.conf
events {
    worker_connections 1024;
}

http {
    include       /etc/nginx/mime.types;
    default_type  application/octet-stream;
    
    # 日志格式
    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';
    
    access_log /var/log/nginx/access.log main;
    error_log /var/log/nginx/error.log warn;
    
    # 基础配置
    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;
    
    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript 
               application/javascript application/xml+rss application/json;
    
    # 上游服务器
    upstream backend {
        server backend:8080 max_fails=3 fail_timeout=30s;
        keepalive 32;
    }
    
    # 前端服务
    server {
        listen 80;
        server_name localhost;
        root /usr/share/nginx/html;
        index index.html;
        
        # 静态资源缓存
        location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
            expires 1y;
            add_header Cache-Control "public, immutable";
        }
        
        # API代理
        location /api/ {
            proxy_pass http://backend/api/;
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
        
        # SPA路由支持
        location / {
            try_files $uri $uri/ /index.html;
        }
        
        # 安全头
        add_header X-Frame-Options "SAMEORIGIN" always;
        add_header X-Content-Type-Options "nosniff" always;
        add_header X-XSS-Protection "1; mode=block" always;
    }
}
```

### 1.4 MySQL配置

```dockerfile
# mysql/Dockerfile
FROM mysql:8.0

# 复制配置文件
COPY my.cnf /etc/mysql/conf.d/

# 复制初始化脚本
COPY init/ /docker-entrypoint-initdb.d/

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
```

```ini
# mysql/my.cnf
[mysqld]
# 字符集配置
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# 性能优化
innodb_buffer_pool_size = 1G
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

[mysql]
default-character-set = utf8mb4

[client]
default-character-set = utf8mb4
```

## 二、Docker Compose配置

### 2.1 主配置文件

```yaml
# docker-compose.yml
version: '3.8'

services:
  # MySQL数据库
  mysql:
    build: ./mysql
    container_name: indochina-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
      MYSQL_USER: ${MYSQL_USER}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
    volumes:
      - mysql_data:/var/lib/mysql
      - mysql_logs:/var/log/mysql
      - ./mysql/init:/docker-entrypoint-initdb.d:ro
    ports:
      - "3306:3306"
    networks:
      - indochina-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10
      interval: 30s
      start_period: 60s

  # Redis缓存
  redis:
    image: redis:7-alpine
    container_name: indochina-redis
    restart: unless-stopped
    command: redis-server --requirepass ${REDIS_PASSWORD}
    volumes:
      - redis_data:/data
    ports:
      - "6379:6379"
    networks:
      - indochina-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      timeout: 10s
      retries: 5
      interval: 30s

  # 后端服务
  backend:
    build: 
      context: ./springboot-backend
      dockerfile: ../docker-deployment/backend/Dockerfile
    container_name: indochina-backend
    restart: unless-stopped
    environment:
      SPRING_PROFILES_ACTIVE: docker
      DB_HOST: mysql
      DB_PORT: 3306
      DB_NAME: ${MYSQL_DATABASE}
      DB_USERNAME: ${MYSQL_USER}
      DB_PASSWORD: ${MYSQL_PASSWORD}
      REDIS_HOST: redis
      REDIS_PORT: 6379
      REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
    volumes:
      - backend_logs:/app/logs
      - upload_files:/app/uploads
    ports:
      - "8080:8080"
    networks:
      - indochina-network
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/api/actuator/health"]
      timeout: 10s
      retries: 5
      interval: 30s
      start_period: 60s

  # 前端服务
  frontend:
    build:
      context: ./vue-project
      dockerfile: ../docker-deployment/frontend/Dockerfile
    container_name: indochina-frontend
    restart: unless-stopped
    volumes:
      - frontend_logs:/var/log/nginx
    ports:
      - "80:80"
      - "443:443"
    networks:
      - indochina-network
    depends_on:
      backend:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost"]
      timeout: 10s
      retries: 3
      interval: 30s

volumes:
  mysql_data:
    driver: local
  mysql_logs:
    driver: local
  redis_data:
    driver: local
  backend_logs:
    driver: local
  frontend_logs:
    driver: local
  upload_files:
    driver: local

networks:
  indochina-network:
    driver: bridge
    ipam:
      config:
        - subnet: 172.20.0.0/16
```

### 2.2 生产环境配置

```yaml
# docker-compose.prod.yml
version: '3.8'

services:
  mysql:
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD_PROD}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD_PROD}
    volumes:
      - /opt/data/mysql:/var/lib/mysql
      - /opt/logs/mysql:/var/log/mysql
    deploy:
      resources:
        limits:
          memory: 2G
          cpus: '1.0'
        reservations:
          memory: 1G
          cpus: '0.5'

  redis:
    command: redis-server --requirepass ${REDIS_PASSWORD_PROD} --maxmemory 512mb --maxmemory-policy allkeys-lru
    volumes:
      - /opt/data/redis:/data
    deploy:
      resources:
        limits:
          memory: 512M
          cpus: '0.5'

  backend:
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_PASSWORD: ${MYSQL_PASSWORD_PROD}
      REDIS_PASSWORD: ${REDIS_PASSWORD_PROD}
      JWT_SECRET: ${JWT_SECRET_PROD}
      JAVA_OPTS: "-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
    volumes:
      - /opt/logs/backend:/app/logs
      - /opt/data/uploads:/app/uploads
    deploy:
      resources:
        limits:
          memory: 4G
          cpus: '2.0'
        reservations:
          memory: 2G
          cpus: '1.0'
      restart_policy:
        condition: on-failure
        delay: 5s
        max_attempts: 3

  frontend:
    volumes:
      - /opt/logs/nginx:/var/log/nginx
      - /opt/ssl:/etc/nginx/ssl:ro
    deploy:
      resources:
        limits:
          memory: 512M
          cpus: '0.5'
```

### 2.3 环境变量配置

```bash
# .env
# 数据库配置
MYSQL_ROOT_PASSWORD=root_password_123
MYSQL_DATABASE=industry_education
MYSQL_USER=indochina_user
MYSQL_PASSWORD=user_password_123

# Redis配置
REDIS_PASSWORD=redis_password_123

# JWT配置
JWT_SECRET=your-jwt-secret-key-here

# 应用配置
APP_ENV=development
API_BASE_URL=http://localhost:8080/api

# 生产环境变量 (.env.prod)
MYSQL_ROOT_PASSWORD_PROD=secure_root_password
MYSQL_PASSWORD_PROD=secure_user_password
REDIS_PASSWORD_PROD=secure_redis_password
JWT_SECRET_PROD=secure-jwt-secret-key-production
API_BASE_URL_PROD=https://api.indochina-platform.com/api
```

## 三、后端Docker配置

### 3.1 Spring Boot Docker配置

```yaml
# backend/application-docker.yml
spring:
  profiles:
    active: docker
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://${DB_HOST:mysql}:${DB_PORT:3306}/${DB_NAME:industry_education}?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:indochina_user}
    password: ${DB_PASSWORD:password}
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50
      idle-timeout: 300000
      max-lifetime: 1800000
      connection-timeout: 30000

  # Redis配置
  redis:
    host: ${REDIS_HOST:redis}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
    database: 0
    timeout: 5000
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1

  # 文件上传配置
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 100MB

# 管理端点配置
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized

# JWT配置
jwt:
  secret: ${JWT_SECRET:default-secret}
  expiration: 86400000

# 日志配置
logging:
  level:
    root: info
    com.indochina.platform: debug
  file:
    name: /app/logs/application.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
```

## 四、部署脚本

### 4.1 部署脚本

```bash
#!/bin/bash
# scripts/deploy.sh

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查Docker环境
check_docker() {
    log_info "检查Docker环境..."
    
    if ! command -v docker &> /dev/null; then
        log_error "Docker未安装，请先安装Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
    
    log_info "Docker环境检查通过"
}

# 构建镜像
build_images() {
    log_info "构建Docker镜像..."
    
    # 构建后端镜像
    log_info "构建后端镜像..."
    cd ../springboot-backend
    ./mvnw clean package -DskipTests
    cd ../docker-deployment
    
    # 构建前端镜像
    log_info "构建前端镜像..."
    cd ../vue-project
    npm install
    npm run build
    cd ../docker-deployment
    
    # 使用Docker Compose构建
    docker-compose build --no-cache
    
    log_info "镜像构建完成"
}

# 启动服务
start_services() {
    local env=${1:-dev}
    
    log_info "启动服务 (环境: $env)..."
    
    if [ "$env" = "prod" ]; then
        docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
    else
        docker-compose up -d
    fi
    
    log_info "等待服务启动..."
    sleep 30
    
    # 检查服务状态
    check_services
}

# 检查服务状态
check_services() {
    log_info "检查服务状态..."
    
    services=("mysql" "redis" "backend" "frontend")
    
    for service in "${services[@]}"; do
        if docker-compose ps | grep -q "$service.*Up"; then
            log_info "$service 服务运行正常"
        else
            log_error "$service 服务启动失败"
            docker-compose logs $service
            exit 1
        fi
    done
    
    # 健康检查
    log_info "执行健康检查..."
    
    # 检查后端API
    if curl -f http://localhost:8080/api/actuator/health &> /dev/null; then
        log_info "后端API健康检查通过"
    else
        log_warn "后端API健康检查失败，请检查日志"
    fi
    
    # 检查前端
    if curl -f http://localhost &> /dev/null; then
        log_info "前端服务健康检查通过"
    else
        log_warn "前端服务健康检查失败，请检查日志"
    fi
}

# 停止服务
stop_services() {
    log_info "停止服务..."
    docker-compose down
    log_info "服务已停止"
}

# 清理资源
cleanup() {
    log_info "清理Docker资源..."
    
    # 停止并删除容器
    docker-compose down -v
    
    # 删除未使用的镜像
    docker image prune -f
    
    # 删除未使用的卷
    docker volume prune -f
    
    log_info "清理完成"
}

# 查看日志
view_logs() {
    local service=${1:-}
    
    if [ -z "$service" ]; then
        docker-compose logs -f
    else
        docker-compose logs -f $service
    fi
}

# 备份数据
backup_data() {
    log_info "备份数据..."
    
    local backup_dir="/opt/backups/$(date +%Y%m%d_%H%M%S)"
    mkdir -p $backup_dir
    
    # 备份数据库
    docker-compose exec mysql mysqldump -u root -p$MYSQL_ROOT_PASSWORD industry_education > $backup_dir/database.sql
    
    # 备份上传文件
    docker cp indochina-backend:/app/uploads $backup_dir/
    
    # 压缩备份
    tar -czf $backup_dir.tar.gz -C $(dirname $backup_dir) $(basename $backup_dir)
    rm -rf $backup_dir
    
    log_info "备份完成: $backup_dir.tar.gz"
}

# 主函数
main() {
    case "$1" in
        "build")
            check_docker
            build_images
            ;;
        "start")
            check_docker
            start_services $2
            ;;
        "stop")
            stop_services
            ;;
        "restart")
            stop_services
            start_services $2
            ;;
        "status")
            check_services
            ;;
        "logs")
            view_logs $2
            ;;
        "cleanup")
            cleanup
            ;;
        "backup")
            backup_data
            ;;
        "deploy")
            check_docker
            build_images
            start_services $2
            ;;
        *)
            echo "使用方法: $0 {build|start|stop|restart|status|logs|cleanup|backup|deploy} [env]"
            echo "  build    - 构建Docker镜像"
            echo "  start    - 启动服务 [dev|prod]"
            echo "  stop     - 停止服务"
            echo "  restart  - 重启服务 [dev|prod]"
            echo "  status   - 检查服务状态"
            echo "  logs     - 查看日志 [service_name]"
            echo "  cleanup  - 清理Docker资源"
            echo "  backup   - 备份数据"
            echo "  deploy   - 完整部署 [dev|prod]"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"
```

### 4.2 监控脚本

```bash
#!/bin/bash
# scripts/monitor.sh

# 监控Docker容器状态
monitor_containers() {
    echo "=== Docker容器状态 ==="
    docker-compose ps
    echo ""
}

# 监控资源使用
monitor_resources() {
    echo "=== 资源使用情况 ==="
    docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.NetIO}}\t{{.BlockIO}}"
    echo ""
}

# 监控日志错误
monitor_logs() {
    echo "=== 最近错误日志 ==="
    
    # 检查后端错误
    echo "后端服务错误:"
    docker-compose logs backend | grep -i error | tail -5
    
    # 检查前端错误
    echo "前端服务错误:"
    docker-compose logs frontend | grep -i error | tail -5
    
    echo ""
}

# 健康检查
health_check() {
    echo "=== 健康检查 ==="
    
    # 检查MySQL
    if docker-compose exec mysql mysqladmin ping -h localhost --silent; then
        echo "✓ MySQL: 健康"
    else
        echo "✗ MySQL: 异常"
    fi
    
    # 检查Redis
    if docker-compose exec redis redis-cli ping | grep -q PONG; then
        echo "✓ Redis: 健康"
    else
        echo "✗ Redis: 异常"
    fi
    
    # 检查后端API
    if curl -f http://localhost:8080/api/actuator/health &> /dev/null; then
        echo "✓ 后端API: 健康"
    else
        echo "✗ 后端API: 异常"
    fi
    
    # 检查前端
    if curl -f http://localhost &> /dev/null; then
        echo "✓ 前端服务: 健康"
    else
        echo "✗ 前端服务: 异常"
    fi
    
    echo ""
}

# 主监控循环
main() {
    while true; do
        clear
        echo "中印尼平台 - Docker监控面板"
        echo "时间: $(date)"
        echo "=============================="
        
        monitor_containers
        monitor_resources
        health_check
        monitor_logs
        
        echo "按 Ctrl+C 退出监控"
        sleep 30
    done
}

# 如果直接运行脚本
if [ "$1" = "loop" ]; then
    main
else
    monitor_containers
    monitor_resources
    health_check
    monitor_logs
fi
```

## 五、使用指南

### 5.1 快速开始

```bash
# 1. 克隆项目
git clone <repository-url>
cd indochina-platform

# 2. 创建Docker部署目录
mkdir docker-deployment
cd docker-deployment

# 3. 复制配置文件
# (将上述配置文件保存到相应目录)

# 4. 配置环境变量
cp .env.example .env
# 编辑 .env 文件，设置密码等敏感信息

# 5. 一键部署
./scripts/deploy.sh deploy dev

# 6. 访问应用
# 前端: http://localhost
# 后端API: http://localhost:8080/api
# API文档: http://localhost:8080/swagger-ui.html
```

### 5.2 生产环境部署

```bash
# 1. 配置生产环境变量
cp .env.prod.example .env.prod
# 编辑生产环境配置

# 2. 部署到生产环境
./scripts/deploy.sh deploy prod

# 3. 配置SSL证书
# 将SSL证书放到 /opt/ssl/ 目录

# 4. 配置域名解析
# 确保域名指向服务器IP

# 5. 启用HTTPS
# 更新Nginx配置启用SSL
```

### 5.3 常用运维命令

```bash
# 查看服务状态
./scripts/deploy.sh status

# 查看日志
./scripts/deploy.sh logs
./scripts/deploy.sh logs backend

# 重启服务
./scripts/deploy.sh restart prod

# 备份数据
./scripts/deploy.sh backup

# 监控服务
./scripts/monitor.sh
./scripts/monitor.sh loop  # 持续监控

# 清理资源
./scripts/deploy.sh cleanup
```

## 六、扩展配置

### 6.1 负载均衡配置

```yaml
# docker-compose.scale.yml
version: '3.8'

services:
  backend:
    deploy:
      replicas: 3
    
  nginx-lb:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/lb.conf:/etc/nginx/nginx.conf
    depends_on:
      - backend
```

### 6.2 监控配置

```yaml
# docker-compose.monitoring.yml
version: '3.8'

services:
  prometheus:
    image: prom/prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml
    
  grafana:
    image: grafana/grafana
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
    volumes:
      - grafana_data:/var/lib/grafana
```

## 七、故障排除

### 7.1 常见问题

#### 容器启动失败
```bash
# 查看容器日志
docker-compose logs <service_name>

# 检查容器状态
docker-compose ps

# 重新构建镜像
docker-compose build --no-cache <service_name>
```

#### 数据库连接失败
```bash
# 检查MySQL容器
docker-compose exec mysql mysql -u root -p

# 检查网络连接
docker-compose exec backend ping mysql

# 查看数据库日志
docker-compose logs mysql
```

#### 内存不足
```bash
# 查看资源使用
docker stats

# 调整内存限制
# 编辑 docker-compose.prod.yml 中的 deploy.resources.limits

# 清理未使用资源
docker system prune -f
```

### 7.2 性能优化

```yaml
# 优化配置示例
services:
  backend:
    environment:
      JAVA_OPTS: "-Xms2g -Xmx4g -XX:+UseG1GC -XX:+UseStringDeduplication"
    deploy:
      resources:
        limits:
          memory: 4G
          cpus: '2.0'
    
  mysql:
    command: >
      --innodb-buffer-pool-size=2G
      --innodb-log-file-size=256M
      --max-connections=200
```

## 八、安全配置

### 8.1 网络安全

```yaml
# 网络隔离配置
networks:
  frontend-network:
    driver: bridge
    internal: false
  backend-network:
    driver: bridge
    internal: true
  database-network:
    driver: bridge
    internal: true

services:
  frontend:
    networks:
      - frontend-network
      - backend-network
  
  backend:
    networks:
      - backend-network
      - database-network
  
  mysql:
    networks:
      - database-network
```

### 8.2 密钥管理

```bash
# 使用Docker Secrets
docker secret create mysql_root_password mysql_root_password.txt
docker secret create jwt_secret jwt_secret.txt

# 在compose文件中引用
services:
  mysql:
    secrets:
      - mysql_root_password
    environment:
      MYSQL_ROOT_PASSWORD_FILE: /run/secrets/mysql_root_password

secrets:
  mysql_root_password:
    external: true
  jwt_secret:
    external: true
```

---

## 总结

本Docker容器化部署方案提供了：

1. **完整的容器化配置** - 包含所有服务的Dockerfile和配置
2. **自动化部署脚本** - 一键部署、监控、备份
3. **环境隔离** - 开发、测试、生产环境分离
4. **高可用配置** - 健康检查、自动重启、负载均衡
5. **安全配置** - 网络隔离、密钥管理、SSL支持
6. **监控告警** - 资源监控、日志监控、健康检查
7. **备份恢复** - 自动备份、数据恢复

通过Docker容器化部署，可以实现：
- 环境一致性
- 快速部署
- 便捷扩展
- 简化运维
- 提高可靠性

**联系信息**:  
技术支持: tech-support@indochina-platform.com  
文档版本: v1.0  
更新日期: 2025-01-27