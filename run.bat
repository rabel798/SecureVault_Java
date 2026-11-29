@echo off
setlocal
cd /d "%~dp0"

set "JAVA_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE (
    where java.exe >nul 2>&1 && set "JAVA_EXE=java.exe"
)
if not defined JAVA_EXE if exist "%USERPROFILE%\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2\bin\java.exe" set "JAVA_EXE=%USERPROFILE%\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2\bin\java.exe"
if not defined JAVA_EXE for /d %%J in ("%USERPROFILE%\.gradle\jdks\*") do if not defined JAVA_EXE if exist "%%~fJ\bin\java.exe" set "JAVA_EXE=%%~fJ\bin\java.exe"

if not defined JAVA_EXE (
    echo Java was not found. Install Java 17 or later or set JAVA_HOME to your JDK folder.
    pause
    exit /b 1
)
"%JAVA_EXE%" -jar SecureVault.jar %*
set "APP_EXIT=%ERRORLEVEL%"
if not "%APP_EXIT%"=="0" pause
exit /b %APP_EXIT%
