@echo off
echo Cleaning up compiled class files...

REM Delete all .class files in the current directory and subdirectories
del /s /q *.class

REM Clean output directory if it exists
if exist "output" (
    echo Cleaning output directory...
    rd /s /q output
    mkdir output
)

echo Cleanup complete!
pause