$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$gateway = "http://localhost:8080"
$directServices = @(
    @{ Name = "eureka-server"; BaseUrl = "http://localhost:8761" },
    @{ Name = "api-gateway"; BaseUrl = "http://localhost:8080" },
    @{ Name = "auth-service"; BaseUrl = "http://localhost:8081" },
    @{ Name = "application-service"; BaseUrl = "http://localhost:8082" },
    @{ Name = "certificate-service"; BaseUrl = "http://localhost:8083" },
    @{ Name = "verification-service"; BaseUrl = "http://localhost:8084" }
)

$results = New-Object System.Collections.Generic.List[object]
$createdApplicationId = $null
$createdCertificateId = $null
$createdVerificationIds = New-Object System.Collections.Generic.List[object]
$token = $null
$testEmail = $null
$testPassword = $null
$testUserId = $null

function Add-Result {
    param(
        [string]$Name,
        [int[]]$ExpectedStatus,
        [int]$ActualStatus,
        [string]$Details,
        [string]$Status = "PASS"
    )

    $results.Add([PSCustomObject]@{
        Test = $Name
        Expected = ($ExpectedStatus -join "/")
        Actual = if ($ActualStatus -gt 0) { "$ActualStatus" } else { "NO_RESPONSE" }
        Status = $Status
        Details = $Details
    })
}

function Get-ResponseBody {
    param([object]$Response)

    if ($null -eq $Response) {
        return ""
    }

    try {
        $content = $Response.Content
        if ([string]::IsNullOrWhiteSpace($content)) {
            return ""
        }

        $parsed = $content | ConvertFrom-Json
        if ($parsed.error) {
            return "error response received"
        }
        if ($parsed.message) {
            return "message response received"
        }
        return "JSON response received"
    }
    catch {
        return "non-JSON response received"
    }
}

function Invoke-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Uri,
        [object]$Body = $null,
        [string]$BearerToken = $null,
        [int[]]$ExpectedStatus = @(200),
        [switch]$Optional
    )

    $headers = @{}
    if (-not [string]::IsNullOrWhiteSpace($BearerToken)) {
        $headers["Authorization"] = "Bearer $BearerToken"
    }

    $jsonBody = $null
    if ($null -ne $Body) {
        $jsonBody = $Body | ConvertTo-Json -Compress
    }

    try {
        $response = Invoke-WebRequest -Method $Method -Uri $Uri `
            -Headers $headers -Body $jsonBody -ContentType "application/json" `
            -UseBasicParsing
        $actualStatus = [int]$response.StatusCode
        $detail = Get-ResponseBody $response
        $status = if ($ExpectedStatus -contains $actualStatus) { "PASS" } else { "FAIL" }
        Add-Result $Name $ExpectedStatus $actualStatus $detail $status
        return [PSCustomObject]@{
            Response = $response
            StatusCode = $actualStatus
            Body = $detail
            Json = $(try { $response.Content | ConvertFrom-Json } catch { $null })
        }
    }
    catch {
        $webResponse = $_.Exception.Response
        if ($null -ne $webResponse) {
            $actualStatus = [int]$webResponse.StatusCode
            $stream = $webResponse.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $content = $reader.ReadToEnd()
            $reader.Dispose()
            $stream.Dispose()
            $detail = Get-ResponseBody ([PSCustomObject]@{ Content = $content })
            $status = if ($ExpectedStatus -contains $actualStatus) { "PASS" } else { "FAIL" }
            Add-Result $Name $ExpectedStatus $actualStatus $detail $status
            return [PSCustomObject]@{
                Response = $null
                StatusCode = $actualStatus
                Body = $detail
                Json = $null
            }
        }

        $status = if ($Optional) { "NOT VERIFIED" } else { "FAIL" }
        Add-Result $Name $ExpectedStatus 0 "request failed: $($_.Exception.Message)" $status
        return [PSCustomObject]@{
            Response = $null
            StatusCode = 0
            Body = $_.Exception.Message
            Json = $null
        }
    }
}

function Assert-Id {
    param([object]$Json, [string]$PropertyName)

    if ($null -eq $Json) {
        return $null
    }
    $property = $Json.PSObject.Properties[$PropertyName]
    if ($null -eq $property) {
        return $null
    }
    return $property.Value
}

