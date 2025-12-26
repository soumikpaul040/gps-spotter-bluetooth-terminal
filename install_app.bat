@echo off
echo ================================================
echo Installing Spotter GPS to Device/Emulator
echo ================================================
echo.

echo Checking for connected devices...
adb devices

echo.
echo Installing APK...
adb install -r app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================
    echo [SUCCESS] App installed successfully!
    echo ================================================
    echo.
    echo The app is now installed on your device.
    echo Look for "Spotter GPS" in your app drawer.
    echo.
    echo To launch directly from command line:
    echo adb shell am start -n paul.soumik.SpotterGPS/.MainActivity
    echo.
) else (
    echo.
    echo ================================================
    echo [ERROR] Installation failed!
    echo ================================================
    echo.
    echo Common issues:
    echo - No device connected (check 'adb devices')
    echo - USB debugging not enabled
    echo - App not built yet (run diagnose_and_fix.bat first)
    echo.
)

pause

