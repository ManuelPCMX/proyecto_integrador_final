{{portada:Documento integrador|Proyecto integrador de Ingeniería de Software}}

# Documento integrador

<div class="toc" markdown="1">
[TOC]
</div>

## 1. Resumen
The Bear es una aplicación web local en Java para una cafetería ficticia. Integra:
- registro de pedidos con extras;
- tablero de preparación;
- programa de lealtad con niveles y puntos;
- reporte de ventas del día para la gerente.

El producto reúne en un solo sistema los patrones trabajados durante la materia: Builder, Decorator, Facade, Proxy y DTO. Agrega State, Observer y Repository.

El proyecto cubre el ciclo completo:
- requisitos con criterios de aceptación medibles;
- diseño en UML;
- construcción sin dependencias de ejecución;
- 53 pruebas automatizadas;
- pipeline de CI/CD en GitHub Actions con liberación, despliegue al entorno de pruebas y reversión;
- documentos de liberación y mantenimiento.

![Infografía del proyecto](../../imagenes/infografia.png)

## 1.1 Mapa de documentos de apoyo

Cada tema tiene su documento independiente en el repositorio; las rutas son relativas a `01_Documentacion_Tecnica/`.

| Tema | Documento |
|---|---|
| Visión, planeación, viabilidad, cronograma y tecnologías | [02_Vision_y_Planeacion/Plan_del_Proyecto.pdf](../02_Vision_y_Planeacion/Plan_del_Proyecto.pdf) |
| Visión y alcance | [03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf](../03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf) |
| Elicitación, análisis y entrevistas | [Elicitacion_y_Analisis.pdf](../03_Ingenieria_de_Requisitos/Elicitacion_y_Analisis.pdf) · [Guía de entrevista](../03_Ingenieria_de_Requisitos/Entrevistas/Guia_de_Entrevista.md) |
| SRS | [03_Ingenieria_de_Requisitos/SRS.pdf](../03_Ingenieria_de_Requisitos/SRS.pdf) |
| Casos de uso | [03_Ingenieria_de_Requisitos/Casos_de_Uso.pdf](../03_Ingenieria_de_Requisitos/Casos_de_Uso.pdf) |
| Backlog priorizado (historias de usuario) | [03_Ingenieria_de_Requisitos/Backlog.xlsx](../03_Ingenieria_de_Requisitos/Backlog.xlsx) |
| Validación de requisitos | [03_Ingenieria_de_Requisitos/Validacion_de_Requisitos.pdf](../03_Ingenieria_de_Requisitos/Validacion_de_Requisitos.pdf) |
| Matriz de trazabilidad | Hoja *Trazabilidad* de [Registro_de_Calidad.xlsx](../../05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) |
| SDD | [04_Diseno_de_Software/SDD.pdf](../04_Diseno_de_Software/SDD.pdf) |
| Diagramas y modelos (con fuentes) | [04_Diseno_de_Software/Catalogo_de_Diagramas.pdf](../04_Diseno_de_Software/Catalogo_de_Diagramas.pdf) |
| Diccionario de datos | [Modelos_de_Datos/Diccionario_de_Datos.pdf](../04_Diseno_de_Software/Modelos_de_Datos/Diccionario_de_Datos.pdf) |
| Patrones, acoplamiento, cohesión y refactorización | [05_Patrones_y_Calidad_Interna/Patrones_y_Calidad_Interna.pdf](../05_Patrones_y_Calidad_Interna/Patrones_y_Calidad_Interna.pdf) |
| Liberación y mantenimiento | [06_Mantenimiento/Liberacion_y_Mantenimiento.pdf](../06_Mantenimiento/Liberacion_y_Mantenimiento.pdf) |
| CI/CD, despliegue, rollback y liberación | [Diagrama_CI_CD.pdf](../../02_Gestion_CI_CD/Diagrama_CI_CD.pdf) · [Plan_de_Despliegue.pdf](../../02_Gestion_CI_CD/Plan_de_Despliegue.pdf) · [Plan_de_Rollback.pdf](../../02_Gestion_CI_CD/Plan_de_Rollback.pdf) · [Registro_de_Liberacion.pdf](../../02_Gestion_CI_CD/Registro_de_Liberacion.pdf) |
| Manual de usuario | [Manual_de_Usuario.pdf](../../04_Manual_de_Usuario/Manual_de_Usuario.pdf) |
| Pruebas, trazabilidad e indicadores | [Registro_de_Calidad.xlsx](../../05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) |
| Video | [06_Video_Demostrativo](../../06_Video_Demostrativo/Guion_del_Video.md) |
| Colaboración técnica | [Informe_de_Colaboracion.pdf](../../07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf) · [Aportaciones recibidas](../../07_Colaboracion_Tecnica/Aportaciones_Recibidas.md) |

## 2. Introducción y problema
La operación en papel causa errores de cobro de extras, pedidos fuera de orden y falta de información de ventas
(*Visión y alcance*, §1). El objetivo es un sistema que la propia cafetería pueda instalar en su equipo de caja
sin internet ni licencias, con calidad verificable.

## 3. Objetivos

