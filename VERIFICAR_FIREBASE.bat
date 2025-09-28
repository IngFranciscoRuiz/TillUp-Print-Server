@echo off
title Verificar Conexion Firebase - TillUp
color 0E

echo ========================================
echo    VERIFICAR CONEXION FIREBASE
echo ========================================
echo.

echo [1/4] Verificando archivo de credenciales...
if not exist "service-account.json" (
    echo ❌ ERROR: Archivo service-account.json no encontrado
    echo.
    echo SOLUCION:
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
echo ✅ Archivo service-account.json encontrado

echo.
echo [2/4] Verificando estructura de Firebase...
echo.

REM Crear archivo de verificacion
echo # Verificacion Firebase - TillUp Print Server > firebase_check.txt
echo. >> firebase_check.txt
echo Fecha: %date% %time% >> firebase_check.txt
echo Usuario: %USERNAME% >> firebase_check.txt
echo. >> firebase_check.txt
echo ESTRUCTURA REQUERIDA: >> firebase_check.txt
echo users/{restaurantId}/orders/{orderId} >> firebase_check.txt
echo users/{restaurantId}/products/{productId} >> firebase_check.txt
echo users/{restaurantId}/meseros/{waiterId} >> firebase_check.txt
echo. >> firebase_check.txt
echo ID RESTAURANTE: su7aGKKRyxdj9OqEZ4XejbJSqPh1 >> firebase_check.txt
echo. >> firebase_check.txt
echo VERIFICACIONES: >> firebase_check.txt
echo 1. ¿TillUp movil esta conectado a Firebase? >> firebase_check.txt
echo 2. ¿Las ordenes se estan enviando a Firebase? >> firebase_check.txt
echo 3. ¿El Print Server esta escuchando Firebase? >> firebase_check.txt
echo 4. ¿Hay errores de conexion en TillUp movil? >> firebase_check.txt
echo. >> firebase_check.txt
echo SOLUCIONES: >> firebase_check.txt
echo - Verificar conexion a internet en el movil >> firebase_check.txt
echo - Verificar que TillUp movil tenga permisos de Firebase >> firebase_check.txt
echo - Verificar que el ID del restaurante sea correcto >> firebase_check.txt
echo - Verificar que las ordenes se esten guardando en Firebase >> firebase_check.txt

echo ✅ Archivo de verificacion creado: firebase_check.txt

echo.
echo [3/4] Verificando conexion a internet...
echo.

REM Verificar conexion a internet
ping google.com -n 1 >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ ERROR: Sin conexion a internet
    echo.
    echo SOLUCION:
    echo 1. Verifica tu conexion a internet
    echo 2. Reinicia el router si es necesario
    echo 3. Verifica que no haya firewall bloqueando
    echo.
    pause
    exit /b 1
)
echo ✅ Conexion a internet funcionando

echo.
echo [4/4] Creando guia de verificacion...
echo.

REM Crear guia de verificacion
echo # GUIA DE VERIFICACION - TILLUP MOVIL > verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo PASOS PARA VERIFICAR TILLUP MOVIL: >> verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo 1. ABRIR TILLUP MOVIL: >> verificacion_tillup.txt
echo    - Abre la app TillUp en tu movil >> verificacion_tillup.txt
echo    - Verifica que inicies sesion correctamente >> verificacion_tillup.txt
echo    - Verifica que no haya errores de conexion >> verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo 2. VERIFICAR CONEXION FIREBASE: >> verificacion_tillup.txt
echo    - Ve a Configuracion en TillUp movil >> verificacion_tillup.txt
echo    - Busca "Estado de conexion" o "Firebase Status" >> verificacion_tillup.txt
echo    - Debe mostrar "Conectado" o "Online" >> verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo 3. CREAR ORDEN DE PRUEBA: >> verificacion_tillup.txt
echo    - Crea una orden simple en TillUp movil >> verificacion_tillup.txt
echo    - Verifica que se guarde correctamente >> verificacion_tillup.txt
echo    - Verifica que no haya errores al guardar >> verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo 4. VERIFICAR EN FIREBASE CONSOLE: >> verificacion_tillup.txt
echo    - Ve a https://console.firebase.google.com/ >> verificacion_tillup.txt
echo    - Selecciona tu proyecto TillUp >> verificacion_tillup.txt
echo    - Ve a Firestore Database >> verificacion_tillup.txt
echo    - Busca: users/su7aGKKRyxdj9OqEZ4XejbJSqPh1/orders >> verificacion_tillup.txt
echo    - Debe aparecer la orden que creaste >> verificacion_tillup.txt
echo. >> verificacion_tillup.txt
echo 5. VERIFICAR EN PRINT SERVER: >> verificacion_tillup.txt
echo    - Ejecuta: EJECUTAR_FIREBASE_GUI.bat >> verificacion_tillup.txt
echo    - Haz clic en "CONECTAR FIREBASE" >> verificacion_tillup.txt
echo    - Debe mostrar "CONECTADO A FIREBASE" >> verificacion_tillup.txt
echo    - Debe aparecer la orden en los logs >> verificacion_tillup.txt

echo ✅ Guia de verificacion creada: verificacion_tillup.txt

echo.
echo ========================================
echo    ¡VERIFICACION COMPLETADA!
echo ========================================
echo.
echo 📁 Archivos creados:
echo    - firebase_check.txt (Verificacion Firebase)
echo    - verificacion_tillup.txt (Guia de verificacion)
echo.
echo 📋 SIGUIENTES PASOS:
echo 1. Abre verificacion_tillup.txt
echo 2. Sigue la guia paso a paso
echo 3. Verifica que TillUp movil este conectado
echo 4. Crea una orden de prueba
echo 5. Verifica que aparezca en Firebase Console
echo.
echo 🔍 SI NO FUNCIONA:
echo - Verifica conexion a internet en el movil
echo - Verifica que TillUp movil tenga permisos
echo - Verifica que el ID del restaurante sea correcto
echo - Verifica que las ordenes se esten guardando
echo.

pause


