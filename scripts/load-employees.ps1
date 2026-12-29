# Usage: .\scripts\load-employees.ps1 [-Force]
param([switch]$Force)

Push-Location (Join-Path $PSScriptRoot '..')
try {
    docker compose up -d --wait mysql
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    $loadArgs = @()
    if ($Force) { $loadArgs += '--force' }
    docker compose exec -T mysql bash /opt/order-hub/load-employees.sh @loadArgs
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
