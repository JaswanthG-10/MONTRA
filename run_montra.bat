@echo off
setlocal
set "SDK=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%SDK%\platform-tools\adb.exe"
set "EMU=%SDK%\emulator\emulator.exe"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
set "USER_INI=%USERPROFILE%\.android\avd\montra_pixel.avd\emulator-user.ini"
set "AVD_DIR=%USERPROFILE%\.android\avd\montra_pixel.avd"

if not exist "%ADB%" (
    echo ERROR: adb.exe not found at "%ADB%"
    pause
    exit /b 1
)
if not exist "%APK%" (
    echo ERROR: Debug APK not found at "%APK%"
    echo Run: gradlew.bat :app:assembleDebug
    pause
    exit /b 1
)

"%ADB%" -s emulator-5554 get-state >nul 2>&1
if "%ERRORLEVEL%"=="0" (
    echo Montra emulator is already running. Reusing emulator-5554...
    goto waitboot
)

echo Waiting for any previous emulator process to exit...
set /a WAIT_COUNT=0
:waitqemu
tasklist /FI "IMAGENAME eq qemu-system-x86_64.exe" 2>nul | find /I "qemu-system-x86_64.exe" >nul
if "%ERRORLEVEL%"=="0" (
    set /a WAIT_COUNT+=1
    if %WAIT_COUNT% GEQ 20 (
        echo Closing lingering emulator process...
        taskkill /F /IM qemu-system-x86_64.exe >nul 2>&1
        timeout /t 2 /nobreak >nul
        goto startemu
    )
    timeout /t 1 /nobreak >nul
    goto waitqemu
)

:startemu
if exist "%AVD_DIR%\*.lock" (
    del /q "%AVD_DIR%\*.lock" >nul 2>&1
)

echo Ensuring emulator window fits on screen...
> "%USER_INI%" (
    echo window.x = 120
    echo window.y = 60
    echo window.scale = 0.280000
    echo resizable.config.id = -1
    echo posture = 0
)

echo Starting Montra emulator...
start "Montra Emulator" "%EMU%" -avd montra_pixel -no-snapshot-save

echo Waiting for Android to boot...
"%ADB%" -s emulator-5554 wait-for-device

:waitboot
for /f "delims=" %%i in ('"%ADB%" -s emulator-5554 shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%i"
if not "%BOOT%"=="1" (
    timeout /t 2 /nobreak >nul
    goto waitboot
)

"%ADB%" -s emulator-5554 shell input keyevent 82 >nul 2>&1

echo Installing latest Montra APK...
"%ADB%" -s emulator-5554 install -r "%APK%"
if errorlevel 1 (
    echo Failed to install APK.
    pause
    exit /b 1
)

echo Launching Montra...
"%ADB%" -s emulator-5554 shell am force-stop com.montra.app >nul 2>&1
"%ADB%" -s emulator-5554 shell am start -W -n com.montra.app/.MainActivity
echo Montra is open on your emulator!
