@echo off
echo ========================================
echo  RESTART FOOTBALL MANAGEMENT APP
echo ========================================
echo.

echo [1/3] Cleaning previous build...
call mvn clean

echo.
echo [2/3] Building application...
call mvn install -DskipTests

echo.
echo [3/3] Starting application...
echo.
echo Application will start at: http://localhost:8080
echo Press Ctrl+C to stop
echo.

call mvn spring-boot:run


