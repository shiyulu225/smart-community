@echo off
setlocal enabledelayedexpansion

rem 测试登录功能
set SERVER_URL=http://localhost:8083/SmartCommunityServicePlatform
set LOGIN_ENDPOINT=%SERVER_URL%/api/users/login
set USERNAME=resident001
set PASSWORD=password

echo 正在测试登录功能...
echo 服务器URL: %SERVER_URL%
echo 登录接口: %LOGIN_ENDPOINT%
echo 用户名: %USERNAME%
echo 密码: %PASSWORD%
echo.

rem 发送登录请求
curl -X POST -H "Content-Type: application/json" -d "{\"username\":\"%USERNAME%\",\"password\":\"%PASSWORD%\"}" %LOGIN_ENDPOINT%

if %ERRORLEVEL% neq 0 (
    echo.
    echo 登录请求失败
) else (
    echo.
    echo 登录请求发送成功
)

echo.
echo 测试完成
pause
