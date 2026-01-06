# 测试登录功能和个人资料更新功能

$baseUrl = "http://localhost:8083/SmartCommunityServicePlatform"

# 测试登录
Write-Host "=== 测试登录功能 ==="
try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method Post -ContentType "application/json" -Body '{"username":"resident001","password":"123456"}'
    Write-Host "登录成功！"
    $token = $loginResponse.data.token
    Write-Host "JWT Token: $token"
    
    # 测试个人资料更新
    Write-Host "\n=== 测试个人资料更新功能 ==="
    $headers = @{"Authorization" = "Bearer $token"}
    $profileResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method Put -Headers $headers -ContentType "application/json" -Body '{"nickname":"测试用户","phone":"13800138000"}'
    
    if ($profileResponse.code -eq 200) {
        Write-Host "个人资料更新成功！"
        Write-Host "响应: $($profileResponse | ConvertTo-Json)"
    } else {
        Write-Host "个人资料更新失败: $($profileResponse.message)"
    }
} catch {
    Write-Host "错误: $_"
}