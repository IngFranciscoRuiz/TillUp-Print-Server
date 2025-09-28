@echo off
title TillUp Print Server - Desinstalador
color 0C

echo ========================================
echo    TILLUP PRINT SERVER - DESINSTALADOR
echo ========================================
echo.
echo ¿Estas seguro de que quieres desinstalar TillUp Print Server?
echo.
echo Esto eliminara:
echo - Archivos del programa
echo - Accesos directos
echo - Configuraciones
echo.
set /p confirm="Escribe 'SI' para confirmar: "

if /i not "%confirm%"=="SI" (
    echo.
    echo Desinstalacion cancelada.
    pause
    exit /b 0
)

echo.
echo [1/4] Eliminando acceso directo del escritorio...
echo.

REM Eliminar acceso directo del escritorio
set "desktop=%USERPROFILE%\Desktop"
set "shortcut=%desktop%\TillUp Print Server.lnk"

if exist "%shortcut%" (
    del "%shortcut%"
    echo ✅ Acceso directo del escritorio eliminado
) else (
    echo ⚠️ Acceso directo del escritorio no encontrado
)

echo.
echo [2/4] Eliminando acceso directo del menu inicio...
echo.

REM Eliminar acceso directo del menu inicio
set "startMenu=%APPDATA%\Microsoft\Windows\Start Menu\Programs"
set "startShortcut=%startMenu%\TillUp Print Server.lnk"

if exist "%startShortcut%" (
    del "%startShortcut%"
    echo ✅ Acceso directo del menu inicio eliminado
) else (
    echo ⚠️ Acceso directo del menu inicio no encontrado
)

echo.
echo [3/4] Eliminando archivos del programa...
echo.

REM Eliminar directorio de instalacion
set "installDir=%PROGRAMFILES%\TillUp-Print-Server"

if exist "%installDir%" (
    rmdir /s /q "%installDir%"
    echo ✅ Archivos del programa eliminados
) else (
    echo ⚠️ Directorio del programa no encontrado
)

echo.
echo [4/4] Limpiando archivos temporales...
echo.

REM Eliminar archivos temporales
if exist "%TEMP%\TillUp*" (
    del /q "%TEMP%\TillUp*"
    echo ✅ Archivos temporales eliminados
)

echo.
echo ========================================
echo    ¡DESINSTALACION COMPLETADA!
echo ========================================
echo.
echo TillUp Print Server ha sido desinstalado exitosamente.
echo.
echo Si cambias de opinion, puedes reinstalar ejecutando:
echo INSTALADOR_CLIENTE.bat
echo.

pause


