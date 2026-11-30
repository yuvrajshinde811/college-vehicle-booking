# Interactive database setup helper for College Vehicle Booking System
$ErrorActionPreference = "Stop"

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (-not (Test-Path $mysqlExe)) {
    $mysqlExe = "mysql"
}

$dbUser = Read-Host "Enter MySQL username (default: root)"
if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }

$securePwd = Read-Host "Enter MySQL password for $dbUser" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePwd)
$dbPass = [Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$projectRoot = Split-Path -Parent $scriptDir

function Invoke-MySqlSql {
    param(
        [Parameter(Mandatory = $true)][string]$SqlContent,
        [Parameter(Mandatory = $true)][string]$StepName
    )
    $SqlContent | & $mysqlExe -u $dbUser
    if ($LASTEXITCODE -ne 0) {
        throw "$StepName failed (mysql exit code $LASTEXITCODE)."
    }
}

$env:MYSQL_PWD = $dbPass
try {
    Write-Host "Creating database and tables from schema.sql..."
    $schemaSql = Get-Content (Join-Path $scriptDir "schema.sql") -Raw -Encoding UTF8
    Invoke-MySqlSql -SqlContent $schemaSql -StepName "schema.sql execution"

    Write-Host "Verifying users table schema..."
    $colCheckSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'college_vehicle_booking' AND table_name = 'users' AND column_name = 'username';"
    $hasUsernameRaw = ($colCheckSql | & $mysqlExe -u $dbUser -N -B)
    if ($LASTEXITCODE -ne 0) {
        throw "Schema verification query failed (mysql exit code $LASTEXITCODE)."
    }
    $hasUsernameCol = 0
    if (-not [int]::TryParse((($hasUsernameRaw | Out-String).Trim()), [ref]$hasUsernameCol) -or $hasUsernameCol -eq 0) {
        throw "An existing 'college_vehicle_booking.users' table was found without the 'username' column. Because schema.sql uses CREATE TABLE IF NOT EXISTS, the old table was kept. Back up any needed data, drop/recreate 'college_vehicle_booking', and rerun setup-db.ps1."
    }

    Write-Host "Loading sample data from seed.sql..."
    $seedSql = Get-Content (Join-Path $scriptDir "seed.sql") -Raw -Encoding UTF8
    Invoke-MySqlSql -SqlContent $seedSql -StepName "seed.sql execution"

    Write-Host "Verifying sample row counts across all 5 tables..."
    $verifySql = @"
USE college_vehicle_booking;
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'vehicles', COUNT(*) FROM vehicles
UNION ALL SELECT 'drivers', COUNT(*) FROM drivers
UNION ALL SELECT 'vehicle_requests', COUNT(*) FROM vehicle_requests
UNION ALL SELECT 'trips', COUNT(*) FROM trips;
"@
    Invoke-MySqlSql -SqlContent $verifySql -StepName "row count verification"

    $propsPath = Join-Path $projectRoot "src\main\resources\db.properties"
    @"
db.url=jdbc:mysql://localhost:3306/college_vehicle_booking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=$dbUser
db.password=$dbPass
"@ | Set-Content -Path $propsPath -Encoding UTF8

    Write-Host "Done! Created schema, loaded sample data, and wrote local db.properties." -ForegroundColor Green
}
catch {
    Write-Host "Database setup failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
