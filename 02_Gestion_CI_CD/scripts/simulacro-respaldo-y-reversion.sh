#!/usr/bin/env bash
# Simulacro local de operación: instala la versión base, registra datos, respalda, instala una versión
# nueva de prueba, la revierte a la base y restaura el respaldo. Verifica cada paso con la API.
# Uso: ./02_Gestion_CI_CD/scripts/simulacro-respaldo-y-reversion.sh   (desde la raíz, tras empaquetar)
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/../.." && pwd)"; SW="$RAIZ/03_Software"
BASE=$(grep -o 'VERSION = "[^"]*"' "$SW/src/main/java/com/thebear/cafeteria/config/Configuracion.java" | cut -d'"' -f2)
ZIP="$SW/build/dist/thebear-cafeteria-$BASE.zip"; [ -f "$ZIP" ] || { echo "Primero ejecute 03_Software/scripts/empaquetar.sh"; exit 1; }
TRABAJO="$(mktemp -d)"; PUERTO=18095
# Contraseña temporal, solo para este simulacro (la instalación nueva no trae contraseñas)
CLAVE="Simulacro$(date +%s%N | sha256sum | head -c 10)1"; URL="http://127.0.0.1:$PUERTO"; PID=""
detener() { [ -n "$PID" ] && kill "$PID" 2>/dev/null && wait "$PID" 2>/dev/null || true; PID=""; }
trap 'detener; rm -rf "$TRABAJO"' EXIT
iniciar() { # $1 = carpeta de instalación
  (cd "$1" && THEBEAR_PUERTO=$PUERTO THEBEAR_CARPETA_DATOS="$TRABAJO/sucursal/datos" \
     exec java -Dstdout.encoding=UTF-8 -jar thebear-cafeteria-*.jar >> "$TRABAJO/servidor.log" 2>&1) &
  PID=$!; for i in $(seq 1 40); do curl -fs "$URL/api/salud" >/dev/null 2>&1 && return; sleep 0.25; done; echo "No inició"; exit 1; }
version() { curl -fs "$URL/api/version" | grep -o '"version":"[^"]*"' | cut -d'"' -f4; }
pedidos() { curl -fs -b "$TRABAJO/c" "$URL/api/pedidos" | grep -o '"id":"P-[0-9]*"' | wc -l | tr -d ' '; }
sesion() { curl -fs -c "$TRABAJO/c" -H 'X-TheBear: 1' -H 'Content-Type: application/json' \
            -d "{\"usuario\":\"ana.barista\",\"contrasena\":\"$CLAVE\"}" "$URL/api/sesion" >/dev/null; }
asignar_clave() { # la instalación nueva no trae contraseñas: se asigna una temporal con la opción oficial
  (cd "$1" && echo "$CLAVE" | THEBEAR_CARPETA_DATOS="$TRABAJO/sucursal/datos" \
     java -Dstdout.encoding=UTF-8 -jar thebear-cafeteria-*.jar --cambiar-contrasena ana.barista | sed 's/^/   /'); }
pedido() { curl -fs -b "$TRABAJO/c" -H 'X-TheBear: 1' -H 'Content-Type: application/json' \
            -d '{"clienteId":"C-0001","paraLlevar":true,"lineas":[{"productoId":"B-03","cantidad":1,"extras":["SHOT_EXTRA"]}]}' \
            "$URL/api/pedidos" | grep -o '"id":"P-[0-9]*"'; }

echo "=== Simulacro de respaldo y reversión · $(date '+%Y-%m-%d %H:%M:%S') ==="
mkdir -p "$TRABAJO/base" && unzip -q "$ZIP" -d "$TRABAJO/base"; INST_BASE=$(ls -d "$TRABAJO"/base/thebear-cafeteria-*)
echo "1. Instalar v$BASE, asignar contraseña y registrar un pedido"; asignar_clave "$INST_BASE"; iniciar "$INST_BASE"; sesion; echo "   versión=$(version) $(pedido) pedidos=$(pedidos)"
echo "2. Respaldar los datos (respaldar.sh) con el servicio detenido"; detener
(cd "$TRABAJO/sucursal" && "$INST_BASE/respaldar.sh" datos | sed 's/^/   /'); RESPALDO=$(ls "$TRABAJO"/sucursal/respaldos/*.tar.gz)

echo "3. Construir e instalar una versión nueva de prueba (9.9.9-simulacro) sobre los mismos datos"
rm -rf "$TRABAJO/nueva-src" && mkdir -p "$TRABAJO/nueva-src" && cp -r "$SW/src" "$SW/scripts" "$SW/config" "$SW/LEEME-INSTALACION.txt" "$SW/lib" "$SW/tests" "$TRABAJO/nueva-src/"
sed -i 's/VERSION = "[^"]*"/VERSION = "9.9.9"/' "$TRABAJO/nueva-src/src/main/java/com/thebear/cafeteria/config/Configuracion.java"
(cd "$TRABAJO/nueva-src" && ./scripts/compilar.sh >/dev/null 2>&1 && ./scripts/empaquetar.sh >/dev/null 2>&1)
mkdir -p "$TRABAJO/nueva" && unzip -q "$TRABAJO"/nueva-src/build/dist/*.zip -d "$TRABAJO/nueva"; INST_NUEVA=$(ls -d "$TRABAJO"/nueva/thebear-cafeteria-*)
iniciar "$INST_NUEVA"; sesion; echo "   versión=$(version) $(pedido) pedidos=$(pedidos)  ← se registra un pedido con la versión nueva"

echo "4. Incidente simulado: se decide revertir. Detener, reinstalar v$BASE y restaurar el respaldo"
detener; (cd "$TRABAJO/sucursal" && "$INST_BASE/restaurar.sh" "$RESPALDO" datos | sed 's/^/   /')
iniciar "$INST_BASE"; sesion; V=$(version); N=$(pedidos)
echo "   versión=$V pedidos=$N"
[ "$V" = "$BASE" ] && [ "$N" = "1" ] && echo "[OK] Reversión a v$BASE con los datos del respaldo (1 pedido; el de la versión revertida queda en la carpeta datos.antes-de-restaurar-*)" \
  || { echo "[FALLA] versión=$V pedidos=$N"; exit 1; }
ls -d "$TRABAJO"/sucursal/datos.antes-de-restaurar-* >/dev/null && echo "   Copia de seguridad de los datos reemplazados: $(basename "$(ls -d "$TRABAJO"/sucursal/datos.antes-de-restaurar-*)")"
