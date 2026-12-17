{{portada:Casos de uso|Ingeniería de requisitos}}

# Casos de uso

Diagrama general (detalles y relaciones «include»/«extend» en *Diagramas UML*):

![Diagrama de casos de uso](../../04_Diseno_de_Software/Diagramas_UML/01-casos-de-uso.png)

| ID | Caso de uso | Actor | Requisitos |
|---|---|---|---|
| CU-01 | Iniciar / cerrar sesión | Barista, Gerente | RF-01, RNF-03, RNF-04 |
| CU-02 | Consultar menú | Barista, Gerente | RF-02 |
| CU-03 | Registrar pedido | Barista, Gerente | RF-04, RF-05 |
| CU-04 | Personalizar bebida con extras | Barista | RF-03 |
| CU-05 | Avanzar estado del pedido | Barista, Gerente | RF-06 |
| CU-06 | Cancelar pedido | Barista, Gerente | RF-06 |
| CU-07 | Ver avisos de pedido listo | Barista | RF-07 |
| CU-08 | Registrar cliente de lealtad | Barista (con los datos del cliente) | RF-08, RNF-02, RNF-05 |
| CU-09 | Consultar perfil y puntos | Barista, Gerente | RF-09, RF-10 |
| CU-10 | Consultar reporte de ventas del día | Gerente | RF-11 |
| CU-11 | Acumular puntos al entregar | Sistema (disparado por CU-05) | RF-10 |

## CU-01 · Iniciar / cerrar sesión

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-01, RNF-03, RNF-04 |
| Precondición | El empleado tiene usuario con contraseña asignada (`--cambiar-contrasena`; la instalación no trae contraseñas) |
| Postcondición | Sesión abierta y cookie HttpOnly emitida, o sesión cerrada. |

**Flujo principal**

1. El empleado abre http://127.0.0.1:8080.
2. Escribe usuario y contraseña y pulsa «Iniciar sesión».
3. El sistema verifica la contraseña (PBKDF2), abre una sesión y muestra la Caja con su nombre y rol.
4. Al terminar pulsa «Salir»; el sistema cierra la sesión.

**Flujos alternos y excepciones**

- 2a. Datos incorrectos: el sistema muestra «Usuario o contraseña incorrectos» sin decir cuál falló.
- 2b. Quinto intento fallido: la cuenta se bloquea 5 minutos (429).
- *a. 30 minutos sin actividad: la sesión expira y se vuelve a pedir el acceso.

## CU-02 · Consultar menú

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-02 |
| Precondición | — |
| Postcondición | Ninguna (solo lectura). |

**Flujo principal**

1. El empleado abre la vista Caja.
2. El sistema muestra bebidas y alimentos con precio e indica los no disponibles.

**Flujos alternos y excepciones**

- 2a. Producto no disponible: aparece atenuado y no se puede agregar.

## CU-03 · Registrar pedido

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-04, RF-05 |
| Precondición | Sesión iniciada |
| Postcondición | Pedido guardado en RECIBIDO y visible en el tablero. |

**Flujo principal**

1. Si el cliente es de lealtad, el barista escribe su id o correo en «Cliente de lealtad (opcional)» y pulsa «Verificar»; si no, el pedido queda a nombre de «Mostrador».
2. Elige un producto; si es bebida, ejecuta CU-04.
3. Indica la cantidad y pulsa «Agregar al pedido»; se repite hasta completar el pedido.
4. Marca «Para llevar» si aplica y pulsa «Registrar pedido».
5. El sistema valida, calcula subtotal, descuento según nivel y total, guarda el pedido con folio P-#### en RECIBIDO y muestra el ticket.

**Flujos alternos y excepciones**

- 1a. Cliente no encontrado: «Verificar» muestra el error; el barista borra el campo para seguir sin descuento (si registrara con un cliente inexistente, la API responde 404).
- 5a. Pedido vacío, más de 20 líneas, cantidad fuera de 1-10 o producto no disponible: mensaje con el motivo; lo capturado se conserva.

## CU-04 · Personalizar bebida con extras

| Campo | Detalle |
|---|---|
| Actor | Barista |
| Requisitos | RF-03 |
| Precondición | CU-03 en curso |
| Postcondición | Línea con extras en el pedido. |

**Flujo principal**

1. Al elegir una bebida el sistema abre el diálogo con la lista de extras y sus precios.
2. El barista marca hasta 3 extras distintos; el precio se actualiza.
3. Pulsa «Agregar al pedido».

