#!/usr/bin/env python3
"""Genera imagenes/banner.jpg e imagenes/infografia.png desde banner.html e infografia.html.
Requisitos: pip install playwright pillow y Google Chrome. Uso: python3 imagenes/fuentes/generar.py"""
import pathlib
from playwright.sync_api import sync_playwright
from PIL import Image
d = pathlib.Path(__file__).resolve().parent
with sync_playwright() as p:
    b = p.chromium.launch(executable_path="/usr/bin/google-chrome", args=["--no-proxy-server", "--allow-file-access-from-files"])
    for nombre, alto, completa in [("banner", 520, False), ("infografia", 1000, True)]:
        pg = b.new_page(viewport={"width": 1600, "height": alto})
        pg.goto((d / f"{nombre}.html").as_uri())
        pg.wait_for_timeout(500)
        pg.screenshot(path=str(d.parent / f"{nombre}.png"), full_page=completa)
    b.close()
Image.open(d.parent / "banner.png").convert("RGB").save(d.parent / "banner.jpg", quality=86, optimize=True)
(d.parent / "banner.png").unlink()
print("banner.jpg e infografia.png generados")
