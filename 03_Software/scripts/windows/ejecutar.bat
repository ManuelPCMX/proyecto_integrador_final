@echo off
rem Ejecuta la aplicación en Windows. Ejecutar desde 03_Software despues de compilar.bat.
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp build\clases com.thebear.cafeteria.Aplicacion %*
