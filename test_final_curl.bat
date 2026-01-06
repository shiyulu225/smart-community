@echo off
echo === 测试开始 ===

set BASE_URL=http://localhost:8083/SmartCommunityServicePlatform

echo.
echo 1. 测试登录接口...
curl -X POST %BASE_URL%/api/users/login ^
-H "Content-Type: application/json" ^
-d "{\"username\": \"resident001\", \"password\": \"password123\"}"

echo.
echo 2. 测试个人资料更新接口（使用固定Token）...
set TOKEN=eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzY2MzcyNDQ0LCJleHAiOjE3NjYzNzYwNDR9.RPz1YwP5c7Fd7L2sJf8e1lQ2r3tU4v5y6b7n8m9k0J1H2G3F4E5D6C7B8A9Z0Y1X2W3V4U

curl -X PUT %BASE_URL%/api/users/profile ^
-H "Authorization: Bearer %TOKEN%" ^
-H "Content-Type: application/json" ^
-d "{\"nickname\": \"测试昵称\", \"phone\": \"13800138002\"}"

echo.
echo === 测试结束 ===