{{portada:Catálogo de diagramas|Diseño de software}}

# Catálogo de diagramas

Cada diagrama se entrega en **SVG** (vectorial) y **PNG**, con su **fuente editable** en la subcarpeta `fuentes/`
(`.dot` de Graphviz o `.mmd` de Mermaid). Se regeneran con `./herramientas/generar-diagramas.sh`.

## Resumen

| # | Diagrama | Archivo | Requisitos |
|---|---|---|---|
| 1 | Casos de uso | `Diagramas_UML/01-casos-de-uso.svg` | RF-01 a RF-11 |
| 2 | Clases | `Diagramas_UML/02-clases.svg` | RF-03 a RF-11 |
| 3 | Actividades | `Diagramas_UML/03-actividades.svg` | RF-03, RF-04, RF-05 |
| 4 | Secuencia | `Diagramas_UML/04-secuencia.svg` | RF-01, RF-04, RF-05, RF-12 |
| 5 | Comunicación | `Diagramas_UML/05-comunicacion.svg` | RF-06, RF-07, RF-10 |
| 6 | Estados (máquina de estados) | `Diagramas_UML/06-estados.svg` | RF-06, RF-07, RF-10 |
| 7 | Componentes | `Diagramas_UML/07-componentes.svg` | RF-12, RNF-08 |
| 8 | Despliegue | `Diagramas_UML/08-despliegue.svg` | RNF-09, RF-13 |
| 9 | Paquetes | `Diagramas_UML/09-paquetes.svg` | RNF-08 |
| 10 | Arquitectura | `Arquitectura/arquitectura-capas.svg` | RNF-06, RNF-08, RNF-09 |
| 11 | Entidad-relación (conceptual) | `Modelos_de_Datos/modelo-entidad-relacion.svg` | RF-04, RF-08, RF-12 |
| 12 | Modelo lógico relacional (3FN) | `Modelos_de_Datos/modelo-logico.svg` | RF-12, DC-02 |
| 13 | Modelo físico (JSON) | `Modelos_de_Datos/modelo-fisico.svg` | RF-12, RNF-11 |
| 14 | Prototipos | `Prototipos/01…12-*.png` | RF-01 a RF-11, RNF-10 |
| 15 | Flujo CI/CD | `02_Gestion_CI_CD/diagrama-ci-cd.svg` | RNF-08 |

**Exclusiones:** no se excluye ninguno de los 9 diagramas UML solicitados. No se elaboraron diagramas de tiempo
ni de vista general de interacción porque el sistema no tiene restricciones de tiempo real y la secuencia,
la comunicación y las actividades ya cubren las interacciones relevantes.

<div class="salto"></div>

## 1. Casos de uso

**Descripción.** Actores (barista, gerente, cliente) y los 11 casos de uso con relaciones «include» y «extend».

**Propósito.** Delimitar el alcance funcional y quién hace qué.

**Relación con requisitos.** RF-01 a RF-11

**Archivos.** `Diagramas_UML/01-casos-de-uso.svg`, `Diagramas_UML/01-casos-de-uso.png`; fuente en `Diagramas_UML/fuentes/`.

![Casos de uso](../Diagramas_UML/01-casos-de-uso.png)

<div class="salto"></div>

## 2. Clases

**Descripción.** Núcleo del dominio y la fachada, con los patrones Facade, Builder, Decorator, State, Observer y Proxy.

**Propósito.** Mostrar responsabilidades, relaciones y dónde vive cada regla.

**Relación con requisitos.** RF-03 a RF-11

**Archivos.** `Diagramas_UML/02-clases.svg`, `Diagramas_UML/02-clases.png`; fuente en `Diagramas_UML/fuentes/`.

![Clases](../Diagramas_UML/02-clases.png)

<div class="salto"></div>

## 3. Actividades

**Descripción.** Flujo de caja para registrar un pedido, con decisiones de cliente, extras y validación.

**Propósito.** Entender el proceso del barista y sus caminos de error.

**Relación con requisitos.** RF-03, RF-04, RF-05

**Archivos.** `Diagramas_UML/03-actividades.svg`, `Diagramas_UML/03-actividades.png`; fuente en `Diagramas_UML/fuentes/`.

![Actividades](../Diagramas_UML/03-actividades.png)

<div class="salto"></div>

## 4. Secuencia

**Descripción.** Mensajes entre interfaz, API, sesiones, fachada, constructor y repositorios al registrar un pedido.

**Propósito.** Detallar el orden de las llamadas y dónde se valida y persiste.

**Relación con requisitos.** RF-01, RF-04, RF-05, RF-12

**Archivos.** `Diagramas_UML/04-secuencia.svg`, `Diagramas_UML/04-secuencia.png`; fuente en `Diagramas_UML/fuentes/`.

![Secuencia](../Diagramas_UML/04-secuencia.png)

<div class="salto"></div>

## 5. Comunicación

**Descripción.** Objetos que colaboran al entregar un pedido: State, Observer y acumulación de puntos.

**Propósito.** Ver los enlaces entre objetos y la numeración de mensajes.

**Relación con requisitos.** RF-06, RF-07, RF-10

**Archivos.** `Diagramas_UML/05-comunicacion.svg`, `Diagramas_UML/05-comunicacion.png`; fuente en `Diagramas_UML/fuentes/`.

![Comunicación](../Diagramas_UML/05-comunicacion.png)

<div class="salto"></div>

## 6. Estados (máquina de estados)

**Descripción.** Ciclo de vida del pedido con transiciones válidas y acciones de entrada.

**Propósito.** Especificar sin ambigüedad cuándo se avanza y se cancela.

