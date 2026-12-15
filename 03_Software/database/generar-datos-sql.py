#!/usr/bin/env python3
"""Regenera datos-ficticios.sql desde la semilla JSON. Uso (desde 03_Software): python3 database/generar-datos-sql.py"""
import json, pathlib
S = pathlib.Path("src/main/resources/semilla")
q = lambda v: "'" + str(v).replace("'", "''") + "'"
o = ["-- Datos ficticios equivalentes a la semilla de src/main/resources/semilla (generado con database/generar-datos-sql.py).",
     "-- Las contraseñas de demostración del personal están documentadas en el Manual de Usuario; cámbielas antes de un uso real."]
for e in json.load(open(S / "empleados.json", encoding="utf-8")):
    o.append(f"INSERT INTO empleado VALUES ({q(e['usuario'])}, {q(e['nombre'])}, {q(e['rol'])}, {q(e['hashContrasena'])});")
for c in json.load(open(S / "clientes.json", encoding="utf-8")):
    o.append(f"INSERT INTO cliente VALUES ({q(c['id'])}, {q(c['nombre'])}, {q(c['correo'])}, {q(c['telefono'])}, {q(c['hashContrasena'])}, {c['puntos']});")
for p in json.load(open(S / "menu.json", encoding="utf-8")):
    o.append(f"INSERT INTO producto VALUES ({q(p['id'])}, {q(p['nombre'])}, {q(p['categoria'])}, {p['precioCentavos']}, {'TRUE' if p['disponible'] else 'FALSE'});")
for k, v in [("SHOT_EXTRA", 1200), ("LECHE_AVENA", 1000), ("JARABE_VAINILLA", 800), ("CREMA_BATIDA", 900)]:
    o.append(f"INSERT INTO extra VALUES ('{k}', {v});")
pathlib.Path("database/datos-ficticios.sql").write_text("\n".join(o) + "\n", encoding="utf-8")
print("database/datos-ficticios.sql actualizado")
