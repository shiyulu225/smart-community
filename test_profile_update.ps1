# 个人资料更新测试脚本
$ErrorActionPreference = "Stop"

# 配置
$baseUrl = "http://localhost:8083/SmartCommunityServicePlatform"
$loginUrl = "$baseUrl/api/login"
$profileUrl = "$baseUrl/api/profile/update"
$username = "resident001"
$password = "123456"

Write-Host "=== 个人资料更新测试 ===" -ForegroundColor Cyan

# 1. 登录获取JWT令牌
Write-Host "\n1. 登录获取JWT令牌..." -ForegroundColor Green
try {
    $loginResponse = Invoke-RestMethod -Uri $loginUrl -Method POST -ContentType "application/json" -Body (ConvertTo-Json @{ username = $username; password = $password })
    Write-Host "登录成功!" -ForegroundColor Green
    Write-Host "登录响应: " -NoNewline
    Write-Host ($loginResponse | ConvertTo-Json -Depth 5)
    
    # 提取令牌
    $token = $loginResponse.data.token
    if (-not $token) {
        throw "未从登录响应中获取到令牌"
    }
    Write-Host "提取到令牌: $token" -ForegroundColor Green
} catch {
    Write-Host "登录失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "响应详情: $($_.Exception.Response)" -ForegroundColor Red
    exit 1
}

# 2. 获取当前用户信息
Write-Host "\n2. 获取当前用户信息..." -ForegroundColor Green
try {
    $userInfoUrl = "$baseUrl/api/user/info"
    $userInfoResponse = Invoke-RestMethod -Uri $userInfoUrl -Method GET -Headers @{ "Authorization" = "Bearer $token" } -ContentType "application/json"
    Write-Host "获取用户信息成功!" -ForegroundColor Green
    Write-Host "用户信息: " -NoNewline
    Write-Host ($userInfoResponse | ConvertTo-Json -Depth 10)
} catch {
    Write-Host "获取用户信息失败: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "响应详情: $($_.Exception.Response)" -ForegroundColor Red
}

# 3. 测试个人资料更新
Write-Host "\n3. 测试个人资料更新..." -ForegroundColor Green

# 构建更新请求体
$updateData = @{
    username = $username;
    phone = "13800138000";
    email = "test@example.com";
    realName = "测试用户";
    gender = "1";
    address = "测试地址";
    avatar = "";
    serviceType = "";
    serviceScope = "";
    contactPerson = "";
    contactPhone = "";
    version = 0
}

Write-Host "更新数据: " -NoNewline
Write-Host ($updateData | ConvertTo-Json -Depth 5)

try {
    $profileResponse = Invoke-RestMethod -Uri $profileUrl -Method POST -Headers @{ "Authorization" = "Bearer $token" } -ContentType "application/json" -Body (ConvertTo-Json $updateData)
    Write-Host "\n更新成功!" -ForegroundColor Green
    Write-Host "更新响应: " -NoNewline
    Write-Host ($profileResponse | ConvertTo-Json -Depth 5)
} catch {
    Write-Host "\n更新失败: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode
        $statusDescription = $_.Exception.Response.StatusDescription
        Write-Host "HTTP状态: $statusCode $statusDescription" -ForegroundColor Red
        
        try {
            $responseContent = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($responseContent)
            $responseBody = $reader.ReadToEnd()
            Write-Host "响应内容: $responseBody" -ForegroundColor Red
        } catch {
            Write-Host "无法读取响应内容: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
    exit 1
}

Write-Host "\n=== 测试完成 ===" -ForegroundColor Cyan