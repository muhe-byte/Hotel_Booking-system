@echo off
title Open Admin Login
color 0A

cls
echo ========================================
echo ETHIOPIAN HERITAGE HOTEL
echo Opening Admin Login...
echo ========================================
echo.
echo Opening: http://localhost:8080/HotelBookingSystem/pages/admin-login.xhtml
echo.
echo Credentials:
echo Username: admin
echo Password: admin123
echo.
timeout /t 2 >nul
start http://localhost:8080/HotelBookingSystem/pages/admin-login.xhtml
echo.
echo ✅ Browser opened!
echo.
echo If you see 404 error:
echo - Make sure application is deployed in NetBeans
echo - Right-click project -^> Run
echo.
pause
