# 基本的API测试脚本
$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
$publishUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement"

Write-Host "1. 登录获取token"
$loginBody = '{"username":"admin","password":"123456"}'
$loginResponse = Invoke-WebRequest -Uri $loginUrl -Method POST -ContentType "application/json" -Body $loginBody -UseBasicParsing
Write-Host "登录响应: " $loginResponse.Content

# 提取token
$token = $loginResponse.Content -replace '.*"token":"([^"]+)".*', '$1'
Write-Host "提取的token: $token"

if ($token -ne $loginResponse.Content) {
    Write-Host "2. 发布测试公告"
    $publishBody = '{"title":"测试公告","content":"这是测试内容","status":1}'
    $headers = @{"Authorization" = "Bearer $token"}
    $publishResponse = Invoke-WebRequest -Uri $publishUrl -Method POST -ContentType "application/json" -Body $publishBody -Headers $headers -UseBasicParsing
    Write-Host "发布响应: " $publishResponse.Content
    
    Write-Host "3. 获取公告列表"
    $listResponse = Invoke-WebRequest -Uri $publishUrl -Method GET -Headers $headers -UseBasicParsing
    Write-Host "列表响应: " $listResponse.Content
}
