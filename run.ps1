$java = $null
if ($env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME 'bin\java.exe'
    if (Test-Path $candidate -PathType Leaf) {
        $java = $candidate
    }
}

if (-not $java) {
    $java = (Get-Command java.exe -CommandType Application -ErrorAction SilentlyContinue).Source
}

if (-not $java) {
    $jdks = Join-Path $env:USERPROFILE '.gradle\jdks'
    $candidate = Join-Path $jdks 'eclipse_adoptium-21-amd64-windows.2\bin\java.exe'
    if (Test-Path $candidate -PathType Leaf) {
        $java = $candidate
    } else {
        $java = Get-ChildItem $jdks -Directory -ErrorAction SilentlyContinue |
            ForEach-Object { Join-Path $_.FullName 'bin\java.exe' } |
            Where-Object { Test-Path $_ -PathType Leaf } |
            Select-Object -First 1
    }
}

if (-not $java) {
    Write-Error "Java was not found. Install Java 17 or later or set JAVA_HOME to your JDK folder."
    exit 1
}

Push-Location $PSScriptRoot
try {
    & $java -jar SecureVault.jar @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
