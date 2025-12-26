@echo off
echo ====================================
echo Cleaning and Rebuilding Spotter GPS
echo ====================================
echo.

echo Step 1: Cleaning build directories...
if exist "app\build" (
    rmdir /s /q "app\build"
    echo Deleted app\build
)

if exist "build" (
    rmdir /s /q "build"
    echo Deleted build
)

if exist ".gradle" (
    rmdir /s /q ".gradle"
    echo Deleted .gradle
)

echo.
echo Step 2: Running Gradle clean...
call gradlew.bat clean

echo.
echo Step 3: Building debug APK...
call gradlew.bat assembleDebug

echo.
echo ====================================
echo Build Complete!
echo ====================================
echo.
echo If build was successful, the APK is at:
echo app\build\outputs\apk\debug\app-debug.apk
echo.
echo Now install it on your device:
echo adb install -r app\build\outputs\apk\debug\app-debug.apk
echo.
pause

