# 云服务器部署方案

> 迁移与统一入口提示：本文件内容已并入《DEPLOYMENT_整体部署方案》，请以统一部署文档为唯一入口进行部署与运维；本文件仅保留历史参考，后续将下线。统一入口：docs/DEPLOYMENT_整体部署方案.md。

## 概述

本文档提供在主流云服务提供商（阿里云、腾讯云、华为云、AWS）上部署中印尼教育产业合作平台的完整方案，包括服务器配置、环境搭建、应用部署和运维管理。

## 一、云服务器选型

### 1.1 推荐配置

#### 生产环境配置

| 组件 | 规格 | 配置说明 |
|------|------|----------|
| **Web服务器** | 4核8GB | 运行Nginx + Vue前端 |
| **应用服务器** | 8核16GB | 运行Spring Boot后端 |
| **数据库服务器** | 4核8GB | 运行MySQL 8.0 |
| **Redis缓存** | 2核4GB | 运行Redis缓存服务 |
| **负载均衡器** | 2核4GB | Nginx负载均衡 |

#### 开发/测试环境配置

| 组件 | 规格 | 配置说明 |
|------|------|----------|
| **一体化服务器** | 4核8GB | 运行所有服务 |

### 1.2 云服务商对比

| 云服务商 | 优势 | 适用场景 | 价格区间 |
|----------|------|----------|----------|
| **阿里云** | 国内稳定、生态完善 | 国内用户为主 | ¥200-800/月 |
| **腾讯云** | 性价比高、微信生态 | 小程序应用 | ¥180-750/月 |
| **华为云** | 技术先进、安全可靠 | 企业级应用 | ¥220-850/月 |
| **AWS** | 全球覆盖、服务丰富 | 国际化应用 | $30-120/月 |

## 二、阿里云部署方案

### 2.1 ECS实例配置

```bash
# 创建ECS实例脚本
#!/bin/bash

# 阿里云CLI配置
aliyun configure set \
  --profile default \
  --mode AK \
  --region cn-hangzhou \
  --access-key-id $ALIYUN_ACCESS_KEY_ID \
  --access-key-secret $ALIYUN_ACCESS_KEY_SECRET

# 创建VPC网络
aliyun ecs CreateVpc \
  --RegionId cn-hangzhou \
  --VpcName indochina-vpc \
  --CidrBlock 172.16.0.0/16

# 创建交换机
aliyun ecs CreateVSwitch \
  --RegionId cn-hangzhou \
  --ZoneId cn-hangzhou-h \
  --VpcId vpc-xxxxxxxxx \
  --VSwitchName indochina-vswitch \
  --CidrBlock 172.16.1.0/24

# 创建安全组
aliyun ecs CreateSecurityGroup \
  --RegionId cn-hangzhou \
  --SecurityGroupName indochina-sg \
  --Description "Indochina Platform Security Group" \
  --VpcId vpc-xxxxxxxxx

# 添加安全组规则
# HTTP
aliyun ecs AuthorizeSecurityGroup \
  --RegionId cn-hangzhou \
  --SecurityGroupId sg-xxxxxxxxx \
  --IpProtocol tcp \
  --PortRange 80/80 \
  --SourceCidrIp 0.0.0.0/0

# HTTPS
aliyun ecs AuthorizeSecurityGroup \
  --RegionId cn-hangzhou \
  --SecurityGroupId sg-xxxxxxxxx \
  --IpProtocol tcp \
  --PortRange 443/443 \
  --SourceCidrIp 0.0.0.0/0

# SSH
aliyun ecs AuthorizeSecurityGroup \
  --RegionId cn-hangzhou \
  --SecurityGroupId sg-xxxxxxxxx \
  --IpProtocol tcp \
  --PortRange 22/22 \
  --SourceCidrIp 0.0.0.0/0

# 创建ECS实例
aliyun ecs RunInstances \
  --RegionId cn-hangzhou \
  --ImageId centos_8_3_x64_20G_alibase_20210521.vhd \
  --InstanceType ecs.c6.2xlarge \
  --SecurityGroupId sg-xxxxxxxxx \
  --VSwitchId vsw-xxxxxxxxx \
  --InstanceName indochina-app-server \
  --InternetMaxBandwidthOut 100 \
  --SystemDisk.Category cloud_essd \
  --SystemDisk.Size 100 \
  --DataDisk.1.Category cloud_essd \
  --DataDisk.1.Size 200 \
  --KeyPairName indochina-keypair
```

### 2.2 RDS数据库配置

```bash
# 创建RDS实例
aliyun rds CreateDBInstance \
  --RegionId cn-hangzhou \
  --ZoneId cn-hangzhou-h \
  --Engine MySQL \
  --EngineVersion 8.0 \
  --DBInstanceClass mysql.n2.medium.1 \
  --DBInstanceStorage 100 \
  --DBInstanceStorageType cloud_essd \
  --SecurityIPList 172.16.0.0/16 \
  --DBInstanceDescription "Indochina Platform Database"

# 创建数据库账号
aliyun rds CreateAccount \
  --DBInstanceId rm-xxxxxxxxx \
  --AccountName indochina_user \
  --AccountPassword 'SecurePassword123!' \
  --AccountType Normal

# 创建数据库
aliyun rds CreateDatabase \
  --DBInstanceId rm-xxxxxxxxx \
  --DBName industry_education \
  --CharacterSetName utf8mb4

# 授权账号访问数据库
aliyun rds GrantAccountPrivilege \
  --DBInstanceId rm-xxxxxxxxx \
  --AccountName indochina_user \
  --DBName industry_education \
  --AccountPrivilege ReadWrite
```

### 2.3 Redis缓存配置

```bash
# 创建Redis实例
aliyun r-kvstore CreateInstance \
  --RegionId cn-hangzhou \
  --ZoneId cn-hangzhou-h \
  --InstanceName indochina-redis \
  --InstanceClass redis.master.small.default \
  --ChargeType PostPaid \
  --Password 'RedisPassword123!' \
  --VpcId vpc-xxxxxxxxx \
  --VSwitchId vsw-xxxxxxxxx
```

### 2.4 SLB负载均衡配置

