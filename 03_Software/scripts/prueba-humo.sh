#!/usr/bin/env bash
# Prueba de humo (etapa "Operación"): arranca el artefacto, consulta /api/salud y el menú, y lo detiene.
# Uso: ./scripts/prueba-humo.sh [ruta-del-jar] [puerto]
source "$(dirname "$0")/comun.sh"
JAR="${1:-$DIST/thebear-cafeteria-$VERSION.jar}"; PUERTO="${2:-18080}"
DATOS="$(mktemp -d)"
THEBEAR_PUERTO="$PUERTO" THEBEAR_CARPETA_DATOS="$DATOS" java -jar "$JAR" > "$DATOS/servidor.log" 2>&1 &
PID=$!; trap 'kill $PID 2>/dev/null || true; rm -rf "$DATOS"' EXIT
for i in $(seq 1 30); do curl -fs "http://127.0.0.1:$PUERTO/api/salud" > /dev/null 2>&1 && break; sleep 0.5; done
echo "=== Prueba de humo de $(basename "$JAR") en el puerto $PUERTO ==="
SALUD=$(curl -fs "http://127.0.0.1:$PUERTO/api/salud") || { echo "[FALLA] El servidor no respondió"; cat "$DATOS/servidor.log"; exit 1; }
echo "GET /api/salud → $SALUD"
echo "$SALUD" | grep -q '"estado":"OK"' || { echo "[FALLA] Salud distinta de OK"; exit 1; }
PRODUCTOS=$(curl -fs "http://127.0.0.1:$PUERTO/api/menu" | grep -o '"id":"[AB]-[0-9]*"' | wc -l | tr -d ' ')
echo "GET /api/menu → $PRODUCTOS productos"
[ "$PRODUCTOS" -gt 0 ] || { echo "[FALLA] El menú está vacío"; exit 1; }
CODIGO=$(curl -s -o /dev/null -w '%{http_code}' "http://127.0.0.1:$PUERTO/api/pedidos")
echo "GET /api/pedidos sin sesión → $CODIGO (se espera 401)"
[ "$CODIGO" = "401" ] || { echo "[FALLA] La API no exige sesión"; exit 1; }
echo "[OK] La versión $(echo "$SALUD" | grep -o '"version":"[^"]*"' | cut -d'"' -f4) funciona."
