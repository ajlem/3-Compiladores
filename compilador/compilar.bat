@echo off
REM Script para ejecutar el compilador usando el JAR generado por NetBeans
setlocal enabledelayedexpansion

REM Cambiar a la carpeta del script
cd /d %~dp0

REM Pedir nombre de archivo
set /p FILENAME=Introduce el nombre del archivo de entrada (debe estar en CODE_IN/): 

REM Comprobar si el archivo existe
if not exist "CODE_IN\%FILENAME%" (
    echo El archivo CODE_IN\%FILENAME% no existe.
    pause
    exit /b 1
)

REM Ejecutar el JAR generado por NetBeans
if not exist "dist\Compilador.jar" (
    echo No se encuentra dist\Compilador.jar. Compilar el proyecto en NetBeans primero.
    pause
    exit /b 1
)

java -jar dist\Compilador.jar %FILENAME%

REM Mostrar archivos de salida
if exist "CODE_OUT\%FILENAME:_=.%.X68" (
    echo --- Codigo ensamblador generado: CODE_OUT\%FILENAME:_=.%.X68
)
if exist "CODE_OUT\%FILENAME:_=.%_tac.txt" (
    echo --- TAC generado: CODE_OUT\%FILENAME:_=.%_tac.txt
)
if exist "CODE_OUT\%FILENAME:_=.%_symbolTable.txt" (
    echo --- Tabla de simbolos: CODE_OUT\%FILENAME:_=.%_symbolTable.txt
)

pause