```bash
# 创建负载均衡实例
aliyun slb CreateLoadBalancer \
  --RegionId cn-hangzhou \
  --LoadBalancerName indochina-slb \
  --AddressType internet \
  --InternetChargeType paybytraffic \
  --VpcId vpc-xxxxxxxxx \
  --VSwitchId vsw-xxxxxxxxx

# 创建监听器
aliyun slb CreateLoadBalancerHTTPListener \
  --LoadBalancerId lb-xxxxxxxxx \
  --ListenerPort 80 \
  --BackendServerPort 80 \
  --Bandwidth 100 \
  --HealthCheck on \
  --HealthCheckURI /health

# 添加后端服务器
aliyun slb AddBackendServers \
  --LoadBalancerId lb-xxxxxxxxx \
  --BackendServers '[{"ServerId":"i-xxxxxxxxx","Weight":100}]'
```

## 三、腾讯云部署方案

### 3.1 CVM实例配置

```bash
#!/bin/bash
# 腾讯云部署脚本

# 安装腾讯云CLI
pip install tencentcloud-sdk-python

# 配置认证信息
export TENCENTCLOUD_SECRET_ID="your-secret-id"
export TENCENTCLOUD_SECRET_KEY="your-secret-key"
export TENCENTCLOUD_REGION="ap-guangzhou"

# 创建VPC
tccli vpc CreateVpc \
    --region ap-guangzhou \
    --VpcName "indochina-vpc" \
    --CidrBlock "172.16.0.0/16"

# 创建子网
tccli vpc CreateSubnet \
    --region ap-guangzhou \
    --VpcId "vpc-xxxxxxxxx" \
    --SubnetName "indochina-subnet" \
    --CidrBlock "172.16.1.0/24" \
    --Zone "ap-guangzhou-3"

# 创建安全组
tccli cvm CreateSecurityGroup \
    --region ap-guangzhou \
    --GroupName "indochina-sg" \
    --GroupDescription "Indochina Platform Security Group"

# 创建CVM实例
tccli cvm RunInstances \
    --region ap-guangzhou \
    --ImageId "img-pi0ii46r" \
    --InstanceType "S5.2XLARGE16" \
    --Placement '{"Zone":"ap-guangzhou-3"}' \
    --VirtualPrivateCloud '{"VpcId":"vpc-xxxxxxxxx","SubnetId":"subnet-xxxxxxxxx"}' \
    --InternetAccessible '{"InternetChargeType":"TRAFFIC_POSTPAID_BY_HOUR","InternetMaxBandwidthOut":100}' \
    --InstanceCount 1 \
    --InstanceName "indochina-app-server" \
    --LoginSettings '{"KeyIds":["skey-xxxxxxxxx"]}' \
    --SecurityGroupIds '["sg-xxxxxxxxx"]' \
    --SystemDisk '{"DiskType":"CLOUD_PREMIUM","DiskSize":100}' \
    --DataDisks '[{"DiskType":"CLOUD_PREMIUM","DiskSize":200}]'
```

### 3.2 TencentDB配置

```bash
# 创建MySQL实例
tccli cdb CreateDBInstance \
    --region ap-guangzhou \
    --Memory 4000 \
    --Volume 100 \
    --EngineVersion "8.0" \
    --UniqVpcId "vpc-xxxxxxxxx" \
    --UniqSubnetId "subnet-xxxxxxxxx" \
    --ProjectId 0 \
    --InstanceName "indochina-mysql" \
    --Password "SecurePassword123!"

# 创建Redis实例
tccli redis CreateInstances \
    --region ap-guangzhou \
    --ZoneId 100003 \
    --TypeId 2 \
    --MemSize 1024 \
    --GoodsNum 1 \
    --Period 1 \
    --Password "RedisPassword123!" \
    --VpcId "vpc-xxxxxxxxx" \
    --SubnetId "subnet-xxxxxxxxx" \
    --ProjectId 0 \
    --InstanceName "indochina-redis"
```

## 四、服务器环境配置

### 4.1 系统初始化脚本

