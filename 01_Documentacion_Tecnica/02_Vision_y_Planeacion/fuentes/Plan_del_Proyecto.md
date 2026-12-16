{{portada:Visión y planeación del proyecto|Plan de proyecto}}

# Visión y planeación del proyecto

## 1. Visión resumida
Sistema web local que integra caja, tablero de preparación, lealtad y reporte del día para la cafetería
The Bear (detalle en *03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf*). El proyecto integra en un solo
producto los patrones trabajados durante la materia.

## 2. Problema, justificación y objetivos

**Problema.** En la cafetería (caso de estudio de la materia) los pedidos se anotan en papel. Eso causa:
- errores al cobrar extras;
- pedidos que se preparan fuera de orden;
- un programa de lealtad con tarjetas de sellos;
- ninguna información de ventas hasta el cierre.

**Justificación y propuesta.** Un sistema web local, instalable en el equipo de caja sin internet ni licencias,
que automatice los cálculos (extras, descuentos, IVA, puntos) y dé visibilidad del flujo y de las ventas.

**Objetivo general.** Desarrollar y liberar The Bear 1.0.0, un sistema funcional, documentado, verificable,
reproducible y mantenible para registrar y dar seguimiento a pedidos de una cafetería con programa de lealtad.

**Objetivos específicos.**
1. Especificar requisitos funcionales y no funcionales medibles con trazabilidad a pruebas.
2. Diseñar una arquitectura en capas aplicando patrones de diseño pertinentes.
3. Implementar el sistema con validación de entradas, seguridad de acceso y persistencia confiable.
4. Verificarlo con pruebas automatizadas unitarias, de integración, de seguridad y de rendimiento.
5. Automatizar construcción, pruebas, calidad, liberación, despliegue y reversión con GitHub Actions.
6. Entregar manual, planes de despliegue y rollback, y un plan de mantenimiento.

## 2.1 Análisis básico de viabilidad

| Tipo | Análisis | Conclusión |
|---|---|---|
| Técnica | Java 17 y el JDK ya incluyen servidor HTTP, criptografía (PBKDF2) y E/S de archivos; el estudiante conoce Java por las actividades de la materia | Viable |
| Económica | Herramientas gratuitas: JDK, VS Code, Git, GitHub y GitHub Actions (gratis en repositorios públicos). Costo de licencias: $0. Hardware: el equipo de caja existente | Viable |
| Operativa | Interfaz en español, una tarea por pantalla, instalación con un ZIP y un script; meta de aprendizaje ≤ 3 min (RNF-10) | Viable; se valida con usuario real (CP-21) |
| Legal | Solo datos ficticios; datos personales mínimos y enmascarados según la LFPDPPP (2025); sin credenciales publicadas | Viable |
| Tiempo | Proyecto individual con entrega el 19/12/2026; el alcance excluye cobro con tarjeta, facturación e inventario | Viable con el alcance acotado |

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

## 6. Tecnologías y justificación

| Tecnología | Uso | Por qué se eligió |
|---|---|---|
| Java 17 (LTS), probado con JDK 21 | Lenguaje del sistema | Usado en toda la materia; versión LTS con records, sealed interfaces y switch de expresiones |
| `com.sun.net.httpserver` del JDK | Servidor web y API REST | Sin dependencias ni framework; arranque en milisegundos (DD-02) |
| HTML, CSS y JavaScript sin bibliotecas | Interfaz web | Funciona en cualquier navegador y permite una política CSP estricta |
| Archivos JSON con escritura atómica | Persistencia | Sin gestor de base de datos que instalar; migración a BD documentada (DD-03) |
| JUnit 4.13.2 | Pruebas automatizadas | Estándar en Java y se ejecuta sin herramientas extra |
| Git, GitHub, GitHub Actions | Versiones y CI/CD | Lo exige la materia; integración nativa con PR, issues y releases |
| Graphviz y Mermaid | Diagramas con fuente editable | Texto versionable en Git |
| Python (markdown, openpyxl) y Chrome | Generación de PDF y XLSX | Documentos reproducibles desde fuentes |
| Visual Studio Code | Entorno de desarrollo | Indicado por la materia |
| Asistente de IA (Claude, Anthropic) | Apoyo declarado (Documento integrador §10) | Acelerar borradores; el estudiante verifica |

## 6.1 Evidencias de aplicación de la metodología

| Práctica | Evidencia |
|---|---|
| Backlog priorizado | `03_Ingenieria_de_Requisitos/Backlog.xlsx` (MoSCoW, puntos, estado) |
| Iteraciones con incremento | Historial de commits por etapa: estructura → persistencia → aplicación → web → pruebas → refactorización → CI/CD |
| Ramas e integración | Rama `refactor/patron-estado` integrada con merge; PR con revisión ✍ |
| Seguimiento | Issues con plantillas ✍ y tablero del repositorio |
| Definición de terminado | Pipeline: compila, pruebas, calidad |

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
