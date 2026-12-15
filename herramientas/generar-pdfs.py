#!/usr/bin/env python3
"""Convierte cada documento fuente (Markdown) en PDF.

Busca archivos */fuentes/*.md dentro de 01_ a 07_ y escribe el PDF en la carpeta padre con el
mismo nombre (por ejemplo 03_Ingenieria_de_Requisitos/fuentes/SRS.md → 03_Ingenieria_de_Requisitos/SRS.pdf).
Las rutas de imágenes en el Markdown son relativas al archivo .md.

Requisitos: Python 3 con el paquete «markdown» y Google Chrome o Chromium.
Uso: python3 herramientas/generar-pdfs.py [filtro]
"""
import pathlib, subprocess, sys, tempfile, shutil, re, html
import markdown

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import datos_proyecto

RAIZ = pathlib.Path(__file__).resolve().parent.parent
CSS = (RAIZ / "herramientas" / "estilo-documentos.css").read_text(encoding="utf-8")
CHROME = shutil.which("google-chrome") or shutil.which("chromium") or shutil.which("chromium-browser")

LOGO = (RAIZ / "03_Software/src/main/resources/web/logo-the-bear.jpg").as_uri()

def portada(titulo, subtitulo):
    """Portada común: logo, título, datos del proyecto y del estudiante."""
    return f"""<div class="portada"><img src="{LOGO}" alt="Logo The Bear">
<h1>{titulo}</h1><p><b>{subtitulo}</b></p>
<p>The Bear · Sistema de cafetería — versión {datos_proyecto.VERSION}</p>
<p>Proyecto integrador · Ingeniería de Software</p><br>
<p>Estudiante: ✍ [NOMBRE DEL ESTUDIANTE] · Matrícula: ✍ ______</p>
<p>Grupo: ✍ ______ · Docente: ✍ ______</p>
<p>Fecha de entrega: {datos_proyecto.FECHA_ENTREGA}</p></div>"""

ES_LISTA = re.compile(r"^\s*([-*+]|\d+\.)\s")

def separar_listas(texto):
    """Python-Markdown exige una línea en blanco antes de una lista; se agrega donde falte."""
    salida, en_codigo = [], False
    for linea in texto.split("\n"):
        if linea.lstrip().startswith("```"):
            en_codigo = not en_codigo
        anterior = salida[-1] if salida else ""
        if (not en_codigo and ES_LISTA.match(linea) and anterior.strip()
                and not ES_LISTA.match(anterior) and not anterior.startswith((" ", "\t", "|", ">"))):
            salida.append("")
        salida.append(linea)
    return "\n".join(salida)

def convertir(md: pathlib.Path) -> pathlib.Path:
    texto = md.read_text(encoding="utf-8")
    tablas = datos_proyecto.tablas()
    texto = re.sub(r"\{\{tabla:(\w+)\}\}", lambda m: tablas[m.group(1)], texto)
    texto = re.sub(r"\{\{portada:([^|}]+)\|([^}]*)\}\}", lambda m: portada(m.group(1), m.group(2)), texto)
    titulo = re.search(r"^# (.+)$", texto, re.M)
    texto = separar_listas(texto)
    cuerpo = markdown.markdown(texto, extensions=["tables", "fenced_code", "toc", "attr_list", "sane_lists", "md_in_html"],
                               extension_configs={"toc": {"toc_depth": "2-3", "title": "Contenido"}})
    pagina = f"""<!DOCTYPE html><html lang="es"><head><meta charset="utf-8">
<title>{html.escape(titulo.group(1) if titulo else md.stem)}</title><base href="{md.parent.as_uri()}/">
<style>{CSS}</style></head><body>{cuerpo}</body></html>"""
    destino = md.parent.parent / (md.stem + ".pdf")
    with tempfile.NamedTemporaryFile("w", suffix=".html", delete=False, encoding="utf-8", dir=md.parent) as f:
        f.write(pagina); temporal = pathlib.Path(f.name)
    try:
        subprocess.run([CHROME, "--headless=new", "--no-sandbox", "--disable-gpu", "--no-proxy-server",
                        "--allow-file-access-from-files", "--no-pdf-header-footer",
                        f"--print-to-pdf={destino}", temporal.as_uri()],
                       check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=120)
    finally:
        temporal.unlink()
    return destino

if __name__ == "__main__":
    filtro = sys.argv[1] if len(sys.argv) > 1 else ""
    fuentes = sorted(p for p in RAIZ.glob("0[1-7]_*/**/fuentes/*.md") if filtro in str(p))
    for md in fuentes:
        print("  ✔", convertir(md).relative_to(RAIZ))
    print("PDF generados:", len(fuentes))
