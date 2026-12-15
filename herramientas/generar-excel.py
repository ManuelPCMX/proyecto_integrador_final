#!/usr/bin/env python3
"""Genera Backlog.xlsx y Registro_de_Calidad.xlsx a partir de datos_proyecto.py.

Uso: python3 herramientas/generar-excel.py
Las celdas con fondo amarillo y ✍ las completa el estudiante con datos reales (GitHub, usuarios).
"""
import pathlib, sys
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import datos_proyecto as d

RAIZ = pathlib.Path(__file__).resolve().parent.parent
FUENTE = "Arial"
ENC = PatternFill("solid", fgColor="4A2C17")
LLENAR = PatternFill("solid", fgColor="FFF2B3")
BORDE = Border(*(Side(style="thin", color="CDB9A5"),) * 4)
LOC_PRODUCCION = 2604  # líneas de código sin comentarios de src/main/java (15/12/2026)
LOC_PRUEBAS = 938

PRUEBAS_POR_CLASE = [  # (clase, número de pruebas, tipo, requisitos)
    ("ConstructorPedidoTest", 6, "Unitaria", "RF-02, RF-03, RF-04, RF-05"),
    ("DecoradorExtrasTest", 3, "Unitaria", "RF-03"),
    ("EstadosPedidoTest", 4, "Unitaria (regresión de la refactorización)", "RF-06"),
    ("FasesDelPedidoTest", 4, "Unitaria", "RF-06"),
    ("LealtadTest", 5, "Unitaria", "RF-05, RF-08, RF-09, RF-10, RNF-02"),
    ("ReportesYObservadoresTest", 4, "Unitaria", "RF-07, RF-11"),
    ("ApiIntegracionTest", 9, "Integración (servidor real)", "RF-01 a RF-13, RNF-05, RNF-07"),
    ("RendimientoTest", 1, "Rendimiento", "RNF-01, RNF-06"),
    ("PersistenciaTest", 5, "Integración (archivos)", "RF-12, RNF-11"),
    ("SeguridadTest", 3, "Seguridad (reloj simulado)", "RF-01, RNF-03, RNF-04"),
    ("JsonTest", 5, "Unitaria / seguridad", "RF-12, RNF-07"),
    ("MonedaTest", 3, "Unitaria", "RF-04, RF-11"),
]


def hoja(wb, titulo, encabezados, filas, anchos, primera=False):
    ws = wb.active if primera else wb.create_sheet()
    ws.title = titulo
    ws.append(encabezados)
    for fila in filas:
        ws.append(list(fila))
    for c in ws[1]:
        c.font = Font(name=FUENTE, bold=True, color="FFFFFF")
        c.fill = ENC
        c.alignment = Alignment(vertical="center", wrap_text=True)
    for fila in ws.iter_rows(min_row=2):
        for c in fila:
            c.font = Font(name=FUENTE, size=10)
            c.alignment = Alignment(vertical="top", wrap_text=True)
            c.border = BORDE
            if isinstance(c.value, str) and "✍" in c.value:
                c.fill = LLENAR
    for i, a in enumerate(anchos, 1):
        ws.column_dimensions[get_column_letter(i)].width = a
    ws.freeze_panes = "A2"
    ws.auto_filter.ref = ws.dimensions
    return ws


def nota(ws, texto):
    fila = ws.max_row + 2
    ws.cell(fila, 1, texto).font = Font(name=FUENTE, italic=True, size=9, color="555555")


def lista(ws, rango, opciones):
    dv = DataValidation(type="list", formula1='"' + ",".join(opciones) + '"', allow_blank=True)
    ws.add_data_validation(dv)
    dv.add(rango)


