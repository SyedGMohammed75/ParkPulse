@echo off
setlocal enabledelayedexpansion
pushd "%~dp0.."

echo Compiling ParkPulse - Smart Parking System...
echo.

REM Check if FlatLaf is available
if exist "lib\flatlaf-3.2.5.jar" (
    echo Using FlatLaf for modern UI...
    set "FLATLAF_CP=lib\flatlaf-3.2.5.jar;"
) else (
    echo FlatLaf not found - using standard look and feel
    set "FLATLAF_CP="
)

REM Prepare clean output directory
if exist output rd /s /q output
mkdir output

REM Collect sources recursively and compile into output directory
set "SRC_LIST=output\sources.txt"
if exist "%SRC_LIST%" del /q "%SRC_LIST%"
if exist sources.txt del /q sources.txt
for /r src %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!" >> "%SRC_LIST%"
)

javac -encoding UTF-8 -d output -cp "%FLATLAF_CP%lib\sqlite-jdbc-3.50.3.0.jar;output" @"%SRC_LIST%"
set "COMPILE_ERR=%ERRORLEVEL%"
if exist "%SRC_LIST%" del /q "%SRC_LIST%"

if %COMPILE_ERR% EQU 0 (
    echo.
    echo Compilation successful!
    echo You can now run the application with: run.bat
) else (
    echo.
    echo Compilation failed! Please check the errors above.
    popd
    if /i not "%~1"=="--nopause" pause
    endlocal & exit /b 1
)

popd
if /i not "%~1"=="--nopause" pause
endlocal
