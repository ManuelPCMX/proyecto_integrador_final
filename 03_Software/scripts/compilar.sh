#!/usr/bin/env bash
# Compila el código (Java 17, advertencias tratadas como errores) y las pruebas.
source "$(dirname "$0")/comun.sh"
rm -rf "$CLASES" "$PRUEBAS"; mkdir -p "$CLASES" "$PRUEBAS"
echo "=== Compilando The Bear $VERSION ==="
find "$RAIZ/src/main/java" -name '*.java' > "$RAIZ/build/fuentes.txt"
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -d "$CLASES" @"$RAIZ/build/fuentes.txt"
cp -r "$RAIZ/src/main/resources/." "$CLASES/"
find "$RAIZ/tests/java" -name '*.java' > "$RAIZ/build/fuentes-pruebas.txt"
javac -encoding UTF-8 --release 17 -Xlint:all -Werror -cp "$CLASES${SEP}$LIBS" -d "$PRUEBAS" @"$RAIZ/build/fuentes-pruebas.txt"
echo "Compilación correcta: $(find "$CLASES" -name '*.class' | wc -l | tr -d ' ') clases, $(wc -l < "$RAIZ/build/fuentes-pruebas.txt" | tr -d ' ') archivos de prueba."
