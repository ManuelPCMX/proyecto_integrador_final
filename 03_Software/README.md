# 03_Software · The Bear · Sistema de cafetería 1.0.0

Aplicación web local en Java 17 para registrar pedidos, gestionar su preparación, operar un programa de
lealtad y consultar las ventas del día. **Sin dependencias de ejecución**: solo necesita el JDK.

## Estructura

| Carpeta | Contenido |
|---|---|
| `src/main/java` | Código fuente (paquete `com.thebear.cafeteria`): `dominio`, `aplicacion`, `persistencia`, `notificaciones`, `web`, `config`, `util` |
| `src/main/resources` | Interfaz web (`web/`) y datos ficticios iniciales (`semilla/`) |
| `tests/java` | 53 pruebas JUnit 4: unitarias, integración, seguridad y rendimiento |
| `config` | `aplicacion.properties.ejemplo` (copiar a `aplicacion.properties`, que Git ignora) |
| `database` | Esquema SQL de referencia, datos ficticios en SQL y explicación del almacenamiento JSON |
| `scripts` | Compilar, probar, calidad, empaquetar, ejecutar, prueba de humo, respaldo y restauración (`windows/` para .bat) |
| `lib` | JUnit 4.13.2 y Hamcrest 1.3 (solo para pruebas) |
| `pom.xml` | Alternativa con Maven, para el IDE |

## Inicio rápido

Requisito: **JDK 17 o superior**. Ejecuta desde esta carpeta:

```bash
./scripts/compilar.sh          # compila con -Xlint:all -Werror
./scripts/probar.sh            # 53 pruebas → build/reportes/pruebas.txt
./scripts/calidad.sh           # 6 controles de calidad y seguridad
./scripts/ejecutar.sh          # http://127.0.0.1:8080
```

En Windows usa los equivalentes de `scripts\windows\` (`compilar.bat`, `probar.bat`, `ejecutar.bat`), o haz
doble clic en `INICIAR_THE_BEAR.bat` en la raíz del repositorio.

`--preparar-primer-uso` pide la contraseña de cada cuenta que todavía no tenga una; si ya todas tienen, no hace nada.

Con Maven (requiere internet la primera vez):

```bash
mvn test
mvn package
java -jar target/thebear-cafeteria-1.0.0.jar
```

Cuentas del personal: `ana.barista` (BARISTA) y `marta.gerente` (GERENTE). **Se entregan sin contraseña**;
asígnalas antes del primer uso con `./scripts/ejecutar.sh --cambiar-contrasena ana.barista` (y lo mismo para
`marta.gerente`). Las pruebas generan contraseñas temporales en cada ejecución.

## Configuración

| Clave (`aplicacion.properties`) | Variable de entorno | Por omisión |
|---|---|---|
| `host` | `THEBEAR_HOST` | 127.0.0.1 |
| `puerto` | `THEBEAR_PUERTO` | 8080 |
| `carpeta.datos` | `THEBEAR_CARPETA_DATOS` | datos |
| `sesion.minutos` | `THEBEAR_SESION_MINUTOS` | 30 |
| `acceso.intentos.maximos` | `THEBEAR_ACCESO_INTENTOS_MAXIMOS` | 5 |
| `acceso.minutos.bloqueo` | `THEBEAR_ACCESO_MINUTOS_BLOQUEO` | 5 |
| `hash.iteraciones` | `THEBEAR_HASH_ITERACIONES` | 310000 |

Opciones de línea de comandos:
- `--config ruta`: archivo de configuración.
- `--inicializar-datos`: crea los datos y sale.
- `--cambiar-contrasena usuario`: cambia la contraseña de un empleado.
- `--version`: muestra la versión.

## Empaquetar e instalar

```bash
./scripts/empaquetar.sh        # build/dist: JAR, ZIP instalable y SHA256SUMS.txt
./scripts/prueba-humo.sh       # arranca el JAR y verifica salud, menú y control de acceso
```

Instalación, respaldo y reversión: `02_Gestion_CI_CD/Plan_de_Despliegue.pdf` y `Plan_de_Rollback.pdf`.

## API
Ver el SRS §5.2. Todas las respuestas son JSON. Las peticiones que cambian datos requieren la cookie de sesión
y la cabecera `X-TheBear: 1`.
