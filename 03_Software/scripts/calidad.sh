#!/usr/bin/env bash
# Controles automáticos de calidad y seguridad (etapa "Calidad y seguridad" del pipeline).
# Sale con código distinto de 0 si algún control falla.
source "$(dirname "$0")/comun.sh"
mkdir -p "$REPORTES"; FALLOS=0; INFORME="$REPORTES/calidad.txt"; : > "$INFORME"
registrar() { echo "$1" | tee -a "$INFORME"; }

# 1. Javadoc estricto: toda clase y método público documentados, sin errores.
if javadoc -quiet -encoding UTF-8 -Xdoclint:all -d "$RAIZ/build/javadoc" -sourcepath "$RAIZ/src/main/java" -subpackages com.thebear.cafeteria > "$REPORTES/javadoc.txt" 2>&1 \
   && ! grep -q "warning" "$REPORTES/javadoc.txt"; then registrar "[OK]   Javadoc sin advertencias"
else registrar "[FALLA] Javadoc con advertencias (ver build/reportes/javadoc.txt)"; FALLOS=$((FALLOS+1)); fi

# 2. Secretos: no deben subirse contraseñas, llaves ni tokens.
if grep -rInE "(BEGIN (RSA |EC )?PRIVATE KEY|AKIA[0-9A-Z]{16}|ghp_[A-Za-z0-9]{36}|password\s*=\s*[^$ ]+)" "$RAIZ/src" "$RAIZ/config" "$RAIZ/scripts" --exclude=calidad.sh > "$REPORTES/secretos.txt"; then
  registrar "[FALLA] Posibles secretos en el código (ver build/reportes/secretos.txt)"; FALLOS=$((FALLOS+1))
else registrar "[OK]   Sin secretos detectados"; fi

# 3. Reglas de arquitectura: el dominio no depende de la web ni de la persistencia.
if grep -rlE "import com\.thebear\.cafeteria\.(web|persistencia|aplicacion)" "$RAIZ/src/main/java/com/thebear/cafeteria/dominio" > "$REPORTES/arquitectura.txt"; then
  registrar "[FALLA] El dominio importa capas superiores (ver build/reportes/arquitectura.txt)"; FALLOS=$((FALLOS+1))
else registrar "[OK]   El dominio no depende de web, aplicación ni persistencia"; fi

# 4. Seguridad de la interfaz: nada de innerHTML, eval ni scripts en línea (XSS).
if grep -nE "innerHTML|outerHTML|eval\(|document\.write" "$RAIZ/src/main/resources/web/app.js" | grep -vE "^[0-9]+:\s*//" > "$REPORTES/xss.txt" \
   || grep -nE "<script>|on(click|load|submit)=" "$RAIZ/src/main/resources/web/index.html" >> "$REPORTES/xss.txt"; then
  registrar "[FALLA] Construcción insegura de HTML (ver build/reportes/xss.txt)"; FALLOS=$((FALLOS+1))
else registrar "[OK]   Interfaz sin innerHTML, eval ni scripts en línea"; fi

# 5. Tamaño de clases: ninguna clase de más de 500 líneas (mantenibilidad).
GRANDES=$(find "$RAIZ/src/main/java" -name '*.java' -exec awk 'END { if (NR > 500) print FILENAME " (" NR " líneas)" }' {} \;)
if [ -n "$GRANDES" ]; then registrar "[FALLA] Clases demasiado grandes: $GRANDES"; FALLOS=$((FALLOS+1))
else registrar "[OK]   Todas las clases tienen 500 líneas o menos"; fi

# 6. Dependencias de ejecución: el artefacto no debe depender de bibliotecas externas.
if grep -rh "^import " "$RAIZ/src/main/java" | grep -vE "^import (static )?(java|javax|com\.sun|com\.thebear)\." > "$REPORTES/dependencias.txt"; then
  registrar "[FALLA] Imports de bibliotecas externas en el código de producción (ver build/reportes/dependencias.txt)"; FALLOS=$((FALLOS+1))
else registrar "[OK]   Sin dependencias externas en tiempo de ejecución"; fi

echo "Informe: build/reportes/calidad.txt"
[ "$FALLOS" -eq 0 ] || { echo "Controles fallidos: $FALLOS"; exit 1; }
