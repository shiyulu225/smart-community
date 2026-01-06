# 登录获取token
$loginBody = @{username = "admin"; password = "123456"}
$loginResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/users/login" -Method POST -ContentType "application/json" -Body ($loginBody | ConvertTo-Json) -UseBasicParsing
$loginResponse.StatusCode | Out-File -FilePath login_status.txt
$loginResponse.Content | Out-File -FilePath login_response.txt

# 解析token
$loginResult = $loginResponse.Content | ConvertFrom-Json
if ($loginResult.code -eq 200) {
    $token = $loginResult.data.token
    $token | Out-File -FilePath token.txt
    
    # 测试添加公告
    $testAddResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement/test-add" -Method GET -Headers @{Authorization = "Bearer $token"} -UseBasicParsing
    Write-Host "添加公告状态码: $($testAddResponse.StatusCode)"
    Write-Host "添加公告响应内容: $($testAddResponse.Content)"
    $testAddResponse.StatusCode | Out-File -FilePath test_add_status.txt
    $testAddResponse.Content | Out-File -FilePath test_add_response.txt
    
    # 获取公告列表
    $announcementResponse = Invoke-WebRequest -Uri "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement" -Method GET -Headers @{Authorization = "Bearer $token"} -UseBasicParsing
    Write-Host "获取公告列表状态码: $($announcementResponse.StatusCode)"
    Write-Host "获取公告列表响应内容: $($announcementResponse.Content)"
    $announcementResponse.StatusCode | Out-File -FilePath announcement_status.txt
    $announcementResponse.Content | Out-File -FilePath announcement_response.txt
}