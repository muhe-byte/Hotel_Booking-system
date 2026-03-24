@echo off
title DEPLOY ETHIOPIAN HERITAGE HOTEL NOW
color 0A

cls
echo ========================================
echo ETHIOPIAN HERITAGE HOTEL
echo QUICK DEPLOYMENT GUIDE
echo ========================================
echo.
echo ✅ Files have been fixed!
echo ✅ Welcome file configured
echo ✅ Redirect page created
echo.
echo ========================================
echo DEPLOY IN 6 SIMPLE STEPS:
echo ========================================
echo.
echo STEP 1: Open NetBeans
echo ----------------------
echo Open NetBeans IDE and load "Hotel Website" project
echo.
pause
echo.
echo STEP 2: Clean Project
echo ---------------------
echo In NetBeans:
echo - Right-click "Hotel Website" project
echo - Select "Clean"
echo - Wait for "BUILD SUCCESSFUL"
echo.
pause
echo.
echo STEP 3: Build Project
echo ---------------------
echo - Right-click "Hotel Website" project
echo - Select "Build"
echo - Wait for "BUILD SUCCESSFUL"
echo.
pause
echo.
echo STEP 4: Check GlassFish
echo -----------------------
echo - Press Ctrl+5 (Services tab)
echo - Expand: Servers -^> GlassFish Server
echo - If NOT running (no green arrow):
echo   * Right-click "GlassFish Server"
echo   * Click "Start"
echo   * Wait for green arrow
echo.
pause
echo.
echo STEP 5: Undeploy Old Apps (if any)
echo -----------------------------------
echo - In Services tab: GlassFish Server -^> Applications
echo - If you see any applications:
echo   * Right-click each one
echo   * Click "Undeploy"
echo.
pause
echo.
echo STEP 6: Run Project
echo -------------------
echo - Go to Projects tab (Ctrl+1)
echo - Right-click "Hotel Website" project
echo - Click "Run"
echo - Browser will open automatically
echo.
pause
echo.
echo ========================================
echo ACCESSING THE APPLICATION
echo ========================================
echo.
echo The application should now be available at:
echo.
echo   http://localhost:8080/HotelBookingSystem/
echo.
echo Opening browser now...
timeout /t 2 >nul
start http://localhost:8080/HotelBookingSystem/
echo.
echo ========================================
echo IF YOU STILL SEE 404 ERROR:
echo ========================================
echo.
echo Try these URLs in order:
echo.
echo 1. http://localhost:8080/HotelBookingSystem/pages/index.xhtml
echo 2. http://localhost:8080/HotelBookingSystem/index.xhtml
echo 3. http://localhost:8080/Hotel_Website/
echo.
echo If none work, check NetBeans:
echo - Services tab -^> GlassFish -^> Applications
echo - Verify "HotelBookingSystem" is listed
echo - Note the actual context root shown
echo.
echo ========================================
echo ADMIN ACCESS:
echo ========================================
echo.
echo Once homepage loads, access admin at:
echo http://localhost:8080/HotelBookingSystem/pages/admin-login.xhtml
echo.
echo Username: admin
echo Password: admin123
echo.
echo ========================================
pause
