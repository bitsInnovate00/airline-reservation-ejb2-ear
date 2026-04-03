param(
    [Parameter(Mandatory = $true)]
    [string]$WildFlyHome,

    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $WildFlyHome)) {
    throw "WildFly path not found: $WildFlyHome"
}

$cli = Join-Path $WildFlyHome "bin\jboss-cli.bat"
if (-not (Test-Path $cli)) {
    throw "jboss-cli.bat was not found under: $WildFlyHome\bin"
}

if (-not $SkipBuild) {
    Write-Host "Building EAR..."
    mvn clean package
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed."
    }
}

$earPath = Join-Path $PWD "airline-ear\target\airline-ear-1.0.0-SNAPSHOT.ear"
if (-not (Test-Path $earPath)) {
    throw "EAR not found at: $earPath"
}

Write-Host "Provisioning resources and deploying EAR..."
& $cli --connect --file=scripts/wildfly/setup-and-deploy.cli
if ($LASTEXITCODE -ne 0) {
    throw "Deployment command failed."
}

Write-Host "Deployment complete."
Write-Host "REST check URL: http://localhost:8080/airline-api/api/bookings/availability?flightNumber=AI101&travelDate=2026-03-30"
Write-Host "Note: create DB tables from docs/schema.sql against datasource java:/jdbc/AirlineDS if not already initialized."