```bash
#!/bin/bash
# server-init.sh - 服务器初始化脚本

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查系统
check_system() {
    log_info "检查系统信息..."
    
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        OS=$NAME
        VER=$VERSION_ID
        log_info "操作系统: $OS $VER"
    else
        log_error "无法确定操作系统版本"
        exit 1
    fi
}

# 更新系统
update_system() {
    log_info "更新系统包..."
    
    if command -v yum &> /dev/null; then
        yum update -y
        yum install -y wget curl vim git unzip
    elif command -v apt &> /dev/null; then
        apt update
        apt upgrade -y
        apt install -y wget curl vim git unzip
    else
        log_error "不支持的包管理器"
        exit 1
    fi
}

# 配置防火墙
setup_firewall() {
    log_info "配置防火墙..."
    
    if command -v firewall-cmd &> /dev/null; then
        # CentOS/RHEL
        systemctl enable firewalld
        systemctl start firewalld
        
        firewall-cmd --permanent --add-service=http
        firewall-cmd --permanent --add-service=https
        firewall-cmd --permanent --add-port=8080/tcp
        firewall-cmd --permanent --add-port=22/tcp
        firewall-cmd --reload
    elif command -v ufw &> /dev/null; then
        # Ubuntu/Debian
        ufw enable
        ufw allow 22
        ufw allow 80
        ufw allow 443
        ufw allow 8080
    fi
}

# 安装Docker
install_docker() {
    log_info "安装Docker..."
    
    # 卸载旧版本
    if command -v yum &> /dev/null; then
        yum remove -y docker docker-client docker-client-latest docker-common docker-latest docker-latest-logrotate docker-logrotate docker-engine
        
        # 安装依赖
        yum install -y yum-utils device-mapper-persistent-data lvm2
        
        # 添加Docker仓库
        yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
        
        # 安装Docker
        yum install -y docker-ce docker-ce-cli containerd.io
    elif command -v apt &> /dev/null; then
        apt remove -y docker docker-engine docker.io containerd runc
        
        # 安装依赖
        apt install -y apt-transport-https ca-certificates curl gnupg lsb-release
        
        # 添加Docker GPG密钥
        curl -fsSL https://download.docker.com/linux/ubuntu/gpg | gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg
        
        # 添加Docker仓库
        echo "deb [arch=amd64 signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null
        
        # 安装Docker
        apt update
        apt install -y docker-ce docker-ce-cli containerd.io
    fi
    
    # 启动Docker服务
    systemctl enable docker
    systemctl start docker
    
    # 添加当前用户到docker组
    usermod -aG docker $USER
    
    log_info "Docker安装完成"
}

# 安装Docker Compose
install_docker_compose() {
    log_info "安装Docker Compose..."
    
    # 下载Docker Compose
    curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    
    # 添加执行权限
    chmod +x /usr/local/bin/docker-compose
    
    # 创建软链接
    ln -sf /usr/local/bin/docker-compose /usr/bin/docker-compose
    
    log_info "Docker Compose安装完成"
}

# 安装Java
install_java() {
    log_info "安装Java 17..."
    
    if command -v yum &> /dev/null; then
        yum install -y java-17-openjdk java-17-openjdk-devel
    elif command -v apt &> /dev/null; then
        apt install -y openjdk-17-jdk
    fi
    
    # 设置JAVA_HOME
    echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk' >> /etc/profile
    echo 'export PATH=$JAVA_HOME/bin:$PATH' >> /etc/profile
    source /etc/profile
    
    log_info "Java安装完成"
}

# 安装Node.js
install_nodejs() {
    log_info "安装Node.js..."
    
    # 安装Node.js 20.x
    curl -fsSL https://rpm.nodesource.com/setup_20.x | bash -
    
    if command -v yum &> /dev/null; then
        yum install -y nodejs
    elif command -v apt &> /dev/null; then
        curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
        apt install -y nodejs
    fi
    
    # 安装pnpm
    npm install -g pnpm
    
    log_info "Node.js安装完成"
}

# 安装Nginx
install_nginx() {
    log_info "安装Nginx..."
    
    if command -v yum &> /dev/null; then
        yum install -y nginx
    elif command -v apt &> /dev/null; then
        apt install -y nginx
    fi
    
    # 启动Nginx
    systemctl enable nginx
    systemctl start nginx
    
    log_info "Nginx安装完成"
}

# 创建应用目录
setup_directories() {
    log_info "创建应用目录..."
    
    # 创建应用目录
    mkdir -p /opt/indochina-platform/{app,logs,data,backups,ssl}
    mkdir -p /opt/indochina-platform/app/{frontend,backend}
    mkdir -p /opt/indochina-platform/logs/{nginx,app,mysql}
    
    # 设置权限
    chown -R $USER:$USER /opt/indochina-platform
    chmod -R 755 /opt/indochina-platform
    
    log_info "目录创建完成"
}

# 配置系统优化
optimize_system() {
    log_info "优化系统配置..."
    
    # 优化内核参数
    cat >> /etc/sysctl.conf << EOF
# 网络优化
net.core.rmem_max = 16777216
net.core.wmem_max = 16777216
net.ipv4.tcp_rmem = 4096 87380 16777216
net.ipv4.tcp_wmem = 4096 65536 16777216
net.core.netdev_max_backlog = 5000
net.ipv4.tcp_congestion_control = bbr

# 文件描述符限制
fs.file-max = 1000000

# 虚拟内存优化
vm.swappiness = 10
vm.dirty_ratio = 15
vm.dirty_background_ratio = 5
EOF
    
    # 应用配置
    sysctl -p
    
    # 优化文件描述符限制
    cat >> /etc/security/limits.conf << EOF
* soft nofile 65536
* hard nofile 65536
* soft nproc 65536
* hard nproc 65536
EOF
    
    log_info "系统优化完成"
}

# 主函数
main() {
    log_info "开始初始化服务器..."
    
    check_system
    update_system
    setup_firewall
    install_docker
    install_docker_compose
    install_java
    install_nodejs
    install_nginx
    setup_directories
    optimize_system
    
    log_info "服务器初始化完成！"
    log_info "请重新登录以使用户组更改生效"
}

# 执行主函数
main "$@"
```

### 4.2 应用部署脚本

```bash
#!/bin/bash
# deploy-app.sh - 应用部署脚本

set -e

# 配置变量
APP_DIR="/opt/indochina-platform/app"
BACKUP_DIR="/opt/indochina-platform/backups"
LOG_DIR="/opt/indochina-platform/logs"
GIT_REPO="https://github.com/your-org/indochina-platform.git"
BRANCH="main"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 备份当前版本
backup_current() {
    if [ -d "$APP_DIR/current" ]; then
        log_info "备份当前版本..."
        
        local backup_name="backup_$(date +%Y%m%d_%H%M%S)"
        cp -r $APP_DIR/current $BACKUP_DIR/$backup_name
        
        log_info "备份完成: $BACKUP_DIR/$backup_name"
    fi
}

# 下载代码
download_code() {
    log_info "下载最新代码..."
    
    local temp_dir="$APP_DIR/temp_$(date +%Y%m%d_%H%M%S)"
    
    # 克隆代码
    git clone -b $BRANCH $GIT_REPO $temp_dir
    
    # 移动到当前目录
    if [ -d "$APP_DIR/current" ]; then
        rm -rf $APP_DIR/current
    fi
    
    mv $temp_dir $APP_DIR/current
    
    log_info "代码下载完成"
}

# 构建后端
build_backend() {
    log_info "构建后端应用..."
    
    cd $APP_DIR/current/springboot-backend
    
    # 构建JAR包
    ./mvnw clean package -DskipTests
    
    # 复制JAR包
    cp target/*.jar $APP_DIR/backend/app.jar
    
    log_info "后端构建完成"
}

# 构建前端
build_frontend() {
    log_info "构建前端应用..."
    
    cd $APP_DIR/current/vue-project
    
    # 安装依赖
    npm install
    
    # 构建生产版本
    npm run build
    
    # 复制构建文件
    rm -rf $APP_DIR/frontend/*
    cp -r dist/* $APP_DIR/frontend/
    
    log_info "前端构建完成"
}

# 配置Nginx
setup_nginx() {
    log_info "配置Nginx..."
    
    cat > /etc/nginx/sites-available/indochina-platform << 'EOF'
server {
    listen 80;
    server_name _;
    root /opt/indochina-platform/app/frontend;
    index index.html;
    
    # 日志配置
    access_log /opt/indochina-platform/logs/nginx/access.log;
    error_log /opt/indochina-platform/logs/nginx/error.log;
    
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
    
    # API代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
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
EOF
    
    # 启用站点
    ln -sf /etc/nginx/sites-available/indochina-platform /etc/nginx/sites-enabled/
    
    # 测试配置
    nginx -t
    
    # 重载Nginx
    systemctl reload nginx
    
    log_info "Nginx配置完成"
}

# 配置系统服务
setup_systemd() {
    log_info "配置系统服务..."
    
    # 创建后端服务
    cat > /etc/systemd/system/indochina-backend.service << EOF
[Unit]
Description=Indochina Platform Backend
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/indochina-platform/app/backend
ExecStart=/usr/bin/java -Xms2g -Xmx4g -jar app.jar --spring.profiles.active=prod
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

# 环境变量
Environment=JAVA_HOME=/usr/lib/jvm/java-17-openjdk
Environment=LOG_DIR=/opt/indochina-platform/logs/app

[Install]
WantedBy=multi-user.target
EOF
    
    # 重载systemd
    systemctl daemon-reload
    
    # 启用服务
    systemctl enable indochina-backend
    
    log_info "系统服务配置完成"
}

# 启动服务
start_services() {
    log_info "启动服务..."
    
    # 启动后端服务
    systemctl restart indochina-backend
    
    # 等待服务启动
    sleep 10
    
    # 检查服务状态
    if systemctl is-active --quiet indochina-backend; then
        log_info "后端服务启动成功"
    else
        log_error "后端服务启动失败"
        systemctl status indochina-backend
        exit 1
    fi
    
    # 重启Nginx
    systemctl restart nginx
    
    log_info "所有服务启动完成"
}

# 健康检查
health_check() {
    log_info "执行健康检查..."
    
    # 检查后端API
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -f http://localhost:8080/api/actuator/health &> /dev/null; then
            log_info "后端API健康检查通过"
            break
        else
            log_warn "后端API健康检查失败，重试 $attempt/$max_attempts"
            sleep 5
            ((attempt++))
        fi
    done
    
    if [ $attempt -gt $max_attempts ]; then
        log_error "后端API健康检查失败"
        exit 1
    fi
    
    # 检查前端
    if curl -f http://localhost &> /dev/null; then
        log_info "前端服务健康检查通过"
    else
        log_error "前端服务健康检查失败"
        exit 1
    fi
    
    log_info "所有健康检查通过"
}

# 清理旧版本
cleanup() {
    log_info "清理旧版本..."
    
    # 保留最近5个备份
    cd $BACKUP_DIR
    ls -t | tail -n +6 | xargs -r rm -rf
    
    log_info "清理完成"
}

# 主函数
main() {
    log_info "开始部署应用..."
    
    backup_current
    download_code
    build_backend
    build_frontend
    setup_nginx
    setup_systemd
    start_services
    health_check
    cleanup
    
    log_info "应用部署完成！"
    log_info "访问地址: http://$(curl -s ifconfig.me)"
}

# 执行主函数
main "$@"
```

