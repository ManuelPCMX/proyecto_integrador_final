@echo off
rem Inicia la version instalada (desde la carpeta del paquete descomprimido).
cd /d "%~dp0"
for %%j in (thebear-cafeteria-*.jar) do java -jar "%%j" --config config\aplicacion.properties %*
