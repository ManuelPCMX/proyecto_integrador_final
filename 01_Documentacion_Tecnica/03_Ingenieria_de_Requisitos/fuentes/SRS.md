{{portada:Especificación de requisitos de software (SRS)|Basado en ISO/IEC/IEEE 29148:2018}}

# Especificación de requisitos de software

<div class="toc" markdown="1">
[TOC]
</div>

## 1. Introducción

### 1.1 Propósito
Este documento especifica los requisitos de **The Bear · Sistema de cafetería 1.0.0**. Lo usan el estudiante
(desarrollo y pruebas) y el docente (evaluación). Es la base de la trazabilidad del *Registro de Calidad*.

### 1.2 Alcance
Aplicación web local para registrar pedidos, gestionar su preparación, operar un programa de lealtad y
consultar las ventas del día. El detalle del alcance está en *Visión y alcance*.

### 1.3 Definiciones

| Término | Definición |
|---|---|
| Pedido | Conjunto de 1 a 20 líneas de productos con folio P-#### |
| Extra | Complemento de bebida con costo (SHOT_EXTRA $12, LECHE_AVENA $10, JARABE_VAINILLA $8, CREMA_BATIDA $9) |
| Nivel de lealtad | BRONCE (< 300 puntos, 0 %), PLATA (≥ 300, 5 %), ORO (≥ 1000, 10 %) |
| Centavos | Todos los montos se guardan como enteros en centavos para evitar errores de redondeo |
| IVA incluido | Los precios del menú ya incluyen 16 % de IVA; el reporte desglosa cuánto es IVA |
| CSRF | Falsificación de petición entre sitios; se evita con la cabecera `X-TheBear: 1` |

### 1.4 Referencias
Ver la sección de referencias del *Documento integrador*.

## 2. Descripción general

### 2.1 Perspectiva
Producto nuevo e independiente. Arquitectura cliente-servidor local: un JAR de Java sirve la interfaz web y la
API REST en `http://127.0.0.1:8080` y guarda los datos en archivos JSON (ver SDD).

### 2.2 Usuarios
- **Barista:** uso diario, sin conocimientos técnicos.
- **Gerente:** puede hacer todo lo del barista y además consultar reportes.
- El cliente no usa el sistema directamente: el barista lo registra y consulta.

### 2.3 Restricciones
- Java 17 o superior y sin dependencias de ejecución.
- Interfaz en español.
- Montos en pesos mexicanos.
- Zona horaria America/Mexico_City.
- Datos ficticios.

### 2.4 Supuestos y dependencias
- Un solo equipo de caja ejecuta el servidor.
- Los navegadores de la sucursal están en la misma máquina, o en una red de confianza (ver DC-03).

## 3. Requisitos funcionales

Formato: cada requisito tiene ID, origen, prioridad (MoSCoW), criterio de aceptación verificable y estado.

{{tabla:rf}}

## 4. Requisitos no funcionales (medibles)

{{tabla:rnf}}

## 5. Requisitos de interfaz

### 5.1 Interfaz de usuario
- Cuatro vistas tras iniciar sesión: **Caja**, **Pedidos** (tablero por estado), **Clientes** y **Reportes**. Reportes solo se muestra a la gerente.
- Los mensajes de error indican qué corregir.
- Todos los campos tienen etiqueta.

### 5.2 Interfaz de programación (API REST, JSON)

| Método | Ruta | Sesión | Descripción |
|---|---|---|---|
| GET | `/api/salud`, `/api/version` | No | Estado y versión (RF-13) |
| GET | `/api/menu` | No | Menú con extras (RF-02) |
| POST / GET / DELETE | `/api/sesion` | — / Sí / Sí | Iniciar, consultar y cerrar sesión (RF-01) |
| GET / POST | `/api/pedidos` | Sí | Pedidos de hoy / registrar (RF-04, RF-05) |
| POST | `/api/pedidos/{P-####}/avanzar` y `/cancelar` | Sí | Cambiar estado (RF-06) |
| GET | `/api/avisos` | Sí | Avisos de pedido listo (RF-07) |
| POST / GET | `/api/clientes`, `/api/clientes?buscar=` | Sí | Registrar y consultar cliente (RF-08, RF-09) |
| GET | `/api/reportes/ventas-hoy` | Gerente | Reporte del día (RF-11) |

Códigos de respuesta:
- 400: datos inválidos.
- 401: sin sesión.
- 403: sin permiso o sin la cabecera CSRF.
- 404: el recurso no existe.
- 409: regla de negocio.
- 413: cuerpo mayor a 16 KB.
- 429: cuenta bloqueada.
- 500: error interno, con un mensaje genérico.

## 6. Requisitos de datos
Ver *Modelos de datos* y el *Diccionario de datos* (carpeta 04_Diseno_de_Software/Modelos_de_Datos).

## 7. Verificación
Cada requisito se verifica con al menos una prueba (ver trazabilidad en el *Registro de Calidad*, hoja
*Trazabilidad*). Resultado de la ejecución local del 15/12/2026: ver *Registro de Calidad*, hoja *Resultados*.
