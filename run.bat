@echo off
cd /d "%~dp0"

if not exist out\quiz\Main.class (
    echo The project has not been compiled yet. Run build.bat first.
    exit /b 1
)

java -cp out quiz.Main
