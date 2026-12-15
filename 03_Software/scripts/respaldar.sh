#!/usr/bin/env bash
# Respalda la carpeta de datos en respaldos/datos-AAAAMMDD-HHMMSS.tar.gz.
# Uso: ./respaldar.sh [carpeta-de-datos]   (por defecto: datos)
set -euo pipefail
DATOS="${1:-datos}"; mkdir -p respaldos
[ -d "$DATOS" ] || { echo "No existe la carpeta de datos '$DATOS'"; exit 1; }
ARCHIVO="respaldos/datos-$(date +%Y%m%d-%H%M%S).tar.gz"
tar -czf "$ARCHIVO" -C "$(dirname "$DATOS")" "$(basename "$DATOS")"
echo "Respaldo creado: $ARCHIVO ($(tar -tzf "$ARCHIVO" | grep -c '\.json$') archivos JSON)"