## 五、SSL证书配置

### 5.1 Let's Encrypt免费证书

```bash
#!/bin/bash
# ssl-setup.sh - SSL证书配置脚本

# 安装Certbot
if command -v yum &> /dev/null; then
    yum install -y epel-release
    yum install -y certbot python3-certbot-nginx
elif command -v apt &> /dev/null; then
    apt install -y certbot python3-certbot-nginx
fi

# 获取证书
certbot --nginx -d your-domain.com -d www.your-domain.com

# 设置自动续期
echo "0 12 * * * /usr/bin/certbot renew --quiet" | crontab -
```

### 5.2 Nginx HTTPS配置

```nginx
# /etc/nginx/sites-available/indochina-platform-ssl
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com www.your-domain.com;
    
    # SSL配置
    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    
    # SSL优化
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES128-GCM-SHA256:ECDHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;
    
    # HSTS
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    
    root /opt/indochina-platform/app/frontend;
    index index.html;
    
    # 其他配置与HTTP版本相同...
}
```

## 六、监控和日志

### 6.1 系统监控脚本

```bash
#!/bin/bash
# monitor.sh - 系统监控脚本

# 检查系统资源
check_resources() {
    echo "=== 系统资源使用情况 ==="
    
    # CPU使用率
    cpu_usage=$(top -bn1 | grep "Cpu(s)" | awk '{print $2}' | cut -d'%' -f1)
    echo "CPU使用率: ${cpu_usage}%"
    
    # 内存使用率
    mem_usage=$(free | grep Mem | awk '{printf "%.2f", $3/$2 * 100.0}')
    echo "内存使用率: ${mem_usage}%"
    
    # 磁盘使用率
    disk_usage=$(df -h / | awk 'NR==2 {print $5}')
    echo "磁盘使用率: $disk_usage"
    
    echo ""
}

# 检查服务状态
check_services() {
    echo "=== 服务状态 ==="
    
    services=("nginx" "indochina-backend")
    
    for service in "${services[@]}"; do
        if systemctl is-active --quiet $service; then
            echo "✓ $service: 运行中"
        else
            echo "✗ $service: 已停止"
        fi
    done
    
    echo ""
}

# 检查网络连接
check_network() {
    echo "=== 网络连接检查 ==="
    
    # 检查端口监听
    if netstat -tlnp | grep -q ":80 "; then
        echo "✓ HTTP端口(80): 正常"
    else
        echo "✗ HTTP端口(80): 异常"
    fi
    
    if netstat -tlnp | grep -q ":443 "; then
        echo "✓ HTTPS端口(443): 正常"
    else
        echo "✗ HTTPS端口(443): 异常"
    fi
    
    if netstat -tlnp | grep -q ":8080 "; then
        echo "✓ 后端端口(8080): 正常"
    else
        echo "✗ 后端端口(8080): 异常"
    fi
    
    echo ""
}

# 检查应用健康
check_health() {
    echo "=== 应用健康检查 ==="
    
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

# 检查日志错误
check_logs() {
    echo "=== 最近错误日志 ==="
    
    # 检查系统日志
    echo "系统错误:"
    journalctl --since "1 hour ago" -p err --no-pager | tail -5
    
    # 检查应用日志
    echo "应用错误:"
    journalctl -u indochina-backend --since "1 hour ago" -p err --no-pager | tail -5
    
    # 检查Nginx错误
    echo "Nginx错误:"
    tail -5 /opt/indochina-platform/logs/nginx/error.log
    
    echo ""
}

# 主函数
main() {
    echo "中印尼平台 - 系统监控报告"
    echo "时间: $(date)"
    echo "=============================="
    
    check_resources
    check_services
    check_network
    check_health
    check_logs
}

# 如果是循环监控
if [ "$1" = "loop" ]; then
    while true; do
        clear
        main
        echo "按 Ctrl+C 退出监控"
        sleep 60
    done
else
    main
fi
```

