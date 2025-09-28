@echo off
title Crear Paquete de Instalacion - TillUp Print Server
color 0E

echo ========================================
echo    CREAR PAQUETE DE INSTALACION
echo ========================================
echo.

echo [1/4] Creando directorio del paquete...
echo.

REM Crear directorio del paquete
set "packageDir=TillUp-Print-Server-Package"
if exist "%packageDir%" rmdir /s /q "%packageDir%"
mkdir "%packageDir%"

echo ✅ Directorio creado: %packageDir%

echo.
echo [2/4] Copiando archivos del sistema...
echo.

REM Copiar archivos principales
copy "EJECUTAR_SIMPLE_GUI.bat" "%packageDir%\" >nul
copy "service-account.json" "%packageDir%\" >nul
copy "build.gradle.kts" "%packageDir%\" >nul
copy "settings.gradle.kts" "%packageDir%\" >nul
copy "INSTALADOR_CLIENTE.bat" "%packageDir%\" >nul
copy "DESINSTALADOR.bat" "%packageDir%\" >nul
copy "README.md" "%packageDir%\" >nul
copy "INSTALACION.md" "%packageDir%\" >nul

echo ✅ Archivos principales copiados

echo.
echo [3/4] Copiando directorios del sistema...
echo.

REM Copiar directorio src
xcopy "src" "%packageDir%\src" /E /I /Q >nul

REM Copiar directorio gradle
xcopy "gradle" "%packageDir%\gradle" /E /I /Q >nul

REM Copiar directorio logs
if exist "logs" xcopy "logs" "%packageDir%\logs" /E /I /Q >nul

echo ✅ Directorios del sistema copiados

echo.
echo [4/4] Creando archivo de instrucciones...
echo.

REM Crear archivo de instrucciones
echo # TillUp Print Server - Instrucciones de Instalacion > "%packageDir%\INSTRUCCIONES.txt"
echo. >> "%packageDir%\INSTRUCCIONES.txt"
echo 1. INSTALACION AUTOMATICA: >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Ejecuta: INSTALADOR_CLIENTE.bat >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Sigue las instrucciones en pantalla >> "%packageDir%\INSTRUCCIONES.txt"
echo. >> "%packageDir%\INSTRUCCIONES.txt"
echo 2. EJECUTAR APLICACION: >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Doble clic en "TillUp Print Server" en el escritorio >> "%packageDir%\INSTRUCCIONES.txt"
echo    - O ejecuta: EJECUTAR_SIMPLE_GUI.bat >> "%packageDir%\INSTRUCCIONES.txt"
echo. >> "%packageDir%\INSTRUCCIONES.txt"
echo 3. DESINSTALAR: >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Ejecuta: DESINSTALADOR.bat >> "%packageDir%\INSTRUCCIONES.txt"
echo. >> "%packageDir%\INSTRUCCIONES.txt"
echo 4. SOPORTE: >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Email: soporte@tillup.com >> "%packageDir%\INSTRUCCIONES.txt"
echo    - Documentacion: README.md >> "%packageDir%\INSTRUCCIONES.txt"
echo. >> "%packageDir%\INSTRUCCIONES.txt"
echo REQUISITOS: >> "%packageDir%\INSTRUCCIONES.txt"
echo - Java 17 o superior >> "%packageDir%\INSTRUCCIONES.txt"
echo - Windows 10 o superior >> "%packageDir%\INSTRUCCIONES.txt"
echo - Conexion a internet >> "%packageDir%\INSTRUCCIONES.txt"

echo ✅ Archivo de instrucciones creado

echo.
echo ========================================
echo    ¡PAQUETE DE INSTALACION CREADO!
echo ========================================
echo.
echo 📁 Ubicacion del paquete: %packageDir%
echo 📁 Archivos incluidos:
echo    - INSTALADOR_CLIENTE.bat (Instalador automatico)
echo    - DESINSTALADOR.bat (Desinstalador)
echo    - EJECUTAR_SIMPLE_GUI.bat (Ejecutar aplicacion)
echo    - service-account.json (Credenciales Firebase)
echo    - INSTRUCCIONES.txt (Instrucciones de uso)
echo    - README.md (Documentacion completa)
echo.
echo 🚀 Para instalar en el cliente:
echo 1. Copia la carpeta "%packageDir%" al PC del cliente
echo 2. Ejecuta INSTALADOR_CLIENTE.bat
echo 3. Sigue las instrucciones en pantalla
echo.
echo 📞 Soporte: soporte@tillup.com
echo.

pause


