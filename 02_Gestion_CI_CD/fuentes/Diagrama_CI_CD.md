{{portada:Diagrama y descripción del flujo CI/CD|Gestión de CI/CD}}

# Flujo CI/CD

![Flujo CI/CD](../diagrama-ci-cd.png)

Archivo de configuración: `.github/workflows/ci-cd.yml`. Fuente editable del diagrama: `02_Gestion_CI_CD/fuentes/diagrama-ci-cd.dot`.

## Etapas

| Etapa | Dónde ocurre | Disparador | Qué hace | Criterio para avanzar | Evidencia |
|---|---|---|---|---|---|
| Planeación | Issues de GitHub, Backlog.xlsx | Nuevo requisito o defecto | Plantillas *Requisito o mejora* y *Defecto* con ID, prioridad y criterio | Issue con criterio de aceptación | Captura 03 |
| Desarrollo | Rama `feature/`, `fix/`, `refactor/` | — | Código + pruebas; `compilar.sh`, `probar.sh`, `calidad.sh` locales | Definición de terminado (Plan del proyecto §3) | Historial de commits |
| Integración | Pull Request a `main` | PR | Plantilla de PR, revisión de un compañero, checks obligatorios | Aprobación + checks en verde | Captura 04 y 05 |
| 1 · Construcción | GitHub Actions | push / PR | `javac -Xlint:all -Werror` del código y las pruebas | 0 errores y 0 advertencias | Log del trabajo |
| 2 · Pruebas | GitHub Actions | después de 1 | 52 pruebas JUnit; publica `reporte-pruebas` | 0 fallas | Captura 02, artefacto |
| 3 · Calidad y seguridad | GitHub Actions | después de 1 | Javadoc, secretos, arquitectura, XSS, tamaño, dependencias; en PR además *dependency review* | 6/6 controles OK | Artefacto `informe-calidad` |
| 4 · Empaquetado | GitHub Actions | después de 2 y 3 | JAR + ZIP + SHA256SUMS y prueba de humo del JAR | Humo OK | Artefacto `thebear-cafeteria-<sha>` |
| 5 · Liberación | GitHub Actions | etiqueta `v*.*.*` | Verifica etiqueta = versión del código; crea la *Release* con artefactos y CHANGELOG | Release publicada | Captura 10 |
| 6 · Despliegue (CD) | Entorno `pruebas` | después de 5 | Descarga de la Release, verifica SHA-256, instala desde el ZIP y ejecuta la prueba de humo | Humo OK | Captura 09 |
| 7 · Operación | GitHub Actions | después de 6 | Verifica la versión publicada y deja resumen | Versión correcta respondiendo | Captura 11 |
| Reversión | Ejecución manual | `workflow_dispatch` | Instala y verifica una versión anterior | Versión anterior respondiendo | Captura 12 |
| Retroalimentación | PR, Actions, issues | Siempre | Resultados visibles en el PR; fallas → issue de defecto | — | Captura 06–08 |

## Cómo bloquea una liberación defectuosa
- Las etapas 4 a 7 dependen (`needs`) de las pruebas y de la calidad. Si una falla, no se empaqueta ni se libera.
- La protección de la rama `main` exige los checks en verde para hacer merge.
- Comprobado localmente con el cambio controlado DEF-01: 52 pruebas, 1 falla (`02_Gestion_CI_CD/Evidencias_de_Ejecucion/locales/fallo_controlado_local.txt`).

## Secretos y permisos
- El pipeline solo usa el `GITHUB_TOKEN` automático y tiene permisos mínimos: `contents: read`, y `write` únicamente en la liberación.
- No hay contraseñas ni claves en el repositorio; el control de secretos de `calidad.sh` lo verifica.

## Estado de las evidencias

| Evidencia | Estado |
|---|---|
| Ejecución local de los mismos scripts (compilar, probar, calidad, empaquetar, humo) | ✔ 15/12/2026, `Evidencias_de_Ejecucion/locales/` |
| Fallo controlado reproducido localmente | ✔ 15/12/2026 |
| Simulacro de respaldo, reversión y restauración | ✔ 15/12/2026 |
| Ejecuciones en GitHub Actions (éxito, falla, corrección, release, despliegue, reversión) | ✍ Se generan al subir el repositorio: *Guia_de_Evidencias_CI_CD.md* |