### 6.2 日志轮转配置

```bash
# /etc/logrotate.d/indochina-platform
/opt/indochina-platform/logs/nginx/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 nginx nginx
    postrotate
        systemctl reload nginx
    endscript
}

/opt/indochina-platform/logs/app/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 root root
    postrotate
        systemctl restart indochina-backend
    endscript
}
```

## 七、备份和恢复

### 7.1 自动备份脚本

```bash
#!/bin/bash
# backup.sh - 自动备份脚本

set -e

# 配置
BACKUP_DIR="/opt/indochina-platform/backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_NAME="backup_$DATE"
RETENTION_DAYS=30

# 数据库配置
DB_HOST="your-db-host"
DB_NAME="industry_education"
DB_USER="your-db-user"
DB_PASS="your-db-password"

# 创建备份目录
mkdir -p $BACKUP_DIR/$BACKUP_NAME

log_info() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1"
}

# 备份数据库
backup_database() {
    log_info "备份数据库..."
    
    mysqldump -h $DB_HOST -u $DB_USER -p$DB_PASS $DB_NAME > $BACKUP_DIR/$BACKUP_NAME/database.sql
    
    log_info "数据库备份完成"
}

# 备份应用文件
backup_application() {
    log_info "备份应用文件..."
    
    # 备份应用代码
    tar -czf $BACKUP_DIR/$BACKUP_NAME/application.tar.gz -C /opt/indochina-platform/app .
    
    # 备份配置文件
    cp -r /etc/nginx/sites-available $BACKUP_DIR/$BACKUP_NAME/nginx-config
    cp /etc/systemd/system/indochina-backend.service $BACKUP_DIR/$BACKUP_NAME/
    
    log_info "应用文件备份完成"
}

# 备份日志
backup_logs() {
    log_info "备份日志文件..."
    
    tar -czf $BACKUP_DIR/$BACKUP_NAME/logs.tar.gz -C /opt/indochina-platform/logs .
    
    log_info "日志备份完成"
}

# 清理旧备份
cleanup_old_backups() {
    log_info "清理旧备份..."
    
    find $BACKUP_DIR -name "backup_*" -type d -mtime +$RETENTION_DAYS -exec rm -rf {} +
    
    log_info "旧备份清理完成"
}

# 压缩备份
compress_backup() {
    log_info "压缩备份文件..."
    
    cd $BACKUP_DIR
    tar -czf $BACKUP_NAME.tar.gz $BACKUP_NAME
    rm -rf $BACKUP_NAME
    
    log_info "备份压缩完成: $BACKUP_DIR/$BACKUP_NAME.tar.gz"
}

# 上传到云存储（可选）
upload_to_cloud() {
    if [ -n "$CLOUD_STORAGE_ENABLED" ] && [ "$CLOUD_STORAGE_ENABLED" = "true" ]; then
        log_info "上传备份到云存储..."
        
        # 阿里云OSS示例
        # ossutil cp $BACKUP_DIR/$BACKUP_NAME.tar.gz oss://your-bucket/backups/
        
        # 腾讯云COS示例
        # coscmd upload $BACKUP_DIR/$BACKUP_NAME.tar.gz /backups/
        
        log_info "云存储上传完成"
    fi
}

# 主函数
main() {
    log_info "开始备份..."
    
    backup_database
    backup_application
    backup_logs
    compress_backup
    upload_to_cloud
    cleanup_old_backups
    
    log_info "备份完成！"
}

# 执行备份
main "$@"
```

### 7.2 恢复脚本

```bash
#!/bin/bash
# restore.sh - 数据恢复脚本

set -e

BACKUP_FILE="$1"

if [ -z "$BACKUP_FILE" ]; then
    echo "使用方法: $0 <backup_file.tar.gz>"
    exit 1
fi

log_info() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1"
}

# 解压备份文件
extract_backup() {
    log_info "解压备份文件..."
    
    local temp_dir="/tmp/restore_$(date +%Y%m%d_%H%M%S)"
    mkdir -p $temp_dir
    
    tar -xzf $BACKUP_FILE -C $temp_dir
    
    RESTORE_DIR="$temp_dir/$(basename $BACKUP_FILE .tar.gz)"
    
    log_info "备份文件解压完成"
}

# 停止服务
stop_services() {
    log_info "停止服务..."
    
    systemctl stop indochina-backend
    systemctl stop nginx
    
    log_info "服务已停止"
}

# 恢复数据库
restore_database() {
    log_info "恢复数据库..."
    
    if [ -f "$RESTORE_DIR/database.sql" ]; then
        mysql -h $DB_HOST -u $DB_USER -p$DB_PASS $DB_NAME < $RESTORE_DIR/database.sql
        log_info "数据库恢复完成"
    else
        log_info "未找到数据库备份文件"
    fi
}

# 恢复应用文件
restore_application() {
    log_info "恢复应用文件..."
    
    if [ -f "$RESTORE_DIR/application.tar.gz" ]; then
        # 备份当前版本
        mv /opt/indochina-platform/app /opt/indochina-platform/app.backup.$(date +%Y%m%d_%H%M%S)
        
        # 恢复应用文件
        mkdir -p /opt/indochina-platform/app
        tar -xzf $RESTORE_DIR/application.tar.gz -C /opt/indochina-platform/app
        
        log_info "应用文件恢复完成"
    else
        log_info "未找到应用备份文件"
    fi
}

# 恢复配置文件
restore_config() {
    log_info "恢复配置文件..."
    
    if [ -d "$RESTORE_DIR/nginx-config" ]; then
        cp -r $RESTORE_DIR/nginx-config/* /etc/nginx/sites-available/
    fi
    
    if [ -f "$RESTORE_DIR/indochina-backend.service" ]; then
        cp $RESTORE_DIR/indochina-backend.service /etc/systemd/system/
        systemctl daemon-reload
    fi
    
    log_info "配置文件恢复完成"
}

# 启动服务
start_services() {
    log_info "启动服务..."
    
    systemctl start indochina-backend
    systemctl start nginx
    
    # 等待服务启动
    sleep 10
    
    # 检查服务状态
    if systemctl is-active --quiet indochina-backend && systemctl is-active --quiet nginx; then
        log_info "服务启动成功"
    else
        log_info "服务启动失败，请检查日志"
        exit 1
    fi
}

# 清理临时文件
cleanup() {
    log_info "清理临时文件..."
    
    rm -rf $(dirname $RESTORE_DIR)
    
    log_info "清理完成"
}

# 主函数
main() {
    log_info "开始恢复..."
    
    extract_backup
    stop_services
    restore_database
    restore_application
    restore_config
    start_services
    cleanup
    
    log_info "恢复完成！"
}

# 执行恢复
main "$@"
```

