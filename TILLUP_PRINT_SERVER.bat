@echo off
title TillUp Print Server - Principal
color 0A

echo ========================================
echo    TILLUP PRINT SERVER - PRINCIPAL
echo ========================================
echo.

echo [1/4] Compilando proyecto...
call gradlew compileKotlin
if %errorlevel% neq 0 (
    echo ERROR: Compilacion fallo
    pause
    exit /b 1
)
echo Compilacion exitosa
echo.

echo [2/4] Verificando archivo de Firebase...
if not exist "service-account.json" (
    echo ERROR: Archivo service-account.json no encontrado
    echo Por favor descarga las credenciales de Firebase desde la consola.
    pause
    exit /b 1
)
echo Archivo de Firebase encontrado
echo.

echo [3/4] Verificando configuración guardada...
if exist "printserver.config" (
    echo ✅ Archivo de configuración encontrado
    type printserver.config
    echo.
) else (
    echo ⚠️ Archivo de configuración no encontrado
    echo Se usaran valores por defecto
    echo.
)

echo [4/4] Ejecutando Print Server...
echo.
echo ========================================
echo    FUNCIONALIDADES IMPLEMENTADAS:
echo ========================================
echo ✅ Configuración para impresora 80mm
echo ✅ Formato optimizado (48 caracteres)
echo ✅ ESC/POS para 80mm
echo ✅ Formato de ticket mejorado
echo ========================================
echo.
echo INSTRUCCIONES:
echo 1. Se abrira la interfaz con botón "Configurar"
echo 2. Haz clic en "⚙️ Configurar" para abrir el menú
echo 3. Configura la impresora térmica (POS-80)
echo 4. Haz clic en "Guardar Configuración"
echo 5. Crea una orden desde tu app TillUp
echo 6. Observa si se imprime correctamente
echo.
echo ========================================
echo.

call gradlew run

echo.
echo ========================================
echo    PROGRAMA TERMINADO
echo ========================================
echo.
pause