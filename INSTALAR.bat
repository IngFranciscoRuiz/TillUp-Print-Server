@echo off
echo ========================================
echo    TILLUP PRINT SERVER - INSTALADOR
echo ========================================
echo.

echo [1/4] Verificando Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ ERROR: Java no está instalado
    echo Por favor instala Java 17 o superior desde: https://adoptium.net/
    pause
    exit /b 1
)
echo ✅ Java está instalado correctamente

echo.
echo [2/4] Verificando archivo de Firebase...
if not exist "service-account.json" (
    echo ❌ ERROR: Archivo service-account.json no encontrado
    echo.
    echo INSTRUCCIONES:
    echo 1. Ve a https://console.firebase.google.com/
    echo 2. Selecciona tu proyecto TillUp
    echo 3. Ve a Configuracion ^> Cuentas de servicio
    echo 4. Genera una nueva clave privada
    echo 5. Descarga el archivo JSON
    echo 6. Renombralo a 'service-account.json'
    echo 7. Colocalo en esta carpeta
    echo.
    pause
    exit /b 1
)
echo ✅ Archivo de Firebase encontrado

echo.
echo [3/4] Descargando dependencias...
call gradlew.bat build --no-daemon
if %errorlevel% neq 0 (
    echo ❌ ERROR: No se pudieron descargar las dependencias
    pause
    exit /b 1
)
echo ✅ Dependencias descargadas

echo.
echo [4/4] Iniciando TillUp Print Server...
echo.
echo ========================================
echo    ¡INSTALACIÓN COMPLETADA!
echo ========================================
echo.
echo La aplicación se abrirá ahora...
echo.

call gradlew.bat run --no-daemon

pause


