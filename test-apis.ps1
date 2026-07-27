param(
    [string]$BaseUrl = "http://localhost:8080"
)

# Color output
function Write-Success { Write-Host $args -ForegroundColor Green }
function Write-ErrorMsg { Write-Host $args -ForegroundColor Red }
function Write-WarningMsg { Write-Host $args -ForegroundColor Yellow }
function Write-InfoMsg { Write-Host $args -ForegroundColor Cyan }

# Global variables to track test results
$script:testResults = @()
$script:totalTests = 0
$script:passedTests = 0
$script:jwtToken = ""
$script:userId = ""
$script:testEmail = "testuser_$(Get-Random)@test.com"

# Function to add test result
function Add-TestResult {
    param([string]$name, [string]$status, [string]$message = "")
    $script:totalTests++
    if ($status -eq "PASS") { $script:passedTests++ }
    $result = @{
        Name = $name
        Status = $status
        Message = $message
        Timestamp = Get-Date
    }
    $script:testResults += $result
    
    if ($status -eq "PASS") {
        Write-Success ("PASS: " + $name)
    } else {
        Write-ErrorMsg ("FAIL: " + $name + " - " + $message)
    }
}

# Function to make API request
function Invoke-ApiRequest {
    param(
        [string]$Method,
        [string]$Endpoint,
        [object]$Body = $null,
        [bool]$RequireAuth = $true,
        [string]$ContentType = "application/json"
    )
    
    try {
        $uri = $BaseUrl + $Endpoint
        $headers = @{
            "Content-Type" = $ContentType
        }
        
        if ($RequireAuth -and $script:jwtToken) {
            $headers["Authorization"] = "Bearer " + $script:jwtToken
        }
        
        $params = @{
            Uri = $uri
            Method = $Method
            Headers = $headers
            ErrorAction = "Stop"
        }
        
        if ($Body -and $Method -ne "GET") {
            if ($Body -is [string]) {
                $params["Body"] = $Body
            } else {
                $params["Body"] = ($Body | ConvertTo-Json)
            }
        }
        
        $response = Invoke-WebRequest @params
        return @{
            StatusCode = $response.StatusCode
            Content = $response.Content | ConvertFrom-Json
        }
    } catch {
        return @{
            StatusCode = $_.Exception.Response.StatusCode.Value__
            Error = $_.Exception.Message
            Content = $null
        }
    }
}

# ============== TESTS ==============

Write-InfoMsg "=========================================="
Write-InfoMsg "INTERVIEW HUB API TEST SUITE"
Write-InfoMsg ("Base URL: " + $BaseUrl)
Write-InfoMsg "=========================================="
Write-InfoMsg ""

