@echo off
setlocal

echo 测试个人资料更新功能...

REM 登录获取token
curl -X POST http://localhost:8083/api/users/login -H "Content-Type: application/json" -d "{\"username\":\"admin001\",\"password\":\"admin123\"}" > login_response.txt

echo 登录响应:
type login_response.txt
echo.

REM 提取token
for /f "tokens=2 delims=:,
{\"}" %%a in (login_response.txt) do (
    if "%%~a" equ "token" set TOKEN=%%~b
)

set TOKEN=%TOKEN: =%
echo 提取的token: %TOKEN%
echo.

REM 测试个人资料更新
echo 测试个人资料更新...
curl -X PUT http://localhost:8083/api/users/profile -H "Content-Type: application/json" -H "Authorization: Bearer %TOKEN%" -d "{\"nickname\":\"testuser\",\"phone\":\"13800138002\"}" > profile_response.txt

echo 个人资料更新响应:
type profile_response.txt
echo.

del login_response.txt profile_response.txt
echo 测试完成！
pause
