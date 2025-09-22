# 图形验证码系统设计文档

## 1. 背景分析

### 1.1 滑块验证问题分析
根据日志分析，滑块验证失败的主要原因：
- **精度要求过高**: 目标位置204px，用户拖拽到280px，偏差76px超过容忍度15px
- **用户体验差**: 需要精确拖拽，对移动端不友好
- **技术复杂**: 轨迹分析、时间验证等逻辑复杂，容易出错

### 1.2 解决方案
采用传统图形验证码，具有以下优势：
- **简单可靠**: 用户输入4位字符，无需精确操作
- **兼容性好**: 支持所有设备和浏览器
- **成功率高**: 字符识别相对容易，验证成功率高
- **技术成熟**: 实现简单，维护成本低

## 2. 系统架构设计

### 2.1 整体架构图
```mermaid
graph TB
    subgraph "前端层"
        A[登录页面] --> B[图形验证码组件]
        B --> C[验证码图片显示]
        C --> D[用户输入框]
        D --> E[刷新按钮]
    end
    
    subgraph "网络层"
        E --> F[HTTP请求]
        F --> G[响应处理]
    end
    
    subgraph "后端层"
        G --> H[验证码控制器]
        H --> I[图形验证码服务]
        I --> J[验证码生成器]
        J --> K[图片渲染器]
    end
    
    subgraph "缓存层"
        K --> L[Redis缓存]
        L --> M[验证码存储]
    end
```

### 2.2 核心组件关系
```mermaid
classDiagram
    class GraphicCaptcha {
        +width: number
        +height: number
        +length: number
        +generateImage()
        +refreshCaptcha()
        +validateInput()
    }
    
    class CaptchaGenerator {
        +generateCode()
        +createImage()
        +addNoise()
        +addDistortion()
    }
    
    class CaptchaAPI {
        +generate()
        +verify(token, code)
        +refresh()
    }
    
    class GraphicCaptchaService {
        +generateCaptcha()
        +verifyCaptcha()
        +cleanExpired()
    }
    
    GraphicCaptcha --> CaptchaAPI
    CaptchaAPI --> GraphicCaptchaService
    GraphicCaptchaService --> CaptchaGenerator
```

## 3. 技术规范

### 3.1 验证码规格
- **字符集**: 数字0-9 + 大写字母A-Z（排除易混淆字符：0、O、1、I、L）
- **长度**: 4位字符
- **图片尺寸**: 120x40像素
- **字体**: Arial Bold, 16-20px随机大小
- **颜色**: 随机前景色，浅色背景
- **干扰**: 随机线条和噪点
- **有效期**: 5分钟
- **大小写**: 不敏感

### 3.2 安全特性
- **防暴力破解**: 同一IP 1分钟内最多获取10次验证码
- **防重放攻击**: Token一次性使用
- **防机器识别**: 添加干扰线条和噪点
- **字符变形**: 轻微旋转和扭曲

## 4. 接口设计

### 4.1 生成验证码接口
```http
GET /api/captcha/graphic/generate

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "uuid-token",
    "imageData": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...",
    "expireTime": 1640995200000
  }
}
```

### 4.2 验证验证码接口
```http
POST /api/captcha/graphic/verify

Request:
{
  "token": "uuid-token",
  "code": "AB3C"
}

Response:
{
  "code": 200,
  "message": "验证成功",
  "data": {
    "success": true,
    "verifyToken": "verify-token"
  }
}
```

## 5. 前端组件设计

### 5.1 组件结构
```vue
<template>
  <div class="graphic-captcha">
    <!-- 验证码图片 -->
    <div class="captcha-image" @click="refreshCaptcha">
      <img v-if="imageData" :src="imageData" alt="验证码" />
      <div v-else class="loading">加载中...</div>
    </div>
    
    <!-- 输入框 -->
    <el-input
      v-model="inputValue"
      placeholder="请输入验证码"
      maxlength="4"
      @keyup.enter="handleVerify"
    />
    
    <!-- 刷新按钮 -->
    <el-button @click="refreshCaptcha" :loading="loading">
      <el-icon><Refresh /></el-icon>
    </el-button>
  </div>
</template>
```

