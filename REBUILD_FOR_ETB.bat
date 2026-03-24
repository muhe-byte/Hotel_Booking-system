@echo off
title Rebuild Project - ETB Currency Update
color 0A

cls
echo ========================================
echo ETHIOPIAN HERITAGE HOTEL
echo Rebuild for ETB Currency
echo ========================================
echo.
echo ✅ CHANGES MADE:
echo - Changed $ to ETB in booking-confirmation.xhtml
echo - Changed $ to ETB in search-results.xhtml sample data
echo - All prices now display in Ethiopian Birr (ETB)
echo.
echo ========================================
echo REBUILD STEPS:
echo ========================================
echo.
echo 1. Open NetBeans
echo 2. Right-click "Hotel Website" project
echo 3. Click "Clean"
echo 4. Wait for "BUILD SUCCESSFUL"
echo 5. Right-click project again
echo 6. Click "Build"
echo 7. Wait for "BUILD SUCCESSFUL"
echo.
echo The changes will be applied after rebuild!
echo.
echo ========================================
echo VERIFY THE CHANGES:
echo ========================================
echo.
echo After rebuild, check these pages:
echo.
echo 1. Make a test booking
echo 2. Go to confirmation page
echo 3. Prices should show "ETB" instead of "$"
echo.
echo Example: ETB 5,250.00 instead of $5,250.00
echo.
pause
