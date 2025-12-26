@echo off
echo ================================================
echo Spotter GPS - Complete Diagnostic and Fix
echo ================================================
echo.

echo STEP 1: Checking Android SDK and ADB...
echo ================================================
where adb >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [WARNING] ADB not found in PATH!
    echo Please make sure Android SDK platform-tools is in your PATH.
    echo.
) else (
    echo [OK] ADB found
    adb devices
    echo.
)

echo.
echo STEP 2: Checking Java and Gradle...
echo ================================================
where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [WARNING] Java not found in PATH!
    echo Please install JDK 8 or higher.
    echo.
) else (
    echo [OK] Java found
    java -version
    echo.
)

echo.
echo STEP 3: Cleaning All Build Artifacts...
echo ================================================
echo Deleting app\build...
if exist "app\build" (
    rmdir /s /q "app\build"
    echo [DONE] Deleted app\build
) else (
    echo [INFO] app\build doesn't exist
)

echo Deleting build...
if exist "build" (
    rmdir /s /q "build"
    echo [DONE] Deleted build
) else (
    echo [INFO] build doesn't exist
)

echo Deleting .gradle cache...
if exist ".gradle" (
    rmdir /s /q ".gradle"
    echo [DONE] Deleted .gradle
) else (
    echo [INFO] .gradle doesn't exist
)

echo.
echo STEP 4: Running Gradle Clean...
echo ================================================
call gradlew.bat clean
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Gradle clean failed!
    echo Check the error messages above.
    pause
    exit /b 1
)
echo [OK] Gradle clean successful

echo.
echo STEP 5: Building Debug APK...
echo ================================================
echo Building with crash fixes applied...
call gradlew.bat assembleDebug --stacktrace --info > build_log.txt 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build failed!
    echo.
    echo Checking build log for specific errors...
    echo ================================================
    findstr /i "error exception failed" build_log.txt
    echo ================================================
    echo.
    echo Common issues:
    echo - Missing Android SDK (set ANDROID_HOME environment variable)
    echo - Gradle download issues (check internet connection)
    echo - Java version issues (need JDK 8 or higher)
    echo - XML parsing errors (check layouts)
    echo.
    echo Full build log saved to: build_log.txt
    pause
    exit /b 1
)
echo [OK] Build successful with crash fixes!

echo.
echo STEP 6: Checking for APK...
echo ================================================
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo [OK] APK created successfully!
    echo Location: app\build\outputs\apk\debug\app-debug.apk

    echo.
    echo APK Details:
    dir "app\build\outputs\apk\debug\app-debug.apk"
) else (
    echo [ERROR] APK not found!
    echo The build may have failed. Check errors above.
    pause
    exit /b 1
)

echo.
echo ================================================
echo BUILD COMPLETE!
echo ================================================
echo.
echo Next steps:
echo 1. Connect your Android device or start an emulator
echo 2. Enable USB debugging on your device
echo 3. Run this command to install:
echo.
echo    adb install -r app\build\outputs\apk\debug\app-debug.apk
echo.
echo Or simply run:
echo    install_app.bat
echo.

echo Checking for connected devices...
adb devices -l

echo.
echo ================================================
pause

