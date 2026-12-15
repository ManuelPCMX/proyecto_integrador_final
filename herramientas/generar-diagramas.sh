#!/usr/bin/env bash
# Regenera todos los diagramas (SVG + PNG) a partir de sus fuentes editables.
#   *.dot → Graphviz (https://graphviz.org)      *.mmd → Mermaid CLI (npm i -g @mermaid-js/mermaid-cli)
# Uso: ./herramientas/generar-diagramas.sh   (desde la raíz del repositorio)
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
CONFIG_MERMAID="$RAIZ/herramientas/mermaid-config.json"
total=0
while IFS= read -r fuente; do
  destino="$(dirname "$(dirname "$fuente")")"
  base="$(basename "${fuente%.*}")"
  case "$fuente" in
    *.dot)
      dot -Tsvg "$fuente" -o "$destino/$base.svg"
      dot -Tpng -Gdpi=150 "$fuente" -o "$destino/$base.png" ;;
    *.mmd)
      mmdc -q -c "$CONFIG_MERMAID" -b white -i "$fuente" -o "$destino/$base.svg"
      mmdc -q -c "$CONFIG_MERMAID" -b white -w 1800 -s 2 -i "$fuente" -o "$destino/$base.png" ;;
  esac
  echo "  ✔ ${destino#$RAIZ/}/$base.{svg,png}"
  total=$((total+1))
done < <(find "$RAIZ/01_Documentacion_Tecnica" "$RAIZ/02_Gestion_CI_CD" -path '*/fuentes/*' \( -name '*.dot' -o -name '*.mmd' \) | sort)
echo "Diagramas generados: $total"
