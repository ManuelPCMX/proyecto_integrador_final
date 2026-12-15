@echo off
rem Ejecuta las pruebas JUnit en Windows. Ejecutar desde 03_Software despues de compilar.bat.
setlocal enabledelayedexpansion
set CLASES=
for /r build\pruebas %%f in (*Test.class) do (
  set "R=%%f"
  set "R=!R:%CD%\build\pruebas\=!"
  set "R=!R:.class=!"
  set "R=!R:\=.!"
  set CLASES=!CLASES! !R!
)
java -cp "build\clases;build\pruebas;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" org.junit.runner.JUnitCore %CLASES%