Write-Host "=== CertiVerify backend integration tests ===" -ForegroundColor Cyan

foreach ($service in $directServices) {
    Invoke-Api `
        -Name "$($service.Name) health" `
        -Method "GET" `
        -Uri "$($service.BaseUrl)/actuator/health" `
        -ExpectedStatus @(200) `
        -Optional | Out-Null
}

Invoke-Api -Name "Unauthenticated applications rejected" -Method "GET" `
    -Uri "$gateway/applications" -ExpectedStatus @(401, 403) | Out-Null
Invoke-Api -Name "Unauthenticated certificates rejected" -Method "GET" `
    -Uri "$gateway/certificates" -ExpectedStatus @(401, 403) | Out-Null
Invoke-Api -Name "Unauthenticated verifications rejected" -Method "GET" `
    -Uri "$gateway/verifications" -ExpectedStatus @(401, 403) | Out-Null
Invoke-Api -Name "Malformed JWT rejected" -Method "GET" `
    -Uri "$gateway/applications" -BearerToken "not-a-jwt" `
    -ExpectedStatus @(401, 403) | Out-Null
Invoke-Api -Name "Invalid JWT signature rejected" -Method "GET" `
    -Uri "$gateway/applications" `
    -BearerToken "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0In0.invalid" `
    -ExpectedStatus @(401, 403) | Out-Null

$suffix = [Guid]::NewGuid().ToString("N").Substring(0, 12)
$testEmail = "backend.integration.$suffix@example.test"
$testPassword = "BackendIntegration-$suffix!"
$registration = @{
    fullName = "Backend Integration $suffix"
    email = $testEmail
    password = $testPassword
    role = "STUDENT"
}

$registered = Invoke-Api -Name "Register integration user" -Method "POST" `
    -Uri "$gateway/auth/register" -Body $registration -ExpectedStatus @(201)
if ($registered.StatusCode -eq 201) {
    $testUserId = Assert-Id $registered.Json "id"
}

$login = Invoke-Api -Name "Login with registered user" -Method "POST" `
    -Uri "$gateway/auth/login" `
    -Body @{ email = $testEmail; password = $testPassword } `
    -ExpectedStatus @(200)
if ($login.StatusCode -eq 200 -and $null -ne $login.Json) {
    $tokenProperty = $login.Json.PSObject.Properties["token"]
    if ($null -ne $tokenProperty -and -not [string]::IsNullOrWhiteSpace($tokenProperty.Value)) {
        $token = $tokenProperty.Value
        Add-Result "Login response contains JWT" @(200) 200 "token field present; token value suppressed" "PASS"
    }
    else {
        Add-Result "Login response contains JWT" @(200) 200 "token field missing" "FAIL"
    }
}
else {
    Add-Result "Login response contains JWT" @(200) 0 "login did not return a usable response" "NOT VERIFIED"
}

if ([string]::IsNullOrWhiteSpace($token)) {
    Add-Result "Authenticated Gateway request" @(200) 0 "blocked because login did not produce a token" "NOT VERIFIED"
    Add-Result "Application CRUD" @(201, 200, 204) 0 "blocked because login did not produce a token" "NOT VERIFIED"
    Add-Result "Certificate CRUD" @(201, 200, 204) 0 "blocked because login did not produce a token" "NOT VERIFIED"
    Add-Result "Verification CRUD and hash checks" @(201, 200, 204) 0 "blocked because login did not produce a token" "NOT VERIFIED"
}
else {
    Invoke-Api -Name "Authenticated Gateway applications request" -Method "GET" `
        -Uri "$gateway/applications" -BearerToken $token -ExpectedStatus @(200) | Out-Null

    $applicationRequest = @{
        userId = $testUserId
        courseName = "Backend Integration Course $suffix"
    }
    $createdApplication = Invoke-Api -Name "Create application" -Method "POST" `
        -Uri "$gateway/applications" -BearerToken $token `
        -Body $applicationRequest -ExpectedStatus @(201)
    if ($createdApplication.StatusCode -eq 201) {
        $createdApplicationId = Assert-Id $createdApplication.Json "applicationId"
    }

    if ($null -ne $createdApplicationId) {
        Invoke-Api -Name "Read application" -Method "GET" `
            -Uri "$gateway/applications/$createdApplicationId" `
            -BearerToken $token -ExpectedStatus @(200) | Out-Null
        $updatedApplicationRequest = @{
            userId = $testUserId
            courseName = "Updated Integration Course $suffix"
        }
        Invoke-Api -Name "Update application" -Method "PUT" `
            -Uri "$gateway/applications/$createdApplicationId" `
            -BearerToken $token -Body $updatedApplicationRequest `
            -ExpectedStatus @(200) | Out-Null
    }
    else {
        Add-Result "Read application" @(200) 0 "create application did not return applicationId" "NOT VERIFIED"
        Add-Result "Update application" @(200) 0 "create application did not return applicationId" "NOT VERIFIED"
    }

    $certificateRequest = @{
        applicationId = $createdApplicationId
        userId = $testUserId
        courseName = "Backend Integration Certificate $suffix"
    }
    $createdCertificate = Invoke-Api -Name "Create certificate" -Method "POST" `
        -Uri "$gateway/certificates" -BearerToken $token `
        -Body $certificateRequest -ExpectedStatus @(201)
    if ($createdCertificate.StatusCode -eq 201) {
        $createdCertificateId = Assert-Id $createdCertificate.Json "certificateId"
    }

    if ($null -ne $createdCertificateId) {
        $certificateHash = $createdCertificate.Json.certificateHash
        Invoke-Api -Name "Read certificate" -Method "GET" `
            -Uri "$gateway/certificates/$createdCertificateId" `
            -BearerToken $token -ExpectedStatus @(200) | Out-Null
        Invoke-Api -Name "Update certificate" -Method "PUT" `
            -Uri "$gateway/certificates/$createdCertificateId" `
            -BearerToken $token -Body @{
                applicationId = $createdApplicationId
                userId = $testUserId
                courseName = "Updated Integration Certificate $suffix"
            } -ExpectedStatus @(200) | Out-Null
        Invoke-Api -Name "Missing certificate returns 404" -Method "GET" `
            -Uri "$gateway/certificates/2147483647" `
            -BearerToken $token -ExpectedStatus @(404) | Out-Null

        $matchingVerification = Invoke-Api -Name "Create matching verification" `
            -Method "POST" -Uri "$gateway/verifications" -BearerToken $token `
            -Body @{
                certificateId = "$createdCertificateId"
                certificateHash = $certificateHash
                verifiedBy = $testEmail
            } -ExpectedStatus @(201)
        if ($matchingVerification.StatusCode -eq 201) {
            $verificationId = Assert-Id $matchingVerification.Json "id"
            if ($null -ne $verificationId) {
                $createdVerificationIds.Add($verificationId)
                Invoke-Api -Name "Read matching verification" -Method "GET" `
                    -Uri "$gateway/verifications/$verificationId" `
                    -BearerToken $token -ExpectedStatus @(200) | Out-Null
                Invoke-Api -Name "Update matching verification" -Method "PUT" `
                    -Uri "$gateway/verifications/$verificationId" `
                    -BearerToken $token -Body @{
                        certificateId = "$createdCertificateId"
                        certificateHash = $certificateHash
                        verifiedBy = $testEmail
                    } -ExpectedStatus @(200) | Out-Null
            }
            if ($matchingVerification.Json.status -eq "VALID") {
                Add-Result "Matching certificate hash is VALID" @(201) 201 `
                    "status VALID; certificate lookup and hash comparison completed through Docker service configuration" "PASS"
            }
            else {
                Add-Result "Matching certificate hash is VALID" @(201) 201 "verification status was not VALID" "FAIL"
            }
        }
        else {
            Add-Result "Matching certificate hash is VALID" @(201) 0 "verification request did not complete" "NOT VERIFIED"
        }

        $mismatchingVerification = Invoke-Api -Name "Create mismatching verification" `
            -Method "POST" -Uri "$gateway/verifications" -BearerToken $token `
            -Body @{
                certificateId = "$createdCertificateId"
                certificateHash = "mismatched-hash-$suffix"
                verifiedBy = $testEmail
            } -ExpectedStatus @(201)
        if ($mismatchingVerification.StatusCode -eq 201) {
            $verificationId = Assert-Id $mismatchingVerification.Json "id"
            if ($null -ne $verificationId) {
                $createdVerificationIds.Add($verificationId)
            }
            if ($mismatchingVerification.Json.status -eq "INVALID") {
                Add-Result "Mismatching certificate hash is INVALID" @(201) 201 "verification status INVALID" "PASS"
            }
            else {
                Add-Result "Mismatching certificate hash is INVALID" @(201) 201 "verification status was not INVALID" "FAIL"
            }
        }
        else {
            Add-Result "Mismatching certificate hash is INVALID" @(201) 0 "verification request did not complete" "NOT VERIFIED"
        }
    }
    else {
        Add-Result "Read certificate" @(200) 0 "create certificate did not return certificateId" "NOT VERIFIED"
        Add-Result "Update certificate" @(200) 0 "create certificate did not return certificateId" "NOT VERIFIED"
        Add-Result "Missing certificate returns 404" @(404) 0 "create certificate did not return certificateId" "NOT VERIFIED"
        Add-Result "Matching certificate hash is VALID" @(201) 0 "create certificate did not return certificateId" "NOT VERIFIED"
        Add-Result "Mismatching certificate hash is INVALID" @(201) 0 "create certificate did not return certificateId" "NOT VERIFIED"
    }

    Invoke-Api -Name "List applications" -Method "GET" `
        -Uri "$gateway/applications" -BearerToken $token -ExpectedStatus @(200) | Out-Null
    Invoke-Api -Name "List certificates" -Method "GET" `
        -Uri "$gateway/certificates" -BearerToken $token -ExpectedStatus @(200) | Out-Null
    $verifications = Invoke-Api -Name "List verifications" -Method "GET" `
        -Uri "$gateway/verifications" -BearerToken $token -ExpectedStatus @(200)
    if ($verifications.StatusCode -eq 200) {
        Add-Result "Verification Service reachable through Gateway" @(200) 200 `
            "verification list request completed through the discovered route" "PASS"
    }
    else {
        Add-Result "Verification Service reachable through Gateway" @(200) 0 `
            "verification list request did not complete" "NOT VERIFIED"
    }
}

foreach ($verificationId in $createdVerificationIds) {
    Invoke-Api -Name "Delete verification (cleanup) $verificationId" -Method "DELETE" `
        -Uri "$gateway/verifications/$verificationId" -BearerToken $token `
        -ExpectedStatus @(204) -Optional | Out-Null
}
if ($null -ne $createdCertificateId) {
    Invoke-Api -Name "Delete certificate (cleanup) $createdCertificateId" -Method "DELETE" `
        -Uri "$gateway/certificates/$createdCertificateId" -BearerToken $token `
        -ExpectedStatus @(204) -Optional | Out-Null
}
if ($null -ne $createdApplicationId) {
    Invoke-Api -Name "Delete application (cleanup) $createdApplicationId" -Method "DELETE" `
        -Uri "$gateway/applications/$createdApplicationId" -BearerToken $token `
        -ExpectedStatus @(204) -Optional | Out-Null
}

$reportPath = Join-Path $root "backend-integration-test-report.md"
$passCount = @($results | Where-Object { $_.Status -eq "PASS" }).Count
$failCount = @($results | Where-Object { $_.Status -eq "FAIL" }).Count
$unverifiedCount = @($results | Where-Object { $_.Status -eq "NOT VERIFIED" }).Count
$report = New-Object System.Collections.Generic.List[string]
$report.Add("# Backend integration test report")
$report.Add("")
$report.Add("Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')")
$report.Add("")
$report.Add("| Metric | Count |")
$report.Add("|---|---:|")
$report.Add("| PASS | $passCount |")
$report.Add("| FAIL | $failCount |")
$report.Add("| NOT VERIFIED | $unverifiedCount |")
$report.Add("")
$report.Add("| Test | Expected | Actual | Status | Details |")
$report.Add("|---|---|---|---|---|")
foreach ($result in $results) {
    $safeDetails = $result.Details -replace "\|", "\|"
    $report.Add("| $($result.Test) | $($result.Expected) | $($result.Actual) | $($result.Status) | $safeDetails |")
}
Set-Content -Path $reportPath -Value $report -Encoding UTF8

Write-Host "`nPASS: $passCount  FAIL: $failCount  NOT VERIFIED: $unverifiedCount" -ForegroundColor Cyan
Write-Host "Report: $reportPath"

if ($failCount -gt 0) {
    exit 1
}
exit 0
