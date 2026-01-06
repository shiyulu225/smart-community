# 测试公告API的PowerShell脚本

# 配置服务器地址
$serverUrl = "http://localhost:8083/SmartCommunityServicePlatform"

Write-Host "=== 测试公告API功能 ==="
Write-Host ""

# 1. 获取JWT Token - 使用物业管理员账号
Write-Host "1. 获取JWT Token（物业管理员）..."
$loginData = @{"username"="property_admin";"password"="password123"}
$loginJson = ConvertTo-Json $loginData

$loginResponse = Invoke-WebRequest -Uri "$serverUrl/api/auth/login" -Method POST -Body $loginJson -ContentType "application/json" -UseBasicParsing
$loginResult = $loginResponse.Content | ConvertFrom-Json

if ($loginResponse.StatusCode -eq 200 -and $loginResult.code -eq 0) {
    $token = $loginResult.data
    Write-Host "✅ Token获取成功: $token" -ForegroundColor Green
} else {
    Write-Host "❌ Token获取失败: $($loginResponse.StatusCode) - $($loginResponse.Content)" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 2. 测试添加公告
Write-Host "2. 测试添加公告..."
try {
    $addResponse = Invoke-WebRequest -Uri "$serverUrl/api/messages/announcement/test-add" -Method GET -Headers @{"Authorization"="Bearer $token"} -UseBasicParsing
    $addResult = $addResponse.Content | ConvertFrom-Json
    
    if ($addResponse.StatusCode -eq 200 -and $addResult.code -eq 0) {
        Write-Host "✅ 公告添加成功: $($addResult.message)" -ForegroundColor Green
    } else {
        Write-Host "❌ 公告添加失败: $($addResponse.StatusCode) - $($addResponse.Content)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ 公告添加请求异常: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 3. 获取公告列表
Write-Host "3. 获取公告列表..."
try {
    $listResponse = Invoke-WebRequest -Uri "$serverUrl/api/messages/announcement?type=1" -Method GET -Headers @{"Authorization"="Bearer $token"} -UseBasicParsing
    $listResult = $listResponse.Content | ConvertFrom-Json
    
    if ($listResponse.StatusCode -eq 200 -and $listResult.code -eq 0) {
        $announcementCount = $listResult.data.Count
        Write-Host "✅ 公告列表获取成功，共 $announcementCount 条公告" -ForegroundColor Green
        if ($announcementCount -gt 0) {
            Write-Host "   最新公告: $($listResult.data[0].title)" -ForegroundColor Yellow
        }
    } else {
        Write-Host "❌ 公告列表获取失败: $($listResponse.StatusCode) - $($listResponse.Content)" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ 公告列表请求异常: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== 测试完成 ==="