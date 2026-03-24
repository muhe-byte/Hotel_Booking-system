@echo off
echo ========================================
echo Checking GlassFish Deployment Status
echo ========================================
echo.
echo GlassFish is running on port 8080
echo.
echo MANUAL STEPS TO CHECK DEPLOYMENT:
echo.
echo 1. Open NetBeans
echo 2. Press Ctrl+5 (Services tab)
echo 3. Expand: Servers -^> GlassFish Server
echo 4. Check if server has green arrow (running)
echo 5. Expand: Applications
echo 6. Look for deployed applications
echo.
echo EXPECTED:
echo - Application name: HotelBookingSystem
echo - Context root: /HotelBookingSystem
echo.
echo IF NO APPLICATION IS DEPLOYED:
echo - Right-click "Hotel Website" project
echo - Select "Clean and Build"
echo - Then select "Run"
echo.
echo IF WRONG APPLICATION IS DEPLOYED:
echo - Right-click the application
echo - Select "Undeploy"
echo - Then deploy the correct one
echo.
pause
