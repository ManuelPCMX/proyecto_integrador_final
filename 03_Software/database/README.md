# Base de datos

La versión 1.0.0 **no usa un gestor de base de datos**: guarda los datos en archivos JSON (decisión DD-03 del SDD).

| Archivo | Para qué |
|---|---|
| `../src/main/resources/semilla/*.json` | **Datos ficticios iniciales** que usa el sistema: menú (12 productos), 2 empleados, 3 clientes, 0 pedidos. Si falta un archivo en la carpeta de datos, se crea desde aquí. |
| `esquema-referencia.sql` | Modelo lógico relacional (3FN) como script SQL, preparado para la migración de la versión 2.0.0 |
| `datos-ficticios.sql` | Los mismos datos ficticios de la semilla en SQL (generado con `generar-datos-sql.py`) |

Probar el esquema con SQLite:

```bash
sqlite3 thebear.db < database/esquema-referencia.sql
sqlite3 thebear.db < database/datos-ficticios.sql
```

**Crear, respaldar y restaurar** la carpeta de datos real:

- Inicializar sin arrancar el servidor: `./scripts/ejecutar.sh --inicializar-datos`.
- Respaldar: `./scripts/respaldar.sh datos`.
- Restaurar: `./scripts/restaurar.sh respaldos/datos-FECHA.tar.gz datos`.

Todos los datos son **ficticios**. El personal se entrega sin contraseña (hash vacío) y se asigna en la
instalación con `--cambiar-contrasena`; ningún archivo del repositorio contiene contraseñas utilizables.
