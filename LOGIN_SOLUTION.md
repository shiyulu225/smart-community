# 登录问题解决方案

## 问题描述
- JWT令牌已过期
- 登录失败，状态码401
- 响应内容：{"code":401,"message":"用户不存在","data":null}

## 原因分析
1. 数据库中可能没有默认用户
2. 密码不正确
3. JWT令牌过期时间设置过短

## 解决方案

### 方案1：使用正确的默认账号

根据数据库脚本，系统默认账号如下：

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| `admin` | `admin123` | 管理员 | 物业超级管理员 |
| `resident001` | `abc123` | 居民 | 测试居民账号 |
| `property001` | `def456` | 物业 | 物业管理员 |

**注意**：密码不是 `123456`，而是上面表格中显示的密码！

### 方案2：执行SQL脚本插入测试用户

执行以下SQL脚本插入测试用户：

```sql
-- 文件位置：src/main/resources/insert_test_users.sql
-- 在MySQL中执行此脚本
```

或者使用Java程序执行：

```bash
# 编译并运行测试程序
mvn test-compile
java -cp "target/test-classes;target/classes;target/SmartCommunityServicePlatform/WEB-INF/lib/*" com.smartcommunity.test.TestLogin
```

### 方案3：直接在浏览器中测试

访问登录页面：http://localhost:8083/SmartCommunityServicePlatform/login.html

使用以下账号测试：
1. 用户名：`admin`，密码：`admin123`
2. 用户名：`resident001`，密码：`abc123`
3. 用户名：`property001`，密码：`def456`

### 方案4：检查数据库

如果以上方案都不行，检查数据库：

```sql
-- 查看所有用户
SELECT id, username, real_name, phone, role, status FROM user;

-- 查看admin用户
SELECT * FROM user WHERE username = 'admin';
```

## 测试结果

运行测试程序后的预期结果：

```
=== 测试登录功能 ===

测试 管理员账号:
  用户名: admin
  密码: admin123
  请求体: {"username":"admin","password":"admin123"}
  响应码: 200
  响应内容: {"code":200,"message":"操作成功","data":{...}}
  ✅ 登录成功！
  用户ID: 6
  用户名: admin
  真实姓名: 管理员
  角色: 2
  Token前20位: eyJhbGciOiJIUzUxMiJ9.eyJyb2xlIjoy...
```

## 常见问题

### Q1: 为什么密码是 admin123 而不是 123456？
A: 数据库脚本中设置的是 admin123，这是系统的默认密码。

### Q2: 如何修改密码？
A: 需要实现修改密码功能，或者直接在数据库中更新：

```sql
UPDATE user SET password = 'e10adc3949ba59abbe56e057f20f883e', salt = '123456' 
WHERE username = 'admin';
```

### Q3: JWT令牌为什么会过期？
A: 检查JWTUtil中的过期时间设置，通常设置为24小时或更长。

## 快速解决步骤

1. 打开浏览器访问：http://localhost:8083/SmartCommunityServicePlatform/login.html
2. 输入用户名：`admin`
3. 输入密码：`admin123`（注意不是123456！）
4. 点击登录
5. 如果成功，会跳转到首页并显示用户信息

## 测试二维码功能

登录成功后，访问二维码页面：
http://localhost:8083/SmartCommunityServicePlatform/activity-qrcode.html

输入活动ID（例如：29）并生成二维码。