| Objetivo | Indicador | Resultado (16/12/2026) |
|---|---|---|
| Producto funcional y reproducible | Compila desde cero con scripts; paquete ZIP instalable | Logrado |
| Requisitos verificados | % de requisitos cubiertos por una prueba que pasó | 23 de 24 (95.8 %); RNF-10 pendiente con usuario |
| Calidad interna | Advertencias de compilación y Javadoc; regla de capas | 0 advertencias; regla cumplida |
| Rendimiento | p95 de /api/menu < 200 ms; arranque < 3 s | 48 ms; 3 ms (equipo de desarrollo) |
| CI/CD | Pipeline con 7 etapas + reversión | Configurado y probado localmente; ejecución en GitHub ✍ |

## 4. Metodología
- Proceso iterativo e incremental inspirado en Scrum, con un backlog priorizado (MoSCoW) y dos iteraciones.
- Flujo de trabajo *GitHub Flow*: ramas, PR con revisión y checks obligatorios.

Ver *02_Vision_y_Planeacion/Plan_del_Proyecto.pdf*.

## 5. Ingeniería de requisitos
- **Elicitación:** análisis documental de los casos de uso CU-04 a CU-17 de la materia, personas **simuladas** (declaradas como tales) y **entrevistas reales** a dos compañeros como clientes (16/12/2026). Las entrevistas confirmaron 4 requisitos y produjeron el cambio SC-07 (teléfono opcional) y dos ideas para el backlog.
- **Especificación:** 13 requisitos funcionales y 11 no funcionales medibles, con ID, origen, prioridad, criterio de aceptación y estado (*SRS.pdf*), y 11 casos de uso (*Casos_de_Uso.pdf*).
- **Validación:** lista de verificación, prototipo, casos de prueba y entrevistas. La prueba de usabilidad con un usuario que opere la caja (CP-21) queda pendiente y se registra como riesgo R-05.

## 6. Diseño
- Monolito modular en capas: un servidor HTTP del JDK, una SPA sin bibliotecas y persistencia en JSON con escritura atómica.
- Ocho decisiones registradas con alternativas y justificación (*SDD.pdf*).
- Diagramas: los 9 UML solicitados, arquitectura, modelos conceptual, lógico y físico, diccionario de datos y prototipos. Todos con fuente editable y catálogo (*Catalogo_de_Diagramas.pdf*).
- Diseño de seguridad con STRIDE y OWASP ASVS.

## 7. Patrones y calidad interna
Análisis de acoplamiento y cohesión de tres componentes con métricas Ce/Ca/I:
- CafeteriaFachada: acoplamiento alto, aceptado por diseño, con una mejora propuesta.
- Pedido: estable.
- AlmacenJson: el más estable.

Refactorización significativa al patrón State:
- las reglas de estado pasaron de 4 lugares a 1;
- se hizo con regresión protegida por pruebas en una rama propia;
- el *antes/después* está en el historial de Git.

Ver *Patrones_y_Calidad_Interna.pdf*.

## 8. Construcción, pruebas y calidad
- Java 17, compilado con `-Xlint:all -Werror` y Javadoc sin advertencias.
- 53 pruebas JUnit: unitarias, integración con el servidor real, seguridad con reloj simulado y rendimiento.
- 25 casos de prueba trazados a requisitos en *Registro_de_Calidad.xlsx*, que tiene 11 hojas e indicadores calculados con fórmulas.

Resultados reales:
- 24 casos ejecutados y aprobados.
- 1 caso no ejecutado: CP-21, que requiere una persona real.
- 4 defectos registrados y corregidos, entre ellos un fallo controlado que demuestra que el pipeline bloquea la liberación.

## 9. CI/CD, liberación y mantenimiento
- El pipeline `.github/workflows/ci-cd.yml` tiene estas etapas:
  - construcción, pruebas y calidad/seguridad;
  - revisión de dependencias en los PR;
  - empaquetado con SHA-256 y prueba de humo;
  - liberación con etiqueta, despliegue al entorno `pruebas` y operación;
  - reversión manual.
- Los mismos scripts se ejecutaron localmente y sus registros están en `02_Gestion_CI_CD/Evidencias_de_Ejecucion/locales/`.
- Se ejecutó un simulacro real de respaldo, reversión y restauración.
- Las ejecuciones en GitHub se generan siguiendo la *Guía de evidencias*.
- Plan de despliegue, rollback, registro de liberación, acta de aceptación, defectos conocidos, plan de mantenimiento y hoja de ruta en *06_Mantenimiento*.

## 10. Declaración de uso de inteligencia artificial
Se usó un asistente de IA (Claude, de Anthropic) como apoyo para:
- generar borradores de código, pruebas, scripts, diagramas y documentos;
- ejecutar localmente las pruebas y los simulacros cuyos registros se incluyen.

**Lo que no se hizo con IA:**
- no se inventaron entrevistas, resultados, commits de terceros ni contribuciones;
- lo que depende de personas o de GitHub está marcado con ✍ y queda a cargo del estudiante.

**Verificación del estudiante:** ✍ Describe en tus palabras qué revisaste y entendiste. Por ejemplo:
- leíste el código de los patrones;
- volviste a ejecutar `probar.sh` en tu equipo;
- revisaste los requisitos;
- corregiste algo.

