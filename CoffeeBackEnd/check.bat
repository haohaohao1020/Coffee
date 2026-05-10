@echo off
echo ============================================
echo   Coffee Shop - Database & Build Check
echo ============================================
echo.

echo [1/3] Checking MySQL...
mysql -u root -proot -e "SELECT 'MySQL OK' as status;" >nul 2>&1
if %errorlevel% neq 0 (
    echo     [ERROR] MySQL is not running!
    echo     Please start MySQL: net start MySQL80
    pause
    exit /b 1
)
echo     [OK] MySQL is running
echo.

echo [2/3] Checking database...
mysql -u root -proot -e "USE coffee_shop; SELECT COUNT(*) as goods_count FROM goods;"
if %errorlevel% neq 0 (
    echo     [INFO] Initializing database...
    mysql -u root -proot < src\main\resources\init.sql
)
echo.

echo [3/3] Verifying data...
echo.
echo --- Categories (6 categories with icons) ---
mysql -u root -proot -e "USE coffee_shop; SELECT id, name, icon FROM category;"
echo.
echo --- Hot Goods (is_hot=1, has image) ---
mysql -u root -proot -proot -e "USE coffee_shop; SELECT id, name, image, price, is_hot FROM goods WHERE is_hot=1;"
echo.
echo --- New Goods (is_new=1, has image) ---
mysql -u root -proot -e "USE coffee_shop; SELECT id, name, image, price, is_new FROM goods WHERE is_new=1;"
echo.
echo --- Store Info ---
mysql -u root -proot -e "USE coffee_shop; SELECT id, name, logo, business_hours FROM store;"
echo.

echo ============================================
echo   Ready! Now start backend in IDEA
echo ============================================
echo.
echo Steps:
echo 1. Open IntelliJ IDEA
echo 2. File - Open - select e:\LLMcode\Coffee\CoffeeBackEnd
echo 3. Wait for Maven to download dependencies
echo 4. Right-click CoffeeBackendApplication.java - Run
echo 5. Test: http://localhost:8080/store/info
echo.
pause