**Flujos alternos y excepciones**

- 2a. Cuarto extra o extra repetido: el sistema lo rechaza con mensaje.

## CU-05 · Avanzar estado del pedido

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-06 |
| Precondición | Pedido no final |
| Postcondición | Estado cambiado e historial actualizado. |

**Flujo principal**

1. El barista abre la vista Pedidos (tablero por columnas).
2. Pulsa el botón de la tarjeta («Iniciar preparación», «Marcar como listo» o «Entregar»).
3. El sistema cambia el estado, registra la hora y mueve la tarjeta.
4. Si pasa a LISTO incluye CU-07; si pasa a ENTREGADO incluye CU-11.

**Flujos alternos y excepciones**

- 2a. El pedido ya es final: 409 con mensaje.

## CU-06 · Cancelar pedido

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-06 |
| Precondición | Pedido en RECIBIDO o EN_PREPARACION |
| Postcondición | Pedido cancelado; no suma puntos ni cuenta en el reporte. |

**Flujo principal**

1. El barista pulsa «Cancelar» en la tarjeta.
2. El sistema pide confirmación («¿Cancelar el pedido P-####?») y cambia el estado a CANCELADO.

**Flujos alternos y excepciones**

- 1a. Pedido LISTO o ENTREGADO: el botón no aparece; por API se responde 409.

## CU-07 · Ver avisos de pedido listo

| Campo | Detalle |
|---|---|
| Actor | Barista |
| Requisitos | RF-07 |
| Precondición | — |
| Postcondición | Aviso visible en Pedidos. |

**Flujo principal**

1. Un pedido pasa a LISTO.
2. El sistema agrega «HH:mm · Pedido P-#### listo para <nombre>» a la lista de avisos (últimos 20) y registra el correo simulado.

**Flujos alternos y excepciones**

- 2a. Falla el registro del correo: el aviso de barra se muestra igual (el publicador tolera oyentes que fallan).

## CU-08 · Registrar cliente de lealtad

| Campo | Detalle |
|---|---|
| Actor | Barista (con los datos del cliente) |
| Requisitos | RF-08, RNF-02, RNF-05 |
| Precondición | Sesión iniciada |
| Postcondición | Cliente BRONCE con 0 puntos. |

**Flujo principal**

1. El barista abre Clientes y captura nombre, correo, teléfono (opcional) y una contraseña que elige el cliente.
2. El sistema valida, guarda el hash de la contraseña y asigna id C-####.
3. Muestra el perfil sin datos sensibles.

**Flujos alternos y excepciones**

- 2a. Correo ya registrado: 409.
- 2b. Teléfono escrito pero inválido, o contraseña inválida: 400 indicando el campo. Si el teléfono se deja vacío, se acepta.

## CU-09 · Consultar perfil y puntos

| Campo | Detalle |
|---|---|
| Actor | Barista, Gerente |
| Requisitos | RF-09, RF-10 |
| Precondición | Sesión iniciada |
| Postcondición | Ninguna. |

**Flujo principal**

1. El barista escribe id o correo y pulsa «Buscar».
2. El sistema muestra nombre, nivel, puntos, descuento, puntos para el siguiente nivel y correo enmascarado.

**Flujos alternos y excepciones**

- 1a. No existe: 404 «No existe el cliente C-####» o «No hay un cliente con ese correo».

## CU-10 · Consultar reporte de ventas del día

| Campo | Detalle |
|---|---|
| Actor | Gerente |
| Requisitos | RF-11 |
| Precondición | Sesión de gerente |
| Postcondición | Ninguna; queda registro en la auditoría. |

**Flujo principal**

1. La gerente abre Reportes.
2. El sistema muestra pedidos entregados hoy, total vendido, IVA incluido y productos más vendidos.

**Flujos alternos y excepciones**

- 1a. Una barista intenta consultar: la pestaña no aparece y la API responde 403 (Proxy).

## CU-11 · Acumular puntos al entregar

| Campo | Detalle |
|---|---|
| Actor | Sistema (disparado por CU-05) |
| Requisitos | RF-10 |
| Precondición | Pedido con cliente pasa a ENTREGADO |
| Postcondición | Puntos y nivel actualizados. |

**Flujo principal**

1. El observador AcumuladorPuntos calcula 1 punto por cada $10 completos del total.
2. Suma los puntos al cliente, recalcula su nivel y guarda.

**Flujos alternos y excepciones**

- 1a. Pedido sin cliente: no hace nada.
