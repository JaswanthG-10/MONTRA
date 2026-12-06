@echo off
setlocal
set "SDK=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%SDK%\platform-tools\adb.exe"
set "EMU=%SDK%\emulator\emulator.exe"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
set "USER_INI=%USERPROFILE%\.android\avd\montra_pixel.avd\emulator-user.ini"

echo Closing any existing emulator instance...
"%ADB%" -s emulator-5554 emu kill >nul 2>&1
timeout /t 2 /nobreak >nul

echo Ensuring emulator window fits on screen...
> "%USER_INI%" (
    echo window.x = 120
    echo window.y = 60
    echo window.scale = 0.280000
    echo resizable.config.id = -1
    echo posture = 0
)

echo Starting Montra emulator...
start "" /B "%EMU%" -avd montra_pixel -no-skin -scale 0.28 >nul 2>&1

echo Waiting for Android to boot...
"%ADB%" wait-for-device
:waitboot
for /f "delims=" %%i in ('"%ADB%" shell getprop sys.boot_completed 2^>nul') do set "BOOT=%%i"
if not "%BOOT%"=="1" (
    timeout /t 2 /nobreak >nul
    goto waitboot
)

if exist "%APK%" (
    echo Installing latest Montra APK...
    "%ADB%" install -r "%APK%"
)

echo Launching Montra...
"%ADB%" shell am start -W -n com.montra.app/.MainActivity
echo Montra is open on your emulator!
