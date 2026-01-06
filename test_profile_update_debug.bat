@echo off
setlocal

REM 设置变量
set BASE_URL=http://localhost:8083
set LOGIN_URL=%BASE_URL%/api/users/login
set PROFILE_URL=%BASE_URL%/api/users/profile

REM 用户凭证
set USERNAME=admin001
set PASSWORD=admin123

REM 登录获取token
echo 正在登录获取token...
curl -X POST %LOGIN_URL% -H "Content-Type: application/json" -d "{\"username\":\"%USERNAME%\",\"password\":\"%PASSWORD%\"}" > login_response.json

REM 解析token
echo 解析token...
for /f "tokens=2 delims=:,
{\"}" %%a in (login_response.json) do (
    if "%%~a" equ "token" set TOKEN=%%~b
)

set TOKEN=%TOKEN: =%
echo 获取到的token: %TOKEN%

REM 测试个人资料更新
echo 正在测试个人资料更新...
curl -X PUT %PROFILE_URL% -H "Content-Type: application/json" -H "Authorization: Bearer %TOKEN%" -d "{\"username\":\"%USERNAME%\",\"phone\":\"13800138001\"}" > profile_response.json

echo 登录响应:
type login_response.json
echo.
echo 个人资料更新响应:
type profile_response.json

del login_response.json
set /p=按任意键退出...
