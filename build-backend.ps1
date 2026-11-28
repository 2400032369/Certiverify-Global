
$ErrorActionPreference = "Stop"

$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.3"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

$services = @(
    "eureka-server",
    "auth-service",
    "application-service",
    "certificate-service",
    "verification-service",
    "api-gateway"
)

$failed = @()

Write-Host "`n=== CertiVerify Backend Build ===" -ForegroundColor Cyan
java -version
mvn -version

foreach ($service in $services) {
    Write-Host "`nBuilding $service ..." -ForegroundColor Yellow

    Push-Location $service
    try {
        & mvn clean package -DskipTests
        if ($LASTEXITCODE -ne 0) {
            $failed += $service
        }
    }
    catch {
        $failed += $service
    }
    finally {
        Pop-Location
    }
}

Write-Host "`n=== Build Summary ===" -ForegroundColor Cyan

if ($failed.Count -eq 0) {
    Write-Host "All six services built successfully." -ForegroundColor Green
    exit 0
}
else {
    Write-Host "Build failures: $($failed -join ', ')" -ForegroundColor Red
    exit 1
}
