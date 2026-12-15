#!/usr/bin/env bash
# Variables compartidas por los scripts. Se ejecutan desde cualquier carpeta.
set -euo pipefail
RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(grep -o 'VERSION = "[^"]*"' "$RAIZ/src/main/java/com/thebear/cafeteria/config/Configuracion.java" | cut -d'"' -f2)"
CLASES="$RAIZ/build/clases"
PRUEBAS="$RAIZ/build/pruebas"
REPORTES="$RAIZ/build/reportes"
DIST="$RAIZ/build/dist"
SEP=":"; case "$(uname -s 2>/dev/null)" in MINGW*|MSYS*|CYGWIN*) SEP=";";; esac
LIBS="$RAIZ/lib/junit-4.13.2.jar${SEP}$RAIZ/lib/hamcrest-core-1.3.jar"
JAVA_OPCIONES=(-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 "-Djava.util.logging.SimpleFormatter.format=%1\$tF %1\$tT %4\$s %3\$s: %5\$s%6\$s%n")
export RAIZ VERSION CLASES PRUEBAS REPORTES DIST SEP LIBS
