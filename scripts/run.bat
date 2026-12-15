@echo off
setlocal
pushd "%~dp0.."

if not exist "output\MainApp.class" (
    echo Compiled classes not found. Compiling first...
    call "scripts\compile.bat" --nopause
    if errorlevel 1 (
        popd
        exit /b 1
    )
)

echo Starting ParkPulse - Smart Parking System...
echo.

REM Check if FlatLaf is available
if exist "lib\flatlaf-3.2.5.jar" (
    echo Running with FlatLaf Modern Theme...
    java -cp "output;lib\flatlaf-3.2.5.jar;lib\sqlite-jdbc-3.50.3.0.jar" MainApp
) else (
    echo Running with System Look and Feel...
    java -cp "output;lib\sqlite-jdbc-3.50.3.0.jar" MainApp
)

popd
endlocal
