# 测试动态发布功能的PowerShell脚本

# 测试发布动态
function Test-PublishMoment {
    Write-Host "测试发布动态..."
    
    $url = "http://localhost:8081/SmartCommunityServicePlatform/api/moments"
    $content = @{ content = "测试动态内容" }
    $json = $content | ConvertTo-Json
    
    try {
        $response = Invoke-WebRequest -Uri $url -Method Post -Body $json -ContentType "application/json" -TimeoutSec 30
        $result = $response.Content | ConvertFrom-Json
        
        Write-Host "响应状态码: $($response.StatusCode)"
        Write-Host "响应内容: $($result | ConvertTo-Json -Depth 10)"
        
        if ($result.code -eq 200) {
            Write-Host "发布动态成功!" -ForegroundColor Green
            return $true
        } else {
            Write-Host "发布动态失败: $($result.message)" -ForegroundColor Red
            return $false
        }
    } catch {
        Write-Host "发布动态时发生错误: $_" -ForegroundColor Red
        return $false
    }
}

# 测试获取动态列表
function Test-GetMoments {
    Write-Host "\n测试获取动态列表..."
    
    $url = "http://localhost:8081/SmartCommunityServicePlatform/api/moments?pageNum=1&pageSize=10"
    
    try {
        $response = Invoke-WebRequest -Uri $url -Method Get -TimeoutSec 30
        $result = $response.Content | ConvertFrom-Json
        
        Write-Host "响应状态码: $($response.StatusCode)"
        Write-Host "响应内容: $($result | ConvertTo-Json -Depth 10)"
        
        if ($result.code -eq 200) {
            Write-Host "获取动态列表成功! 共获取到 $($result.data.list.Count) 条动态" -ForegroundColor Green
            return $true
        } else {
            Write-Host "获取动态列表失败: $($result.message)" -ForegroundColor Red
            return $false
        }
    } catch {
        Write-Host "获取动态列表时发生错误: $_" -ForegroundColor Red
        return $false
    }
}

# 运行测试
Write-Host "=== 邻里圈功能测试 ==="
$publishSuccess = Test-PublishMoment
$getSuccess = Test-GetMoments

if ($publishSuccess -and $getSuccess) {
    Write-Host "\n=== 所有测试通过! ===" -ForegroundColor Green
} else {
    Write-Host "\n=== 部分测试失败! ===" -ForegroundColor Red
}
