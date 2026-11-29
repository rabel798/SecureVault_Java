@echo off
title SecureVault - Enterprise Password Manager
cls

echo ======================================================================
echo          SECUREVAULT: FILE-BASED ENCRYPTED PASSWORD MANAGER
echo               Thapar Institute of Engineering & Technology
echo ======================================================================
echo.

:: Check if java is available in PATH
where java >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set JAVA_CMD=java
) else (
    set JAVA_CMD="C:\Users\Rahul\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2\bin\java.exe"
)

if not exist %JAVA_CMD% (
    echo [ERROR] Java runtime not found. Please ensure Java 17+ or 21 is installed.
    pause
    exit /b 1
)

echo [INFO] Launching SecureVault Desktop GUI Application...
echo [INFO] Using Java: %JAVA_CMD%
echo.

start "" %JAVA_CMD% -jar SecureVault.jar

exit /b 0
