@echo off
echo ========================================
echo    TILLUP PRINT SERVER - EJECUTAR
echo ========================================
echo.

echo [1/3] Verificando Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ ERROR: Java no está instalado
    pause
    exit /b 1
)
echo ✅ Java está instalado

echo.
echo [2/3] Verificando archivo de Firebase...
if not exist "service-account.json" (
    echo ❌ ERROR: Archivo service-account.json no encontrado
    pause
    exit /b 1
)
echo ✅ Archivo de Firebase encontrado

echo.
echo [3/3] Iniciando TillUp Print Server...
echo.
echo ========================================
echo    ¡INICIANDO APLICACIÓN!
echo ========================================
echo.

REM Crear directorio de clases si no existe
if not exist "build\classes" mkdir build\classes

REM Compilar la aplicación
echo Compilando aplicación...
javac -d build\classes -cp "src\main\kotlin" src\main\kotlin\com\tillup\printserver\*.kt src\main\kotlin\com\tillup\printserver\model\*.kt src\main\kotlin\com\tillup\printserver\service\*.kt src\main\kotlin\com\tillup\printserver\ui\*.kt

if %errorlevel% neq 0 (
    echo ❌ ERROR: Error compilando la aplicación
    echo.
    echo NOTA: Esta aplicación requiere Kotlin y Compose Desktop.
    echo Por favor usa el instalador automático: .\INSTALAR.bat
    pause
    exit /b 1
)

echo ✅ Aplicación compilada
echo.
echo 🚀 Iniciando TillUp Print Server...
echo.

REM Ejecutar la aplicación
java -cp "build\classes" com.tillup.printserver.Main

pause