## 八、性能优化

### 8.1 系统优化配置

```bash
# /etc/sysctl.d/99-indochina-platform.conf
# 网络优化
net.core.rmem_max = 16777216
net.core.wmem_max = 16777216
net.ipv4.tcp_rmem = 4096 87380 16777216
net.ipv4.tcp_wmem = 4096 65536 16777216
net.core.netdev_max_backlog = 5000
net.ipv4.tcp_congestion_control = bbr
net.ipv4.tcp_slow_start_after_idle = 0

# 文件描述符
fs.file-max = 1000000

# 虚拟内存
vm.swappiness = 10
vm.dirty_ratio = 15
vm.dirty_background_ratio = 5
vm.overcommit_memory = 1
```

### 8.2 JVM优化配置

```bash
# /opt/indochina-platform/config/jvm.conf
# 堆内存配置
-Xms4g
-Xmx8g

# 垃圾收集器
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:G1HeapRegionSize=16m

# GC日志
-Xlog:gc*:logs/gc.log:time,tags
-XX:+UseGCLogFileRotation
-XX:NumberOfGCLogFiles=10
-XX:GCLogFileSize=10M

# JIT优化
-XX:+TieredCompilation
-XX:TieredStopAtLevel=4

# 内存优化
-XX:+UseStringDeduplication
-XX:+OptimizeStringConcat

# 监控
-Dcom.sun.management.jmxremote
-Dcom.sun.management.jmxremote.port=9999
-Dcom.sun.management.jmxremote.authenticate=false
-Dcom.sun.management.jmxremote.ssl=false
```

## 九、安全配置

### 9.1 防火墙配置

```bash
#!/bin/bash
# firewall-setup.sh - 防火墙配置脚本

# 清空现有规则
iptables -F
iptables -X
iptables -t nat -F
iptables -t nat -X

# 设置默认策略
iptables -P INPUT DROP
iptables -P FORWARD DROP
iptables -P OUTPUT ACCEPT

# 允许本地回环
iptables -A INPUT -i lo -j ACCEPT
iptables -A OUTPUT -o lo -j ACCEPT

# 允许已建立的连接
iptables -A INPUT -m state --state ESTABLISHED,RELATED -j ACCEPT

# 允许SSH
iptables -A INPUT -p tcp --dport 22 -j ACCEPT

# 允许HTTP/HTTPS
iptables -A INPUT -p tcp --dport 80 -j ACCEPT
iptables -A INPUT -p tcp --dport 443 -j ACCEPT

# 允许内网访问应用端口
iptables -A INPUT -p tcp -s 172.16.0.0/16 --dport 8080 -j ACCEPT

# 防止DDoS攻击
iptables -A INPUT -p tcp --dport 80 -m limit --limit 25/minute --limit-burst 100 -j ACCEPT
iptables -A INPUT -p tcp --dport 443 -m limit --limit 25/minute --limit-burst 100 -j ACCEPT

# 保存规则
if command -v iptables-save &> /dev/null; then
    iptables-save > /etc/iptables/rules.v4
fi
```

### 9.2 Fail2Ban配置

```ini
# /etc/fail2ban/jail.local
[DEFAULT]
bantime = 3600
findtime = 600
maxretry = 5
ignoreip = 127.0.0.1/8 172.16.0.0/16

[sshd]
enabled = true
port = ssh
logpath = /var/log/auth.log
maxretry = 3

[nginx-http-auth]
enabled = true
filter = nginx-http-auth
logpath = /opt/indochina-platform/logs/nginx/error.log
maxretry = 6

[nginx-limit-req]
enabled = true
filter = nginx-limit-req
logpath = /opt/indochina-platform/logs/nginx/error.log
maxretry = 10
```

## 十、运维管理

### 10.1 一键运维脚本

