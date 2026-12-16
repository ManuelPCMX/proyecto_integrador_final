# The Bear · Sistema de cafetería — Proyecto integrador

![The Bear · Sistema de cafetería](imagenes/banner.jpg)

![CI/CD](https://github.com/USUARIO/REPOSITORIO/actions/workflows/ci-cd.yml/badge.svg)
<!-- ✍ Cambia USUARIO/REPOSITORIO por los tuyos para que la insignia muestre el estado real del pipeline -->

| | |
|---|---|
| **Estudiante** | ✍ [NOMBRE DEL ESTUDIANTE] · Matrícula ✍ · Grupo ✍ |
| **Materia / docente** | Ingeniería de Software · ✍ |
| **Versión** | 1.0.0 |
| **Entrega** | 19/12/2026 |

Aplicación web local en Java 17 para una cafetería ficticia. Integra:
- caja con extras para bebidas (Decorator) y armado de pedidos (Builder);
- tablero de preparación con estados (State) y avisos (Observer);
- programa de lealtad con niveles y puntos;
- reporte de ventas del día protegido por rol (Proxy).

Todo pasa por una fachada (Facade) y DTO. Sin dependencias de ejecución; datos ficticios.

## Así se ve

| Caja con fotos del menú | Extras de una bebida |
|---|---|
| ![Caja](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/03-caja-menu.png) | ![Extras](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/04-personalizar-bebida.png) |
| **Tablero de pedidos** | **Reporte de la gerente** |
| ![Tablero](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/07-tablero-pedidos.png) | ![Reporte](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/12-reporte-ventas.png) |

Resumen visual del proyecto: [infografía](imagenes/infografia.png). Créditos de fotos: [CREDITOS_DE_IMAGENES.md](imagenes/CREDITOS_DE_IMAGENES.md).

## Inicio rápido

**Windows:** doble clic en [`INICIAR_THE_BEAR.bat`](INICIAR_THE_BEAR.bat). Compila si hace falta, la primera vez pide
las contraseñas del personal y abre `http://127.0.0.1:8080`. En Linux o macOS: `./iniciar-the-bear.sh`.

Paso a paso desde la terminal:

```bash
cd 03_Software
./scripts/compilar.sh && ./scripts/probar.sh   # 53 pruebas
./scripts/ejecutar.sh --cambiar-contrasena ana.barista   # primer uso: el sistema no trae contraseñas
./scripts/ejecutar.sh                          # http://127.0.0.1:8080
```

## Instalación, configuración y pruebas

| Tema | Dónde |
|---|---|
| Requisitos (JDK 17+), compilar, configurar (`config/aplicacion.properties` o variables `THEBEAR_*`), ejecutar y probar | [`03_Software/README.md`](03_Software/README.md) |
| Instalar el paquete en un equipo, respaldar y revertir | [`Plan_de_Despliegue.pdf`](02_Gestion_CI_CD/Plan_de_Despliegue.pdf), [`Plan_de_Rollback.pdf`](02_Gestion_CI_CD/Plan_de_Rollback.pdf) |
| Paquete instalable (JAR + ZIP + SHA-256) | Release `v1.0.0` del repositorio ✍ |

El sistema **se entrega sin contraseñas**: antes del primer uso se asignan con `--cambiar-contrasena`.

## Índice de entregables

| # | Entregable | Dónde |
|---|---|---|
| 1 | **Documentación técnica** | [`01_Documentacion_Tecnica/`](01_Documentacion_Tecnica) |
| | Documento integrador | [`01_Documento_Integrador.pdf`](01_Documentacion_Tecnica/01_Documento_Integrador.pdf) |
| | Visión y planeación | [`02_Vision_y_Planeacion/`](01_Documentacion_Tecnica/02_Vision_y_Planeacion) |
| | Ingeniería de requisitos | [`03_Ingenieria_de_Requisitos/`](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos) — Visión y alcance, Elicitación, SRS, Casos de uso, Backlog.xlsx, Validación |
| | Diseño de software | [`04_Diseno_de_Software/`](01_Documentacion_Tecnica/04_Diseno_de_Software) — SDD, catálogo de diagramas, 9 diagramas UML, arquitectura, modelos de datos, diccionario, prototipos |
| | Patrones y calidad interna | [`05_Patrones_y_Calidad_Interna/`](01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna) |
| | Liberación y mantenimiento | [`06_Mantenimiento/`](01_Documentacion_Tecnica/06_Mantenimiento) |
| 2 | **Gestión CI/CD** | [`02_Gestion_CI_CD/`](02_Gestion_CI_CD) — diagrama, planes de despliegue y rollback, registro de liberación, registro de cambios, evidencias, [guía de evidencias](02_Gestion_CI_CD/Guia_de_Evidencias_CI_CD.md); pipeline en [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) |
| 3 | **Software** | [`03_Software/`](03_Software) — `src`, `tests`, `config`, `database`, `scripts`, [README](03_Software/README.md) |
| 4 | **Manual de usuario** | [`04_Manual_de_Usuario/Manual_de_Usuario.pdf`](04_Manual_de_Usuario/Manual_de_Usuario.pdf) |
| 5 | **Pruebas y calidad** | [`05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) (11 hojas) y [`Evidencias/`](05_Pruebas_y_Calidad/Evidencias) |
| 6 | **Video demostrativo** | `06_Video_Demostrativo/Demostracion.mp4` ✍ (en el repositorio o como archivo de la Release v1.0.0) — [guion](06_Video_Demostrativo/Guion_del_Video.md) |
| 7 | **Colaboración técnica** | [`07_Colaboracion_Tecnica/`](07_Colaboracion_Tecnica) — informe ✍ y evidencias ✍ |

## Estado honesto de las evidencias

| Hecho y verificado (15/12/2026) | Pendiente del estudiante (✍) |
|---|---|
| Código, 53 pruebas en verde, 6/6 controles de calidad | Subir a GitHub y ejecutar el pipeline (Guía de evidencias) |
| Paquete, prueba de humo, simulacro de respaldo y reversión | Issues, PR revisado, ejecución fallida y corregida, release v1.0.0, rollback en Actions |
| Fallo controlado reproducido localmente | Validación con un usuario real (CP-21) |
| Documentos, diagramas y Excel con resultados reales | Entrevistas reales ([guía](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Entrevistas/Guia_de_Entrevista.md)), video, 4 contribuciones a compañeros, conclusiones y datos personales |

Nada marcado con ✍ debe llenarse con datos inventados.

## Colaboradores

¿Eres compañero de la materia y quieres aportar? Lee [CONTRIBUTING.md](CONTRIBUTING.md) y registra tu
aportación en [Aportaciones_Recibidas.md](07_Colaboracion_Tecnica/Aportaciones_Recibidas.md).

| Compañero(a) | Aportación | Enlace |
|---|---|---|
| _(espacio libre)_ | | |
| _(espacio libre)_ | | |
| _(espacio libre)_ | | |
| _(espacio libre)_ | | |

## Regenerar documentos

```bash
./herramientas/generar-diagramas.sh      # SVG/PNG desde fuentes .dot/.mmd (Graphviz, Mermaid CLI)
python3 herramientas/generar-pdfs.py     # PDF desde */fuentes/*.md (Python markdown + Chrome)
python3 herramientas/generar-excel.py    # Backlog.xlsx y Registro_de_Calidad.xlsx (openpyxl)
```

Las fórmulas de los Excel se calculan al abrirlos.

## Uso de IA
Se usó un asistente de IA como apoyo, como se declara en el Documento integrador §10. ✍ El estudiante describe
ahí qué revisó y verificó personalmente.

## Licencia
[MIT](LICENSE). Datos y marca ficticios con fines académicos.
