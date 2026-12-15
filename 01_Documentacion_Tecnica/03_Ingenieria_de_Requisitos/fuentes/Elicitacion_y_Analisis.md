{{portada:Elicitación y análisis de requisitos|Ingeniería de requisitos}}

# Elicitación y análisis de requisitos

## 1. Técnicas utilizadas y honestidad del proceso

| Técnica | ¿Se aplicó? | Fuente / evidencia |
|---|---|---|
| Análisis documental | Sí | Casos de uso de la materia CU-04 a CU-17 (patrones Builder, Adapter, Decorator, Composite, Business Delegate, Role Object, Extension Object, Flyweight, Bridge, Proxy, Facade, Remote Facade, DTO), entregados durante el curso |
| Personas y escenarios | Sí, **simulados** | Tres personas construidas a partir del análisis documental (§2) |
| Análisis de normas | Sí | OWASP ASVS 4.0 y Top 10, Ley Federal de Protección de Datos Personales (§4) |
| Prototipado | Sí | Interfaz implementada y recorrida con navegador automatizado (Prototipos/) |
| Entrevista o cuestionario con usuarios reales | **No realizado aún** | Plantilla en el Anexo A. ✍ El estudiante la aplica a una persona real y anota las respuestas reales |

> **Declaración.** No se inventaron entrevistas. Las personas de §2 son arquetipos ficticios y así se marcan en
> todo el proyecto. El requisito RNF-10 y el caso de prueba CP-21 quedan pendientes hasta validar con una
> persona real.

## 2. Personas simuladas

**Ana Torres — barista (persona simulada).** Atiende la caja en la hora pico de 8:00 a 10:00. Necesita
encontrar los productos en un toque, ver los extras y saber qué pedido sigue. Frustración: cobrar mal un extra.
→ RF-02, RF-03, RF-04, RF-06, RF-07, RNF-01, RNF-10.

**Marta Ríos — gerente (persona simulada).** Abre y cierra la sucursal. Quiere saber cuánto se vendió hoy y
qué se vende más, y que nadie más vea esos números. Le preocupa perder los datos y que se filtren contraseñas.
→ RF-01, RF-11, RF-12, RNF-02 a RNF-06, RNF-11.

**Laura Gómez — clienta frecuente (persona simulada).** Compra un latte casi diario. Quiere su descuento sin
cargar una tarjeta de sellos y saber cuántos puntos le faltan. → RF-05, RF-08, RF-09, RF-10, RNF-05.

## 3. Escenarios analizados

1. **Hora pico:** Ana registra un latte con shot y avena para llevar a nombre de Laura; el descuento ORO se
   aplica solo; el pedido pasa por el tablero hasta "Entregar" y Laura suma puntos.
2. **Error de captura:** Ana agrega un cuarto extra o una cantidad de 11 → el sistema lo rechaza explicando por qué.
3. **Cierre del día:** Marta inicia sesión y consulta el reporte; si Ana intenta verlo recibe "acceso denegado".
4. **Ataque de contraseñas:** alguien prueba contraseñas → tras 5 intentos la cuenta se bloquea 5 minutos.

## 4. Análisis y priorización

- **Clasificación:** funcionales (RF-01 a RF-13) y no funcionales medibles (RNF-01 a RNF-11).
- **Priorización MoSCoW:** *Must* lo que sin ello no se puede vender ni proteger datos; *Should* lo que mejora la
  operación (avisos, perfil, reporte, salud). No hay *Could* en 1.0.0; los *Won't* están en "Fuera del alcance".
- **Conflictos resueltos:**
  - Rapidez vs. seguridad: el hash PBKDF2 tarda unos 0.25 s, pero solo al iniciar sesión; el menú no se afecta (RNF-01).
  - Privacidad vs. utilidad: el perfil muestra el correo enmascarado y nunca el teléfono (RNF-05).
  - Sin base de datos vs. fiabilidad: archivos JSON con escritura atómica y respaldo (RNF-11).
- **Normas aplicadas:**
  - OWASP ASVS V2/V3: contraseñas, bloqueo y sesiones.
  - OWASP Top 10 A03/A05: XSS, cabeceras.
  - LFPDPPP: datos mínimos.

## 5. Requisitos resultantes

Ver el SRS. Resumen de origen por requisito:

{{tabla:trazabilidad}}

## Anexo A · Cuestionario para validar con un usuario real (✍ por aplicar)

Aplicar a una persona que trabaje o haya trabajado en una cafetería o comercio. Anotar respuestas
**textuales**, fecha y medio. Si no se aplica, dejarlo vacío; no completar con respuestas inventadas.

| # | Pregunta | Respuesta real |
|---|---|---|
| 1 | ¿Cómo registran hoy los pedidos y qué errores son más comunes? | |
| 2 | ¿Qué tan importante es cobrar bien los extras? ¿Cuántos extras pide normalmente un cliente? | |
| 3 | ¿Quién debe poder ver las ventas del día? | |
| 4 | ¿Les serviría un descuento automático por nivel? ¿Qué porcentajes parecen razonables? | |
| 5 | ¿Cuánto tiempo aceptable tarda en registrarse un pedido? | |
| 6 | Después de usar el sistema 5 minutos: ¿qué cambiaría? | |

Persona entrevistada (iniciales y rol): ________ · Fecha: ________ · Medio: ________
