@echo off
rem Compila el código y las pruebas en Windows (cmd o PowerShell). Ejecutar desde 03_Software.
setlocal
if exist build rmdir /s /q build
mkdir build\clases build\pruebas
dir /s /b src\main\java\*.java > build\fuentes.txt
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -d build\clases @build\fuentes.txt || exit /b 1
xcopy /e /i /q src\main\resources build\clases > nul
dir /s /b tests\java\*.java > build\fuentes-pruebas.txt
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -cp "build\clases;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d build\pruebas @build\fuentes-pruebas.txt || exit /b 1
echo Compilacion correcta.
