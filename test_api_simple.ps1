# Simple test script for announcement API
$baseUrl = "http://localhost:8083/SmartCommunityServicePlatform"

Write-Host "1. Getting JWT Token..."
$loginBody = @{"username"="admin";"password"="123456"} | ConvertTo-Json
$loginResponse = Invoke-WebRequest -Uri "$baseUrl/api/users/login" -Method POST -Body $loginBody -ContentType "application/json" -UseBasicParsing
$loginData = $loginResponse.Content | ConvertFrom-Json
$token = $loginData.data.token

if ($token) {
    Write-Host "Token obtained: $token"
}

Write-Host "2. Adding announcement..."
$headers = @{"Authorization"="Bearer $token"}
$addResponse = Invoke-WebRequest -Uri "$baseUrl/api/messages/announcement/test-add" -Method GET -Headers $headers -UseBasicParsing
Write-Host "Add response: $($addResponse.StatusCode)"
Write-Host "Add content: $($addResponse.Content)"

Write-Host "3. Getting announcements..."
$listResponse = Invoke-WebRequest -Uri "$baseUrl/api/messages/announcement?type=1" -Method GET -Headers $headers -UseBasicParsing
Write-Host "List response: $($listResponse.StatusCode)"
Write-Host "List content: $($listResponse.Content)"