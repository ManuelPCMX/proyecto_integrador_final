#!/usr/bin/env bash
# Ejecuta todas las pruebas JUnit y guarda el resultado en build/reportes/pruebas.txt.
source "$(dirname "$0")/comun.sh"
[ -d "$PRUEBAS" ] || "$RAIZ/scripts/compilar.sh"
mkdir -p "$REPORTES"
CLASES_PRUEBA=$(cd "$PRUEBAS" && find . -name '*Test.class' ! -name '*$*' | sed 's|^\./||; s|\.class$||; s|/|.|g' | sort)
echo "=== Ejecutando pruebas JUnit ==="
set +e
java "${JAVA_OPCIONES[@]}" -cp "$CLASES${SEP}$PRUEBAS${SEP}$LIBS" org.junit.runner.JUnitCore $CLASES_PRUEBA 2>&1 | tee "$REPORTES/pruebas.txt"
RESULTADO=${PIPESTATUS[0]}
set -e
echo "Reporte: build/reportes/pruebas.txt"
exit $RESULTADO
