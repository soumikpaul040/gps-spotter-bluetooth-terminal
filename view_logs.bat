@echo off
echo ================================================
echo Spotter GPS - View Live Logs
echo ================================================
echo.
echo This will show real-time logs from the app.
echo Press Ctrl+C to stop viewing logs.
echo.
echo Starting logcat...
echo ================================================
echo.

adb logcat -c
adb logcat | findstr /i "SpotterGPS AndroidRuntime FATAL ERROR Exception"