```bash
#!/bin/bash
# ops.sh - 一键运维脚本

set -e

# 显示菜单
show_menu() {
    echo "=============================="
    echo "  中印尼平台 - 运维管理工具"
    echo "=============================="
    echo "1. 查看系统状态"
    echo "2. 重启应用服务"
    echo "3. 查看应用日志"
    echo "4. 执行备份"
    echo "5. 更新应用"
    echo "6. 性能监控"
    echo "7. 安全检查"
    echo "8. 清理系统"
    echo "9. 退出"
    echo "=============================="
}

# 查看系统状态
check_status() {
    echo "=== 系统状态 ==="
    
    # 系统信息
    echo "系统负载: $(uptime | awk -F'load average:' '{print $2}')"
    echo "内存使用: $(free -h | grep Mem | awk '{print $3"/"$2}')"
    echo "磁盘使用: $(df -h / | awk 'NR==2 {print $5}')"
    
    # 服务状态
    echo ""
    echo "=== 服务状态 ==="
    systemctl status nginx indochina-backend --no-pager -l
    
    # 端口监听
    echo ""
    echo "=== 端口监听 ==="
    netstat -tlnp | grep -E ':(80|443|8080) '
}

# 重启服务
restart_services() {
    echo "重启应用服务..."
    
    systemctl restart indochina-backend
    systemctl restart nginx
    
    echo "服务重启完成"
    
    # 等待服务启动
    sleep 10
    
    # 健康检查
    if curl -f http://localhost:8080/api/actuator/health &> /dev/null; then
        echo "✓ 服务健康检查通过"
    else
        echo "✗ 服务健康检查失败"
    fi
}

# 查看日志
view_logs() {
    echo "选择要查看的日志:"
    echo "1. 应用日志"
    echo "2. Nginx访问日志"
    echo "3. Nginx错误日志"
    echo "4. 系统日志"
    
    read -p "请选择 (1-4): " log_choice
    
    case $log_choice in
        1)
            journalctl -u indochina-backend -f
            ;;
        2)
            tail -f /opt/indochina-platform/logs/nginx/access.log
            ;;
        3)
            tail -f /opt/indochina-platform/logs/nginx/error.log
            ;;
        4)
            journalctl -f
            ;;
        *)
            echo "无效选择"
            ;;
    esac
}

# 执行备份
run_backup() {
    echo "执行系统备份..."
    
    /opt/indochina-platform/scripts/backup.sh
    
    echo "备份完成"
}

# 更新应用
update_application() {
    echo "更新应用..."
    
    read -p "确认要更新应用吗？(y/N): " confirm
    
    if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
        /opt/indochina-platform/scripts/deploy-app.sh
        echo "应用更新完成"
    else
        echo "取消更新"
    fi
}

# 性能监控
performance_monitor() {
    echo "启动性能监控..."
    
    /opt/indochina-platform/scripts/monitor.sh loop
}

# 安全检查
security_check() {
    echo "=== 安全检查 ==="
    
    # 检查登录失败
    echo "最近登录失败记录:"
    grep "Failed password" /var/log/auth.log | tail -10
    
    # 检查异常连接
    echo ""
    echo "当前网络连接:"
    netstat -an | grep ESTABLISHED | wc -l
    
    # 检查进程
    echo ""
    echo "可疑进程:"
    ps aux | grep -v grep | grep -E '(nc|netcat|nmap|wget|curl)' | head -5
    
    # 检查文件权限
    echo ""
    echo "重要文件权限检查:"
    ls -la /etc/passwd /etc/shadow /etc/sudoers
    
    echo "安全检查完成"
}

# 清理系统
cleanup_system() {
    echo "清理系统..."
    
    # 清理日志
    journalctl --vacuum-time=30d
    
    # 清理包缓存
    if command -v yum &> /dev/null; then
        yum clean all
    elif command -v apt &> /dev/null; then
        apt autoremove -y
        apt autoclean
    fi
    
    # 清理临时文件
    find /tmp -type f -atime +7 -delete
    
    echo "系统清理完成"
}

# 主函数
main() {
    while true; do
        show_menu
        read -p "请选择操作 (1-9): " choice
        
        case $choice in
            1)
                check_status
                ;;
            2)
                restart_services
                ;;
            3)
                view_logs
                ;;
            4)
                run_backup
                ;;
            5)
                update_application
                ;;
            6)
                performance_monitor
                ;;
            7)
                security_check
                ;;
            8)
                cleanup_system
                ;;
            9)
                echo "退出"
                exit 0
                ;;
            *)
                echo "无效选择，请重新输入"
                ;;
        esac
        
        echo ""
        read -p "按回车键继续..."
        clear
    done
}

# 执行主函数
main "$@"
```

### 10.2 定时任务配置

```bash
# 添加到crontab
# crontab -e

# 每天凌晨2点执行备份
0 2 * * * /opt/indochina-platform/scripts/backup.sh

# 每小时检查服务状态
0 * * * * /opt/indochina-platform/scripts/monitor.sh > /dev/null 2>&1

# 每天清理日志
0 3 * * * /usr/sbin/logrotate /etc/logrotate.conf

# 每周更新系统
0 4 * * 0 yum update -y && systemctl reboot

# SSL证书续期检查
0 12 * * * /usr/bin/certbot renew --quiet
```

## 十一、故障排除指南

### 11.1 常见问题解决

#### 服务启动失败
```bash
# 检查服务状态
systemctl status indochina-backend

# 查看详细日志
journalctl -u indochina-backend -f

# 检查端口占用
netstat -tlnp | grep 8080

# 检查Java进程
ps aux | grep java

# 重启服务
systemctl restart indochina-backend
```

#### 数据库连接失败
```bash
# 检查数据库服务
systemctl status mysql

# 测试数据库连接
mysql -h localhost -u indochina_user -p

# 检查数据库配置
cat /opt/indochina-platform/app/backend/application-prod.yml

# 查看数据库日志
tail -f /var/log/mysql/error.log
```

#### 内存不足
```bash
# 查看内存使用
free -h
top -o %MEM

# 清理缓存
echo 3 > /proc/sys/vm/drop_caches

# 调整JVM参数
vim /etc/systemd/system/indochina-backend.service
# 修改 -Xmx 参数

# 重启服务
systemctl daemon-reload
systemctl restart indochina-backend
```

#### 磁盘空间不足
```bash
# 查看磁盘使用
df -h
du -sh /opt/indochina-platform/*

# 清理日志文件
find /opt/indochina-platform/logs -name "*.log" -mtime +30 -delete

# 清理备份文件
find /opt/indochina-platform/backups -name "*.tar.gz" -mtime +30 -delete

# 清理系统缓存
yum clean all
apt autoremove -y
```

### 11.2 性能问题排查

#### CPU使用率过高
```bash
# 查看CPU使用情况
top -p $(pgrep java)
htop

# 分析Java线程
jstack $(pgrep java) > thread_dump.txt

# 查看GC情况
jstat -gc $(pgrep java) 5s

# 优化JVM参数
# 增加 -XX:+UseG1GC 参数
```

#### 响应时间过长
```bash
# 检查网络延迟
ping your-domain.com

# 分析Nginx日志
awk '{print $NF}' /opt/indochina-platform/logs/nginx/access.log | sort -n | tail -10

# 检查数据库慢查询
mysql -e "SHOW PROCESSLIST;"
mysql -e "SELECT * FROM information_schema.PROCESSLIST WHERE TIME > 10;"

# 优化数据库
mysql -e "ANALYZE TABLE your_table;"
mysql -e "OPTIMIZE TABLE your_table;"
```

## 十二、扩展部署

### 12.1 负载均衡配置

```nginx
# /etc/nginx/conf.d/load-balancer.conf
upstream backend_servers {
    least_conn;
    server 172.16.1.10:8080 weight=3 max_fails=3 fail_timeout=30s;
    server 172.16.1.11:8080 weight=3 max_fails=3 fail_timeout=30s;
    server 172.16.1.12:8080 weight=2 max_fails=3 fail_timeout=30s;
    
    # 健康检查
    keepalive 32;
}

server {
    listen 80;
    server_name api.your-domain.com;
    
    location /api/ {
        proxy_pass http://backend_servers/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 连接池配置
        proxy_http_version 1.1;
        proxy_set_header Connection "";
        
        # 超时配置
        proxy_connect_timeout 5s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        
        # 重试配置
        proxy_next_upstream error timeout invalid_header http_500 http_502 http_503;
        proxy_next_upstream_tries 3;
        proxy_next_upstream_timeout 10s;
    }
}
```

