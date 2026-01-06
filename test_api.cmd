@echo off
setlocal

echo Testing API endpoints...
echo.

REM 定义API URL
set LOGIN_URL=http://localhost:8083/SmartCommunityServicePlatform/api/users/login
set ANNOUNCEMENT_URL=http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement

echo Step 1: Login to get token
echo ------------------------
curl -X POST -H "Content-Type: application/json" -d "{\"username\": \"admin\", \"password\": \"123456\"}" %LOGIN_URL%

echo.
echo Step 2: Get announcement list
echo -----------------------------
echo Please enter the token from the login response above:
set /p TOKEN=
echo.

if defined TOKEN (
    curl -X GET -H "Authorization: Bearer %TOKEN%" %ANNOUNCEMENT_URL%
) else (
    echo No token provided. Skipping announcement list test.
)

echo.
echo Test completed!
