@echo off
title Fix 404 Error - Ethiopian Heritage Hotel
color 0C

cls
echo ========================================
echo FIX 404 ERROR
echo ========================================
echo.
echo You're getting 404 error because:
echo 1. Application is not deployed, OR
echo 2. Old application with wrong context root is deployed
echo.
echo ========================================
echo SOLUTION - FOLLOW THESE STEPS:
echo ========================================
echo.
echo STEP 1: OPEN NETBEANS
echo ------------------------
echo - Open NetBeans IDE
echo - Open "Hotel Website" project
echo.
pause
echo.
echo STEP 2: CHECK GLASSFISH STATUS
echo -------------------------------
echo - Press Ctrl+5 (Services tab)
echo - Expand: Servers -^> GlassFish Server
echo - Check if server has GREEN ARROW (running)
echo.
echo If server is NOT running:
echo   - Right-click "GlassFish Server"
echo   - Click "Start"
echo   - Wait for green arrow
echo.
pause
echo.
echo STEP 3: UNDEPLOY OLD APPLICATIONS
echo ----------------------------------
echo - In Services tab, expand: GlassFish Server -^> Applications
echo - If you see ANY applications listed:
echo   - Right-click each application
echo   - Click "Undeploy"
echo   - Wait for it to complete
echo.
echo Do this for ALL applications shown!
echo.
pause
echo.
echo STEP 4: CLEAN THE PROJECT
echo -------------------------
echo - Go to Projects tab (Ctrl+1)
echo - Right-click "Hotel Website" project
echo - Click "Clean"
echo - Wait for "BUILD SUCCESSFUL"
echo.
pause
echo.
echo STEP 5: BUILD THE PROJECT
echo -------------------------
echo - Right-click "Hotel Website" project
echo - Click "Build"
echo - Wait for "BUILD SUCCESSFUL"
echo - Check Output window for any errors
echo.
pause
echo.
echo STEP 6: RUN THE PROJECT
echo -----------------------
echo - Right-click "Hotel Website" project
echo - Click "Run"
echo - NetBeans will deploy and open browser
echo.
pause
echo.
echo STEP 7: FIX THE URL
echo -------------------
echo When browser opens, it may show wrong URL:
echo   http://localhost:8080/hotel-booking/
echo.
echo CHANGE IT TO:
echo   http://localhost:8080/HotelBookingSystem/
echo.
echo Press any key to open the correct URL now...
pause >nul
start http://localhost:8080/HotelBookingSystem/
echo.
echo ========================================
echo VERIFICATION
echo ========================================
echo.
echo If you see the Ethiopian Heritage Hotel homepage:
echo   ✅ SUCCESS! Application is deployed correctly
echo.
echo If you still see 404 error:
echo   1. Go back to NetBeans Services tab
echo   2. Check Applications under GlassFish
echo   3. Verify "HotelBookingSystem" is listed
echo   4. If not, repeat STEP 6 (Run)
echo.
echo ========================================
echo ALTERNATIVE URLS TO TRY:
echo ========================================
echo.
echo Try these URLs in order:
echo 1. http://localhost:8080/HotelBookingSystem/
echo 2. http://localhost:8080/HotelBookingSystem/pages/index.xhtml
echo 3. http://localhost:8080/Hotel_Website/
echo 4. http://localhost:8080/
echo.
pause
