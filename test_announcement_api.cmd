@echo off
echo 开始测试公告列表API...

set BASE_URL=http://localhost:8083/SmartCommunityServicePlatform
set LOGIN_URL=%BASE_URL%/api/users/login
set ANNOUNCEMENT_URL=%BASE_URL%/api/messages/announcement

REM 1. 登录系统获取JWT Token
echo.
echo 1. 正在登录系统...
curl -X POST -H "Content-Type: application/json" -d "{\"username\": \"admin\", \"password\": \"123456\"}" %LOGIN_URL%

REM 2. 提示用户手动输入Token
echo.
echo 2. 请复制上面登录响应中的token值，粘贴到下方并按回车：
set /p TOKEN=输入Token: 

REM 3. 使用Token调用公告列表API
echo.
echo 3. 正在调用公告列表API...
curl -X GET -H "Authorization: Bearer %TOKEN%" %ANNOUNCEMENT_URL%

echo.
echo 测试完成！