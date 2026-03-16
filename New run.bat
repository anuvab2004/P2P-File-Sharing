@echo off
echo Compiling P2P File Share (Web UI Edition)...

REM Create output directory
if not exist out mkdir out

REM Get all Java files
dir /s /b src\*.java > sources.txt

REM Compile
javac -cp "lib\core-3.4.1.jar;." -d out @sources.txt

REM Run
echo.
echo Starting server...
java -cp "lib\core-3.4.1.jar;out" com.p2p.fileshare.Main

pause