$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
$testAddUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement/test-add"
$announcementUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement"

# 登录获取token
$loginBody = @{"username" = "admin"; "password" = "123456"}
Write-Host "正在登录..."
$loginResponse = Invoke-WebRequest -Uri $loginUrl -Method POST -ContentType "application/json" -Body ($loginBody | ConvertTo-Json) -UseBasicParsing
$loginResult = $loginResponse.Content | ConvertFrom-Json

if ($loginResult.code -eq 200) {
    Write-Host "登录成功！"
    $token = $loginResult.data.token
    Write-Host "Token: $token"
    
    # 测试添加公告
    Write-Host "\n正在测试添加公告..."
    $testAddResponse = Invoke-WebRequest -Uri $testAddUrl -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    Write-Host "测试添加公告响应状态: $($testAddResponse.StatusCode)"
    Write-Host "测试添加公告响应内容: $($testAddResponse.Content)"
    
    # 获取公告列表
    Write-Host "\n正在获取公告列表..."
    $announcementResponse = Invoke-WebRequest -Uri $announcementUrl -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    Write-Host "获取公告列表响应状态: $($announcementResponse.StatusCode)"
    Write-Host "获取公告列表响应内容: $($announcementResponse.Content)"
    
    $announcementResult = $announcementResponse.Content | ConvertFrom-Json
    
    if ($announcementResult.code -eq 200) {
        Write-Host "\n获取公告列表成功！"
        $announcements = $announcementResult.data
        Write-Host "公告数量: $($announcements.Count)"
        
        if ($announcements.Count -gt 0) {
            Write-Host "\n第一个公告信息:"
            Write-Host "ID: $($announcements[0].id)"
            Write-Host "标题: $($announcements[0].title)"
            Write-Host "内容: $($announcements[0].content)"
            Write-Host "创建时间: $($announcements[0].createTime)"
        } else {
            Write-Host "\n警告：公告列表仍然为空！"
        }
    } else {
        Write-Host "\n获取公告列表失败！错误信息: $($announcementResult.message)"
    }
} else {
    Write-Host "登录失败！错误信息: $($loginResult.message)"
}