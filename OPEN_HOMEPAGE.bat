@echo off
title Open Homepage
color 0A

cls
echo ========================================
echo ETHIOPIAN HERITAGE HOTEL
echo Opening Homepage...
echo ========================================
echo.
echo Opening: http://localhost:8080/HotelBookingSystem/
echo.
timeout /t 2 >nul
start http://localhost:8080/HotelBookingSystem/
echo.
echo ✅ Browser opened!
echo.
echo If you see 404 error:
echo - Make sure application is deployed in NetBeans
echo - Right-click "Hotel Website" project -^> Run
echo.
pause
