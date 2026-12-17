{{portada:Diccionario de datos y modelos de datos|Diseño de software}}

# Diccionario de datos

Almacenamiento de la versión 1.0.0: archivos JSON UTF-8 en la carpeta `carpeta.datos` (por omisión `datos/`).
Las columnas «Columna lógica» indican el nombre en el modelo relacional de referencia para migrar a una base de datos.

## 1. Modelos

![Entidad-relación](../modelo-entidad-relacion.png)

![Modelo lógico](../modelo-logico.png)

![Modelo físico](../modelo-fisico.png)

## 2. menu.json — Producto

| Campo JSON | Columna lógica | Tipo | Obligatorio | Dominio / regla | Ejemplo |
|---|---|---|---|---|---|
| id | producto.id (PK) | texto | Sí | `B-##` bebida, `A-##` alimento; único | B-03 |
| nombre | producto.nombre | texto (≤ 60) | Sí | No vacío | Latte de la casa |
| categoria | producto.categoria | enumeración | Sí | BEBIDA, ALIMENTO | BEBIDA |
| precioCentavos | producto.precio_centavos | entero | Sí | > 0; incluye IVA 16 % | 6800 |
| disponible | producto.disponible | booleano | Sí | false impide venderlo | true |

## 3. Extras (en código: `TipoExtra`)

| Código | Columna lógica | Precio (centavos) | Regla |
|---|---|---|---|
| SHOT_EXTRA | extra.codigo (PK) | 1200 | Solo bebidas; máx. 3 por bebida; sin repetir |
| LECHE_AVENA | | 1000 | |
| JARABE_VAINILLA | | 800 | |
| CREMA_BATIDA | | 900 | |

## 4. empleados.json — Empleado

| Campo JSON | Columna lógica | Tipo | Obligatorio | Dominio / regla | Ejemplo |
|---|---|---|---|---|---|
| usuario | empleado.usuario (PK) | texto | Sí | Único | ana.barista |
| nombre | empleado.nombre | texto | Sí | | Ana Torres |
| rol | empleado.rol | enumeración | Sí | BARISTA, GERENTE | BARISTA |
| hashContrasena | empleado.hash_contrasena | texto | Sí | `pbkdf2$iteraciones$sal(Base64)$hash(Base64)`; **nunca** sale del servidor | pbkdf2$310000$… |

## 5. clientes.json — Cliente de lealtad

| Campo JSON | Columna lógica | Tipo | Obligatorio | Dominio / regla | Ejemplo |
|---|---|---|---|---|---|
| id | cliente.id (PK) | texto | Sí | `C-####` consecutivo | C-0001 |
| nombre | cliente.nombre | texto | Sí | 2 a 60 letras (espacios normalizados) | Laura Gómez |
| correo | cliente.correo (UK) | texto | Sí | Formato de correo; único (sin distinguir mayúsculas) | laura.gomez@correo.mx |
| telefono | cliente.telefono | texto | No | Vacío o 10 a 13 dígitos (opcional desde SC-07); dato personal, no se devuelve en la API | 5512345678 |
| hashContrasena | cliente.hash_contrasena | texto | Sí | PBKDF2 como en empleados | pbkdf2$… |
| puntos | cliente.puntos | entero | Sí | ≥ 0; nivel derivado: < 300 BRONCE, ≥ 300 PLATA, ≥ 1000 ORO | 1240 |

## 6. pedidos.json — Pedido

| Campo JSON | Columna lógica | Tipo | Obligatorio | Dominio / regla | Ejemplo |
|---|---|---|---|---|---|
| id | pedido.id (PK) | texto | Sí | `P-####` consecutivo | P-0001 |
| clienteId | pedido.cliente_id (FK) | texto o null | No | Id de cliente existente al registrar | C-0001 |
| nombreCliente | pedido.nombre_cliente | texto | Sí | Nombre del cliente o «Mostrador» si no hay cliente | Laura Gómez |
| paraLlevar | pedido.para_llevar | booleano | Sí | | true |
| lineas[] | linea_pedido | arreglo | Sí | 1 a 20 líneas | |
| lineas[].productoId | linea_pedido.producto_id (FK) | texto | Sí | Producto disponible al registrar | B-03 |
| lineas[].descripcion | linea_pedido.descripcion | texto | Sí | Copia histórica con extras | Latte de la casa + Shot extra |
| lineas[].extras | linea_extra.extra_codigo | arreglo de texto | Sí | 0 a 3 códigos | ["SHOT_EXTRA"] |
| lineas[].cantidad | linea_pedido.cantidad | entero | Sí | 1 a 10 | 2 |
| lineas[].precioUnitarioCentavos | linea_pedido.precio_unitario_centavos | entero | Sí | Precio con extras al momento de la venta | 8000 |
| subtotalCentavos | pedido.subtotal_centavos | entero | Sí | Σ cantidad × precio unitario | 20500 |
| descuentoPorcentaje | pedido.descuento_porcentaje | entero | Sí | 0, 5 o 10 según nivel | 10 |
| descuentoCentavos | pedido.descuento_centavos | entero | Sí | Redondeado al centavo | 2050 |
| totalCentavos | pedido.total_centavos | entero | Sí | subtotal − descuento | 18450 |
| creado | pedido.creado | texto ISO-8601 UTC | Sí | | 2026-12-15T16:00:00Z |
| historial[] | cambio_estado | arreglo | Sí | ≥ 1; el último es el estado actual | |
| historial[].estado | cambio_estado.estado | enumeración | Sí | RECIBIDO, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO | LISTO |
| historial[].momento | cambio_estado.momento | texto ISO-8601 UTC | Sí | | |
| puntosOtorgados | pedido.puntos_otorgados | entero | Sí | Se fija al ENTREGAR | 18 |

## 7. Otros archivos

| Archivo | Contenido | Política |
|---|---|---|
| correos-enviados.log | Una línea por aviso simulado de «pedido listo» | Solo texto; se puede borrar |
| respaldos/datos-FECHA.tar.gz | Copia de la carpeta de datos | Ver Plan de Despliegue (respaldo) |

## 8. Reglas generales
- Codificación UTF-8.
- Montos en centavos enteros.
- Fechas en UTC; se muestran en America/Mexico_City.
- Escritura atómica: se escribe `archivo.tmp` y se reemplaza con `ATOMIC_MOVE`.
- Si un archivo no existe, se crea desde la semilla incluida en el JAR.
- Los datos de ejemplo son ficticios.