Explica también qué cambiaste respecto a lo propuesto.

Las conclusiones de la §11 se redactaron con apoyo de IA a partir de lo realizado en el proyecto. El estudiante
las revisa y ajusta para que reflejen su experiencia antes de entregar.

## 11. Conclusiones individuales

**Trazabilidad.** Antes de este proyecto veía los requisitos, los diagramas y las pruebas como entregas separadas.
Al armar la matriz de trazabilidad me di cuenta de que cada requisito tiene que poder seguirse hasta una clase y
hasta una prueba que pase. Cuando eso no se cumplía, el problema casi siempre estaba en el requisito: estaba
escrito de forma que no se podía probar. Por ejemplo, «el sistema debe ser rápido» no sirve. Lo cambié por
«el menú responde en menos de 200 ms», y así sí pude escribir la prueba y medirlo.

**Refactorización con el patrón State.** El código del pedido funcionaba, pero las reglas de cada estado estaban
repetidas en cuatro lugares. Para agregar un estado nuevo habría tenido que tocar varias clases y era fácil que
se me olvidara una. Al pasar esas reglas a una clase por fase, el pedido solo delega y cada regla queda en un
lugar. Lo que más me sirvió fue tener primero las pruebas de los estados: hice el cambio sin modificarlas y,
como siguieron pasando, supe que el comportamiento era el mismo. Ahí entendí para qué sirven las pruebas de
regresión.

**CI/CD.** El pipeline hace más que compilar: si una prueba falla, ya no se empaqueta ni se publica la versión. Lo
comprobé con un cambio a propósito. Bajé el umbral del nivel PLATA de 300 a 250 puntos, la prueba de niveles
falló y la etapa de empaquetado ya no se ejecutó. Al revertir el cambio todo volvió a verde. Ese ejercicio me
enseñó que las pruebas automáticas cuidan la versión que llega al usuario.

**Lo que aprendí de las entrevistas.** Entrevisté a dos compañeros, Jocelyn Lara Jiménez y José Manuel Carpio
Peña, como clientes de cafetería, y sus respuestas cambiaron cosas del sistema:
- Ninguno de los dos daría los tres datos que yo pedía para registrarse. Por eso el teléfono quedó opcional (cambio SC-07).
- José comentó que una vez no le dieron bien el cambio. Es una necesidad que no había considerado, así que la
  dejé en el backlog para una siguiente versión.
- Su respuesta sobre el tiempo de espera me hizo ver que la pregunta estaba mal planteada: uno respondió
  pensando en el tiempo total hasta recibir su bebida y no en el tiempo en caja.

La próxima vez haré preguntas más concretas y entrevistaré antes de escribir los requisitos, no después.

**Lecciones para el siguiente proyecto.**
- Empezar con los issues y el backlog desde el primer día, no al final, para que el historial muestre el avance real.
- Hacer las entrevistas al inicio y con personas que usarían el sistema de verdad, como alguien que atienda una caja.
- Escribir las pruebas junto con el código. Las que ya tenía fueron las que me dejaron refactorizar sin miedo.
- Revisar y entender todo lo que genera la IA antes de usarlo. Tengo que poder explicar cada parte del proyecto
  y defenderla técnicamente.

## 12. Referencias

Fowler, M. (2018). *Refactoring: Improving the design of existing code* (2nd ed.). Addison-Wesley.

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.

GitHub. (s. f.). *GitHub Actions documentation*. Recuperado el 15 de diciembre de 2026, de https://docs.github.com/actions

Humble, J., & Farley, D. (2010). *Continuous delivery: Reliable software releases through build, test, and deployment automation*. Addison-Wesley.

IEEE. (2009). *IEEE standard for information technology—Systems design—Software design descriptions* (IEEE Std 1016-2009). https://doi.org/10.1109/IEEESTD.2009.5167255

ISO/IEC/IEEE. (2018). *Systems and software engineering—Life cycle processes—Requirements engineering* (ISO/IEC/IEEE 29148:2018).

Ley Federal de Protección de Datos Personales en Posesión de los Particulares. (2025). *Diario Oficial de la Federación*, 20 de marzo de 2025. https://www.diputados.gob.mx/LeyesBiblio/pdf/LFPDPPP.pdf

Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.

OWASP Foundation. (2019). *Application Security Verification Standard 4.0*. https://owasp.org/www-project-application-security-verification-standard/

OWASP Foundation. (2021). *OWASP Top 10:2021*. https://owasp.org/Top10/

OWASP Foundation. (s. f.). *Password storage cheat sheet*. Recuperado el 15 de diciembre de 2026, de https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

Preston-Werner, T. (s. f.). *Semantic versioning 2.0.0*. https://semver.org/

Pressman, R. S., & Maxim, B. R. (2020). *Software engineering: A practitioner's approach* (9th ed.). McGraw-Hill Education.

Schwaber, K., & Sutherland, J. (2020). *The Scrum guide*. https://scrumguides.org/

Sommerville, I. (2016). *Software engineering* (10th ed.). Pearson.
