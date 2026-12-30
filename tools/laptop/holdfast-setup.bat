@echo off
title Holdfast setup
set "T=%LOCALAPPDATA%\holdfast-setup"
set "LOG=%~dp0holdfast-setup.log"
if not exist "%T%" mkdir "%T%"
cd /d "%T%"
if exist platform-tools\adb.exe goto have
echo Downloading Google's Android cable tool. This takes a minute...
curl -L -o pt.zip https://dl.google.com/android/repository/platform-tools-latest-windows.zip
if errorlevel 1 goto nodl
tar -xf pt.zip
if not exist platform-tools\adb.exe goto nodl
:have
set "A=platform-tools\adb.exe"
echo.
echo   1 = Install or update Holdfast and lock it in place
echo   2 = Unlock Holdfast so it can be uninstalled
echo       (only after tamper protection has been turned off in the app)
echo.
choice /c 12 /n /m "Press 1 or 2: "
set "JOB=%errorlevel%"
if "%JOB%"=="2" goto phone
rem The lock needs build 48 or newer.
if exist version.txt del /q version.txt
curl -s -L -f -o version.txt https://github.com/aaronlancemanalo-art/holdfast/releases/latest/download/version.txt
if errorlevel 1 goto nodl
set "V="
set /p V=<version.txt
if not defined V goto nodl
if %V% LSS 48 goto early
echo Downloading Holdfast build %V%...
if exist holdfast.apk del /q holdfast.apk
curl -L -f -o holdfast.apk https://github.com/aaronlancemanalo-art/holdfast/releases/latest/download/holdfast.apk
if errorlevel 1 goto nodl
if not exist holdfast.apk goto nodl
:phone
echo.
echo Looking for the phone. If it asks "Allow USB debugging?", tap Allow.
echo.
%A% start-server
:look
%A% devices
echo GOOD   = a code followed by the word: device
echo NOT YET = the word unauthorized, or an empty list. Fix it on the phone, then press R.
echo.
choice /c GR /n /m "Press G if GOOD, or R to look again: "
if errorlevel 2 goto look
echo Holdfast setup %DATE% %TIME% job %JOB% > "%LOG%"
if "%JOB%"=="2" goto unlock

echo.
echo STEP 1 of 3: installing Holdfast. Keep the phone unlocked.
%A% install -r holdfast.apk >> "%LOG%" 2>&1
if not errorlevel 1 goto installed
echo The first method did not work. Trying the second.
%A% wait-for-device
%A% install --no-streaming -r holdfast.apk >> "%LOG%" 2>&1
if errorlevel 1 goto bad
:installed
echo STEP 2 of 3: switching on self-repair...
%A% shell pm grant com.aaron.holdfast android.permission.WRITE_SECURE_SETTINGS >> "%LOG%" 2>&1
if errorlevel 1 goto bad
echo STEP 3 of 3: locking Holdfast in place...
%A% shell "CLASSPATH=$(pm path com.aaron.holdfast | head -n1 | cut -d: -f2) app_process /system/bin com.aaron.holdfast.KeepInstalled on" >> "%LOG%" 2>&1
findstr /b /c:"KEPT" "%LOG%" >nul
if errorlevel 1 goto halfway
echo.
echo DONE. Holdfast is installed and locked in place. Carry on with the steps in the chat.
goto end

:unlock
%A% shell "CLASSPATH=$(pm path com.aaron.holdfast | head -n1 | cut -d: -f2) app_process /system/bin com.aaron.holdfast.KeepInstalled off" >> "%LOG%" 2>&1
type "%LOG%"
findstr /b /c:"FREE" "%LOG%" >nul
if errorlevel 1 goto bad
echo.
echo DONE. Holdfast can now be uninstalled.
goto end

:halfway
type "%LOG%"
echo.
echo ALMOST. Holdfast is installed and self-repair is on, but the lock did NOT take.
echo Carry on with the steps in the chat, and send a photo of this window.
goto end
:bad
set KEEPKEY=1
type "%LOG%"
echo.
echo It did NOT work. Take a photo of this window and send it in the chat.
goto end
:early
set KEEPKEY=1
echo.
echo NOT READY YET. The newest build online is %V%, and this needs 48.
echo Nothing was changed. Close this window and try again later.
goto end
:nodl
set KEEPKEY=1
echo.
echo A download failed. Take a photo of this window and send it in the chat.
:end
if exist platform-tools\adb.exe platform-tools\adb.exe kill-server
rem Forget this laptop's key, so an "always allow" tick on the phone opens nothing later.
if not defined KEEPKEY if exist "%USERPROFILE%\.android\adbkey" del /q "%USERPROFILE%\.android\adbkey" "%USERPROFILE%\.android\adbkey.pub" 2>nul
echo.
pause
