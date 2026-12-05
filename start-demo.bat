@echo off
setlocal
cd /d "%~dp0"
java -version
if errorlevel 1 (
  echo Java 21 is required.
  pause
  exit /b 1
)
set "JAR=ipos-1.0.0.jar"
if not exist "%JAR%" set "JAR=target\ipos-1.0.0.jar"
if not exist "%JAR%" (
  echo JAR not found. Download the CI demo artifact or run mvn clean verify.
  pause
  exit /b 1
)
echo Open http://localhost:8080 after startup. Press Ctrl+C to stop.
java -jar "%JAR%" --server.address=127.0.0.1
pause
