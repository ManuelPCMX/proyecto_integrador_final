{{portada:Plan de despliegue|Gestión de CI/CD · Liberación}}

# Plan de despliegue

## 1. Alcance
Instalación de **The Bear 1.0.0** en el equipo de caja de una sucursal (entorno de producción) y en el entorno
`pruebas` de GitHub Actions (automático).

## 2. Requisitos del equipo

| Recurso | Mínimo |
|---|---|
| Sistema operativo | Windows 10+, Linux o macOS |
| Java | JRE 17 o superior (`java -version`) |
| Memoria / disco | 4 GB RAM / 200 MB libres |
| Navegador | Chrome, Edge o Firefox actuales |
| Red | No requiere internet; puerto 8080 libre en 127.0.0.1 |

## 3. Artefactos

| Artefacto | Origen | Verificación |
|---|---|---|
| `thebear-cafeteria-1.0.0.zip` (JAR, config, scripts, LEEME) | GitHub Release v1.0.0 | `sha256sum -c` con `SHA256SUMS.txt` |
| `thebear-cafeteria-1.0.0.jar` | Misma release | Idem |

## 4. Lista de verificación previa
- [ ] Java 17+ instalado.
- [ ] Puerto 8080 libre, o un puerto alternativo configurado.
- [ ] Respaldo de la instalación anterior, si existe (§6).
- [ ] Release descargada y con el SHA-256 verificado.
- [ ] Ventana de instalación fuera del horario de atención.

## 5. Procedimiento de instalación

1. Descargar el ZIP y `SHA256SUMS.txt` de la Release y verificar:
   - Linux/macOS: `sha256sum -c SHA256SUMS.txt` (solo la línea del zip).
   - Windows: `certutil -hashfile thebear-cafeteria-1.0.0.zip SHA256`, y comparar el resultado.
2. Descomprimir en la carpeta de instalación (por ejemplo `C:\TheBear\` o `/opt/thebear/`).
3. Revisar `config/aplicacion.properties`:
   - `puerto`;
   - `carpeta.datos`;
   - `sesion.minutos`.

   Cualquier valor también puede darse con la variable de entorno `THEBEAR_<CLAVE>`.
4. Iniciar con `iniciar.bat` (Windows) o `./iniciar.sh`. La primera vez se crea `datos/` desde la semilla.
5. **Asignar las contraseñas del personal**: el sistema se entrega sin contraseñas y nadie puede entrar hasta asignarlas:
   - `./iniciar.sh --cambiar-contrasena ana.barista`
   - `./iniciar.sh --cambiar-contrasena marta.gerente`
6. Verificar:
   - `http://127.0.0.1:8080/api/salud` responde `{"estado":"OK","version":"1.0.0",...}`;
   - se puede iniciar sesión y registrar un pedido de prueba, que luego se cancela.
7. Registrar la instalación en el *Registro de liberación*.

## 6. Respaldo
- **Qué:** la carpeta `datos/` completa (los JSON y el log de correos).
- **Cuándo:** diario al cierre, y siempre antes de actualizar.
- **Cómo:**
  - Linux/macOS: `./respaldar.sh datos` crea `respaldos/datos-AAAAMMDD-HHMMSS.tar.gz`.
  - Windows: copiar la carpeta `datos` a `respaldos\datos-FECHA` (el script `.bat` está pendiente; ver mantenimiento M-04).
- **Retención:** 30 días; una copia semanal fuera del equipo (memoria USB).
- **Restaurar:** `./restaurar.sh respaldos/datos-FECHA.tar.gz datos`. Los datos reemplazados se conservan como `datos.antes-de-restaurar-FECHA`.
- **Probado:** simulacro del 16/12/2026 (`Evidencias_de_Ejecucion/locales/simulacro_respaldo_y_reversion.txt`).

## 7. Despliegue automático al entorno de pruebas
Al publicar una etiqueta `vX.Y.Z`, las etapas 5 a 7 del pipeline liberan la versión, la instalan desde el ZIP
en un equipo limpio y la verifican (ver *Diagrama_CI_CD.pdf*).

## 8. Criterios de éxito y de reversión
- **Éxito:**
  - salud OK con la versión correcta;
  - inicio de sesión correcto;
  - pedido de prueba registrado;
  - sin errores en la consola del servidor.
- **Revertir** (ver *Plan_de_Rollback.pdf*):
  - la salud no responde en 1 minuto;
  - los datos no cargan;
  - un defecto crítico impide vender.
