# 登录获取token
$loginResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/users/login" -Method POST -ContentType "application/json" -Body '{"username":"admin","password":"123456"}' -UseBasicParsing
Write-Host "登录响应:"
$loginResponse.Content

# 解析token
$loginResult = $loginResponse.Content | ConvertFrom-Json
if ($loginResult.code -eq 200) {
    $token = $loginResult.data.token
    Write-Host "\nToken: $token"
    
    # 测试添加公告
    Write-Host "\n测试添加公告:"
    $testAddResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement/test-add" -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    $testAddResponse.Content
    
    # 获取公告列表
    Write-Host "\n获取公告列表:"
    $announcementResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement" -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    $announcementResponse.Content
}
