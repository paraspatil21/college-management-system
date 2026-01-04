@echo off
echo Compiling College Management System...
javac -d bin -cp ".;lib/*;src" src/Main.java src/backend/*.java src/frontend/*.java

if %errorlevel% neq 0 (
    echo Compilation failed! Make sure the MySQL Connector JAR is in the 'lib' folder.
    pause
    exit /b
)

echo Starting Application...
java -cp "bin;lib/*" Main
pause