#!/usr/bin/env bash
# Genera el artefacto liberable: build/dist/thebear-cafeteria-VERSION.jar y un .zip instalable.
source "$(dirname "$0")/comun.sh"
[ -d "$CLASES" ] || "$RAIZ/scripts/compilar.sh"
rm -rf "$DIST"; mkdir -p "$DIST/thebear-cafeteria-$VERSION/config"
JAR="$DIST/thebear-cafeteria-$VERSION.jar"
printf 'Main-Class: com.thebear.cafeteria.Aplicacion\nImplementation-Title: The Bear Cafeteria\nImplementation-Version: %s\n' "$VERSION" > "$RAIZ/build/manifiesto.txt"
jar --create --file "$JAR" --manifest "$RAIZ/build/manifiesto.txt" -C "$CLASES" .
PAQ="$DIST/thebear-cafeteria-$VERSION"
cp "$JAR" "$PAQ/"
cp "$RAIZ/config/aplicacion.properties.ejemplo" "$PAQ/config/aplicacion.properties"
cp "$RAIZ/scripts/iniciar.sh" "$RAIZ/scripts/windows/iniciar.bat" "$RAIZ/scripts/respaldar.sh" "$RAIZ/scripts/restaurar.sh" "$PAQ/"
cp "$RAIZ/LEEME-INSTALACION.txt" "$PAQ/"
(cd "$DIST" && rm -f "thebear-cafeteria-$VERSION.zip" && \
  if command -v zip >/dev/null; then zip -qr "thebear-cafeteria-$VERSION.zip" "thebear-cafeteria-$VERSION"; \
  else jar --create --file "thebear-cafeteria-$VERSION.zip" "thebear-cafeteria-$VERSION"; fi)
(cd "$DIST" && sha256sum "thebear-cafeteria-$VERSION.jar" "thebear-cafeteria-$VERSION.zip" > SHA256SUMS.txt)
echo "Artefactos en build/dist:"; ls -1 "$DIST"
