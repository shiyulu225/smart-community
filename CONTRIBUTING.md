# 贡献指南 (Contributing Guide)

感谢您对智慧社区服务平台的关注！本文档将指导您如何参与项目开发。

## 📋 目录

- [环境准备](#环境准备)
- [开发流程](#开发流程)
- [代码规范](#代码规范)
- [提交规范](#提交规范)
- [测试指南](#测试指南)
- [问题反馈](#问题反馈)

## 环境准备

### 1. 克隆项目

```bash
git clone https://github.com/your-username/SmartCommunityServicePlatform.git
cd SmartCommunityServicePlatform
```

### 2. 配置开发环境

#### 安装JDK
```bash
# 检查Java版本
java -version
# 需要JDK 8或更高版本
```

#### 安装Maven
```bash
# 检查Maven版本
mvn -version
# 需要Maven 3.6或更高版本
```

#### 安装MySQL
```bash
# 启动MySQL服务
net start mysql

# 创建数据库
mysql -u root -p
CREATE DATABASE smart_community CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 配置数据库连接
编辑 `src/main/resources/config/db.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/smart_community
db.username=root
db.password=your_password
```

### 3. 安装IDE插件

#### IntelliJ IDEA
- 安装Maven Helper插件
- 安装Git Integration插件

#### Eclipse
- 安装M2Eclipse插件
- 安装EGit插件

## 开发流程

### 1. 创建功能分支

```bash
# 拉取最新代码
git pull origin master

# 创建功能分支
git checkout -b feature/your-feature-name

# 或者创建bug修复分支
git checkout -b bugfix/your-bugfix
```

### 2. 开发新功能

#### 2.1 编写代码

遵循项目结构和代码规范（见[代码规范](#代码规范)章节）。

#### 2.2 本地测试

```bash
# 运行项目
mvn cargo:run

# 或运行测试
mvn test
```

#### 2.3 查看修改

```bash
# 查看修改状态
git status

# 查看具体修改
git diff
```

### 3. 提交代码

#### 3.1 添加修改的文件

```bash
# 添加所有修改
git add .

# 或添加特定文件
git add path/to/file.java
```

#### 3.2 提交修改

```bash
# 提交并添加描述
git commit -m "feat(activity): add QR code generation for check-in"
```

提交信息规范见[提交规范](#提交规范)章节。

### 4. 推送代码

```bash
# 推送功能分支
git push -u origin feature/your-feature-name
```

### 5. 创建Pull Request

1. 访问GitHub/GitLab项目页面
2. 点击"New Pull Request"或"Create Merge Request"
3. 选择源分支：`feature/your-feature-name`
4. 选择目标分支：`master`
5. 填写PR描述：
   - 功能说明
   - 测试情况
   - 相关Issue
6. 提交PR

### 6. 代码审查

- 其他团队成员会审查您的代码
- 根据反馈进行修改
- 修改后推送更新：
  ```bash
  git add .
  git commit -m "fix: address code review feedback"
  git push
  ```

### 7. 合并代码

- 审查通过后，由维护者合并代码
- 合并后删除功能分支：
  ```bash
  git checkout master
  git pull origin master
  git branch -d feature/your-feature-name
  ```

## 代码规范

### Java代码规范

#### 命名规范

```java
// 类名：大驼峰命名法
public class ActivityService { }

// 方法名：小驼峰命名法
public void getActivityById() { }

// 变量名：小驼峰命名法
private String activityName;

// 常量：全大写，下划线分隔
private static final int MAX_SIZE = 100;
```

#### 注释规范

```java
/**
 * 活动服务类
 * 提供活动的增删改查功能
 * 
 * @author 作者名
 * @since 1.0.0
 */
public class ActivityService {
    
    /**
     * 根据ID获取活动信息
     * 
     * @param activityId 活动ID
     * @return 活动对象
     * @throws SQLException 数据库异常
     */
    public Activity getActivityById(int activityId) throws SQLException {
        // 单行注释：说明代码逻辑
        Activity activity = activityDAO.findById(activityId);
        return activity;
    }
}
```

#### 异常处理

```java
try {
    // 业务逻辑
} catch (SQLException e) {
    logger.error("数据库操作失败", e);
    throw new RuntimeException("系统错误，请联系管理员");
}
```

### SQL规范

```sql
-- 表名：小写，下划线分隔
CREATE TABLE activity (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 字段名：小写，下划线分隔
SELECT activity_id, activity_name FROM activity;

-- 使用参数化查询，防止SQL注入
SELECT * FROM activity WHERE id = ?;
```

### HTML/CSS/JavaScript规范

#### HTML规范

```html
<!-- 使用语义化标签 -->
<section class="activity-list">
    <h2>活动列表</h2>
    <article class="activity-item">
        <!-- 内容 -->
    </article>
</section>
```

#### CSS规范

```css
/* 使用BEM命名规范 */
.activity-list { }

.activity-list__item { }

.activity-list__item--active { }

/* 使用CSS变量 */
:root {
    --primary-color: #007bff;
}
```

#### JavaScript规范

```javascript
// 使用const和let，避免var
const activityId = 29;
let activityName = '社区活动';

// 使用箭头函数
const loadActivity = (id) => {
    // 逻辑
};

// 添加注释
// 加载活动详情
function getActivityDetails(id) {
    // 实现
}
```

## 提交规范

### 提交信息格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### 类型（type）

- `feat`: 新功能
- `fix`: Bug修复
- `docs`: 文档更新
- `style`: 代码格式调整（不影响功能）
- `refactor`: 重构（既不是新功能也不是修复）
- `perf`: 性能优化
- `test`: 测试相关
- `chore`: 构建/工具相关
- `revert`: 回退之前的提交

### 范围（scope）

范围指明提交影响的模块，例如：
- `activity`: 活动模块
- `user`: 用户模块
- `auth`: 认证模块
- `db`: 数据库
- `api`: API接口

### 主题（subject）

- 简洁描述，不超过50个字符
- 使用祈使句
- 首字母小写
- 不以句号结尾

### 正文（body）

- 详细描述提交内容
- 说明修改原因
- 列出主要变更
- 每行不超过72个字符

### 页脚（footer）

- 关联Issue：`Closes #123` 或 `Fixes #456`
- 破坏性变更：`BREAKING CHANGE:`

### 提交示例

#### 新功能

```
feat(activity): add QR code generation for check-in

- Implement QR code generation API endpoint
- Add JWT filter exemption for QR code
- Create QR code display pages
- Support QR code download and print

Closes #123
```

#### Bug修复

```
fix(user): resolve login token expiration issue

- Fix token validation logic
- Update token expiration time to 24 hours
- Add proper error messages

Fixes #456
```

#### 文档更新

```
docs: update README with new features

- Add QR code generation section
- Update installation guide
- Add troubleshooting section
```

## 测试指南

### 单元测试

```java
@Test
public void testGetActivityById() {
    // 准备测试数据
    int activityId = 1;
    
    // 执行测试
    Activity activity = activityService.getActivityById(activityId);
    
    // 验证结果
    assertNotNull(activity);
    assertEquals(activityId, activity.getId());
}
```

### 集成测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=ActivityServiceTest

# 运行特定测试方法
mvn test -Dtest=ActivityServiceTest#testGetActivityById
```

### 手动测试

#### 测试清单

- [ ] 功能正常工作
- [ ] 边界情况处理正确
- [ ] 错误提示友好
- [ ] 日志记录完整
- [ ] 性能符合要求
- [ ] 兼容主流浏览器

## 问题反馈

### 报告Bug

使用GitHub Issues报告Bug，请包含：

1. **Bug描述**
   - 清晰描述问题
   - 复现步骤
   - 预期行为
   - 实际行为

2. **环境信息**
   - 操作系统
   - 浏览器版本
   - JDK版本
   - Maven版本

3. **日志信息**
   - 相关错误日志
   - 堆栈跟踪

4. **截图/录屏**
   - 如果可能，提供截图或录屏

### 功能建议

1. 清晰描述建议的功能
2. 说明使用场景
3. 提供可能的实现方案
4. 讨论技术可行性

### Pull Request检查清单

提交PR前，请确认：

- [ ] 代码通过编译
- [ ] 所有测试通过
- [ ] 遵循代码规范
- [ ] 添加必要的注释
- [ ] 更新相关文档
- [ ] 提交信息符合规范
- [ ] PR描述清晰完整

## 开发工具推荐

### IDE

- **IntelliJ IDEA**（推荐）
- **Eclipse**
- **VS Code**（前端开发）

### 数据库工具

- **MySQL Workbench**
- **Navicat**
- **DBeaver**

### API测试工具

- **Postman**
- **cURL**

### Git工具

- **GitKraken**
- **SourceTree**
- **GitHub Desktop**

## 常见问题

### Q: 如何解决合并冲突？

```bash
# 1. 拉取最新代码
git pull origin master

# 2. 如果有冲突，手动解决
# 编辑冲突文件，保留需要的代码

# 3. 标记冲突已解决
git add .

# 4. 提交合并
git commit -m "resolve conflicts"

# 5. 推送
git push
```

### Q: 如何回退提交？

```bash
# 撤销最后一次提交（保留修改）
git reset --soft HEAD~1

# 撤销最后一次提交（丢弃修改）
git reset --hard HEAD~1

# 回退到指定提交
git reset --hard <commit-hash>
```

### Q: 如何查看提交历史？

```bash
# 查看提交历史
git log --oneline

# 查看图形化历史
git log --graph --oneline --all

# 查看某次提交的详情
git show <commit-hash>
```

## 联系方式

- **项目负责人**：石雨露，颜榕，倪君怡
- **邮箱**：1926596027@qq.com
- **GitHub**：[https://github.com/your-username/SmartCommunityServicePlatform]

---

再次感谢您的贡献！🎉
