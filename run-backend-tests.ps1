$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHome = $env:JAVA_HOME
$services = @(
    "eureka-server",
    "auth-service",
    "application-service",
    "certificate-service",
    "verification-service",
    "api-gateway"
)

if ([string]::IsNullOrWhiteSpace($javaHome)) {
    Write-Error "JAVA_HOME must point to a Java 25 installation."
}

$results = @()
foreach ($service in $services) {
    $servicePath = Join-Path $root $service
    $started = Get-Date
    Push-Location $servicePath
    try {
        & mvn -B test
        $exitCode = $LASTEXITCODE
        $status = if ($exitCode -eq 0) { "PASS" } else { "FAIL" }
    }
    catch {
        $exitCode = 1
        $status = "FAIL"
        Write-Host $_ -ForegroundColor Red
    }
    finally {
        Pop-Location
    }

    $results += [PSCustomObject]@{
        Service = $service
        Status = $status
        ExitCode = $exitCode
        DurationSeconds = [math]::Round(((Get-Date) - $started).TotalSeconds, 1)
    }
}

$reportPath = Join-Path $root "backend-test-report.csv"
$results | Export-Csv -Path $reportPath -NoTypeInformation

Write-Host "`n=== CertiVerify backend test report ===" -ForegroundColor Cyan
$results | Format-Table -AutoSize
Write-Host "Report: $reportPath"

if (($results | Where-Object { $_.Status -eq "FAIL" }).Count -gt 0) {
    exit 1
}
exit 0
