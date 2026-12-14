@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src/exam/*.java || (echo Build failed. Install JDK 17 or newer. & pause & exit /b 1)
java -cp "out;lib/*" exam.App
pause
