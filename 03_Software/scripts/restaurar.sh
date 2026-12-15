#!/usr/bin/env bash
# Restaura un respaldo. Detenga la aplicación antes. Uso: ./restaurar.sh respaldos/datos-....tar.gz [carpeta-de-datos]
set -euo pipefail
RESPALDO="${1:?Indique el archivo de respaldo}"; DATOS="${2:-datos}"
[ -f "$RESPALDO" ] || { echo "No existe $RESPALDO"; exit 1; }
if [ -d "$DATOS" ]; then mv "$DATOS" "$DATOS.antes-de-restaurar-$(date +%Y%m%d-%H%M%S)"; fi
mkdir -p "$(dirname "$DATOS")"
tar -xzf "$RESPALDO" -C "$(dirname "$DATOS")"
echo "Datos restaurados desde $RESPALDO en $DATOS"
