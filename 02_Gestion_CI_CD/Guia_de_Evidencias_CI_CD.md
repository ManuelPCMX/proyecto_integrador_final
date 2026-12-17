# Guía para generar las evidencias reales de CI/CD

Las evidencias de ejecución **no vienen incluidas**: el proyecto pide que no se fabriquen. Se generan
cuando subes el repositorio a GitHub y sigues estos pasos (unos 40 minutos en total). Guarda cada
captura en `02_Gestion_CI_CD/Evidencias_de_Ejecucion/` con el nombre indicado.

> Necesitas: cuenta de GitHub, Git y (opcional) GitHub CLI `gh`. Todo lo de abajo también se puede
> hacer desde la página web de GitHub.

## Paso 0 · Pon tu nombre (antes de subir)

```bash
cd TheBearCafeteria
git config user.name  "Tu Nombre Completo"
git config user.email "tu-correo@ejemplo.com"
```

1. `LICENSE` y las portadas ya tienen tu nombre (Evelin Cabrera Cabello); solo falta tu autor en Git.
2. Los commits existentes están firmados como "Estudiante (cambiar)". Puedes reescribir el autor:

```bash
git rebase -r --root --exec "git commit --amend --no-edit --reset-author"
```

3. Haz commit del cambio en `LICENSE`.

## Paso 1 · Subir el repositorio y ver la primera ejecución

```bash
git remote add origin https://github.com/TU_USUARIO/the-bear-cafeteria.git
git push -u origin main
```

1. Abre la pestaña **Actions**. El flujo **CI/CD** corre solo y muestra los trabajos Construcción, Pruebas, Calidad y Empaquetado.
2. Captura → `01_ejecucion_exitosa_main.png`, con todos los trabajos en verde.
3. Abre el trabajo **2 · Pruebas** y captura el resumen con `OK (53 tests)` → `02_resumen_pruebas.png`.
4. Descarga el artefacto `reporte-pruebas` y guárdalo como `02_pruebas.txt`.
5. Descarga también el informe de calidad.
6. En **Settings → Environments** crea el entorno `pruebas`. Opcional: agrega "Required reviewers" para que el despliegue pida aprobación.

## Paso 2 · Issues (al menos 3)

Crea los issues con las plantillas **Requisito o mejora** y **Defecto**:

- **Issue A:** "SC-01 Refactorizar estados del pedido con patrón State". Ciérralo con referencia al merge `52e7ca5`.
- **Issue B:** "SC-02 Cambio de contraseñas del personal".
- **Issue C (defecto):** "DEF-01 Cambio de umbral de lealtad rompe nivel PLATA". Lo usas en el paso 4.

Captura la lista de issues → `03_issues.png`.

## Paso 3 · Pull Request con revisión

1. Crea una rama, por ejemplo para actualizar el README con tu nombre:

```bash
git checkout -b feature/datos-del-estudiante
# edita README.md (portada: nombre, matrícula, grupo)
git commit -am "Agrega datos del estudiante al README"
git push -u origin feature/datos-del-estudiante
```

2. Abre el PR hacia `main`. Se llena la plantilla; escribe `Cierra #<issue>`.
3. Pide a un compañero que lo revise y deje un comentario o "Approve". Así también cuenta como colaboración para él o ella.
4. Espera el check verde y haz **Merge**.
5. Captura el PR con la revisión y los checks → `04_pull_request_revisado.png`.

> Para obligar a que todo pase por PR: **Settings → Branches → Add rule** sobre `main` con "Require
> status checks to pass" (elige *2 · Pruebas automatizadas* y *3 · Calidad y seguridad*).
> Captura → `05_proteccion_rama.png`.

## Paso 4 · Ejecución fallida que bloquea la liberación (controlada)

Simula un cambio de negocio mal hecho: alguien baja el umbral de PLATA de 300 a 250 puntos sin
actualizar los requisitos ni las pruebas.

```bash
git checkout main && git pull
git checkout -b demo/fallo-controlado
sed -i 's/PLATA(300, 5)/PLATA(250, 5)/' 03_Software/src/main/java/com/thebear/cafeteria/dominio/clientes/NivelLealtad.java
git commit -am "Baja el umbral del nivel PLATA a 250 puntos (DEF-01, fallo controlado)"
git push -u origin demo/fallo-controlado
```

1. Abre un PR hacia `main`.
2. El trabajo **2 · Pruebas** falla con `expected:<BRONCE> but was:<PLATA>` en `LealtadTest.nivelesEnSusLimites`. **Empaquetado** queda en gris (*skipped*), así que no se genera nada liberable. Ese comportamiento ya se comprobó localmente con el mismo cambio: 53 pruebas y 1 falla.
3. Captura el PR bloqueado → `06_ejecucion_fallida_bloquea.png`.
4. Captura el log con el error → `07_log_falla.png`.

## Paso 5 · Corrección y nueva ejecución

```bash
git revert --no-edit HEAD
git push
```

1. El PR vuelve a verde. Puedes hacer merge (el resultado no cambia el código) o cerrar el PR explicando la decisión.
2. Captura → `08_correccion_reejecucion.png`.
3. Cierra el issue DEF-01 con el enlace a la ejecución verde.

## Paso 6 · Etiqueta y liberación v1.0.0

```bash
git checkout main && git pull
git tag -a v1.0.0 -m "The Bear · Sistema de cafetería 1.0.0"
git push origin v1.0.0
```

Se ejecutan también **5 · Liberación**, **6 · Despliegue al entorno de pruebas** y **7 · Operación**.

1. Captura las 7 etapas en verde → `09_pipeline_liberacion.png`.
2. Captura la página **Releases** con el JAR, el ZIP y `SHA256SUMS.txt` → `10_release_v1.0.0.png`.
3. Captura el resumen de **7 · Operación** → `11_operacion.png`.
4. Anota el hash del commit en `Registro_de_Liberacion` y en el Excel.

## Paso 7 · Demostración de reversión (rollback)

1. Crea una versión nueva para tener a qué revertir. Por ejemplo, un cambio pequeño en el CHANGELOG y la versión `1.0.1`:
   - `Configuracion.VERSION = "1.0.1"`.
   - Sección `[1.0.1]` en el CHANGELOG.
   - Commit, luego `git tag -a v1.0.1 -m "1.0.1"` y `git push origin main v1.0.1`.
2. En **Actions → CI/CD → Run workflow** elige `accion = revertir` y `version = v1.0.0`.
3. El trabajo **Despliegue manual / reversión** descarga la v1.0.0, verifica su SHA-256, la instala y corre la prueba de humo.
4. Captura → `12_rollback_v1.0.0.png`, con la versión `1.0.0` en la verificación.

## Paso 8 · Registra los resultados reales

Con las capturas listas, completa en `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx` lo siguiente:

- las celdas marcadas **✍** en las hojas *Resultados* (columna "Ejecución en CI"), *Gestión de cambios* y *Aceptación*;
- los números de issue y PR en `Registro_de_Cambios/Solicitudes_de_Cambio.md`.

No marques como ejecutado nada que no hayas visto correr.