**Relación con requisitos.** RF-06, RF-07, RF-10

**Archivos.** `Diagramas_UML/06-estados.svg`, `Diagramas_UML/06-estados.png`; fuente en `Diagramas_UML/fuentes/`.

![Estados (máquina de estados)](../Diagramas_UML/06-estados.png)

<div class="salto"></div>

## 7. Componentes

**Descripción.** Módulos del JAR, sus interfaces y la carpeta de datos.

**Propósito.** Mostrar la estructura física del software y sus dependencias.

**Relación con requisitos.** RF-12, RNF-08

**Archivos.** `Diagramas_UML/07-componentes.svg`, `Diagramas_UML/07-componentes.png`; fuente en `Diagramas_UML/fuentes/`.

![Componentes](../Diagramas_UML/07-componentes.png)

<div class="salto"></div>

## 8. Despliegue

**Descripción.** Equipo de caja, JRE, artefactos, almacenes, tableta opcional y GitHub Actions/Releases.

**Propósito.** Planear la instalación y el flujo de liberación.

**Relación con requisitos.** RNF-09, RF-13

**Archivos.** `Diagramas_UML/08-despliegue.svg`, `Diagramas_UML/08-despliegue.png`; fuente en `Diagramas_UML/fuentes/`.

![Despliegue](../Diagramas_UML/08-despliegue.png)

<div class="salto"></div>

## 9. Paquetes

**Descripción.** Paquetes Java y sus dependencias reales («import»), extraídas del código.

**Propósito.** Comprobar la regla de capas: el dominio no depende de capas superiores.

**Relación con requisitos.** RNF-08

**Archivos.** `Diagramas_UML/09-paquetes.svg`, `Diagramas_UML/09-paquetes.png`; fuente en `Diagramas_UML/fuentes/`.

![Paquetes](../Diagramas_UML/09-paquetes.png)

<div class="salto"></div>

## 10. Arquitectura

**Descripción.** Capas cliente, presentación, aplicación, dominio e infraestructura con patrones por capa.

**Propósito.** Explicar el estilo arquitectónico y sus reglas.

**Relación con requisitos.** RNF-06, RNF-08, RNF-09

**Archivos.** `Arquitectura/arquitectura-capas.svg`, `Arquitectura/arquitectura-capas.png`; fuente en `Arquitectura/fuentes/`.

![Arquitectura](../Arquitectura/arquitectura-capas.png)

<div class="salto"></div>

## 11. Entidad-relación (conceptual)

**Descripción.** Entidades del negocio y cardinalidades.

**Propósito.** Acordar qué información maneja el sistema.

**Relación con requisitos.** RF-04, RF-08, RF-12

**Archivos.** `Modelos_de_Datos/modelo-entidad-relacion.svg`, `Modelos_de_Datos/modelo-entidad-relacion.png`; fuente en `Modelos_de_Datos/fuentes/`.

![Entidad-relación (conceptual)](../Modelos_de_Datos/modelo-entidad-relacion.png)

<div class="salto"></div>

## 12. Modelo lógico relacional (3FN)

**Descripción.** Tablas, llaves y tipos para una futura base de datos.

**Propósito.** Dejar lista la evolución a BD (mantenimiento evolutivo).

**Relación con requisitos.** RF-12, DC-02

**Archivos.** `Modelos_de_Datos/modelo-logico.svg`, `Modelos_de_Datos/modelo-logico.png`; fuente en `Modelos_de_Datos/fuentes/`.

![Modelo lógico relacional (3FN)](../Modelos_de_Datos/modelo-logico.png)

<div class="salto"></div>

## 13. Modelo físico (JSON)

**Descripción.** Archivos reales de la versión 1.0.0, sus campos y reglas de escritura.

**Propósito.** Documentar cómo se guardan los datos hoy.

**Relación con requisitos.** RF-12, RNF-11

**Archivos.** `Modelos_de_Datos/modelo-fisico.svg`, `Modelos_de_Datos/modelo-fisico.png`; fuente en `Modelos_de_Datos/fuentes/`.

![Modelo físico (JSON)](../Modelos_de_Datos/modelo-fisico.png)

<div class="salto"></div>

## 14. Prototipos

Prototipo de alta fidelidad: capturas reales de la interfaz implementada, tomadas el 15/12/2026 con navegador automatizado (`herramientas/capturar-pantallas.py`).

| Captura | Vista / caso de uso |
|---|---|
| `01-inicio-sesion.png` | Inicio de sesión · CU-01 |
| `02-error-credenciales.png` | Error de credenciales · CU-01 |
| `03-caja-menu.png` | Caja y menú · CU-02 |
| `04-personalizar-bebida.png` | Extras · CU-04 |
| `05-pedido-armado.png` | Pedido con cliente ORO · CU-03 |
| `06-pedido-registrado.png` | Ticket · CU-03 |
| `07-tablero-pedidos.png` | Tablero · CU-05/07 |
| `08-pedido-entregado.png` | Entregado · CU-05/11 |
| `09-cliente-registrado.png` | Registro de cliente · CU-08 |
| `10-perfil-cliente.png` | Perfil · CU-09 |
| `11-validacion-cliente.png` | Validación · CU-08 |
| `12-reporte-ventas.png` | Reporte · CU-10 |

![Caja](../Prototipos/03-caja-menu.png)

![Tablero](../Prototipos/07-tablero-pedidos.png)

<div class="salto"></div>

## 15. Flujo CI/CD

Ver *02_Gestion_CI_CD/Diagrama_CI_CD.pdf*.