# ------------------------------------------------------------------ Backlog
def backlog():
    wb = Workbook()
    puntos = {"RF-01": 5, "RF-02": 2, "RF-03": 3, "RF-04": 5, "RF-05": 3, "RF-06": 3, "RF-07": 3,
              "RF-08": 3, "RF-09": 2, "RF-10": 2, "RF-11": 5, "RF-12": 5, "RF-13": 1}
    roles = {"RF-11": "gerente", "RF-01": "empleado"}
    filas = []
    for r in d.REQUISITOS_FUNCIONALES:
        rol = roles.get(r[0], "barista")
        filas.append((f"HU-{r[0][3:]}", f"Como {rol} quiero {r[1].lower()} para {r[2][0].lower() + r[2][1:]}",
                      r[0], r[4], puntos[r[0]], "Iteración 1", "Terminado", r[5]))
    tareas = [
        ("T-01", "Refactorizar estados del pedido con el patrón State", "RF-06 / RNF-08", "Should", 3, "Iteración 2", "Terminado", "51 pruebas en verde tras el cambio"),
        ("T-02", "Cambio de contraseñas del personal por línea de comandos", "RNF-02", "Must", 2, "Iteración 2", "Terminado", "Prueba cambiaLaContrasenaDeUnEmpleado"),
        ("T-03", "Pipeline CI/CD con liberación, despliegue y reversión", "RNF-08", "Must", 5, "Iteración 2", "Terminado", "YAML válido; scripts ejecutados localmente"),
        ("T-04", "Diagramas, SDD y documentación técnica", "—", "Must", 5, "Iteración 2", "Terminado", "PDF y diagramas generados"),
        ("T-05", "Subir a GitHub, issues, PR revisado, ejecuciones y release v1.0.0", "—", "Must", 3, "Iteración 2", "✍ Pendiente", "Guía de evidencias pasos 1-7"),
        ("T-06", "Validar requisitos y usabilidad con un usuario real (CP-21)", "RNF-10", "Must", 2, "Iteración 2", "✍ Pendiente", "Acta de validación"),
        ("T-07", "Video demostrativo (≤ 3 min, 720p)", "—", "Must", 2, "Iteración 2", "✍ Pendiente", "06_Video_Demostrativo/Demostracion.mp4"),
        ("T-08", "4 contribuciones a repositorios de 2 compañeros", "—", "Must", 3, "Iteración 2", "✍ Pendiente", "Informe de colaboración"),
        ("T-09", "respaldar.bat / restaurar.bat para Windows", "RNF-11", "Could", 1, "Versión 1.0.1", "Por hacer", "M-04"),
        ("T-10", "Registrar empleado que atendió el pedido", "DC-01", "Could", 3, "Versión 1.1.0", "Por hacer", "DC-01 cerrado"),
    ]
    ws = hoja(wb, "Backlog", ["ID", "Historia / tarea", "Requisito", "Prioridad (MoSCoW)", "Puntos (estimación)",
                               "Iteración", "Estado", "Criterio de aceptación / evidencia"],
              filas + tareas, [8, 60, 14, 12, 11, 14, 14, 60], primera=True)
    lista(ws, f"G2:G{ws.max_row}", ["Por hacer", "En curso", "Terminado", "✍ Pendiente"])
    n = ws.max_row
    ws.cell(n + 2, 1, "Total de puntos").font = Font(name=FUENTE, bold=True)
    ws.cell(n + 2, 5, f"=SUM(E2:E{n})").font = Font(name=FUENTE, bold=True)
    ws.cell(n + 3, 1, "Puntos terminados").font = Font(name=FUENTE, bold=True)
    ws.cell(n + 3, 5, f'=SUMIF(G2:G{n},"Terminado",E2:E{n})').font = Font(name=FUENTE, bold=True)
    ws.cell(n + 4, 1, "Avance").font = Font(name=FUENTE, bold=True)
    c = ws.cell(n + 4, 5, f'=IF(E{n+2}=0,"N/A",E{n+3}/E{n+2})')
    c.font = Font(name=FUENTE, bold=True); c.number_format = "0.0%"
    nota(ws, "Los puntos son la estimación inicial del estudiante (escala de Fibonacci). Las filas amarillas (✍) se actualizan al completarlas.")
    destino = RAIZ / "01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Backlog.xlsx"
    wb.save(destino)
    return destino


