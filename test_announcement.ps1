# 测试公告API的PowerShell脚本

Write-Host "=== 测试公告API ==="
Write-Host ""

# 1. 登录获取Token
Write-Host "1. 登录获取Token..."
try {
    $loginResponse = Invoke-WebRequest -Uri 'http://localhost:8083/SmartCommunityServicePlatform/api/users/login' `
        -Method POST `
        -ContentType 'application/json' `
        -Body '{"username": "admin", "password": "123456"}' `
        -UseBasicParsing
    
    Write-Host "   登录状态码: $($loginResponse.StatusCode)"
    
    if ($loginResponse.StatusCode -eq 200) {
        $loginData = $loginResponse.Content | ConvertFrom-Json
        $token = $loginData.data.token
        Write-Host "   Token获取成功: $token"
        Write-Host ""
        
        # 2. 测试添加公告
        Write-Host "2. 测试添加公告..."
        try {
            $addResponse = Invoke-WebRequest -Uri 'http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement/test-add' `
                -Method GET `
                -Headers @{Authorization = "Bearer $token"} `
                -UseBasicParsing
            
            Write-Host "   添加状态码: $($addResponse.StatusCode)"
            Write-Host "   添加响应内容: $($addResponse.Content)"
            Write-Host ""
        } catch {
            Write-Host "   添加公告失败: $($_.Exception.Message)"
            Write-Host ""
        }
        
        # 3. 获取公告列表
        Write-Host "3. 获取公告列表..."
        try {
            $listResponse = Invoke-WebRequest -Uri 'http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement' `
                -Method GET `
                -Headers @{Authorization = "Bearer $token"} `
                -UseBasicParsing
            
            Write-Host "   列表状态码: $($listResponse.StatusCode)"
            Write-Host "   列表响应内容: $($listResponse.Content)"
            Write-Host ""
        } catch {
            Write-Host "   获取公告列表失败: $($_.Exception.Message)"
            Write-Host ""
        }
    } else {
        Write-Host "   登录失败，响应内容: $($loginResponse.Content)"
        Write-Host ""
    }
} catch {
    Write-Host "   登录请求失败: $($_.Exception.Message)"
    Write-Host ""
}

Write-Host "=== 测试完成 ==="