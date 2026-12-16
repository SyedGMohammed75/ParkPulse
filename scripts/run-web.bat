@echo off
setlocal
pushd "%~dp0.."

if not exist "output\WebServer.class" (
    echo Compiled classes not found. Compiling first...
    call "scripts\compile.bat" --nopause
    if errorlevel 1 (
        popd
        exit /b 1
    )
)

set "WEB_PORT=8080"
if not "%~1"=="" set "WEB_PORT=%~1"

echo Starting ParkPulse Web UI on http://localhost:%WEB_PORT% ...
echo Press Ctrl+C to stop the server.
echo.

java -cp "output;lib\sqlite-jdbc-3.50.3.0.jar" WebServer %WEB_PORT%

popd
endlocal
