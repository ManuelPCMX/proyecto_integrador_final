{{portada:Visión y planeación del proyecto|Plan de proyecto}}

# Visión y planeación del proyecto

## 1. Visión resumida
Sistema web local que integra caja, tablero de preparación, lealtad y reporte del día para la cafetería
The Bear (detalle en *03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf*). El proyecto integra en un solo
producto los patrones trabajados durante la materia.

## 2. Objetivos del proyecto

1. Entregar la versión 1.0.0 funcional, instalable y reproducible el 19/12/2026.
2. Demostrar el ciclo completo:
   - requisitos;
   - diseño;
   - construcción;
   - pruebas;
   - CI/CD;
   - liberación;
   - mantenimiento.
3. Mantener trazabilidad requisito → diseño → código → prueba → resultado.

## 3. Metodología

Proceso **iterativo e incremental** inspirado en Scrum, adaptado a un proyecto individual:

| Práctica | Adaptación |
|---|---|
| Product backlog | `03_Ingenieria_de_Requisitos/Backlog.xlsx` (historias, prioridad MoSCoW, estimación en puntos, estado) |
| Iteraciones | 2 iteraciones cortas (ver cronograma) con un incremento ejecutable al final de cada una |
| Definición de terminado | Compila sin advertencias, pruebas en verde, `calidad.sh` en verde, documentación actualizada, commit con mensaje descriptivo |
| Revisión | Revisión por pares mediante Pull Request (un compañero) |
| Retrospectiva | Sección de lecciones aprendidas en las conclusiones del Documento integrador |
| Flujo de trabajo Git | *GitHub Flow*: `main` siempre liberable, ramas `feature/`, `fix/`, `refactor/`, integración por PR con revisión y checks |

## 4. Estructura de desglose del trabajo (EDT)

1. Gestión: plan, backlog, riesgos, registro de cambios.
2. Requisitos: visión, elicitación, SRS, casos de uso, validación.
3. Diseño:
   - arquitectura;
   - UML;
   - modelos de datos;
   - prototipos;
   - SDD.
4. Construcción: dominio, persistencia, aplicación, web, seguridad.
5. Pruebas: unitarias, integración, seguridad, rendimiento, sistema, aceptación.
6. CI/CD: pipeline, liberación, despliegue, reversión, evidencias.
7. Transición: manual de usuario, plan de despliegue, mantenimiento, video.
8. Colaboración técnica con compañeros.

## 5. Cronograma

![Cronograma](../cronograma.png)

Las tareas marcadas con ✍ dependen del estudiante (GitHub, usuarios reales, compañeros, video). Las fechas de la
iteración 2 corresponden al historial de commits; las de los antecedentes son aproximadas y el estudiante
debe ajustarlas a sus fechas reales.

## 6. Recursos y herramientas

| Recurso | Uso |
|---|---|
| JDK 17+ (probado con 21), JUnit 4.13.2 | Construcción y pruebas |
| Visual Studio Code, Git, GitHub, GitHub Actions | Desarrollo, control de versiones y CI/CD |
| Graphviz, Mermaid CLI | Diagramas con fuente editable |
| Python (markdown, openpyxl), Google Chrome | Generación de PDF y hojas de cálculo; capturas |
| Asistente de IA (Claude, Anthropic) | Apoyo declarado: ver Documento integrador §9 |

## 7. Gestión de la configuración

- Todo el proyecto (código, documentos fuente, diagramas fuente) está en Git; los PDF y PNG se regeneran con
  `herramientas/generar-pdfs.py` y `herramientas/generar-diagramas.sh`.
- Versionado semántico (MAJOR.MINOR.PATCH): la versión vive en `Configuracion.VERSION` y el pipeline exige que
  la etiqueta `vX.Y.Z` coincida.
- Cambios registrados en `02_Gestion_CI_CD/Registro_de_Cambios/` y en el *Registro de Calidad*.
- Archivos que nunca se suben (`.gitignore`): datos de ejecución, respaldos, configuración local y secretos.

## 7.1 Estimación

| Concepto | Estimación |
|---|---|
| Tamaño del backlog | Ver la columna «Puntos» de Backlog.xlsx |
| Esfuerzo registrado | ✍ El estudiante anota sus horas reales por iteración |

## 8. Riesgos

{{tabla:riesgos}}

## 9. Comunicación y seguimiento
- Seguimiento con el tablero de issues de GitHub y la lista de tareas del backlog.
- Avances revisados con el docente en las sesiones de la materia.
