# 中印尼国际产教融合信息平台 - 微信小程序

## 项目简介

本项目是中印尼国际产教融合信息平台的微信小程序版本，旨在为用户提供便捷的移动端访问体验。小程序复用现有的SpringBoot后台API，提供院校信息、企业信息、学生服务、新闻资讯和在线咨询等核心功能。

## 功能特性

### 🏠 首页模块
- 轮播新闻展示
- 数据统计概览
- 快速导航入口
- 联盟介绍展示

### 📰 新闻资讯
- 新闻列表浏览
- 分类筛选功能
- 搜索功能
- 新闻详情查看

### 🏫 院校信息
- 印尼院校信息查看
- 中国院校信息展示
- 院校详情浏览
- 专业信息查看

### 🏢 企业服务
- 中资企业信息
- 企业详情查看
- 招聘信息展示

### 👨‍🎓 学生服务
- 留学生信息管理
- 奖学金信息查看
- 就业指导服务

### 💬 在线咨询
- 实时聊天功能
- 文件传输支持
- 历史记录查看

### 👤 用户中心
- 用户登录注册
- 个人信息管理
- 设置中心

## 技术架构

### 前端技术栈
- **框架**: 微信小程序原生开发
- **样式**: WXSS + CSS3
- **状态管理**: 小程序全局数据管理
- **网络请求**: 封装的wx.request
- **工具函数**: 自定义工具库

### 后端接口
- **API**: 复用现有SpringBoot后台接口
- **认证**: JWT Token认证
- **数据格式**: JSON
- **通信协议**: HTTPS

## 项目结构

```
miniprogram/
├── app.js                 # 小程序入口文件
├── app.json              # 小程序配置文件
├── app.wxss              # 全局样式文件
├── sitemap.json          # 站点地图配置
├── project.config.json   # 项目配置文件
├── api/                  # API接口目录
│   ├── auth.js          # 用户认证接口
│   ├── news.js          # 新闻接口
│   ├── schools.js       # 院校接口
│   ├── companies.js     # 企业接口
│   ├── students.js      # 学生接口
│   ├── consultation.js  # 咨询接口
│   ├── public.js        # 公共接口
│   └── index.js         # 接口统一导出
├── utils/               # 工具函数目录
│   ├── request.js       # 网络请求封装
│   └── util.js          # 通用工具函数
├── components/          # 组件目录
├── assets/             # 静态资源目录
│   └── icons/          # 图标资源
└── pages/              # 页面目录
    ├── index/          # 首页
    ├── news/           # 新闻模块
    │   ├── list/       # 新闻列表
    │   └── detail/     # 新闻详情
    ├── schools/        # 院校模块
    ├── companies/      # 企业模块
    ├── students/       # 学生模块
    ├── consultation/   # 咨询模块
    └── user/           # 用户模块
        ├── login/      # 登录页面
        ├── register/   # 注册页面
        └── profile/    # 个人中心
```

## 开发环境搭建

### 1. 环境要求
- **微信开发者工具**: 最新稳定版
- **Node.js**: 16.x 或以上版本
- **小程序基础库**: 2.10.0 或以上

### 2. 项目配置

#### 2.1 修改API地址
在 `miniprogram/app.js` 中修改API基础地址：

```javascript
globalData: {
  // 修改为你的API地址
  apiBase: 'https://your-api-domain.com/api',
  // ...其他配置
}
```

#### 2.2 配置小程序AppID
在 `miniprogram/project.config.json` 中修改AppID：

```json
{
  "appid": "your-miniprogram-appid",
  // ...其他配置
}
```

### 3. 开发步骤

