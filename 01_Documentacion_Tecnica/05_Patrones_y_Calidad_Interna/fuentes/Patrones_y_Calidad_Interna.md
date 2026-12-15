{{portada:Patrones y calidad interna|Acoplamiento, cohesión y refactorización}}

# Patrones y calidad interna

<div class="toc" markdown="1">
[TOC]
</div>

## 1. Patrones aplicados
Resumen (detalle en el SDD §4):

| Patrón | Categoría | Dónde | Beneficio medible |
|---|---|---|---|
| Facade | Estructural | CafeteriaFachada | La capa web usa 1 clase de aplicación en lugar de las 7 dependencias que la fachada coordina (menú, 2 repositorios, contraseñas, reportes, publicador, pantalla) |
| Builder | Creacional | ConstructorPedido | 6 validaciones concentradas antes de crear el pedido (ConstructorPedidoTest) |
| Decorator | Estructural | ExtraDecorador | 4 extras se combinan sin clases por combinación (64 combinaciones posibles) |
| State | Comportamiento | FaseDelPedido | Reglas de estado en 1 lugar (antes 4), ver §3 |
| Observer | Comportamiento | PublicadorPedidos | Agregar una reacción nueva no modifica la fachada (3 oyentes hoy) |
| Proxy | Estructural | ReportesProtegidos | Control de acceso en 23 líneas, sin tocar el generador real |
| DTO | Arquitectónico | aplicacion.dto | 0 campos sensibles en respuestas (RNF-05) |
| Repository | Arquitectónico | persistencia | El dominio no conoce JSON ni archivos |

## 2. Análisis de acoplamiento y cohesión de tres componentes

**Método.** Las métricas se calcularon el 15/12/2026 sobre el código fuente:
- **Ce** (acoplamiento eferente): clases del proyecto que la clase usa.
- **Ca** (acoplamiento aferente): clases del proyecto que la usan.
- **I = Ce / (Ce + Ca)**: inestabilidad; 0 es estable y 1 es inestable.
- **LOC**: líneas de código sin comentarios ni líneas vacías.

La cohesión se evalúa por el tipo de cohesión (escala de Yourdon y Constantine) y por la proporción de métodos que usan los campos de la clase.

| Componente | Capa | Ce | Ca | I | LOC | Cohesión |
|---|---|---|---|---|---|---|
| CafeteriaFachada | Aplicación | 24 | 2 | 0.92 | 164 | Funcional por caso de uso, pero agrupa 3 áreas (pedidos, clientes, reportes): **media** |
| Pedido (después de refactorizar) | Dominio | 5 | 10 | 0.33 | 106 | Funcional: todos los métodos operan sobre el mismo pedido: **alta** |
| AlmacenJson | Persistencia | 1 | 6 | 0.14 | 63 | Funcional: leer y escribir JSON de forma segura: **alta** |

### 2.1 CafeteriaFachada
- **Acoplamiento alto (Ce = 24), aceptado por diseño.** Una fachada existe para concentrar dependencias; a cambio, `RutasApi` y la interfaz no dependen del dominio.
- Su inestabilidad alta (0.92) es correcta: las clases estables (dominio) no dependen de ella.
- **Riesgo:** crece con cada caso de uso y mezcla tres áreas.
- **Mejora propuesta (mantenimiento perfectivo, versión 1.1):** dividirla en `FachadaPedidos`, `FachadaClientes` y `FachadaReportes`, conservando una fachada compuesta para la web.

### 2.2 Pedido
- **Acoplamiento bajo (Ce = 5) y muy usado (Ca = 10): estable**, como debe ser una entidad central del dominio.
- Antes de la refactorización, sus reglas de estado se repetían en 4 lugares (§3), lo que bajaba su cohesión y aumentaba el acoplamiento del mapeador con detalles del dominio.

### 2.3 AlmacenJson
- **Acoplamiento mínimo (solo usa `Json`) y estable (I = 0.14).**
- Los seis repositorios dependen de él para la escritura atómica, así que un cambio de formato o de política de escritura se hace en un solo lugar.

### 2.4 Comprobación automática
`scripts/calidad.sh` (pipeline, etapa 3) verifica en cada ejecución:
- el dominio no importa capas superiores;
- ninguna clase supera 500 líneas;
- 0 advertencias de Javadoc;
- 0 dependencias externas.

## 3. Refactorización significativa: estados del pedido con el patrón State

### 3.1 Motivación (olor de código)
- *Switch statements* repetidos y *shotgun surgery*: agregar un estado (por ejemplo, «EN_CAMINO» para entregas) obligaba a modificar 4 lugares en 2 clases de 2 capas distintas.
- Las condiciones de `esFinal()` y `puedeCancelarse()` duplicaban la misma información que el `switch`.

### 3.2 Antes (commit e73abe5)

