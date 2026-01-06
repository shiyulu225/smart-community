$loginUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/users/login"
$announcementUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement"
$testAddUrl = "http://localhost:8083/SmartCommunityServicePlatform/api/messages/announcement/test-add"

# Login to get token
$loginBody = @{"username" = "admin"; "password" = "123456"}
Write-Host "Logging in..."
$loginResponse = Invoke-WebRequest -Uri $loginUrl -Method POST -ContentType "application/json" -Body ($loginBody | ConvertTo-Json) -UseBasicParsing
$loginResult = $loginResponse.Content | ConvertFrom-Json

if ($loginResult.code -eq 200) {
    Write-Host "Login successful!"
    $token = $loginResult.data.token
    Write-Host "Token: $token"
    
    # Call test add announcement endpoint
    Write-Host "\nAdding test announcement..."
    $testAddResponse = Invoke-WebRequest -Uri $testAddUrl -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    $testAddResult = $testAddResponse.Content | ConvertFrom-Json
    
    if ($testAddResult.code -eq 200) {
        Write-Host "Test announcement added successfully!"
    } else {
        Write-Host "Failed to add test announcement! Error: $($testAddResult.message)"
    }
    
    # Get announcement list
    Write-Host "\nGetting announcement list..."
    $announcementResponse = Invoke-WebRequest -Uri $announcementUrl -Method GET -Headers @{"Authorization" = "Bearer $token"} -ContentType "application/json" -UseBasicParsing
    $announcementResult = $announcementResponse.Content | ConvertFrom-Json
    
    if ($announcementResult.code -eq 200) {
        Write-Host "Successfully got announcement list!"
        $announcements = $announcementResult.data
        Write-Host "Announcement count: $($announcements.Count)"
        
        if ($announcements.Count -gt 0) {
            Write-Host "\nFirst announcement info:"
            Write-Host "ID: $($announcements[0].id)"
            Write-Host "Title: $($announcements[0].title)"
            Write-Host "Content: $($announcements[0].content)"
            Write-Host "Create Time: $($announcements[0].createTime)"
        } else {
            Write-Host "\nWarning: Announcement list is still empty!"
        }
    } else {
        Write-Host "Failed to get announcement list! Error: $($announcementResult.message)"
    }
} else {
    Write-Host "Login failed! Error: $($loginResult.message)"
}