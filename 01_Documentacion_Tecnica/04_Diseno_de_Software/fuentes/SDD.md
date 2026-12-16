{{portada:Documento de diseño de software (SDD)|Basado en IEEE 1016-2009}}

# Documento de diseño de software

<div class="toc" markdown="1">
[TOC]
</div>

## 1. Introducción
Describe cómo está construido The Bear 1.0.0 para cumplir el SRS. Los diagramas completos, con su fuente
editable, están en `Diagramas_UML/`, `Arquitectura/`, `Modelos_de_Datos/` y `Prototipos/`; su catálogo
(título, descripción, propósito y requisitos) está en *Catalogo_de_Diagramas.pdf*.

## 2. Decisiones de diseño (registro de decisiones)

| ID | Decisión | Alternativas consideradas | Justificación | Requisitos |
|---|---|---|---|---|
| DD-01 | Monolito modular en capas en un solo JAR | Microservicios; cliente de escritorio Swing | Una sucursal y un equipo: lo más simple de instalar y operar; las capas permiten crecer | RNF-09 |
| DD-02 | Servidor HTTP del JDK (`com.sun.net.httpserver`) + SPA sin bibliotecas | Spring Boot; Javalin | Cero dependencias de ejecución, arranque en milisegundos | RNF-06, RNF-09 |
| DD-03 | Archivos JSON con escritura atómica | SQLite; H2 | Sin controladores externos; el modelo lógico deja lista la migración a BD | RF-12, RNF-11 |
| DD-04 | Montos en centavos (`long`) | `double`; `BigDecimal` | Sin errores de redondeo y más simple que BigDecimal | RF-04, RF-05 |
| DD-05 | PBKDF2-HMAC-SHA256 del JDK | bcrypt/Argon2 con biblioteca | Recomendado por OWASP y disponible sin dependencias | RNF-02 |
| DD-06 | Sesión con token aleatorio en cookie HttpOnly + cabecera anti-CSRF | JWT en localStorage | El token no es accesible desde JavaScript (mitiga XSS) | RNF-04, RNF-07 |
| DD-07 | La API solo devuelve DTO (records) | Serializar entidades | Imposible filtrar hash o teléfono por accidente | RNF-05 |
| DD-08 | Estados del pedido con patrón State | `switch` sobre enum | Reglas de cada estado en un solo lugar (ver Patrones y calidad interna) | RF-06 |

## 3. Vista de arquitectura

![Arquitectura en capas](../Arquitectura/arquitectura-capas.png)

Reglas:
- Las dependencias van hacia abajo (web → aplicación → dominio).
- La persistencia implementa el almacenamiento que usa la aplicación.
- **El dominio no importa web, aplicación ni persistencia**: lo comprueba `calidad.sh` en cada ejecución del pipeline.

## 4. Vista lógica (clases y patrones)

![Diagrama de clases](../Diagramas_UML/02-clases.png)

| Patrón | Clases | Problema que resuelve | Requisito |
|---|---|---|---|
| Facade | `CafeteriaFachada` | La web no conoce repositorios ni reglas: un método por caso de uso | Todos |
| Builder | `ConstructorPedido` | Armar un pedido paso a paso validando cada línea | RF-04 |
| Decorator | `ExtraDecorador`, `ArticuloVendible` | Sumar extras a una bebida sin una clase por combinación | RF-03 |
| State | `FaseDelPedido` y sus 5 fases | Transiciones y acciones por estado | RF-06 |
| Observer | `PublicadorPedidos`, `OyentePedido` | Avisos, correo y puntos reaccionan al cambio de estado sin acoplarse | RF-07, RF-10 |
| Proxy | `ReportesProtegidos` | Control de acceso y auditoría antes del reporte real | RF-11 |
| DTO | `aplicacion.dto.*`, `Mapeadores` | Contrato estable de la API, sin datos sensibles | RNF-05 |
| Repository | `Repositorio*` | Aísla el formato de almacenamiento | RF-12 |
| Raíz de composición | `SistemaCafeteria` | Crea y conecta todos los objetos en un solo lugar (inyección por constructor) | — |

## 5. Vista de procesos (comportamiento)

- Registrar pedido: diagrama de secuencia.
- Entregar y sumar puntos: diagrama de comunicación.
- Flujo de caja: diagrama de actividades.
- Ciclo de vida del pedido: diagrama de estados.

![Secuencia de registrar pedido](../Diagramas_UML/04-secuencia.png)

![Estados del pedido](../Diagramas_UML/06-estados.png)

Concurrencia:
- El servidor atiende con 8 hilos.
- Los métodos de la fachada que modifican datos son `synchronized`, y los repositorios también, para que dos cajas no obtengan el mismo folio.

## 6. Vista de componentes y despliegue

![Componentes](../Diagramas_UML/07-componentes.png)

![Despliegue](../Diagramas_UML/08-despliegue.png)

## 7. Vista de datos
Modelo conceptual, lógico y físico en `Modelos_de_Datos/` y *Diccionario_de_Datos.pdf*.

## 8. Diseño de la interfaz
Prototipos de alta fidelidad: capturas de la interfaz implementada en `Prototipos/` (también usadas en el
Manual de Usuario). Principios:
- Una tarea por vista.
- Botones con verbo.
- Errores junto al formulario que los originó.
- Contraste alto.
- Etiquetas en todos los campos.

Fotos de productos:
- Cada producto del menú muestra una foto `fotos/<id>.jpg` de 600×400, con licencia libre (créditos en `/creditos-fotos.html`).
- El servidor solo entrega rutas que cumplen `^/fotos/[AB]-\d{2}\.jpg$`, así que no hay forma de leer otros archivos.
- Si falta una foto, la tarjeta se muestra sin ella.

![Caja con fotos](../Prototipos/03-caja-menu.png)

## 9. Diseño de seguridad

| Amenaza (STRIDE) | Control | Requisito |
|---|---|---|
| Suplantación | Instalación sin contraseñas (se asignan con `--cambiar-contrasena`), PBKDF2, bloqueo tras 5 intentos, mensaje genérico, hash ficticio contra enumeración de usuarios | RF-01, RNF-02, RNF-03 |
| Manipulación | CSRF por cabecera, validación de entradas en dominio, límite de 16 KB | RNF-07 |
| Repudio | Registro de auditoría `thebear.auditoria` (sesiones y reportes) | RF-11 |
| Divulgación | DTO sin datos sensibles, `toString` seguro, CSP, nosniff, lista blanca de archivos | RNF-05, RNF-07 |
| Denegación de servicio | Límite de cuerpo, profundidad JSON ≤ 32, bloqueo de cuenta | RNF-03 |
| Elevación de privilegios | Proxy de reportes por rol; validación de rol en el servidor, no solo en la interfaz | RF-11 |

## 10. Diseño de pruebas
- Pirámide: muchas pruebas unitarias de dominio, pruebas de integración de la API real sobre un puerto libre, pruebas de seguridad y una de rendimiento.
- Reloj inyectable (`Clock`) para probar expiraciones sin esperar.
- Detalle en el *Registro de Calidad*.
