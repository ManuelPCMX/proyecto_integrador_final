#!/usr/bin/env bash
# Inicia la versión instalada (desde la carpeta del paquete descomprimido).
cd "$(dirname "$0")"
exec java -jar thebear-cafeteria-*.jar --config config/aplicacion.properties "$@"