# Test 1: Status - Health Check
Write-InfoMsg "[1/17] Testing Status Endpoints"
$endpoint = "/api/v1/status/health"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $false
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/status/health" "PASS"
} else {
    Add-TestResult "GET /api/v1/status/health" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 2: Status - Ready Check
$endpoint = "/api/v1/status/ready"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $false
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/status/ready" "PASS"
} else {
    Add-TestResult "GET /api/v1/status/ready" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 3: Auth - Signup
Write-InfoMsg "[2/17] Testing Auth Endpoints"
$signupBody = @{
    email = $script:testEmail
    password = "TestPassword123!"
    fullName = "Test User"
} | ConvertTo-Json

$endpoint = "/api/v1/auth/signup"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -Body $signupBody -RequireAuth $false
if ($response.StatusCode -eq 201 -and $response.Content.token) {
    $script:jwtToken = $response.Content.token
    $script:userId = $response.Content.userId
    Add-TestResult "POST /api/v1/auth/signup" "PASS"
} else {
    Add-TestResult "POST /api/v1/auth/signup" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 4: Auth - Login
$loginBody = @{
    email = $script:testEmail
    password = "TestPassword123!"
} | ConvertTo-Json

$endpoint = "/api/v1/auth/login"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -Body $loginBody -RequireAuth $false
if ($response.StatusCode -eq 200 -and $response.Content.token) {
    Add-TestResult "POST /api/v1/auth/login" "PASS"
} else {
    Add-TestResult "POST /api/v1/auth/login" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 5: User - Get Current User
Write-InfoMsg "[3/17] Testing User Endpoints"
$endpoint = "/api/v1/users/me"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/users/me" "PASS"
} else {
    Add-TestResult "GET /api/v1/users/me" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 6: User - Get User By ID
if ($script:userId) {
    $endpoint = "/api/v1/users/" + $script:userId
    $response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
    if ($response.StatusCode -eq 200) {
        Add-TestResult "GET /api/v1/users/{userId}" "PASS"
    } else {
        Add-TestResult "GET /api/v1/users/{userId}" "FAIL" ("Status code: " + $response.StatusCode)
    }
} else {
    Add-TestResult "GET /api/v1/users/{userId}" "SKIP" "No userId available"
}

# Test 7: Questions - Get Questions by Category
Write-InfoMsg "[4/17] Testing Question Endpoints"
$endpoint = "/api/v1/questions/category/javascript"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/questions/category/{category}" "PASS"
} else {
    Add-TestResult "GET /api/v1/questions/category/{category}" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 8: Questions - Create Question
$endpoint = "/api/v1/questions"
$endpoint = $endpoint + "?questionText=What is JavaScript"
$endpoint = $endpoint + "&answerText=A programming language"
$endpoint = $endpoint + "&category=javascript"
$endpoint = $endpoint + "&difficulty=easy"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 201) {
    Add-TestResult "POST /api/v1/questions" "PASS"
} else {
    Add-TestResult "POST /api/v1/questions" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 9: Chat - Create Chat Session
Write-InfoMsg "[5/17] Testing Chat Endpoints"
$endpoint = "/api/v1/chat/sessions?title=Test Session&topic=javascript"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 201) {
    Add-TestResult "POST /api/v1/chat/sessions" "PASS"
} else {
    Add-TestResult "POST /api/v1/chat/sessions" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 10: Chat - Get Chat Sessions
$endpoint = "/api/v1/chat/sessions"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/chat/sessions" "PASS"
} else {
    Add-TestResult "GET /api/v1/chat/sessions" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 11: Bookmarks - Get Bookmarks
Write-InfoMsg "[6/17] Testing Bookmark Endpoints"
$endpoint = "/api/v1/bookmarks"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/bookmarks" "PASS"
} else {
    Add-TestResult "GET /api/v1/bookmarks" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 12: Interview - Get Sessions
Write-InfoMsg "[7/17] Testing Interview Endpoints"
$endpoint = "/api/v1/interviews"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/interviews" "PASS"
} else {
    Add-TestResult "GET /api/v1/interviews" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 13: Progress - Get Progress
Write-InfoMsg "[8/17] Testing Progress Endpoints"
$endpoint = "/api/v1/progress"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/progress" "PASS"
} else {
    Add-TestResult "GET /api/v1/progress" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 14: Playground - Get Status
Write-InfoMsg "[9/17] Testing Playground Endpoints"
$endpoint = "/api/v1/playground/status"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $false
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/playground/status" "PASS"
} else {
    Add-TestResult "GET /api/v1/playground/status" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 15: Documents - Get Documents
Write-InfoMsg "[10/17] Testing Document Endpoints"
$endpoint = "/api/v1/documents"
$response = Invoke-ApiRequest -Method GET -Endpoint $endpoint -RequireAuth $true
if ($response.StatusCode -eq 200) {
    Add-TestResult "GET /api/v1/documents" "PASS"
} else {
    Add-TestResult "GET /api/v1/documents" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 16: Playground - Hint Request
Write-InfoMsg "[11/17] Testing Additional Endpoints"
$endpoint = "/api/v1/playground/hint?topic=javascript&question=What is a closure"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -RequireAuth $false
if ($response.StatusCode -eq 200) {
    Add-TestResult "POST /api/v1/playground/hint" "PASS"
} else {
    Add-TestResult "POST /api/v1/playground/hint" "FAIL" ("Status code: " + $response.StatusCode)
}

# Test 17: Playground - Explain Concept
$endpoint = "/api/v1/playground/explain?topic=javascript&concept=closure"
$response = Invoke-ApiRequest -Method POST -Endpoint $endpoint -RequireAuth $false
if ($response.StatusCode -eq 200) {
    Add-TestResult "POST /api/v1/playground/explain" "PASS"
} else {
    Add-TestResult "POST /api/v1/playground/explain" "FAIL" ("Status code: " + $response.StatusCode)
}

# ============== SUMMARY ==============
Write-InfoMsg ""
Write-InfoMsg "=========================================="
Write-InfoMsg "TEST SUMMARY"
Write-InfoMsg "=========================================="
Write-Success ("Total Tests: " + $script:totalTests)
Write-Success ("Passed: " + $script:passedTests)
Write-ErrorMsg ("Failed: " + ($script:totalTests - $script:passedTests))
$passRate = [math]::Round(($script:passedTests / $script:totalTests) * 100, 2)
Write-InfoMsg ("Pass Rate: " + $passRate + "%")
Write-InfoMsg "=========================================="
Write-InfoMsg ""

# Generate detailed report
Write-InfoMsg "DETAILED RESULTS:"
Write-InfoMsg "=========================================="
$script:testResults | ForEach-Object {
    $statusColor = if ($_.Status -eq "PASS") { "Green" } elseif ($_.Status -eq "FAIL") { "Red" } else { "Yellow" }
    Write-Host ("[" + $_.Status + "] " + $_.Name) -ForegroundColor $statusColor
    if ($_.Message) {
        Write-Host ("  " + $_.Message) -ForegroundColor Gray
    }
}

Write-InfoMsg "=========================================="
