# Cómo colaborar con The Bear

¡Gracias por revisar este proyecto! 🐻☕ Esta guía es para **compañeros de la materia** que quieran hacer una
aportación técnica, que también les cuenta para su propio *Informe de colaboración*.

## Qué aportaciones son útiles

| Tipo | Ejemplo en este proyecto |
|---|---|
| Revisión de código | Comentar en un PR un riesgo en `CafeteriaFachada` o una mejora de nombres |
| Pruebas | Agregar un caso de valor límite (por ejemplo, 20 líneas exactas en un pedido) |
| Defectos | Reportar algo que no funciona con pasos para reproducirlo (plantilla **Defecto**) |
| Arquitectura o seguridad | Proponer cómo separar la fachada o reforzar una cabecera |
| Refactorización | Simplificar un método largo manteniendo las pruebas en verde |
| Documentación | Corregir un paso del manual que no fue claro al usarlo |

No cuentan las felicitaciones, los comentarios genéricos ni los cambios superficiales.

## Pasos

1. Haz un **fork** del repositorio, o pide acceso como colaborador.
2. Crea una rama: `git checkout -b aporte/tu-nombre-tema`.
3. Antes de enviar, ejecuta las pruebas:

   ```
   cd 03_Software
   ./scripts/compilar.sh
   ./scripts/probar.sh
   ./scripts/calidad.sh
   ```

   En Windows: `scripts\windows\compilar.bat` y `probar.bat`.
4. Abre un **Pull Request** con la plantilla. Explica el problema, tu aportación y su justificación técnica.
5. **Regístrate** en [`07_Colaboracion_Tecnica/Aportaciones_Recibidas.md`](07_Colaboracion_Tecnica/Aportaciones_Recibidas.md):
   llena una de las filas libres en el mismo PR.

## Reglas
- No subas contraseñas, tokens ni datos personales reales. Usa datos ficticios.
- Respeta la estructura de carpetas y el estilo del código (nombres en español, Javadoc).
- Una aportación por PR o issue, para que se pueda verificar.
