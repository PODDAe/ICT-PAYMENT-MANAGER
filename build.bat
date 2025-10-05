@echo off
echo ========================================
echo Student Fee Manager APK Builder
echo ========================================
echo.

echo Building APK...
if exist "gradlew.bat" (
    echo Using Gradle Wrapper...
    call gradlew assembleDebug
) else (
    echo Gradle Wrapper not found. Please install Gradle manually.
    echo Download from: https://gradle.org/install/
    pause
    exit /b 1
)

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Build successful!
    echo 📱 APK location: app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo You can now install this APK on your Android device.
) else (
    echo.
    echo ❌ Build failed!
    echo Check the error messages above.
)

echo.
pause