# ------------------------------------------------------------------ Registro de calidad
def registro():
    wb = Workbook()
    rf = d.REQUISITOS_FUNCIONALES; rnf = d.REQUISITOS_NO_FUNCIONALES
    req = [(r[0], "Funcional", r[1], r[2], r[3], r[4], r[5], "Implementado y verificado") for r in rf]
    req += [(r[0], "No funcional · " + r[1], r[2], r[3], r[4], r[5], r[3],
             "✍ Pendiente de prueba con usuario" if r[0] == "RNF-10" else "Implementado y verificado") for r in rnf]
    hoja(wb, "Requisitos", ["ID", "Tipo", "Requisito", "Descripción / métrica", "Origen", "Prioridad",
                            "Criterio de aceptación", "Estado"], req, [9, 20, 28, 50, 32, 10, 55, 22], primera=True)

    # Trazabilidad: requisito → CU → diseño → pruebas → casos → ¿cubierto por prueba ejecutada?
    diseno = {"RF-01": "web.seguridad", "RF-02": "Menu, RepositorioMenu", "RF-03": "ExtraDecorador (Decorator)",
              "RF-04": "ConstructorPedido (Builder)", "RF-05": "NivelLealtad, ConstructorPedido",
              "RF-06": "FaseDelPedido (State)", "RF-07": "PublicadorPedidos (Observer), PantallaBarra",
              "RF-08": "CafeteriaFachada, ServicioContrasenas", "RF-09": "PerfilClienteDTO (DTO)",
              "RF-10": "AcumuladorPuntos (Observer)", "RF-11": "ReportesProtegidos (Proxy)",
              "RF-12": "AlmacenJson, Repositorio*", "RF-13": "RutasApi"}
    casos_de = {}
    for cp in d.CASOS_DE_PRUEBA:
        for ident in [x.strip() for x in cp[1].replace("…", ",").replace("/", ",").split(",")]:
            casos_de.setdefault(ident, []).append(cp[0])
    # rangos «RF-04…RF-07» y «RF-01…RF-11»
    def en_rango(ident):
        res = list(casos_de.get(ident, []))
        for cp in d.CASOS_DE_PRUEBA:
            if "…" in cp[1]:
                a, b = cp[1].split(" ")[0].rstrip(",").split("…")
                if ident.startswith("RF") and a.startswith("RF") and int(a[3:]) <= int(ident[3:]) <= int(b[3:]):
                    res.append(cp[0])
        return sorted(set(res))
    traz = []
    for i, r in enumerate(rf + rnf, 2):
        casos = en_rango(r[0])
        traz.append((r[0], r[6] if r in rf else "—", diseno.get(r[0], "Ver SDD §9" if r[0].startswith("RNF") else "—"),
                     r[7] if r in rf else r[6], ", ".join(casos),
                     f'=IF(SUMPRODUCT(ISNUMBER(SEARCH(","&Resultados!$A$2:$A$100&",",","&SUBSTITUTE(E{i}," ","")&","))*(Resultados!$E$2:$E$100="Pasó"))>0,"Sí","No")'))
    hoja(wb, "Trazabilidad", ["Requisito", "Caso de uso", "Diseño (clases / patrón)", "Pruebas automatizadas",
                              "Casos de prueba", "¿Cubierto por prueba que pasó?"], traz, [11, 14, 34, 60, 22, 16])

    cus = [("CU-01", "Iniciar / cerrar sesión", "Barista, Gerente", "RF-01"), ("CU-02", "Consultar menú", "Barista, Gerente", "RF-02"),
           ("CU-03", "Registrar pedido", "Barista, Gerente", "RF-04, RF-05"), ("CU-04", "Personalizar bebida con extras", "Barista", "RF-03"),
           ("CU-05", "Avanzar estado del pedido", "Barista, Gerente", "RF-06"), ("CU-06", "Cancelar pedido", "Barista, Gerente", "RF-06"),
           ("CU-07", "Ver avisos de pedido listo", "Barista", "RF-07"), ("CU-08", "Registrar cliente de lealtad", "Barista", "RF-08"),
           ("CU-09", "Consultar perfil y puntos", "Barista, Gerente", "RF-09, RF-10"), ("CU-10", "Consultar reporte de ventas", "Gerente", "RF-11"),
           ("CU-11", "Acumular puntos al entregar", "Sistema", "RF-10")]
    hoja(wb, "Casos de uso", ["ID", "Caso de uso", "Actor", "Requisitos", "Especificación"],
         [c + ("Casos_de_Uso.pdf",) for c in cus], [8, 34, 18, 16, 22])

    hoja(wb, "Casos de prueba", ["ID", "Requisito", "Caso", "Precondición", "Pasos", "Resultado esperado", "Tipo", "Prueba automatizada / script"],
         d.CASOS_DE_PRUEBA, [8, 16, 32, 22, 45, 40, 22, 45])

    res = []
    for cp in d.CASOS_DE_PRUEBA:
        r = d.RESULTADOS[cp[0]]
        quien = "✍ Estudiante" if r[0] == "No ejecutado" else "Ejecución local con los scripts del proyecto (apoyo de IA)"
        res.append((cp[0], cp[2], r[1], quien, r[0], r[2], "✍ Resultado en GitHub Actions" if cp[7] not in ("Manual",) else "N/A", "✍"))
    ws = hoja(wb, "Resultados", ["Caso", "Descripción", "Fecha", "Ejecutado por", "Resultado", "Evidencia",
                                 "Ejecución en CI (GitHub Actions)", "Reejecución del estudiante (fecha y resultado)"],
              res, [8, 34, 11, 30, 13, 55, 26, 26])
    lista(ws, "E2:E100", ["Pasó", "Falló", "Bloqueado", "No ejecutado"])
    nota(ws, f"Ejecución local: {d.EJECUCION_LOCAL['fecha']}, {d.EJECUCION_LOCAL['entorno']}. "
             f"{d.EJECUCION_LOCAL['total']} pruebas JUnit, {d.EJECUCION_LOCAL['fallidas']} fallas. "
             "No se marca como ejecutado nada que no se haya ejecutado.")

    auto = [(c, n, t, req_, "JUnit 4.13.2", "scripts/probar.sh · pipeline etapa 2") for c, n, t, req_ in PRUEBAS_POR_CLASE]
    auto += [("calidad.sh (6 controles)", 6, "Análisis estático", "RNF-07, RNF-08, RNF-09", "Bash + javadoc", "pipeline etapa 3"),
             ("prueba-humo.sh", 3, "Humo (despliegue)", "RF-13", "Bash + curl", "pipeline etapas 4, 6, 7 y reversión"),
             ("simulacro-respaldo-y-reversion.sh", 4, "Operación", "RF-12, RNF-11", "Bash + curl", "Manual (local)"),
             ("capturar-pantallas.py", 12, "Sistema (interfaz)", "RF-01 a RF-11", "Playwright", "Manual (local)")]
    ws = hoja(wb, "Automatización", ["Suite / script", "Pruebas o verificaciones", "Tipo", "Requisitos", "Herramienta", "Dónde se ejecuta"],
              auto, [34, 14, 34, 30, 16, 34])
    n = ws.max_row
    ws.cell(n + 2, 1, "Total de pruebas JUnit").font = Font(name=FUENTE, bold=True)
    ws.cell(n + 2, 2, f"=SUM(B2:B{len(PRUEBAS_POR_CLASE)+1})").font = Font(name=FUENTE, bold=True)

    ws = hoja(wb, "Defectos", ["ID", "Defecto", "Severidad", "Requisito", "Detectado en", "Estado", "Corrección"],
              d.DEFECTOS + [(dc[0], dc[1], dc[2], "—", "Análisis (limitación conocida)", "Abierto (conocido)", dc[3]) for dc in d.DEFECTOS_CONOCIDOS],
              [9, 55, 10, 10, 38, 18, 55])
    lista(ws, "F2:F100", ["Abierto", "Abierto (conocido)", "Corregido", "Corregido (revertido)", "Cerrado"])

    hoja(wb, "Gestión de cambios", ["ID", "Cambio", "Motivo", "Impacto", "Estado", "Commit", "Issue / PR"],
         [c + ("✍",) for c in d.CAMBIOS], [8, 45, 40, 32, 18, 22, 14])
    hoja(wb, "Riesgos", ["ID", "Riesgo", "Probabilidad", "Impacto", "Mitigación", "Estado"], d.RIESGOS, [7, 45, 12, 10, 60, 16])

    acept = [("1. RF Must verificados", "Trazabilidad / Resultados", f'=IF(COUNTIF(Trazabilidad!F2:F14,"No")=0,"Sí","No")'),
             ("2. Sin defectos críticos o altos abiertos", "Defectos", '=IF(COUNTIFS(Defectos!C2:C100,"Alta",Defectos!F2:F100,"Abierto")+COUNTIFS(Defectos!C2:C100,"Crítica",Defectos!F2:F100,"Abierto")=0,"Sí","No")'),
             ("3. Pipeline completo y Release publicada", "Capturas 09 y 10", "✍"),
             ("4. Respaldo y reversión probados", "Simulacro local OK; reversión en Actions", "✍"),
             ("5. Escenario con usuario (CP-21)", "Resultados CP-21", '=IF(INDEX(Resultados!E2:E100,MATCH("CP-21",Resultados!A2:A100,0))="Pasó","Sí","No")'),
             ("Decisión de aceptación", "Liberacion_y_Mantenimiento.pdf §3", "✍"),
             ("Usuario que acepta / fecha", "", "✍")]
    hoja(wb, "Aceptación", ["Criterio", "Evidencia", "¿Cumple?"], acept, [42, 40, 16])

    ind = [
        ("Casos de prueba definidos", "=COUNTA('Casos de prueba'!A2:A100)", "0"),
        ("Casos ejecutados", '=COUNTIF(Resultados!E2:E100,"Pasó")+COUNTIF(Resultados!E2:E100,"Falló")', "0"),
        ("Casos aprobados", '=COUNTIF(Resultados!E2:E100,"Pasó")', "0"),
        ("% de casos aprobados (aprobados / ejecutados)", '=IF(B3=0,"N/A",B4/B3)', "0.0%"),
        ("% de casos ejecutados (ejecutados / definidos)", '=IF(B2=0,"N/A",B3/B2)', "0.0%"),
        ("Requisitos totales", "=COUNTA(Requisitos!A2:A100)", "0"),
        ("Requisitos cubiertos por una prueba que pasó", '=COUNTIF(Trazabilidad!F2:F100,"Sí")', "0"),
        ("% de cobertura de requisitos", '=IF(B7=0,"N/A",B8/B7)', "0.0%"),
        ("Pruebas JUnit automatizadas", f"=Automatización!B{len(auto)+3}", "0"),
        ("% de casos de prueba automatizados", "=IF(B2=0,\"N/A\",(B2-COUNTIF('Casos de prueba'!H2:H100,\"Manual\"))/B2)", "0.0%"),
        ("Defectos registrados (sin limitaciones conocidas)", '=COUNTA(Defectos!A2:A100)-COUNTIF(Defectos!F2:F100,"Abierto (conocido)")', "0"),
        ("Defectos corregidos", '=COUNTIF(Defectos!F2:F100,"Corregido*")+COUNTIF(Defectos!F2:F100,"Cerrado")', "0"),
        ("Eficiencia de corrección (corregidos / registrados)", '=IF(B12=0,"N/A",B13/B12)', "0.0%"),
        ("Defectos abiertos de severidad crítica o alta", '=COUNTIFS(Defectos!C2:C100,"Alta",Defectos!F2:F100,"Abierto*")+COUNTIFS(Defectos!C2:C100,"Crítica",Defectos!F2:F100,"Abierto*")', "0"),
        ("Tamaño del código de producción (LOC, sin comentarios)", LOC_PRODUCCION, "#,##0"),
        ("Densidad de defectos (registrados por KLOC)", '=IF(B16=0,"N/A",B12/(B16/1000))', "0.00"),
        ("Relación código de pruebas / producción", f'=IF(B16=0,"N/A",{LOC_PRUEBAS}/B16)', "0.00"),
        ("Cambios registrados", "=COUNTA('Gestión de cambios'!A2:A100)", "0"),
        ("Riesgos abiertos", '=COUNTIF(Riesgos!F2:F100,"Abierto*")', "0"),
        ("Tiempo de respuesta p95 de /api/menu (ms) · meta < 200", d.EJECUCION_LOCAL["p95_ms"], "0"),
        ("Tiempo de arranque (ms) · meta < 3000", d.EJECUCION_LOCAL["arranque_ms"], "0"),
    ]
    ws = hoja(wb, "Indicadores", ["Indicador", "Valor"], [(a, b) for a, b, _ in ind], [58, 16])
    for i, (_, _, fmt) in enumerate(ind, 2):
        ws.cell(i, 2).number_format = fmt
        ws.cell(i, 2).alignment = Alignment(horizontal="right")
        if not str(ws.cell(i, 2).value).startswith("="):
            ws.cell(i, 2).font = Font(name=FUENTE, size=10, color="0000FF")
    nota(ws, f"Valores en azul: datos medidos el {d.EJECUCION_LOCAL['fecha']} (LOC con grep sin comentarios; tiempos de RendimientoTest). "
             "El resto son fórmulas; muestran N/A cuando el denominador es 0.")
    destino = RAIZ / "05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx"
    destino.parent.mkdir(parents=True, exist_ok=True)
    wb.save(destino)
    return destino


if __name__ == "__main__":
    for archivo in (backlog(), registro()):
        print("  ✔", archivo.relative_to(RAIZ))
