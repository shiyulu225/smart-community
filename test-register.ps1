# 测试注册API脚本
$url = "http://localhost:8080/SmartCommunityServicePlatform/api/users/register"
$headers = @{"Content-Type" = "application/json"}
$body = @{
    "username" = "testuser"
    "password" = "123456"
    "name" = "测试用户"
    "phone" = "13800138000"
    "role" = 2
} | ConvertTo-Json

Write-Host "发送注册请求..."
Write-Host "URL: $url"
Write-Host "请求体: $body"

$response = Invoke-RestMethod -Uri $url -Method Post -Headers $headers -Body $body -TimeoutSec 30

Write-Host "\n响应状态: " $response.success
Write-Host "响应消息: " $response.msg
Write-Host "用户ID: " $response.data