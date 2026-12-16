@echo off
rem ============================================================
rem  The Bear - Sistema de cafeteria
rem  Doble clic en este archivo para compilar (si hace falta),
rem  asignar las contrasenas la primera vez y arrancar el sistema.
rem ============================================================
title The Bear - Sistema de cafeteria
chcp 65001 > nul
cd /d "%~dp003_Software"

where javac > nul 2> nul
if errorlevel 1 (
  echo.
  echo No se encontro Java ^(JDK^). Instale el JDK 21 desde https://adoptium.net
  echo y vuelva a abrir este archivo.
  echo.
  pause
  exit /b 1
)

if not exist build\clases\com\thebear\cafeteria\Aplicacion.class (
  echo Compilando por primera vez...
  call scripts\windows\compilar.bat
  if errorlevel 1 (
    echo.
    echo La compilacion fallo. Revise los mensajes de arriba.
    pause
    exit /b 1
  )
)

call scripts\windows\ejecutar.bat --preparar-primer-uso
if errorlevel 1 (
  echo.
  pause
  exit /b 1
)

echo.
echo Abriendo http://127.0.0.1:8080 en el navegador...
echo Para detener el sistema cierre esta ventana o presione Ctrl+C.
echo.
start "" cmd /c "timeout /t 3 > nul & start http://127.0.0.1:8080"
call scripts\windows\ejecutar.bat
pause
