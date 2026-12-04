@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

javac -encoding UTF-8 -d out -sourcepath src src\quiz\Main.java
set BUILD_RESULT=%ERRORLEVEL%

if not "%BUILD_RESULT%"=="0" (
    echo.
    echo Build failed.
    exit /b %BUILD_RESULT%
)

echo Build complete. Run run.bat to start the quiz.
