# 测试登录功能
$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
$loginData = @{
    username = "resident001"
    password = "123456"
}

$loginJson = $loginData | ConvertTo-Json
$loginResponse = Invoke-RestMethod -Uri $loginUrl -Method Post -Body $loginJson -ContentType "application/json"

Write-Host "登录响应:"
$loginResponse | ConvertTo-Json -Depth 10
