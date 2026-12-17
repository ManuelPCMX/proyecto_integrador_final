{{portada:Registro de liberación|Gestión de CI/CD · Liberación}}

# Registro de liberación

## 1. Versión liberada

| Campo | Valor |
|---|---|
| Producto | The Bear · Sistema de cafetería |
| Versión | 1.0.0 |
| Tipo | Primera versión (MAJOR) |
| Etiqueta Git | `v1.0.0` ✍ (se crea al seguir la Guía de evidencias, paso 6) |
| Commit liberado | ✍ hash del commit etiquetado |
| URL de la Release | ✍ https://github.com/USUARIO/REPO/releases/tag/v1.0.0 |
| Ejecución del pipeline | ✍ URL de la ejecución con las 7 etapas en verde |
| Fecha | ✍ |
| Responsable | ✍ [NOMBRE DEL ESTUDIANTE] |

## 2. Contenido
Ver `Registro_de_Cambios/CHANGELOG.md`, sección 1.0.0: RF-01 a RF-13, refactorización State, cambio de
contraseñas y pipeline CI/CD.

## 3. Artefactos y verificación

| Artefacto | SHA-256 |
|---|---|
| thebear-cafeteria-1.0.0.jar | ✍ copiar de `SHA256SUMS.txt` de la Release |
| thebear-cafeteria-1.0.0.zip | ✍ |

> Los SHA-256 cambian en cada construcción porque el JAR incluye fechas; por eso se registran los de la Release.

## 4. Calidad verificada antes de liberar

| Verificación | Resultado local (16/12/2026) | Resultado en GitHub Actions |
|---|---|---|
| Compilación sin advertencias | OK | ✍ |
| Pruebas automatizadas | 53/53 en verde | ✍ |
| Controles de calidad y seguridad | 6/6 OK | ✍ |
| Prueba de humo del paquete | OK | ✍ |
| Simulacro de respaldo y reversión | OK | ✍ (reversión manual) |
| Prueba de usabilidad con usuario (CP-21) | No ejecutada | — |

## 5. Defectos conocidos en esta versión

{{tabla:defectos_conocidos}}

## 6. Aprobación de la liberación

<table class="firma">
<tr><th>Rol</th><th>Nombre</th><th>Decisión</th><th>Fecha</th></tr>
<tr><td>Responsable técnico (estudiante)</td><td>✍</td><td>✍ Liberar / No liberar</td><td>✍</td></tr>
<tr><td>Usuario / aceptación</td><td>✍</td><td>✍</td><td>✍</td></tr>
</table>
