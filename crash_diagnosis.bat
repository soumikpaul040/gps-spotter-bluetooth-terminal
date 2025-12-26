@echo off
echo ================================================
echo Spotter GPS - Crash Diagnosis Tool
echo ================================================
echo.
echo This script will help identify why the app is crashing.
echo.

echo STEP 1: Checking if device is connected...
echo ================================================
adb devices
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] ADB not found or no devices connected!
    echo.
    echo Make sure:
    echo - Android device is connected via USB
    echo - USB debugging is enabled
    echo - ADB is in your PATH
    echo.
    pause
    exit /b 1
)

echo.
echo STEP 2: Clearing previous logs...
echo ================================================
adb logcat -c
echo [OK] Log buffer cleared

echo.
echo STEP 3: Installing the latest APK...
echo ================================================
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo Installing APK...
    adb install -r app\build\outputs\apk\debug\app-debug.apk
    if %ERRORLEVEL% NEQ 0 (
        echo [ERROR] Installation failed!
        echo.
        echo Try:
        echo 1. Uninstall the app first: adb uninstall paul.soumik.SpotterGPS
        echo 2. Then run this script again
        pause
        exit /b 1
    )
    echo [OK] APK installed
) else (
    echo [ERROR] APK not found!
    echo.
    echo Run diagnose_and_fix.bat first to build the APK.
    pause
    exit /b 1
)

echo.
echo STEP 4: Starting the app and monitoring for crashes...
echo ================================================
echo Starting app...
adb shell am start -n paul.soumik.SpotterGPS/.MainActivity

echo.
echo Monitoring for crashes... (Press Ctrl+C to stop)
echo ================================================
echo.
echo Looking for these crash patterns:
echo - FATAL EXCEPTION
echo - AndroidRuntime
echo - java.lang.RuntimeException
echo - NullPointerException
echo - SecurityException
echo.

timeout /t 3 /nobreak > nul

echo Starting logcat monitoring...
adb logcat -s AndroidRuntime:E SpotterGPS:D SpotterGPS:E *:F | findstr /v "memtrack"

echo.
echo ================================================
echo Crash monitoring stopped.
echo ================================================
echo.
echo If you saw crash logs above, here are common fixes:
echo.
echo 1. FATAL EXCEPTION - NullPointerException:
echo    → App tried to use something that was null
echo    → This is now fixed in the updated code
echo.
echo 2. SecurityException - Bluetooth permissions:
echo    → Grant Bluetooth permissions when prompted
echo    → Go to Settings > Apps > Spotter GPS > Permissions
echo.
echo 3. RuntimeException - Fragment issues:
echo    → This is fixed with the new fragment lifecycle methods
echo.
echo 4. App not starting at all:
echo    → Check if APK was built successfully
echo    → Run diagnose_and_fix.bat to rebuild
echo.
echo 5. "Loading..." screen stuck:
echo    → This is fixed - rebuild and reinstall
echo.
pause
