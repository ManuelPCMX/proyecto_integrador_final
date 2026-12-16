{{portada:Plan de reversión (rollback)|Gestión de CI/CD · Liberación}}

# Plan de reversión (rollback)

## 1. Cuándo revertir

| Situación | Severidad | Decisión |
|---|---|---|
| El servidor no inicia o `/api/salud` no responde en 1 min | Crítica | Revertir de inmediato |
| No se pueden registrar pedidos o se calculan mal los totales | Crítica | Revertir de inmediato |
| Datos ilegibles tras la actualización | Crítica | Revertir **y** restaurar el respaldo |
| Defecto menor con forma de seguir operando | Media/Baja | No revertir; issue de defecto y corrección en la siguiente versión |

Decide: la gerente de la sucursal (producción) o el estudiante (entorno de pruebas). Tiempo objetivo: ≤ 10 minutos.

## 2. Reversión en la sucursal (manual)

1. Detener el servidor: cerrar la ventana, o Ctrl+C.
2. Respaldar el estado actual, aunque sea defectuoso, para analizarlo: `./respaldar.sh datos`.
3. Iniciar la versión anterior. Su carpeta se conserva, porque nunca se borra al actualizar: `cd ../thebear-cafeteria-1.0.0 && ./iniciar.sh`.
4. Si la versión nueva modificó o dañó datos, restaurar el último respaldo previo a la actualización: `./restaurar.sh respaldos/datos-FECHA.tar.gz datos`.
5. Verificar:
   - salud con la versión anterior;
   - inicio de sesión;
   - pedido de prueba.
6. Registrar el incidente:
   - issue de defecto;
   - *Registro de liberación*;
   - hoja *Defectos* del Registro de Calidad.

## 3. Reversión en el entorno de pruebas (automatizada)
GitHub → **Actions → CI/CD → Run workflow**, con `accion = revertir` y `version = vX.Y.Z` (la anterior).

El trabajo realiza estos pasos:
- descarga la Release;
- verifica el SHA-256;
- instala desde el ZIP;
- ejecuta la prueba de humo, que muestra la versión en el resumen.

Evidencia: ✍ captura 12 (Guía de evidencias, paso 7).

## 4. Prueba del plan
Simulacro local ejecutado el 15/12/2026 con `02_Gestion_CI_CD/scripts/simulacro-respaldo-y-reversion.sh`:

```
1. Instalar v1.0.0, asignar contraseña y registrar un pedido → versión=1.0.0 pedidos=1
2. Respaldar los datos                                      → respaldos/datos-20261215-190033.tar.gz
3. Instalar versión nueva de prueba (9.9.9)                 → versión=9.9.9 pedidos=2
4. Revertir a v1.0.0 y restaurar el respaldo                → versión=1.0.0 pedidos=1
[OK] Reversión a v1.0.0 con los datos del respaldo
```

## 5. Compatibilidad de datos
La versión 1.0.0 es la primera, así que no hay migraciones. Regla para versiones futuras:
- un cambio de formato de datos requiere una versión MAJOR o una migración reversible;
- antes de actualizar se respalda siempre.
