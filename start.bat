@echo off
echo ========================================
echo    TillUp Print Server v1.0.0
echo ========================================
echo.

REM Verificar que Java esté instalado
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java no está instalado o no está en el PATH
    echo Por favor instala Java 17 o superior
    pause
    exit /b 1
)

REM Verificar que el archivo de credenciales existe
if not exist "service-account.json" (
    echo ERROR: Archivo service-account.json no encontrado
    echo Por favor descarga las credenciales de Firebase y colócalas en la raíz del proyecto
    pause
    exit /b 1
)

echo Iniciando TillUp Print Server...
echo.

REM Ejecutar la aplicación
gradlew.bat run

pause


