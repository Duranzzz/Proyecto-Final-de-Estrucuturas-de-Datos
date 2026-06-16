@echo off
set "PATH=C:\Users\Usuario\.jdks\openjdk-25.0.2\bin;%PATH%"
title Sistema Bancario
echo.
echo =========================================
echo    Compilando el Sistema Bancario...
echo =========================================
echo.

where javac >nul 2>nul
if %errorlevel% equ 0 (
    set "JAVAC=javac"
    set "JAVA=java"
    goto COMPILAR
)

echo javac no esta en el PATH. Buscando en tu computadora...
echo.

set "JAVAC_FOUND="

for /d %%D in ("%USERPROFILE%\.jdks\*") do (
    if exist "%%D\bin\javac.exe" (
        set "JAVAC_FOUND=%%D\bin"
    )
)

for /d %%D in ("C:\Program Files\Java\*") do (
    if exist "%%D\bin\javac.exe" (
        set "JAVAC_FOUND=%%D\bin"
    )
)

for /d %%D in ("C:\Program Files (x86)\Java\*") do (
    if exist "%%D\bin\javac.exe" (
        set "JAVAC_FOUND=%%D\bin"
    )
)

if defined JAVAC_FOUND (
    echo =========================================
    echo   SE ENCONTRO javac en:
    echo   %JAVAC_FOUND%
    echo =========================================
    echo.
    echo Para que este archivo funcione automaticamente,
    echo abre run.bat con un editor de texto y agrega
    echo esta linea DEBAJO de "@echo off":
    echo.
    echo   set "PATH=%JAVAC_FOUND%;%%PATH%%"
    echo.
    echo Luego guarda y vuelve a ejecutar.
    echo.
    echo Presiona una tecla para cerrar...
    pause >nul
    exit /b 1
) else (
    echo =========================================
    echo   NO se encontro javac en esta computadora.
    echo   Necesitas instalar el JDK de Java.
    echo =========================================
    echo.
    echo Presiona una tecla para cerrar...
    pause >nul
    exit /b 1
)

:COMPILAR
mkdir bin 2>nul
"%JAVAC%" -d bin src\*.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Hubo un problema al compilar.
    echo.
    echo Presiona una tecla para cerrar...
    pause >nul
    exit /b 1
)

echo [EXITO] Compilacion exitosa. Iniciando...
echo.
"%JAVA%" -cp bin SistemaBancario.Main

echo.
echo Presiona una tecla para cerrar...
pause >nul
