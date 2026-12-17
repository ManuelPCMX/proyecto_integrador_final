@echo off
rem Compila el código y las pruebas en Windows (cmd o PowerShell). Ejecutar desde 03_Software.
setlocal
if exist build rmdir /s /q build
mkdir build\clases build\pruebas
call :listar src\main\java build\fuentes.txt
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -d build\clases @build\fuentes.txt || exit /b 1
xcopy /e /i /q src\main\resources build\clases > nul
call :listar tests\java build\fuentes-pruebas.txt
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -cp "build\clases;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d build\pruebas @build\fuentes-pruebas.txt || exit /b 1
echo Compilacion correcta.
exit /b 0

rem Guarda en %2 las rutas .java de la carpeta %1, relativas a 03_Software. javac separa por
rem espacios las rutas sin comillas, asi que una ruta absoluta falla en "C:\Users\Ana Lopez".
:listar
setlocal enabledelayedexpansion
(for /r %1 %%f in (*.java) do (
  set "R=%%f"
  set "R=!R:%CD%\=!"
  echo !R!
)) > %2
endlocal
exit /b 0
