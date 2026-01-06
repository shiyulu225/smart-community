# 智慧社区服务平台 (Smart Community Service Platform)

智慧社区服务平台是一个基于Java Web技术的综合社区管理系统，提供居民管理、活动管理、报修服务、访客登记等功能。

## 📋 项目概述

本项目是一个完整的智慧社区管理系统，包含以下核心功能：

- **用户管理**：居民注册、登录、个人信息管理
- **活动管理**：活动发布、报名、签到、二维码生成
- **报修服务**：在线报修、进度跟踪
- **访客管理**：访客登记、访问记录
- **公告系统**：社区公告发布与查看
- **车位管理**：车位信息管理

## 🚀 技术栈

### 后端技术
- **Java 8+**
- **Servlet 3.1+**
- **JDBC** - 数据库访问
- **JWT** - 身份认证
- **Log4j2** - 日志管理
- **Maven** - 项目构建

### 前端技术
- **HTML5/CSS3**
- **JavaScript**
- **Bootstrap 5.2.3** - UI框架
- **jQuery 3.6.4** - JavaScript库

### 数据库
- **MySQL 5.7+**

## 📁 项目结构

```
SmartCommunityServicePlatform/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/smartcommunity/
│   │   │       ├── controller/     # 控制器层
│   │   │       ├── dao/          # 数据访问层
│   │   │       ├── model/        # 数据模型
│   │   │       ├── service/      # 业务逻辑层
│   │   │       ├── filter/       # 过滤器
│   │   │       ├── util/         # 工具类
│   │   │       └── config/       # 配置类
│   │   └── resources/
│   │       ├── config/
│   │       │   ├── db.properties  # 数据库配置
│   │       │   └── log4j2.xml    # 日志配置
│   │       └── webapp/          # Web资源
│   │           ├── activity*.html  # 活动相关页面
│   │           ├── login.html      # 登录页面
│   │           └── ...
│   └── test/                   # 测试代码
└── pom.xml                    # Maven配置文件
```

## 🔧 环境要求

- **JDK 8+**
- **Maven 3.6+**
- **MySQL 5.7+**
- **Tomcat 9.x** 或其他Servlet容器

## 📦 安装与运行

### 1. 克隆项目

```bash
git clone https://github.com/your-username/SmartCommunityServicePlatform.git
cd SmartCommunityServicePlatform
```

### 2. 配置数据库

编辑 `src/main/resources/config/db.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/smart_community
db.username=root
db.password=your_password
```

### 3. 创建数据库

```sql
CREATE DATABASE smart_community CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 4. 构建项目

```bash
mvn clean install
```

### 5. 运行项目

#### 方式1：使用Maven Cargo插件

```bash
mvn cargo:run
```

#### 方式2：部署到Tomcat

```bash
mvn package
# 将 target/SmartCommunityServicePlatform.war 部署到Tomcat的webapps目录
```

### 6. 访问应用

- **应用地址**：http://localhost:8083/SmartCommunityServicePlatform/
- **默认端口**：8083（可在pom.xml中修改）

## 👥 团队协作

### 分支策略

本项目采用简化的Git Flow工作流：

- **master/main** - 主分支，稳定版本
- **feature/xxx** - 功能开发分支
- **bugfix/xxx** - Bug修复分支
- **hotfix/xxx** - 紧急修复分支

### 开发流程

1. **拉取最新代码**
   ```bash
   git pull origin master
   ```

2. **创建功能分支**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **开发与提交**
   ```bash
   git add .
   git commit -m "feat: add your feature description"
   ```

4. **推送分支**
   ```bash
   git push -u origin feature/your-feature-name
   ```

5. **创建Pull Request**
   - 在GitHub/GitLab上创建PR
   - 等待代码审查
   - 合并到主分支

### 提交信息规范

采用Conventional Commits规范：

```
<type>(<scope>): <subject>

<body>

<footer>
```

**类型（type）：**
- `feat`: 新功能
- `fix`: Bug修复
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

**示例：**
```
feat(activity): add QR code generation for check-in

- Implement QR code generation API endpoint
- Add JWT filter exemption for QR code
- Create QR code display pages

Closes #123
```

## 📝 核心功能说明

### 活动二维码生成

**API端点**：`GET /api/activities/{id}/qrcode`

**功能**：
- 为活动生成二维码
- 二维码包含活动ID和签到URL
- 无需认证即可访问
- 支持下载和打印

**使用示例**：
```html
<img src="http://localhost:8083/SmartCommunityServicePlatform/api/activities/29/qrcode" 
     alt="活动二维码" 
     width="300" 
     height="300">
```

### JWT认证

**配置**：
- Token有效期：24小时
- 签名算法：HS256
- 免认证路径：登录、注册、活动列表、活动详情、二维码

### 日志管理

**配置文件**：`src/main/resources/config/log4j2.xml`

**日志级别**：
- DEBUG：开发环境
- INFO：生产环境
- ERROR：错误信息

## 🐛 常见问题

### 端口冲突

如果8083端口被占用，修改 `pom.xml` 中的配置：

```xml
<configuration>
    <port>8084</port>  <!-- 修改为其他端口 -->
</configuration>
```

### 数据库连接失败

检查 `db.properties` 配置：
- 确认MySQL服务已启动
- 确认数据库名称正确
- 确认用户名和密码正确
- 确认防火墙允许连接

### 二维码无法显示

1. 检查JWTFilter配置
2. 确认活动ID存在
3. 查看服务器日志
4. 清除浏览器缓存

## 📄 许可证

本项目采用 MIT 许可证。

## 👨‍💻 贡献者

欢迎所有开发者贡献代码！

1. Fork本仓库
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 📞 联系方式

- **项目维护者**：[您的名字]
- **邮箱**：[your.email@example.com]
- **问题反馈**：[GitHub Issues](https://github.com/your-username/SmartCommunityServicePlatform/issues)

## 🔄 更新日志

### v1.0.0 (2026-01-06)
- ✨ 初始版本发布
- ✅ 完成核心功能开发
- ✅ 实现JWT认证
- ✅ 添加活动二维码生成功能
- ✅ 完善日志管理