1. **下载微信开发者工具**
   - 访问 [微信开发者工具官网](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
   - 下载并安装最新版本

2. **导入项目**
   - 打开微信开发者工具
   - 选择"导入项目"
   - 选择 `miniprogram` 目录
   - 输入项目名称和AppID

3. **配置开发环境**
   - 在开发者工具中打开"详情"
   - 勾选"不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"
   - 设置基础库版本为2.10.0或以上

4. **启动开发**
   - 点击"编译"按钮
   - 在模拟器中预览效果
   - 使用真机调试测试功能

## API接口说明

### 认证接口
- `POST /auth/login` - 用户登录
- `POST /auth/register` - 用户注册
- `GET /auth/user-info` - 获取用户信息
- `POST /auth/logout` - 退出登录

### 新闻接口
- `GET /news/list` - 获取新闻列表
- `GET /news/{id}` - 获取新闻详情
- `GET /news/carousel` - 获取轮播新闻
- `GET /news/categories` - 获取新闻分类

### 院校接口
- `GET /indonesia-schools/list` - 获取印尼院校列表
- `GET /indonesia-schools/{id}` - 获取印尼院校详情
- `GET /china-schools/list` - 获取中国院校列表
- `GET /china-schools/{id}` - 获取中国院校详情

### 企业接口
- `GET /companies/list` - 获取企业列表
- `GET /companies/{id}` - 获取企业详情

### 学生接口
- `GET /students/list` - 获取学生列表
- `GET /students/{id}` - 获取学生详情

### 咨询接口
- `POST /consultation/session/create` - 创建咨询会话
- `POST /consultation/message/send` - 发送消息
- `GET /consultation/message/history` - 获取聊天历史

### 公共接口
- `GET /public/alliance-stats` - 获取联盟统计数据
- `GET /public/system-config` - 获取系统配置

## 部署指南

### 1. 代码审核准备

#### 1.1 完善小程序信息
- 在微信公众平台完善小程序基本信息
- 上传小程序头像和介绍
- 设置服务类别和标签

#### 1.2 配置服务器域名
在微信公众平台的"开发管理" -> "开发设置"中配置：
- **request合法域名**: 添加你的API服务器域名
- **uploadFile合法域名**: 添加文件上传服务器域名
- **downloadFile合法域名**: 添加文件下载服务器域名

#### 1.3 隐私设置
在"设置" -> "基本设置" -> "隐私设置"中：
- 配置用户隐私保护指引
- 设置数据收集和使用说明

### 2. 版本发布

#### 2.1 上传代码
1. 在微信开发者工具中点击"上传"
2. 填写版本号和项目备注
3. 确认上传

#### 2.2 提交审核
1. 登录微信公众平台
2. 进入"版本管理"
3. 选择要提交的版本
4. 填写审核信息并提交

#### 2.3 发布上线
1. 审核通过后，在"版本管理"中点击"发布"
2. 确认发布信息
3. 正式发布上线

### 3. 运营维护

#### 3.1 数据统计
- 在微信公众平台查看小程序数据统计
- 分析用户行为和使用情况
- 根据数据优化功能和体验

#### 3.2 版本更新
- 定期更新小程序版本
- 修复已知问题和BUG
- 添加新功能和优化

#### 3.3 用户反馈
- 建立用户反馈渠道
- 及时处理用户问题
- 持续改进用户体验

## 常见问题

### Q1: 如何修改API接口地址？
A: 在 `miniprogram/app.js` 文件中修改 `globalData.apiBase` 的值。

### Q2: 如何添加新的页面？
A: 
1. 在 `pages` 目录下创建新的页面目录
2. 创建对应的 `.wxml`、`.wxss`、`.js`、`.json` 文件
3. 在 `app.json` 的 `pages` 数组中添加页面路径

### Q3: 如何处理网络请求错误？
A: 项目已封装了统一的错误处理机制，在 `utils/request.js` 中可以自定义错误处理逻辑。

### Q4: 如何调试小程序？
A: 
1. 使用微信开发者工具的调试功能
2. 查看控制台日志
3. 使用真机调试测试实际效果

### Q5: 小程序审核被拒怎么办？
A: 
1. 仔细阅读审核反馈意见
2. 根据要求修改代码
3. 重新提交审核

## 技术支持

如有技术问题或建议，请联系开发团队：

- **项目地址**: [GitHub仓库地址]
- **技术文档**: [文档地址]
- **问题反馈**: [Issue地址]

## 许可证

本项目采用 MIT 许可证，详情请查看 [LICENSE](LICENSE) 文件。

---

**开发团队**  
中印尼国际产教融合信息平台  
2025年1月