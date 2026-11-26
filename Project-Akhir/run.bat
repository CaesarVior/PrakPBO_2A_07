@echo off
if not exist out mkdir out
dir /s /B src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if %errorlevel% neq 0 (
    del sources.txt
    pause
    exit /b %errorlevel%
)
del sources.txt
java -cp out com.fintrack.Main
