@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
    echo Java was not found. Install Java 17 or later and add it to PATH.
    pause
    exit /b 1
)
java -jar SecureVault.jar %*
if errorlevel 1 pause
