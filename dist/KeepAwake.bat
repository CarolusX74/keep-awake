@echo off
title KeepAwake - PensaInfra
setlocal

echo ================================
echo     KeepAwake - PensaInfra
echo ================================
echo.
echo Iniciando aplicación...
echo.

rem --- Intentar ejecutar sin consola ---
where javaw >nul 2>nul
if %errorlevel%==0 (
    start "" javaw -jar "%~dp0keep-awake-1.2.0.jar"
) else (
    echo No se encontró javaw.exe, intentando con java...
    java -jar "%~dp0keep-awake-1.2.0.jar"
)

if %errorlevel% neq 0 (
    echo.
    echo ⚠️  Error: asegúrese de tener instalado Java 8 o superior.
    pause
)

endlocal
