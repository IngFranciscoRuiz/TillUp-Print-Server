@echo off
title TillUp Print Server - Instalador para Cliente
color 0B

echo ========================================
echo    TILLUP PRINT SERVER - INSTALADOR
echo ========================================
echo.
echo Bienvenido al instalador de TillUp Print Server
echo Sistema POS para Restaurantes
echo.

echo [1/6] Verificando requisitos del sistema...
echo.

REM Verificar Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ ERROR: Java no esta instalado
    echo.
    echo INSTRUCCIONES:
    echo 1. Descarga Java desde: https://adoptium.net/
    echo 2. Instala Java 17 o superior
    echo 3. Ejecuta este instalador nuevamente
    echo.
    pause
    exit /b 1
)
echo ✅ Java esta instalado correctamente

echo.
echo [2/6] Creando directorio de instalacion...
echo.

REM Crear directorio de instalacion
set "installDir=%PROGRAMFILES%\TillUp-Print-Server"
if not exist "%installDir%" mkdir "%installDir%"
echo ✅ Directorio creado: %installDir%

echo.
echo [3/6] Copiando archivos del sistema...
echo.

REM Copiar archivos principales
copy "EJECUTAR_SIMPLE_GUI.bat" "%installDir%\" >nul
copy "service-account.json" "%installDir%\" >nul
copy "build.gradle.kts" "%installDir%\" >nul
copy "settings.gradle.kts" "%installDir%\" >nul

REM Copiar directorio src
xcopy "src" "%installDir%\src" /E /I /Q >nul

REM Copiar directorio gradle
xcopy "gradle" "%installDir%\gradle" /E /I /Q >nul

echo ✅ Archivos copiados exitosamente

echo.
echo [4/6] Creando acceso directo en el escritorio...
echo.

REM Crear acceso directo en el escritorio
set "desktop=%USERPROFILE%\Desktop"
set "target=%installDir%\EJECUTAR_SIMPLE_GUI.bat"
set "shortcut=%desktop%\TillUp Print Server.lnk"

powershell -Command "$WshShell = New-Object -comObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%shortcut%'); $Shortcut.TargetPath = '%target%'; $Shortcut.WorkingDirectory = '%installDir%'; $Shortcut.Description = 'TillUp Print Server - Sistema POS'; $Shortcut.IconLocation = 'shell32.dll,1'; $Shortcut.Save()"

if exist "%shortcut%" (
    echo ✅ Acceso directo creado en el escritorio
) else (
    echo ❌ Error creando acceso directo
)

echo.
echo [5/6] Creando acceso directo en el menu inicio...
echo.

REM Crear acceso directo en el menu inicio
set "startMenu=%APPDATA%\Microsoft\Windows\Start Menu\Programs"
set "startShortcut=%startMenu%\TillUp Print Server.lnk"

powershell -Command "$WshShell = New-Object -comObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%startShortcut%'); $Shortcut.TargetPath = '%target%'; $Shortcut.WorkingDirectory = '%installDir%'; $Shortcut.Description = 'TillUp Print Server - Sistema POS'; $Shortcut.IconLocation = 'shell32.dll,1'; $Shortcut.Save()"

if exist "%startShortcut%" (
    echo ✅ Acceso directo creado en el menu inicio
) else (
    echo ❌ Error creando acceso directo en menu inicio
)

echo.
echo [6/6] Creando archivo de configuracion...
echo.

REM Crear archivo de configuracion
echo # TillUp Print Server - Configuracion > "%installDir%\config.txt"
echo. >> "%installDir%\config.txt"
echo Ruta de instalacion: %installDir% >> "%installDir%\config.txt"
echo Fecha de instalacion: %date% %time% >> "%installDir%\config.txt"
echo Usuario: %USERNAME% >> "%installDir%\config.txt"
echo. >> "%installDir%\config.txt"
echo Para ejecutar: >> "%installDir%\config.txt"
echo 1. Doble clic en "TillUp Print Server" en el escritorio >> "%installDir%\config.txt"
echo 2. O ejecuta: %installDir%\EJECUTAR_SIMPLE_GUI.bat >> "%installDir%\config.txt"
echo. >> "%installDir%\config.txt"
echo Soporte: soporte@tillup.com >> "%installDir%\config.txt"

echo ✅ Archivo de configuracion creado

echo.
echo ========================================
echo    ¡INSTALACION COMPLETADA EXITOSAMENTE!
echo ========================================
echo.
echo 📁 Ubicacion de instalacion: %installDir%
echo 📁 Acceso directo en escritorio: TillUp Print Server
echo 📁 Acceso directo en menu inicio: TillUp Print Server
echo.
echo 🚀 Para ejecutar:
echo 1. Doble clic en "TillUp Print Server" en el escritorio
echo 2. O busca "TillUp Print Server" en el menu inicio
echo.
echo 📞 Soporte: soporte@tillup.com
echo.

pause


