# 使用PowerShell测试个人资料更新功能

# 登录获取token
Write-Host "=== 登录获取token ==="
$loginParams = @{
    Uri = "http://localhost:8083/api/users/login"
    Method = "POST"
    ContentType = "application/json"
    Body = '{"username":"admin001","password":"admin123"}'
}

$loginResponse = Invoke-WebRequest @loginParams
$loginResult = $loginResponse.Content | ConvertFrom-Json

Write-Host "登录响应:"
$loginResult | ConvertTo-Json
Write-Host ""

# 提取token
$token = $loginResult.data.token
Write-Host "提取的token: $token"
Write-Host ""

# 测试个人资料更新
Write-Host "=== 测试个人资料更新 ==="
$updateParams = @{
    Uri = "http://localhost:8083/api/users/profile"
    Method = "PUT"
    ContentType = "application/json"
    Headers = @{
        "Authorization" = "Bearer $token"
    }
    Body = '{"nickname":"testuser","phone":"13800138002"}'
}

$updateResponse = Invoke-WebRequest @updateParams
$updateResult = $updateResponse.Content | ConvertFrom-Json

Write-Host "个人资料更新响应:"
$updateResult | ConvertTo-Json
Write-Host ""

Write-Host "=== 测试完成 ==="
