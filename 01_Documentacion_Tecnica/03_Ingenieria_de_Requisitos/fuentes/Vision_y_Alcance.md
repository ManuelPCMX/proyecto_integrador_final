{{portada:Visión y alcance|Ingeniería de requisitos}}

# Visión y alcance

## 1. Contexto y problema

The Bear es una cafetería de barrio ficticia, usada en la materia como caso de estudio. En los casos de uso
trabajados durante el curso (CU-04 a CU-17) se describieron problemas de una operación manual:

- Los pedidos se anotan en papel y se pierden o se preparan en desorden en hora pico.
- Los extras de las bebidas (shot, leche de avena, jarabes) se cobran mal o se olvidan.
- El programa de lealtad se lleva en tarjetas de sellos: no hay niveles ni descuentos automáticos.
- La gerente no sabe cuánto se vendió en el día ni qué productos se venden más, hasta hacer cuentas al cierre.

![The Bear](../../../imagenes/banner.jpg)

## 2. Visión del producto

> **Para** el personal de una cafetería pequeña (baristas y gerente), **que** necesita registrar pedidos rápido y
> sin errores, **The Bear · Sistema de cafetería** es una aplicación web local que **integra caja, tablero de
> preparación, programa de lealtad y reporte del día**. **A diferencia de** un punto de venta comercial, funciona
> en el equipo de caja sin internet, sin licencias y sin base de datos que administrar.

## 3. Interesados y usuarios

| Interesado | Rol | Interés principal |
|---|---|---|
| Barista (persona simulada: Ana Torres) | Usuario principal | Registrar y despachar pedidos rápido, sin errores de cobro |
| Gerente (persona simulada: Marta Ríos) | Usuario y patrocinador | Ventas del día, control de acceso, datos seguros |
| Cliente frecuente (persona simulada: Laura Gómez) | Beneficiario | Descuento automático y saber sus puntos |
| Estudiante | Desarrollador | Cumplir el proyecto integrador con calidad verificable |
| Docente | Evaluador | Evidencia de ingeniería de software de extremo a extremo |

> Las personas son **simuladas** (ver *Elicitación y análisis*, §2). No se realizaron entrevistas reales.

## 4. Objetivos y métricas de éxito

| Objetivo | Métrica | Meta |
|---|---|---|
| O1. Registrar pedidos sin errores de cobro | Pruebas de cálculo de totales, extras y descuentos | 100 % en verde |
| O2. Atender rápido en hora pico | p95 de consulta del menú (RNF-01) | < 200 ms |
| O3. Lealtad automática | Puntos y nivel calculados sin intervención | RF-05 y RF-10 verificados |
| O4. Información para decidir | Reporte del día con más vendidos | RF-11 verificado |
| O5. Datos seguros | Requisitos de seguridad RNF-02 a RNF-07 | 100 % verificados |

## 5. Alcance

### Dentro del alcance (versión 1.0.0)

RF-01 a RF-13 del SRS: sesión y roles, menú, extras, pedidos, descuentos, estados, avisos, clientes, puntos,
reporte del día, persistencia y salud/versión. Una sucursal, un equipo de caja, interfaz en español.

### Fuera del alcance

- Cobro con tarjeta o terminal bancaria, facturación electrónica (CFDI) e inventario.
- Envío real de correos o SMS (se simula en un archivo de texto).
- Varias sucursales, aplicación móvil para clientes y acceso por internet.
- Administración del menú desde la interfaz (se edita `menu.json`).

## 6. Supuestos y restricciones

- El equipo de caja tiene Java 17 o superior y un navegador moderno.
- Restricción académica: proyecto individual, entrega el 19/12/2026, sin presupuesto ni servicios de pago.
- Restricción técnica: sin dependencias de ejecución (solo el JDK), para poder instalarse sin internet.
- Todos los datos son ficticios.

## 7. Riesgos principales

{{tabla:riesgos}}
