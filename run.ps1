$java = Get-Command java -ErrorAction SilentlyContinue
if (-not $java) {
    Write-Error "Java was not found. Install Java 17 or later and add it to PATH."
    exit 1
}

Push-Location $PSScriptRoot
try {
    & $java.Source -jar SecureVault.jar @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
