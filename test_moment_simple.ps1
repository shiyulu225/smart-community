# 简单测试邻里圈功能的PowerShell脚本

# 设置API URL
$baseUrl = "http://localhost:8081/SmartCommunityServicePlatform"

# 1. 测试发布动态
Write-Host "1. 测试发布动态..."
try {
    $publishUrl = "$baseUrl/api/moments"
    $content = '{"content": "测试动态内容"}'
    $response = Invoke-RestMethod -Uri $publishUrl -Method Post -Body $content -ContentType "application/json" -TimeoutSec 30
    Write-Host "发布动态成功! 响应: $($response | ConvertTo-Json)" -ForegroundColor Green
} catch {
    Write-Host "发布动态失败: $_" -ForegroundColor Red
}

# 2. 测试获取动态列表
Write-Host "\n2. 测试获取动态列表..."
try {
    $getUrl = "$baseUrl/api/moments?pageNum=1&pageSize=10"
    $response = Invoke-RestMethod -Uri $getUrl -Method Get -TimeoutSec 30
    Write-Host "获取动态列表成功! 共 $($response.data.list.Count) 条动态" -ForegroundColor Green
    Write-Host "第一条动态: $($response.data.list[0] | ConvertTo-Json)" -ForegroundColor Cyan
} catch {
    Write-Host "获取动态列表失败: $_" -ForegroundColor Red
}

# 3. 测试前端页面访问
Write-Host "\n3. 测试前端页面访问..."
try {
    $pageUrl = "$baseUrl/neighborhood_circle.html"
    $response = Invoke-WebRequest -Uri $pageUrl -Method Get -TimeoutSec 30
    Write-Host "前端页面访问成功! 状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "页面大小: $($response.RawContentLength) 字节" -ForegroundColor Cyan
} catch {
    Write-Host "前端页面访问失败: $_" -ForegroundColor Red
}
