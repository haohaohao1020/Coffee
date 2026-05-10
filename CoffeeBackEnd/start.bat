@echo off
echo ============================================
echo   Coffee Shop Backend - Quick Start
echo ============================================
echo.

echo [1/4] Checking MySQL...
mysql -u root -proot -e "SELECT 'MySQL is running' AS status;" >nul 2>&1
if %errorlevel% equ 0 (
    echo     [OK] MySQL is running
) else (
    echo     [ERROR] MySQL is not running!
    echo     Please start MySQL service first:
    echo     net start MySQL80
    pause
    exit /b 1
)
echo.

echo [2/4] Checking database...
mysql -u root -proot -e "USE coffee_shop; SELECT COUNT(*) as goods_count FROM goods;"
if %errorlevel% neq 0 (
    echo     [INFO] Database not found, initializing...
    mysql -u root -proot < src\main\resources\init.sql
)
echo.

echo [3/4] Compiling project...
echo     This may take a few minutes on first run...
echo.

if exist "mvnw.cmd" (
    call mvnw.cmd clean compile spring-boot:run
) else (
    echo     [ERROR] Maven wrapper not found!
    echo.
    echo     Please use one of the following methods:
    echo     1. Open project in IntelliJ IDEA:
    echo        File - Open - Select CoffeeBackEnd folder
    echo        Wait for Maven to download dependencies
    echo        Right-click CoffeeBackendApplication.java - Run
    echo.
    echo     2. Or install Maven and run:
    echo        mvn clean compile spring-boot:run
    echo.
    pause
    exit /b 1
)

pause
