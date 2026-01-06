# 测试脚本：验证个人资料更新修复

# 设置基础URL（包含上下文路径）
$baseUrl = "http://localhost:8083/SmartCommunityServicePlatform"

Write-Host "=== 测试开始 ==="

# 1. 测试登录接口
Write-Host "\n1. 测试登录接口..."
try {
    $loginBody = @{
        username = "resident001"
        password = "password123"
    }
    
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method Post -ContentType "application/json" -Body ($loginBody | ConvertTo-Json)
    Write-Host "✅ 登录成功"
    Write-Host "   Token: $($loginResponse.data.token)"
    Write-Host "   用户信息: $($loginResponse.data.user.username) - $($loginResponse.data.user.role)"
    
    # 保存Token用于后续请求
    $token = $loginResponse.data.token
    $userId = $loginResponse.data.user.id
    
    # 2. 测试个人资料更新接口
    Write-Host "\n2. 测试个人资料更新接口..."
    
    $profileBody = @{
        nickname = "测试昵称"
        phone = "13800138002"
    }
    
    try {
        $profileResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method Put -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -Body ($profileBody | ConvertTo-Json)
        Write-Host "✅ 个人资料更新成功"
        Write-Host "   响应: $($profileResponse | ConvertTo-Json -Depth 2)"
    } catch {
        Write-Host "❌ 个人资料更新失败"
        Write-Host "   错误信息: $($_.Exception.Message)"
        Write-Host "   响应内容: $($_.Response.Content)"
    }
    
} catch {
    Write-Host "❌ 登录失败"
    Write-Host "   错误信息: $($_.Exception.Message)"
    Write-Host "   响应内容: $($_.Response.Content)"
}

Write-Host "\n=== 测试结束 ==="