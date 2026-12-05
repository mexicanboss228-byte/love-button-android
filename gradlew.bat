@echo off
setlocal
set "GRADLE_VERSION=9.6.0"
set "CACHE_ROOT=%USERPROFILE%\.gradle\love-button-bootstrap"
set "INSTALL_DIR=%CACHE_ROOT%\gradle-%GRADLE_VERSION%"
set "ARCHIVE=%CACHE_ROOT%\gradle-%GRADLE_VERSION%-bin.zip"

if not exist "%INSTALL_DIR%\bin\gradle.bat" (
    if not exist "%CACHE_ROOT%" mkdir "%CACHE_ROOT%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%ARCHIVE%'"
    if errorlevel 1 exit /b %errorlevel%
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ARCHIVE%' -DestinationPath '%CACHE_ROOT%' -Force"
    if errorlevel 1 exit /b %errorlevel%
    del "%ARCHIVE%"
)

call "%INSTALL_DIR%\bin\gradle.bat" %*
exit /b %errorlevel%
