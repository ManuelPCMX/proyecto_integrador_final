{{portada:Elicitación y análisis de requisitos|Ingeniería de requisitos}}

# Elicitación y análisis de requisitos

## 1. Técnicas utilizadas y honestidad del proceso

| Técnica | ¿Se aplicó? | Fuente / evidencia |
|---|---|---|
| Análisis documental | Sí | Casos de uso de la materia CU-04 a CU-17 (patrones Builder, Adapter, Decorator, Composite, Business Delegate, Role Object, Extension Object, Flyweight, Bridge, Proxy, Facade, Remote Facade, DTO), entregados durante el curso |
| Personas y escenarios | Sí, **simulados** | Tres personas construidas a partir del análisis documental (§2) |
| Análisis de normas | Sí | OWASP ASVS 4.0 y Top 10, Ley Federal de Protección de Datos Personales (§4) |
| Prototipado | Sí | Interfaz implementada y recorrida con navegador automatizado (Prototipos/) |
| Entrevista estructurada con usuarios reales (compañeros de clase como clientes de cafetería y usuarios de prueba) | ✍ **Pendiente de aplicar** | Guía y registro en el Anexo A y en `Entrevistas/`; capturas en `Entrevistas/Evidencias/`. Solo se registran respuestas reales, textuales |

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

### 4.1 Reglas de negocio

| ID | Regla | Requisito |
|---|---|---|
| RN-01 | Los precios del menú incluyen 16 % de IVA; los montos se manejan en centavos | RF-02, RF-04 |
| RN-02 | Una bebida admite hasta 3 extras distintos; los alimentos no admiten extras | RF-03 |
| RN-03 | Un pedido tiene de 1 a 20 líneas y cada línea de 1 a 10 unidades | RF-04 |
| RN-04 | Niveles: BRONCE < 300 puntos (0 %), PLATA ≥ 300 (5 %), ORO ≥ 1000 (10 %) | RF-05 |
| RN-05 | Estados: RECIBIDO → EN_PREPARACION → LISTO → ENTREGADO; solo se cancela antes de LISTO | RF-06 |
| RN-06 | Se suma 1 punto por cada $10 completos del total, solo al ENTREGAR | RF-10 |
| RN-07 | El reporte cuenta solo pedidos ENTREGADOS del día (America/Mexico_City) y solo lo ve la gerente | RF-11 |
| RN-08 | El correo del cliente es único; el teléfono tiene de 10 a 13 dígitos | RF-08 |

### 4.2 Dependencias entre requisitos

| Requisito | Depende de | Motivo |
|---|---|---|
| RF-04 Registrar pedido | RF-01, RF-02, RF-12 | Requiere sesión, productos del menú y persistencia |
| RF-03 Extras | RF-04 | Los extras se agregan dentro de un pedido |
| RF-05 Descuento | RF-08 | Solo aplica a clientes registrados |
| RF-06 Estados | RF-04 | Opera sobre pedidos existentes |
| RF-07 Aviso | RF-06 | Lo dispara el paso a LISTO |
| RF-10 Puntos | RF-06, RF-08 | Lo dispara el paso a ENTREGADO de un pedido con cliente |
| RF-11 Reporte | RF-01, RF-06 | Requiere rol de gerente y pedidos entregados |
| RNF-02 a RNF-04 | RF-01 | Controles sobre el inicio de sesión |

### 4.3 Factibilidad de los requisitos
Todos los requisitos *Must* y *Should* se pueden construir con el JDK estándar (ver *Plan del proyecto* §2.1).
Se descartaron por factibilidad o alcance: cobro con tarjeta (requiere certificación bancaria), facturación CFDI
(requiere un proveedor autorizado) y correo real (requiere credenciales SMTP; se simula).

## 5. Requisitos resultantes

Ver el SRS. Resumen de origen por requisito:

{{tabla:trazabilidad}}

## Anexo A · Registro de entrevistas reales (✍ por aplicar)

Guía completa y mensaje para enviar: `Entrevistas/Guia_de_Entrevista.md`. Se entrevista a 2 o 3 compañeros
como **clientes frecuentes de cafetería** y, si es posible, se les pide usar el sistema 5 minutos (prueba CP-21).
Se anota la respuesta **tal como la dieron**, con su permiso para citar su nombre. Si alguien no responde,
su columna queda vacía.

| # | Pregunta | Entrevistado 1 ✍ | Entrevistado 2 ✍ | Entrevistado 3 ✍ |
|---|---|---|---|---|
| 1 | ¿Qué tan seguido compras en una cafetería y qué es lo que más te molesta al pedir? | | | |
| 2 | ¿Alguna vez te cobraron mal o te dieron mal un pedido? ¿Qué pasó? | | | |
| 3 | ¿Pides extras en tu bebida (shot, otra leche, jarabe)? ¿Cuántos como máximo? | | | |
| 4 | ¿Usarías un programa de puntos con niveles? ¿Qué descuento te motivaría a volver? | | | |
| 5 | ¿Qué datos estarías dispuesto a dar para registrarte (nombre, correo, teléfono)? | | | |
| 6 | ¿Cuánto tiempo te parece aceptable esperar en caja para que registren tu pedido? | | | |
| 7 | (Si usó el sistema) ¿Qué fue confuso o qué cambiarías? Tiempo medido para registrar un pedido: ___ | | | |

| Entrevistado | Nombre (con permiso) | Fecha | Medio (WhatsApp, presencial, llamada) | Evidencia |
|---|---|---|---|---|
| 1 | ✍ | ✍ | ✍ | `Entrevistas/Evidencias/entrevista-1.png` |
| 2 | ✍ | ✍ | ✍ | `Entrevistas/Evidencias/entrevista-2.png` |
| 3 | ✍ | ✍ | ✍ | `Entrevistas/Evidencias/entrevista-3.png` |

**Análisis de las respuestas (✍ después de entrevistar):** qué requisitos confirman, cuáles cambian
(por ejemplo, el máximo de extras o los porcentajes de descuento) y qué nuevas necesidades aparecen.
