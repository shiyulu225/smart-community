Write-Host "Testing profile update..."

# Login to get token
$loginBody = @{
    username = "admin001"
    password = "admin123"
}

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8083/api/users/login" -Method Post -ContentType "application/json" -Body ($loginBody | ConvertTo-Json)

Write-Host "Login Response:"
$loginResponse | ConvertTo-Json

# Extract token
$token = $loginResponse.data.token
Write-Host "\nToken: $token"

# Test profile update
$profileBody = @{
    nickname = "testuser"
    phone = "13800138002"
}

$headers = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $token"
}

$profileResponse = Invoke-RestMethod -Uri "http://localhost:8083/api/users/profile" -Method Put -Headers $headers -Body ($profileBody | ConvertTo-Json)

Write-Host "\nProfile Update Response:"
$profileResponse | ConvertTo-Json