```java
// Pedido.java
public void avanzar(Instant ahora) {
    switch (estado) {
        case RECIBIDO -> estado = EstadoPedido.EN_PREPARACION;
        case EN_PREPARACION -> estado = EstadoPedido.LISTO;
        case LISTO -> estado = EstadoPedido.ENTREGADO;
        case ENTREGADO -> throw new ReglaNegocioException("El pedido " + id + " ya fue entregado");
        case CANCELADO -> throw new ReglaNegocioException("El pedido " + id + " está cancelado");
        default -> throw new IllegalStateException("Estado desconocido: " + estado);
    }
    historial.add(new CambioEstado(estado, ahora));
}
public void cancelar(Instant ahora) {
    if (estado == EstadoPedido.RECIBIDO || estado == EstadoPedido.EN_PREPARACION) { ... }
    else if (estado == EstadoPedido.LISTO) { throw ... } else { throw ... }
}
public boolean esFinal()         { return estado == ENTREGADO || estado == CANCELADO; }
public boolean puedeCancelarse() { return estado == RECIBIDO || estado == EN_PREPARACION; }

// Mapeadores.java (capa de aplicación) — otro switch con reglas del dominio
private static String accionSiguiente(Pedido p) { return switch (p.estado()) {
    case RECIBIDO -> "Iniciar preparación"; case EN_PREPARACION -> "Marcar como listo";
    case LISTO -> "Entregar"; case ENTREGADO, CANCELADO -> null; }; }
```

### 3.3 Después (rama `refactor/patron-estado`, commit 1e95fee, integrada en 4655863)

```java
// FaseDelPedido.java — interfaz sellada: el compilador conoce todas las fases
public sealed interface FaseDelPedido permits Recibido, EnPreparacion, Listo, Entregado, Cancelado {
    EstadoPedido codigo();
    FaseDelPedido siguiente(String id);
    default boolean puedeCancelarse() { return false; }
    default String accionSiguiente()  { return null; }
    default boolean esFinal()         { return false; }
    default FaseDelPedido cancelar(String id) { if (!puedeCancelarse()) throw ...; return Cancelado.INSTANCIA; }
}
final class Recibido implements FaseDelPedido {          // una clase por fase, sin estado propio
    public EstadoPedido codigo() { return EstadoPedido.RECIBIDO; }
    public FaseDelPedido siguiente(String id) { return EnPreparacion.INSTANCIA; }
    public boolean puedeCancelarse() { return true; }
    public String accionSiguiente() { return "Iniciar preparación"; }
}

// Pedido.java — solo delega
public void avanzar(Instant ahora)  { cambiarA(fase.siguiente(id), ahora); }
public void cancelar(Instant ahora) { cambiarA(fase.cancelar(id), ahora); }
public boolean esFinal()            { return fase.esFinal(); }
public String accionSiguiente()     { return fase.accionSiguiente(); }

// Mapeadores.java — ya no conoce las reglas
p.accionSiguiente()
```

### 3.4 Comparación antes / después

| Indicador | Antes | Después |
|---|---|---|
| Lugares donde viven reglas de estado | 4 (avanzar, cancelar, esFinal/puedeCancelarse, mapeador) | 1 (`FaseDelPedido`) |
| `switch` / cadenas `if` de estado en Pedido | 5 | 0 (solo 1 `switch` de conversión en `FaseDelPedido.de`) |
| `switch` de estado en Mapeadores | 1 | 0 |
| LOC de Pedido | 115 | 106 |
| LOC de Mapeadores | 75 | 67 |
| Clases nuevas | — | `FaseDelPedido` + 5 fases (126 LOC) |
| Archivos a tocar para agregar un estado | 3 (enum, Pedido, Mapeadores) | 2 (enum y `FaseDelPedido.java`; el compilador avisa si falta una fase en el `switch` de conversión) |
| Pruebas | 47 en verde | 51 en verde (47 sin cambios + 4 nuevas) |

**Costo:** más líneas en total (+340/−45 según `git show --stat`) a cambio de que cada regla esté en un solo lugar.

### 3.5 Pruebas de regresión
1. Antes de refactorizar, `EstadosPedidoTest` (4 pruebas) y `ApiIntegracionTest.reglasDeCancelacion` fijaban el comportamiento: transiciones válidas, rechazos y **mensajes exactos**.
2. Se refactorizó sin modificar esas pruebas, y las 47 pruebas existentes pasaron en verde.
3. Se agregaron 4 pruebas nuevas en `FasesDelPedidoTest`.
4. El historial de Git muestra el proceso: rama propia, commit y merge `--no-ff`.

## 4. Relación con principios de diseño

| Principio | Cómo se aplica |
|---|---|
| Responsabilidad única (SRP) | Cada fase decide solo su comportamiento; `Mapeadores` solo convierte |
| Abierto/cerrado (OCP) | Nuevos extras (Decorator), oyentes (Observer) o fases (State) sin modificar las clases existentes |
| Sustitución de Liskov (LSP) | Cualquier `ArticuloVendible` o `FaseDelPedido` se usa igual que otro |
| Segregación de interfaces (ISP) | `OyentePedido` y `ServicioReportes` tienen un solo método |
| Inversión de dependencias (DIP) | La fachada recibe sus dependencias por constructor desde `SistemaCafeteria`; los reportes se usan mediante la interfaz `ServicioReportes` |
| DRY | La refactorización elimina reglas duplicadas |
| KISS / YAGNI | Sin framework ni base de datos mientras una sucursal no los necesite |
| Alta cohesión / bajo acoplamiento (GRASP) | Medido en §2; regla de capas comprobada automáticamente |
| Experto en información (GRASP) | `Pedido` calcula sus totales; `ClienteLealtad` calcula su nivel |
