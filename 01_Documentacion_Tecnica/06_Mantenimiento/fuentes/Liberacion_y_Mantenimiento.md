{{portada:Liberación y mantenimiento|Versión final, aceptación y plan de mantenimiento}}

# Liberación y mantenimiento

<div class="toc" markdown="1">
[TOC]
</div>

## 1. Versión final

| Campo | Valor |
|---|---|
| Versión | 1.0.0 (versionado semántico) |
| Código | `03_Software/` · rama `main` · etiqueta `v1.0.0` ✍ |
| Artefactos | JAR, ZIP instalable y SHA256SUMS en la Release de GitHub ✍ |
| Requisitos cubiertos | RF-01 a RF-13 y RNF-01 a RNF-11 (RNF-10 pendiente de prueba con usuario) |
| Pruebas | 53 automatizadas en verde (15/12/2026) + recorrido de interfaz + simulacro de reversión |

## 2. Documentos de liberación

| Tema | Documento |
|---|---|
| Plan de instalación y respaldo | `02_Gestion_CI_CD/Plan_de_Despliegue.pdf` (§5 instalación, §6 respaldo) |
| Plan de reversión | `02_Gestion_CI_CD/Plan_de_Rollback.pdf` |
| Registro de liberación | `02_Gestion_CI_CD/Registro_de_Liberacion.pdf` |
| Cambios | `02_Gestion_CI_CD/Registro_de_Cambios/` |
| Manual | `04_Manual_de_Usuario/Manual_de_Usuario.pdf` |

## 3. Acta de aceptación

Criterios de aceptación de la versión:
1. Todos los RF *Must* tienen prueba ejecutada en verde.
2. 0 defectos críticos o altos abiertos.
3. Pipeline completo en verde con la Release publicada.
4. Respaldo y reversión probados.
5. El usuario completa el escenario de hora pico (CP-21).

| Criterio | Evidencia | Cumple |
|---|---|---|
| 1. RF *Must* verificados | Registro de Calidad, hojas *Trazabilidad* y *Resultados* | Sí (local, 15/12/2026) |
| 2. Sin defectos críticos/altos abiertos | Hoja *Defectos*: DEF-01 corregido | Sí |
| 3. Pipeline y Release | Capturas 09 y 10 | ✍ |
| 4. Respaldo y reversión | Simulacro local OK; reversión en Actions ✍ | Parcial ✍ |
| 5. Escenario con usuario | CP-21 | ✍ |

**Decisión:** ✍ Aceptada / Aceptada con observaciones / Rechazada
Usuario que acepta: ✍ ________ · Estudiante: ✍ ________ · Fecha: ✍ ________

> Si no hay un usuario real disponible, se marca «Aceptada con observaciones» explicando qué faltó. No se firma
> en nombre de otra persona.

## 4. Defectos conocidos

{{tabla:defectos_conocidos}}

## 5. Plan de mantenimiento

### 5.1 Tipos de mantenimiento y respuesta

| Tipo | Ejemplo en The Bear | Disparador | Tiempo objetivo | Versión |
|---|---|---|---|---|
| Correctivo | Total mal calculado | Issue de defecto | Crítico: 24 h (o revertir); Alto: 3 días; Medio/Bajo: siguiente versión | PATCH (1.0.x) |
| Adaptativo | Nueva versión de Java o del navegador; cambio de IVA | Aviso del proveedor o de la ley | Antes de la fecha de vigencia | MINOR |
| Perfectivo | Dividir la fachada (§2.1 de Patrones), mejoras de interfaz | Backlog priorizado | Por iteración | MINOR |
| Preventivo | Actualizar Actions y JUnit, revisar secretos, probar restauración | Calendario | Mensual | PATCH |

### 5.2 Tareas programadas

| ID | Tarea | Frecuencia | Responsable |
|---|---|---|---|
| M-01 | Respaldo de `datos/` y copia fuera del equipo | Diario / semanal | Gerente |
| M-02 | Probar una restauración en otra carpeta | Mensual | Responsable técnico |
| M-03 | Revisar alertas de Dependabot y actualizar versiones de acciones de GitHub | Mensual | Responsable técnico |
| M-04 | Script `respaldar.bat` para Windows (hoy es manual) | Versión 1.0.1 | Responsable técnico |
| M-05 | Revisar el log de auditoría (inicios de sesión fallidos, accesos a reportes) | Semanal | Gerente |

### 5.3 Proceso de cambio
Todo cambio sigue estos pasos:
1. Issue con plantilla.
2. Análisis de impacto en la hoja *Gestión de cambios*.
3. Rama.
4. PR con revisión y pipeline en verde.
5. Etiqueta y Release.
6. Despliegue con respaldo previo.
7. Registro en el CHANGELOG.

## 6. Evolución (hoja de ruta)

| Versión | Contenido | Motivación |
|---|---|---|
| 1.0.1 | `respaldar.bat`/`restaurar.bat`; corrección de defectos menores | M-04 |
| 1.1.0 | Registrar qué empleado atendió cada pedido (DC-01); dividir la fachada | Auditoría y mantenibilidad |
| 1.2.0 | Envío real de correo (SMTP) con configuración segura de credenciales (DC-05) | RF-07 completo |
| 2.0.0 | Migración a base de datos (SQLite o PostgreSQL) con el modelo lógico ya diseñado; varias cajas y sucursales (DC-02, DC-04) | Crecimiento |
| Futuro | HTTPS detrás de un proxy inverso para acceso en red (DC-03); app de clientes | Seguridad y alcance |

## 7. Métricas para el mantenimiento
Hoja *Indicadores* del Registro de Calidad:
- porcentaje de pruebas aprobadas;
- requisitos cubiertos por pruebas;
- densidad de defectos;
- defectos abiertos por severidad.

Se recalculan en cada versión.
