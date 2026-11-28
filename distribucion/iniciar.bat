@echo off
chcp 65001 >nul
title Salud Vida - Gestor de Farmacia

:: ============================================================
::  INICIADOR DE SALUD VIDA
::  Verifica Java y ejecuta la aplicación
:: ============================================================

echo.
echo  ============================================================
echo   SALUD VIDA - Gestor de Farmacia
echo  ============================================================
echo.

:: Verificar si Java está disponible
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] No se encontro Java en el sistema.
    echo.
    echo Por favor, instale Java 17 o superior desde:
    echo   https://adoptium.net/temurin/releases/
    echo.
    echo Despues de instalar, reinicie la terminal e intente de nuevo.
    echo.
    pause
    exit /b 1
)

:: Verificar versión de Java (requiere 17+)
for /f "tokens=3 delims= " %%a in ('java -version 2^>^&1 ^| findstr /i "version"') do set JAVA_VER=%%a
set JAVA_VER=%JAVA_VER:"=%
for /f "tokens=1-2 delims=." %%a in ("%JAVA_VER%") do (
    set JAVA_MAJOR=%%a
    set JAVA_MINOR=%%b
)

:: Java 8 reporta version 1.8, Java 9+ reporta version directa (11, 17, 21, etc.)
if "%JAVA_MAJOR%"=="1" (
    set /a JAVA_VERSION=%JAVA_MINOR%
) else (
    set /a JAVA_VERSION=%JAVA_MAJOR%
)

if %JAVA_VERSION% lss 17 (
    echo [ERROR] Se requiere Java 17 o superior. Version detectada: %JAVA_VER%
    echo.
    echo Por favor, actualice Java desde:
    echo   https://adoptium.net/temurin/releases/
    echo.
    pause
    exit /b 1
)

echo [OK] Java %JAVA_VER% detectado (requerido: 17+)
echo.

:: Obtener directorio del script
set "SCRIPT_DIR=%~dp0"
cd /d "%SCRIPT_DIR%"

:: Verificar que el JAR existe
if not exist "SaludVida.jar" (
    echo [ERROR] No se encontro SaludVida.jar en %SCRIPT_DIR%
    echo.
    pause
    exit /b 1
)

:: Verificar carpeta de datos
if not exist "datos" (
    echo [INFO] Creando carpeta de datos...
    mkdir datos 2>nul
)

echo Iniciando Salud Vida...
echo.

:: Ejecutar la aplicación
java -jar "SaludVida.jar"

:: Si hay error, mostrarlo
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] La aplicacion termino con codigo %errorlevel%
    echo.
    pause
)