### 12.2 数据库集群配置

```bash
# MySQL主从复制配置

# 主服务器配置 (/etc/mysql/mysql.conf.d/mysqld.cnf)
[mysqld]
server-id = 1
log-bin = mysql-bin
binlog_format = ROW
gtid_mode = ON
enforce_gtid_consistency = ON

# 从服务器配置
[mysqld]
server-id = 2
relay-log = relay-bin
read_only = 1
gtid_mode = ON
enforce_gtid_consistency = ON

# 创建复制用户
CREATE USER 'replication'@'%' IDENTIFIED BY 'replication_password';
GRANT REPLICATION SLAVE ON *.* TO 'replication'@'%';
FLUSH PRIVILEGES;

# 配置从服务器
CHANGE MASTER TO
    MASTER_HOST='172.16.1.10',
    MASTER_USER='replication',
    MASTER_PASSWORD='replication_password',
    MASTER_AUTO_POSITION=1;

START SLAVE;
```

### 12.3 Redis集群配置

```bash
# Redis Sentinel配置
# /etc/redis/sentinel.conf
port 26379
sentinel monitor mymaster 172.16.1.10 6379 2
sentinel auth-pass mymaster redis_password
sentinel down-after-milliseconds mymaster 5000
sentinel failover-timeout mymaster 10000
sentinel parallel-syncs mymaster 1

# 启动Sentinel
redis-sentinel /etc/redis/sentinel.conf
```

## 十三、成本优化

### 13.1 资源优化建议

| 优化项目 | 建议 | 预期节省 |
|----------|------|----------|
| **实例规格** | 根据实际负载调整 | 20-30% |
| **存储类型** | 使用高效云盘替代SSD | 15-25% |
| **带宽配置** | 按量付费替代包年包月 | 10-20% |
| **预留实例** | 长期使用购买预留实例 | 30-50% |
| **自动伸缩** | 配置弹性伸缩策略 | 25-40% |

### 13.2 成本监控脚本

```bash
#!/bin/bash
# cost-monitor.sh - 成本监控脚本

# 阿里云成本查询
query_aliyun_cost() {
    # 使用阿里云CLI查询费用
    aliyun bssopenapi QueryAccountBalance
    aliyun bssopenapi QueryBill --BillingCycle $(date +%Y-%m)
}

# 腾讯云成本查询
query_tencent_cost() {
    # 使用腾讯云CLI查询费用
    tccli billing DescribeAccountBalance
    tccli billing DescribeBillSummaryByProduct --PayerUin $(tccli sts GetCallerIdentity --query Uin --output text)
}

# 资源使用率统计
resource_usage() {
    echo "=== 资源使用率统计 ==="
    
    # CPU平均使用率
    cpu_avg=$(sar -u 1 60 | grep Average | awk '{print 100-$NF}')
    echo "CPU平均使用率: ${cpu_avg}%"
    
    # 内存平均使用率
    mem_avg=$(free | grep Mem | awk '{printf "%.2f", $3/$2 * 100.0}')
    echo "内存平均使用率: ${mem_avg}%"
    
    # 磁盘使用率
    disk_usage=$(df -h / | awk 'NR==2 {print $5}')
    echo "磁盘使用率: $disk_usage"
    
    # 网络流量
    network_in=$(cat /proc/net/dev | grep eth0 | awk '{print $2}')
    network_out=$(cat /proc/net/dev | grep eth0 | awk '{print $10}')
    echo "网络流量: 入 $(($network_in/1024/1024))MB, 出 $(($network_out/1024/1024))MB"
}

# 优化建议
optimization_suggestions() {
    echo "=== 优化建议 ==="
    
    # 基于使用率给出建议
    cpu_usage=$(top -bn1 | grep "Cpu(s)" | awk '{print $2}' | cut -d'%' -f1)
    
    if (( $(echo "$cpu_usage < 30" | bc -l) )); then
        echo "💡 CPU使用率较低，建议降低实例规格"
    fi
    
    mem_usage=$(free | grep Mem | awk '{printf "%.0f", $3/$2 * 100.0}')
    
    if (( mem_usage < 50 )); then
        echo "💡 内存使用率较低，建议降低内存配置"
    fi
    
    # 检查磁盘使用
    disk_usage_num=$(df / | awk 'NR==2 {print $5}' | sed 's/%//')
    
    if (( disk_usage_num < 30 )); then
        echo "💡 磁盘使用率较低，建议减少存储容量"
    fi
}

main() {
    echo "云服务器成本监控报告"
    echo "时间: $(date)"
    echo "=============================="
    
    resource_usage
    echo ""
    optimization_suggestions
    
    # 如果配置了云服务商API，查询费用
    if [ -n "$CLOUD_PROVIDER" ]; then
        echo ""
        case $CLOUD_PROVIDER in
            "aliyun")
                query_aliyun_cost
                ;;
            "tencent")
                query_tencent_cost
                ;;
        esac
    fi
}

main "$@"
```

---

## 总结

本云服务器部署方案提供了：

### ✅ 完整的部署流程
1. **多云平台支持** - 阿里云、腾讯云、华为云、AWS
2. **自动化脚本** - 服务器初始化、应用部署、监控备份
3. **安全配置** - 防火墙、SSL证书、安全检查
4. **性能优化** - 系统调优、JVM优化、数据库优化
5. **运维管理** - 监控告警、日志管理、故障排除

### 🚀 部署优势
- **快速部署** - 一键脚本，30分钟内完成部署
- **高可用性** - 负载均衡、数据库集群、自动故障转移
- **安全可靠** - 多层安全防护、数据备份、SSL加密
- **易于维护** - 自动化运维、监控告警、日志分析
- **成本优化** - 资源监控、弹性伸缩、成本分析

### 📋 部署检查清单
- [ ] 云服务器创建和配置
- [ ] 安全组和防火墙设置
- [ ] 域名解析和SSL证书
- [ ] 数据库和缓存服务
- [ ] 应用部署和配置
- [ ] 负载均衡配置
- [ ] 监控和日志配置
- [ ] 备份和恢复测试
- [ ] 性能测试和优化
- [ ] 安全检查和加固

**技术支持**: tech-support@indochina-platform.com  
**文档版本**: v1.0  
**更新日期**: 2025-01-27