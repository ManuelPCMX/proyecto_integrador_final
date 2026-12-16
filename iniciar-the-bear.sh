#!/usr/bin/env bash
# The Bear - Sistema de cafetería (Linux / macOS): compila si hace falta, pide las contraseñas
# la primera vez y arranca el sistema en http://127.0.0.1:8080
set -e
cd "$(dirname "$0")/03_Software"
command -v javac >/dev/null || { echo "No se encontró Java (JDK). Instale el JDK 21 desde https://adoptium.net"; exit 1; }
[ -f build/clases/com/thebear/cafeteria/Aplicacion.class ] || ./scripts/compilar.sh
./scripts/ejecutar.sh --preparar-primer-uso
echo "Abra http://127.0.0.1:8080 en el navegador. Para detener: Ctrl+C"
./scripts/ejecutar.sh
