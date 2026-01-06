# Git快速开始指南

本文档将帮助您快速将项目部署到Git并开始多人协作。

## 📋 前提条件

1. 已安装Git
2. 有GitHub或GitLab账号
3. 已创建远程仓库（如果没有，请先创建）

## 🚀 快速开始（3步完成）

### 步骤1：运行配置脚本

在项目根目录（`D:\SmartCommunityServicePlatform`）打开PowerShell，执行：

```powershell
.\setup-git.ps1
```

脚本会自动完成：
- ✅ 初始化Git仓库
- ✅ 配置Git用户信息
- ✅ 添加文件到暂存区
- ✅ 提交代码到本地仓库
- ✅ 配置远程仓库连接

### 步骤2：创建远程仓库

#### 如果使用GitHub

1. 访问 https://github.com/new
2. 仓库名称：`SmartCommunityServicePlatform`
3. 选择 Public 或 Private
4. **不要**初始化 README、.gitignore 或 license（因为我们已经有了）
5. 点击"Create repository"

#### 如果使用GitLab

1. 访问您的GitLab服务器
2. 点击"New Project"
3. 项目名称：`SmartCommunityServicePlatform`
4. 选择可见性级别
5. 点击"Create project"

### 步骤3：推送代码到远程仓库

在PowerShell中执行：

```powershell
# 推送到远程仓库
git push -u origin master
```

如果提示输入用户名和密码，请输入您的GitHub/GitLab凭据。

**注意**：如果使用GitHub，建议使用Personal Access Token代替密码。

## 👥 邀请团队成员协作

### GitHub

1. 访问仓库页面
2. 点击"Settings"
3. 选择"Collaborators"
4. 点击"Add people"
5. 输入团队成员的GitHub用户名
6. 设置权限（Read、Write、Admin）
7. 点击"Add collaborator"

### GitLab

1. 访问项目页面
2. 点击"Settings" → "Members"
3. 输入团队成员的GitLab用户名
4. 设置角色（Guest、Reporter、Developer、Maintainer、Owner）
5. 点击"Add to project"

## 📝 团队成员如何参与

### 1. 克隆项目

```bash
git clone https://github.com/your-username/SmartCommunityServicePlatform.git
cd SmartCommunityServicePlatform
```

### 2. 配置开发环境

编辑 `src/main/resources/config/db.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/smart_community
db.username=root
db.password=your_password
```

### 3. 创建功能分支

```bash
git checkout -b feature/your-feature-name
```

### 4. 开发并提交

```bash
# 进行修改...

# 添加文件
git add .

# 提交
git commit -m "feat: add your feature description"
```

### 5. 推送分支

```bash
git push -u origin feature/your-feature-name
```

### 6. 创建Pull Request

1. 访问GitHub/GitLab项目页面
2. 点击"New Pull Request"或"Create Merge Request"
3. 选择源分支：`feature/your-feature-name`
4. 选择目标分支：`master`
5. 填写PR描述
6. 提交PR

## 🔧 常用Git命令

### 日常开发

```bash
# 查看状态
git status

# 查看修改
git diff

# 查看日志
git log --oneline

# 查看分支
git branch
```

### 分支操作

```bash
# 创建分支
git branch feature/new-feature

# 切换分支
git checkout feature/new-feature

# 创建并切换
git checkout -b feature/new-feature

# 删除分支
git branch -d feature/new-feature
```

### 同步代码

```bash
# 拉取最新代码
git pull origin master

# 拉取远程更新
git fetch origin

# 合并远程分支
git merge origin/master
```

### 撤销操作

```bash
# 撤销工作区修改
git checkout -- filename

# 撤销暂存
git reset HEAD filename

# 撤销提交（保留修改）
git reset --soft HEAD~1

# 撤销提交（丢弃修改）
git reset --hard HEAD~1
```

## 📊 项目文件说明

| 文件 | 说明 |
|------|------|
| `setup-git.ps1` | Git配置脚本（自动执行初始化） |
| `.gitignore` | Git忽略文件配置 |
| `README.md` | 项目说明文档 |
| `CONTRIBUTING.md` | 贡献指南（团队必读） |
| `QUICKSTART.md` | 本文档（快速开始指南） |

## 🎯 下一步

1. ✅ 运行 `setup-git.ps1` 脚本
2. ✅ 在GitHub/GitLab上创建远程仓库
3. ✅ 推送代码到远程仓库
4. ✅ 邀请团队成员
5. ✅ 团队成员克隆项目并开始开发

## ❓ 常见问题

### Q1：脚本执行失败

**问题**：PowerShell提示"无法加载文件，因为在此系统上禁止运行脚本"

**解决**：
```powershell
# 以管理员身份运行PowerShell
Set-ExecutionPolicy RemoteSigned -Scope CurrentUser

# 然后重新运行脚本
.\setup-git.ps1
```

### Q2：推送失败

**问题**：提示"Authentication failed"

**解决**：
1. 检查用户名和密码是否正确
2. 如果使用GitHub，使用Personal Access Token：
   - 访问 https://github.com/settings/tokens
   - 生成新Token
   - 使用Token代替密码

### Q3：端口冲突

**问题**：8083端口被占用

**解决**：
1. 修改 `pom.xml` 中的端口号
2. 或停止占用8083端口的程序

### Q4：数据库连接失败

**问题**：无法连接到数据库

**解决**：
1. 检查MySQL服务是否启动
2. 检查 `db.properties` 配置
3. 确认数据库已创建
4. 检查防火墙设置

## 📞 获取帮助

如果遇到问题：

1. 查看 `README.md` - 项目详细说明
2. 查看 `CONTRIBUTING.md` - 开发规范
3. 查看GitHub Issues - 已知问题
4. 联系项目负责人

---

祝您协作愉快！🎉
