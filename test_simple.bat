@echo off
echo === Simple Test ===

REM 设置基础URL
set BASE_URL=http://localhost:8083/SmartCommunityServicePlatform

REM 测试登录
curl -X POST %BASE_URL%/api/users/login -H "Content-Type: application/json" -d "{\"username\":\"resident001\",\"password\":\"password123\"}"

echo.
echo === Test Complete ===