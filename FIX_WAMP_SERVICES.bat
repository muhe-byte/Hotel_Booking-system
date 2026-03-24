@echo off
title Fix WAMP Services - Ethiopian Heritage Hotel
color 0C

cls
echo ========================================
echo EMERGENCY WAMP SERVICES FIX
echo ========================================
echo.
echo WAMP services are not starting!
echo This will fix the issue for your presentation.
echo.
echo ========================================
echo STEP 1: STOP ALL WAMP PROCESSES
echo ========================================
echo.
echo Stopping any running WAMP processes...
taskkill /f /im "wampmanager.exe" 2>nul
taskkill /f /im "apache.exe" 2>nul
taskkill /f /im "mysqld.exe" 2>nul
taskkill /f /im "httpd.exe" 2>nul
echo Done.
echo.
pause

echo ========================================
echo STEP 2: START SERVICES MANUALLY
echo ========================================
echo.
echo Starting Apache service...
net start wampapache64
echo.
echo Starting MySQL service...
net start wampmysqld64
echo.
echo Starting MariaDB service (if needed)...
net start wampmariadb64 2>nul
echo.
pause

echo ========================================
echo STEP 3: START WAMP MANAGER
echo ========================================
echo.
echo Starting WAMP Manager...
start "" "C:\wamp64\wampmanager.exe"
echo.
echo Wait 10 seconds for WAMP to initialize...
timeout /t 10 /nobreak >nul
echo.
pause

echo ========================================
echo STEP 4: TEST DATABASE CONNECTION
echo ========================================
echo.
echo Testing MySQL connection...
echo.
echo If this works, you should see MySQL version:
mysql --version 2>nul
echo.
echo Testing connection to hotel_booking database...
mysql -u root -p -e "USE hotel_booking; SELECT COUNT(*) as room_count FROM rooms;" 2>nul
echo.
pause

echo ========================================
echo STEP 5: ALTERNATIVE - RESTART COMPUTER
echo ========================================
echo.
echo If services still won't start:
echo 1. Restart your computer
echo 2. Run WAMP as Administrator
echo 3. Check Windows Services manually
echo.
echo Would you like to restart now? (Y/N)
set /p restart="Enter Y to restart, N to continue: "
if /i "%restart%"=="Y" shutdown /r /t 30 /c "Restarting for WAMP fix"
echo.
pause

echo ========================================
echo VERIFICATION
echo ========================================
echo.
echo Check WAMP icon in system tray:
echo - Green = All services running (GOOD!)
echo - Orange = Some services running
echo - Red = Services not running (BAD!)
echo.
echo If still red, try these solutions:
echo 1. Run WAMP as Administrator
echo 2. Check Windows Services (services.msc)
echo 3. Restart computer
echo 4. Reinstall WAMP (last resort)
echo.
pause