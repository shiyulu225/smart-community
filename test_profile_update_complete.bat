@echo off

REM 登录获取JWT令牌
echo 正在登录获取JWT令牌...
curl -X POST -H "Content-Type: application/x-www-form-urlencoded" -d "username=resident001&password=123456" http://localhost:8083/SmartCommunityServicePlatform/api/login > login_response.txt

echo 登录响应:
cat login_response.txt

REM 从登录响应中提取JWT令牌
set JWT_TOKEN=
for /f "tokens=3 delims=," %%a in ('findstr "token" login_response.txt') do (
  set TOKEN_LINE=%%a
)
for /f "tokens=2 delims=:" %%a in ("%TOKEN_LINE%") do (
  set JWT_TOKEN=%%~a
)
set JWT_TOKEN=%JWT_TOKEN:~1,-2%

echo 提取的JWT令牌: %JWT_TOKEN%

REM 使用获取的令牌执行个人资料更新
echo 正在执行个人资料更新...
curl -X PUT -H "Content-Type: application/x-www-form-urlencoded" -H "Authorization: Bearer %JWT_TOKEN%" -d "nickname=testuser&phone=13800138000" http://localhost:8083/SmartCommunityServicePlatform/api/users/profile

pause