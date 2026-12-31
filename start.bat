@echo off
setlocal
cd /d "%~dp0"

echo ========================================
echo   Memulai Rental PS (Backend + Web)
echo ========================================
echo.

powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 3306); $c.Close(); exit 0 } catch { exit 1 }"
if errorlevel 1 (
    echo [PERINGATAN] MySQL di port 3306 belum berjalan.
    echo Silakan buka XAMPP Control Panel lalu klik Start pada MySQL.
    echo.
    pause
)

if not exist "apps\api\out\com\rentalps\api\ApiApplication.class" (
    echo Mengompilasi backend Java...
    powershell -NoProfile -Command "$files = Get-ChildItem -Path 'apps\api\src' -Filter '*.java' -Recurse | Select-Object -ExpandProperty FullName; javac -cp 'apps\api\lib\mysql-connector-j-9.1.0.jar' -d 'apps\api\out' $files"
    if errorlevel 1 (
        echo [GAGAL] Kompilasi backend Java gagal.
        pause
        exit /b 1
    )
)

set "NODE_DIR=C:\Users\Ridle\AppData\Roaming\fnm\node-versions\v26.14.0\installation"
if exist "%NODE_DIR%\node.exe" set "PATH=%NODE_DIR%;%PATH%"

echo Menjalankan Backend Java API (http://localhost:8080)...
start "RentalPS - Backend API (8080)" cmd /k java -cp "apps\api\out;apps\api\lib\mysql-connector-j-9.1.0.jar" com.rentalps.api.ApiApplication

echo Menjalankan Frontend Web (http://localhost:5174)...
cd /d "%~dp0apps\web"
start "RentalPS - Frontend Web (5174)" cmd /k npm run dev
cd /d "%~dp0"

echo Menunggu server siap...
timeout /t 3 /nobreak >nul

echo Membuka http://localhost:5174 di browser...
start "" "http://localhost:5174"

echo.
echo Selesai! Kedua jendela server sedang berjalan.
echo Untuk berhenti, tutup kedua jendela "RentalPS - Backend API" dan "RentalPS - Frontend Web".
echo.
pause
