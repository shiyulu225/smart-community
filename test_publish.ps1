# 设置API URL
$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
$publishUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement"
$listUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement"

Write-Host "Testing publish announcement..."
Write-Host "1. Logging in..."

# 登录请求
$loginBody = ConvertTo-Json @{username="admin"; password="123456"}
$loginResponse = Invoke-WebRequest -Uri $loginUrl -Method POST -ContentType "application/json" -Body $loginBody -UseBasicParsing
Write-Host "Login response: " $loginResponse.Content
$loginData = $loginResponse.Content | ConvertFrom-Json

if ($loginData.code -eq 200) {
    $token = $loginData.data.token
    Write-Host "Token: $token"
    
    # 发布公告
    Write-Host "2. Publishing announcement..."
    $publishBody = ConvertTo-Json @{
        title = "测试公告"
        content = "这是一个测试公告内容"
        status = 1
    }
    $headers = @{Authorization="Bearer $token"}
    
    $publishResponse = Invoke-WebRequest -Uri $publishUrl -Method POST -ContentType "application/json" -Body $publishBody -Headers $headers -UseBasicParsing
    Write-Host "Publish response: " $publishResponse.Content
    
    # 查询公告列表
    Write-Host "3. Getting announcement list..."
    $listResponse = Invoke-WebRequest -Uri $listUrl -Method GET -Headers $headers -UseBasicParsing
    Write-Host "List response: " $listResponse.Content
}
