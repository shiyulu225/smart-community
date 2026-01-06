@echo off
curl -X PUT -H "Content-Type: application/x-www-form-urlencoded" -d "nickname=testuser&phone=13800138000" http://localhost:8083/SmartCommunityServicePlatform/api/profile/update
pause