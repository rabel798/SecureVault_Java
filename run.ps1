# SecureVault PowerShell Launcher
$javaPath = "java"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    $fallback = "C:\Users\Rahul\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2\bin\java.exe"
    if (Test-Path $fallback) {
        $javaPath = $fallback
    } else {
        Write-Error "Java runtime not found. Please install Java 17+ or 21."
        Exit 1
    }
}

Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "         SECUREVAULT: FILE-BASED ENCRYPTED PASSWORD MANAGER           " -ForegroundColor Green
Write-Host "              Thapar Institute of Engineering & Technology            " -ForegroundColor Yellow
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "Launching Native Java GUI Application..."
Start-Process $javaPath -ArgumentList "-jar", "SecureVault.jar"
