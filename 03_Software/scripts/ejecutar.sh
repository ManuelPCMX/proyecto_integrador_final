#!/usr/bin/env bash
# Ejecuta la aplicación desde el código compilado. Uso: ./scripts/ejecutar.sh [--config ruta]
source "$(dirname "$0")/comun.sh"
[ -d "$CLASES" ] || "$RAIZ/scripts/compilar.sh"
cd "$RAIZ"
exec java "${JAVA_OPCIONES[@]}" -cp "$CLASES" com.thebear.cafeteria.Aplicacion "$@"