### 5.2 组件接口
```typescript
interface GraphicCaptchaProps {
  disabled?: boolean
}

interface GraphicCaptchaEmits {
  (e: 'success', verifyToken: string): void
  (e: 'error', message: string): void
}
```

## 6. 后端实现设计

### 6.1 数据传输对象
```java
// 生成验证码响应
@Data
public class GraphicCaptchaResponse {
    private String token;
    private String imageData;  // Base64编码的图片
    private Long expireTime;
}

// 验证请求
@Data
public class GraphicVerifyRequest {
    @NotBlank
    private String token;
    
    @NotBlank
    @Size(min = 4, max = 4)
    private String code;
}

// 验证响应
@Data
public class GraphicVerifyResponse {
    private Boolean success;
    private String message;
    private String verifyToken;
}
```

### 6.2 服务接口
```java
public interface GraphicCaptchaService {
    /**
     * 生成图形验证码
     */
    GraphicCaptchaResponse generateCaptcha();
    
    /**
     * 验证图形验证码
     */
    GraphicVerifyResponse verifyCaptcha(GraphicVerifyRequest request);
    
    /**
     * 验证登录令牌
     */
    boolean isValidVerifyToken(String verifyToken);
    
    /**
     * 消费验证令牌
     */
    void consumeVerifyToken(String verifyToken);
}
```

## 7. 缓存设计

### 7.1 Redis键设计
```
# 验证码数据
graphic_captcha:{token} -> {code, expireTime} (TTL: 5分钟)

# 验证令牌
verify_token:{verifyToken} -> {used, expireTime} (TTL: 10分钟)

# 频率限制
captcha_rate:{ip} -> {count} (TTL: 1分钟)
```

### 7.2 缓存策略
- **验证码**: 生成时存储，验证后删除
- **验证令牌**: 验证成功后生成，登录时消费
- **频率限制**: 滑动窗口限制，防止暴力获取

## 8. 集成方案

### 8.1 替换滑块验证
1. 保持现有API路径结构
2. 修改控制器实现
3. 替换前端组件
4. 更新登录页面引用

### 8.2 向后兼容
- 保持相同的事件接口（success、error）
- 保持相同的验证流程
- 保持相同的样式规范

## 9. 性能优化

### 9.1 图片生成优化
- 使用内存缓存常用字体
- 预生成背景模板
- 异步生成图片

### 9.2 缓存优化
- 合理设置TTL
- 定期清理过期数据
- 使用Redis管道批量操作

## 10. 监控指标

### 10.1 业务指标
- 验证码生成成功率
- 验证码验证成功率
- 平均验证时间
- 刷新频率

### 10.2 技术指标
- API响应时间
- 缓存命中率
- 错误率统计
- 并发处理能力

## 11. 安全考虑

### 11.1 防护措施
- IP频率限制
- Token防重放
- 图片防OCR识别
- 输入长度限制

### 11.2 日志记录
- 验证成功/失败日志
- 异常行为监控
- 性能指标记录
- 安全事件告警

## 12. 部署配置

### 12.1 配置参数
```yaml
captcha:
  graphic:
    # 验证码长度
    length: 4
    # 图片尺寸
    width: 120
    height: 40
    # 有效期（分钟）
    expire-minutes: 5
    # 字符集
    charset: "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    # 频率限制
    rate-limit: 10
```

### 12.2 环境要求
- Java 17+
- Redis 6.0+
- 支持图片处理的JVM环境

## 13. 测试策略

### 13.1 单元测试
- 验证码生成测试
- 验证逻辑测试
- 缓存操作测试
- 频率限制测试

### 13.2 集成测试
- API接口测试
- 前后端集成测试
- 并发性能测试
- 安全性测试

## 14. 迁移计划

### 14.1 迁移步骤
1. 实现图形验证码后端服务
2. 创建前端图形验证码组件
3. 在测试环境验证功能
4. 修改登录页面集成新组件
5. 生产环境部署和切换
6. 清理滑块验证相关代码

### 14.2 回滚方案
- 保留滑块验证代码
- 配置开关控制验证方式
- 快速回滚机制