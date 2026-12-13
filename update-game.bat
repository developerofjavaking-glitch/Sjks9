@echo off
REM Windows version of update-game.sh
cd /d "%~dp0web-game"
if not exist node_modules call npm install
call npm run lint || exit /b 1
call npm run build || exit /b 1
rmdir /s /q "..\app\src\main\assets" 2>nul
mkdir "..\app\src\main\assets"
xcopy /e /i /y "dist\*" "..\app\src\main\assets\" >nul
del "..\app\src\main\assets\og-preview.jpg" 2>nul
echo Game copied to app\src\main\assets. Now press Run in Android Studio.
