# Define API endpoints
$baseUrl = "http://localhost:8083/SmartCommunityServicePlatform"
$loginUrl = "$baseUrl/api/users/login"
$profileUpdateUrl = "$baseUrl/api/users/profile"

# Login request - get JWT token
Write-Host "Logging in to get JWT token..."
$loginBody = @{
    username = "resident001"
    password = "123456"
}

$loginResponse = Invoke-RestMethod -Uri $loginUrl -Method Post -ContentType "application/json" -Body (ConvertTo-Json $loginBody)
Write-Host "Login response:"
$loginResponse | ConvertTo-Json -Depth 10

# Extract token
if ($loginResponse -and $loginResponse.data -and $loginResponse.data.token) {
    $token = $loginResponse.data.token
    Write-Host "Token obtained: $token"
} else {
    Write-Host "Failed to get token, login failed"
    exit 1
}

# Get current user info
Write-Host "\nGetting current user info..."
try {
    $userInfoResponse = Invoke-RestMethod -Uri "$baseUrl/api/users/info" -Method Get -Headers @{"Authorization" = $token}
    Write-Host "User info response:"
    $userInfoResponse | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Failed to get user info:"
    Write-Host "Status code: $($_.Exception.Response.StatusCode.value__)"
    exit 1
}

# Prepare update request
Write-Host "\nPreparing profile update..."
$updateBody = @{
    nickname = "TestUser"
    phone = "13800138001"
    version = $userInfoResponse.data.version  # Use latest version number
}

# Send update request
Write-Host "\nSending update request..."
try {
    $updateResponse = Invoke-RestMethod -Uri $profileUpdateUrl -Method Put -ContentType "application/json" -Headers @{"Authorization" = $token} -Body (ConvertTo-Json $updateBody)
    Write-Host "Update response:"
    $updateResponse | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Update request failed:"
    Write-Host "Status code: $($_.Exception.Response.StatusCode.value__)"
    
    # Get detailed error info
    if ($_.Exception.Response) {
        $errorStream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($errorStream)
        $errorContent = $reader.ReadToEnd()
        Write-Host "Error content: $errorContent"
    }
}