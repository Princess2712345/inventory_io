@echo off
setlocal
echo Deploying myinventory_api to XAMPP htdocs...

set "SRC=%~dp0myinventory_api"
set "DEST=C:\xampp\htdocs\myinventory_api"

if not exist "C:\xampp\htdocs" (
    echo ERROR: C:\xampp\htdocs not found. Install XAMPP or edit DEST in this script.
    pause
    exit /b 1
)

if not exist "%SRC%" (
    echo ERROR: Source folder not found: %SRC%
    pause
    exit /b 1
)

if exist "%DEST%" rmdir /s /q "%DEST%"
xcopy "%SRC%" "%DEST%\" /E /I /Y

if exist "%DEST%\ping.php" (
    echo.
    echo SUCCESS. Test in browser:
    echo   http://localhost/myinventory_api/ping.php
    echo.
    echo Then on your phone ^(same Wi-Fi^):
    echo   http://YOUR_PC_IP/myinventory_api/ping.php
    echo.
) else (
    echo ERROR: Copy failed.
)
exit /b 0
