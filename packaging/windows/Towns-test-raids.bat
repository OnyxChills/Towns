@echo off
cd /d "%~dp0"
if not exist "runtime\bin\javaw.exe" goto notextracted
cd game
start "" "..\runtime\bin\javaw.exe" -Xmx2g -Dtowns.testRaids=true "-Djava.library.path=..\natives" "-Donnxruntime.native.path=..\natives" -cp "..\app\*" xaos.launcher.Launcher
exit /b

:notextracted
echo Please unzip the whole Towns folder first, then run this file from there.
pause
