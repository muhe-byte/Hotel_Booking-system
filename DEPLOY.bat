@echo off
title Ethiopian Heritage Hotel - Deployment Tool
color 0A

:MENU
cls
echo ========================================
echo   ETHIOPIAN HERITAGE HOTEL
echo   Deployment and Management Tool
echo ========================================
echo.
echo 1. Quick Deploy (Clean and Build)
echo 2. Complete Redeploy (Undeploy + Clean + Deploy)
echo 3. Open Application in Browser
echo 4. Check Deployment Status
echo 5. Clean Build Folder
echo 6. View Project Documentation
echo 7. Exit
echo.
set /p choice="Select option (1-7): "

if "%choice%"=="1" goto QUICK_DEPLOY
if "%choice%"=="2" goto COMPLETE_REDEPLOY
if "%choice%"=="3" goto OPEN_BROWSER
if "%choice%"=="4" goto CHECK_STATUS
if "%choice%"=="5" goto CLEAN_BUILD
if "%choice%"=="6" goto VIEW_DOCS
if "%choice%"=="7" goto EXIT
goto MENU

:QUICK_DEPLOY
cls
echo ========================================
echo Quick Deploy
echo ========================================
echo.
echo ✅ FIXES APPLIED:
echo - Welcome file configured for pages/index.xhtml
echo - Redirect index.xhtml created in web root
echo - Context root set to /HotelBookingSystem
echo.
echo STEPS TO DO IN NETBEANS:
echo 1. Right-click "Hotel Website" project
echo 2. Click "Clean"
echo 3. Wait for "BUILD SUCCESSFUL"
echo 4. Right-click project again
echo 5. Click "Build"
echo 6. Wait for "BUILD SUCCESSFUL"
echo 7. Right-click project again
echo 8. Click "Run"
echo.
echo When browser opens, it should automatically redirect to:
echo http://localhost:8080/HotelBookingSystem/pages/index.xhtml
echo.
echo If you see 404, manually navigate to:
echo http://localhost:8080/HotelBookingSystem/
echo.
pause
goto MENU

:COMPLETE_REDEPLOY
cls
echo ========================================
echo Complete Redeploy
echo ========================================
echo.
echo This will completely redeploy the application.
echo.

echo Step 1: Cleaning build folder...
if exist "build" (
    rmdir /s /q "build" 2>nul
    if exist "build" (
        echo ⚠️ Build folder locked - close NetBeans and try again
    ) else (
        echo ✅ Build folder cleaned
    )
) else (
    echo ✅ Build folder doesn't exist
)

echo.
echo Step 2: Cleaning NetBeans cache...
if exist "%USERPROFILE%\.netbeans\8.2\var\cache" (
    rmdir /s /q "%USERPROFILE%\.netbeans\8.2\var\cache" 2>nul
    echo ✅ NetBeans cache cleaned
)

echo.
echo ========================================
echo MANUAL STEPS IN NETBEANS:
echo ========================================
echo.
echo 1. Press Ctrl+5 (Services tab)
echo 2. Expand: Servers → GlassFish Server → Applications
echo 3. Right-click any application → Undeploy
echo.
echo 4. Right-click "GlassFish Server" → Stop
echo 5. Wait for server to stop
echo.
echo 6. Right-click "GlassFish Server" → Start
echo 7. Wait for server to start (green arrow)
echo.
echo 8. Go to Projects tab
echo 9. Right-click "Hotel Website" → Clean and Build
echo 10. Right-click "Hotel Website" → Run
echo.
echo 11. When browser opens, use:
echo     http://localhost:8080/HotelBookingSystem/
echo.
pause
goto MENU

:OPEN_BROWSER
cls
echo ========================================
echo Opening Application
echo ========================================
echo.
echo Opening Ethiopian Heritage Hotel in browser...
echo.
start http://localhost:8080/HotelBookingSystem/
echo.
echo ✅ Browser opened
echo.
echo If page doesn't load:
echo - Check GlassFish is running in NetBeans
echo - Verify application is deployed
echo - Try: http://localhost:8080/HotelBookingSystem/pages/index.xhtml
echo.
pause
goto MENU

:CHECK_STATUS
cls
echo ========================================
echo Deployment Status
echo ========================================
echo.
echo CHECK IN NETBEANS:
echo.
echo 1. Press Ctrl+5 (Services tab)
echo 2. Expand: Servers → GlassFish Server
echo 3. Check server status (should have green arrow)
echo 4. Expand: Applications
echo 5. Look for "HotelBookingSystem"
echo.
echo If application is deployed, you should see:
echo - Application name: HotelBookingSystem
echo - Context root: /HotelBookingSystem
echo.
echo ACCESS URLS:
echo - Homepage:  http://localhost:8080/HotelBookingSystem/
echo - Admin:     http://localhost:8080/HotelBookingSystem/pages/admin-dashboard.xhtml
echo - Test:      http://localhost:8080/HotelBookingSystem/test-booking-fix.xhtml
echo.
pause
goto MENU

:CLEAN_BUILD
cls
echo ========================================
echo Clean Build Folder
echo ========================================
echo.
echo This will delete the build folder.
echo.
set /p confirm="Are you sure? (Y/N): "
if /i "%confirm%" NEQ "Y" goto MENU

echo.
echo Cleaning build folder...
if exist "build" (
    rmdir /s /q "build" 2>nul
    if exist "build" (
        echo ⚠️ Build folder still exists (may be locked)
        echo Close NetBeans and try again
    ) else (
        echo ✅ Build folder deleted successfully
    )
) else (
    echo ✅ Build folder doesn't exist
)
echo.
pause
goto MENU

:VIEW_DOCS
cls
echo ========================================
echo Project Documentation
echo ========================================
echo.
echo Opening PROJECT_DOCUMENTATION.md...
echo.
if exist "PROJECT_DOCUMENTATION.md" (
    start PROJECT_DOCUMENTATION.md
    echo ✅ Documentation opened
) else (
    echo ❌ Documentation file not found
)
echo.
pause
goto MENU

:EXIT
cls
echo ========================================
echo Ethiopian Heritage Hotel
echo ========================================
echo.
echo Thank you for using the deployment tool!
echo.
echo Quick Reference:
echo - URL: http://localhost:8080/HotelBookingSystem/
echo - Admin: admin/admin123
echo - Docs: PROJECT_DOCUMENTATION.md
echo.
echo 🇪🇹 Ethiopian Heritage Hotel - Authentic Ethiopian Hospitality
echo.
pause
exit

