@echo off
title Crear Acceso Directo - TillUp Print Server
color 0A

echo ========================================
echo    CREAR ACCESO DIRECTO - TILLUP
echo ========================================
echo.

echo [1/3] Creando acceso directo en el escritorio...
echo.

REM Crear acceso directo en el escritorio
set "desktop=%USERPROFILE%\Desktop"
set "target=%CD%\EJECUTAR_SIMPLE_GUI.bat"
set "shortcut=%desktop%\TillUp Print Server.lnk"

echo Creando acceso directo...
echo Ruta objetivo: %target%
echo Ruta acceso directo: %shortcut%

REM Crear el acceso directo usando PowerShell
powershell -Command "$WshShell = New-Object -comObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%shortcut%'); $Shortcut.TargetPath = '%target%'; $Shortcut.WorkingDirectory = '%CD%'; $Shortcut.Description = 'TillUp Print Server - Sistema POS'; $Shortcut.IconLocation = 'shell32.dll,1'; $Shortcut.Save()"

if exist "%shortcut%" (
    echo ✅ Acceso directo creado exitosamente
    echo 📁 Ubicacion: %shortcut%
) else (
    echo ❌ Error creando acceso directo
)

echo.
echo [2/3] Creando acceso directo en el menu inicio...
echo.

REM Crear acceso directo en el menu inicio
set "startMenu=%APPDATA%\Microsoft\Windows\Start Menu\Programs"
set "startShortcut=%startMenu%\TillUp Print Server.lnk"

powershell -Command "$WshShell = New-Object -comObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%startShortcut%'); $Shortcut.TargetPath = '%target%'; $Shortcut.WorkingDirectory = '%CD%'; $Shortcut.Description = 'TillUp Print Server - Sistema POS'; $Shortcut.IconLocation = 'shell32.dll,1'; $Shortcut.Save()"

if exist "%startShortcut%" (
    echo ✅ Acceso directo en menu inicio creado
) else (
    echo ❌ Error creando acceso directo en menu inicio
)

echo.
echo [3/3] Creando archivo de configuracion...
echo.

REM Crear archivo de configuracion
echo # TillUp Print Server - Configuracion > config.txt
echo. >> config.txt
echo Ruta de instalacion: %CD% >> config.txt
echo Fecha de instalacion: %date% %time% >> config.txt
echo Usuario: %USERNAME% >> config.txt
echo. >> config.txt
echo Para ejecutar: >> config.txt
echo 1. Doble clic en "TillUp Print Server" en el escritorio >> config.txt
echo 2. O ejecuta: EJECUTAR_SIMPLE_GUI.bat >> config.txt
echo. >> config.txt
echo Soporte: soporte@tillup.com >> config.txt

echo ✅ Archivo de configuracion creado

echo.
echo ========================================
echo    ¡ACCESO DIRECTO CREADO EXITOSAMENTE!
echo ========================================
echo.
echo 📁 Acceso directo en escritorio: TillUp Print Server
echo 📁 Acceso directo en menu inicio: TillUp Print Server
echo 📁 Archivo de configuracion: config.txt
echo.
echo 🚀 Para ejecutar: Doble clic en "TillUp Print Server" en el escritorio
echo.

pause


