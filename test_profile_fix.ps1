# 测试登录功能和个人资料更新功能

# 登录API URL
$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
# 个人资料API URL
$profileUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/profile"

# 登录凭证
$loginBody = @{
    username = "resident001"
    password = "123456"
}

Write-Host "正在测试登录功能..."

# 发送登录请求
$loginResponse = Invoke-RestMethod -Uri $loginUrl -Method Post -ContentType "application/json" -Body ($loginBody | ConvertTo-Json)

# 检查登录是否成功
if ($loginResponse.code -eq 200) {
    Write-Host "登录成功！"
    $token = $loginResponse.data.token
    Write-Host "获取到的JWT Token: $token"
    
    # 设置请求头
    $headers = @{
        "Authorization" = "Bearer $token"
    }
    
    # 个人资料更新请求体
    $profileBody = @{
        nickname = "测试用户"
        phone = "13800138000"
    }
    
    Write-Host "\n正在测试个人资料更新功能..."
    
    # 发送个人资料更新请求
    try {
        $profileResponse = Invoke-RestMethod -Uri $profileUrl -Method Put -Headers $headers -ContentType "application/json" -Body ($profileBody | ConvertTo-Json)
        
        if ($profileResponse.code -eq 200) {
            Write-Host "个人资料更新成功！"
            Write-Host "响应内容: $($profileResponse | ConvertTo-Json -Depth 10)"
        } else {
            Write-Host "个人资料更新失败: $($profileResponse.message)"
        }
    } catch {
        Write-Host "个人资料更新请求失败: $_"
    }
} else {
    Write-Host "登录失败: $($loginResponse.message)"
}