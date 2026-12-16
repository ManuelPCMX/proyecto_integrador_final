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

FOTO_PORTADA = (RAIZ / "imagenes/fuentes/portada-cafeteria.jpg").as_uri()
FOTOS_MENU = [(RAIZ / f"03_Software/src/main/resources/web/fotos/{c}.jpg").as_uri() for c in ("B-03", "B-07", "A-01", "A-04")]

def portada(titulo, subtitulo):
    """Portada común: foto de la cafetería con logo y título, datos del proyecto y tira de fotos del menú."""
    tira = "".join(f'<img src="{f}" alt="">' for f in FOTOS_MENU)
    return f"""<div class="portada">
<div class="portada-foto" style="background-image:url('{FOTO_PORTADA}')"><div class="portada-velo">
<img class="portada-logo" src="{LOGO}" alt="Logo The Bear">
<div><div class="portada-marca">The Bear · Sistema de cafetería</div><h1>{titulo}</h1><div class="portada-sub">{subtitulo}</div></div>
</div></div>
<table class="portada-datos">
<tr><th>Proyecto</th><td>Proyecto integrador · Ingeniería de Software</td></tr>
<tr><th>Versión</th><td>{datos_proyecto.VERSION}</td></tr>
<tr><th>Estudiante</th><td>✍ [NOMBRE DEL ESTUDIANTE]</td></tr>
<tr><th>Matrícula / grupo</th><td>✍ ______ / ✍ ______</td></tr>
<tr><th>Docente</th><td>✍ ______</td></tr>
<tr><th>Fecha de entrega</th><td>{datos_proyecto.FECHA_ENTREGA}</td></tr>
</table>
<div class="portada-tira">{tira}</div>
<div class="portada-pie">Marca y datos ficticios con fines académicos · fotos con licencia libre (ver imagenes/CREDITOS_DE_IMAGENES.md)</div>
</div>"""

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
    enlaces_relativos(destino)
    return destino

def enlaces_relativos(pdf):
    """Chrome guarda los enlaces a archivos locales como file:///ruta/absoluta. Se convierten a rutas relativas al
    PDF para que funcionen en cualquier copia del repositorio y no expongan rutas de la máquina."""
    import os
    from urllib.parse import unquote, urlparse
    from pypdf import PdfReader, PdfWriter
    from pypdf.generic import NameObject, TextStringObject
    lector = PdfReader(str(pdf)); cambio = False
    escritor = PdfWriter(clone_from=lector)
    for pagina in escritor.pages:
        for anotacion in pagina.get("/Annots") or []:
            objeto = anotacion.get_object(); accion = objeto.get("/A")
            if accion and str(accion.get("/URI", "")).startswith("file:"):
                ruta = unquote(urlparse(str(accion["/URI"])).path)
                accion[NameObject("/URI")] = TextStringObject(os.path.relpath(ruta, pdf.parent).replace(os.sep, "/"))
                cambio = True
    if cambio:
        escritor.write(str(pdf))

if __name__ == "__main__":
    filtro = sys.argv[1] if len(sys.argv) > 1 else ""
    fuentes = sorted(p for p in RAIZ.glob("0[1-7]_*/**/fuentes/*.md") if filtro in str(p))
    for md in fuentes:
        print("  ✔", convertir(md).relative_to(RAIZ))
    print("PDF generados:", len(fuentes))
