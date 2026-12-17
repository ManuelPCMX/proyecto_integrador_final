{{portada:Validación de requisitos|Ingeniería de requisitos}}

# Validación de requisitos

## 1. Objetivo
Confirmar que los requisitos son correctos, completos, consistentes, verificables y trazables antes de
liberar la versión 1.0.0, y registrar qué parte se validó con usuarios y qué parte no.

## 2. Técnicas de validación aplicadas

| Técnica | Cómo se aplicó | Resultado |
|---|---|---|
| Revisión con lista de verificación | El estudiante revisó cada RF/RNF con la lista de §3 | Ver §3 |
| Prototipado | Recorrido completo de la interfaz (12 pantallas) con navegador automatizado, 15/12/2026 | Flujos de CU-01 a CU-10 funcionan (CP-20) |
| Generación de casos de prueba | Cada requisito tiene ≥ 1 caso de prueba ejecutable; si no se puede escribir la prueba, el requisito no es verificable | 13/13 RF y 10/11 RNF con prueba automatizada ejecutada |
| Validación con usuarios reales | Entrevistas a 2 compañeros como clientes (16/12/2026, Elicitación Anexo A). Prueba de usabilidad CP-21 **pendiente** ✍ | 4 requisitos confirmados (RF-03, RF-05, RF-10, RNF-01), 1 cambio (SC-07: teléfono opcional), 2 ideas para el backlog (T-11, T-12) |

## 3. Lista de verificación de calidad de requisitos

| Criterio | Pregunta | Resultado |
|---|---|---|
| Correcto | ¿Refleja una necesidad de los casos de uso de la materia o de una norma? | Sí: cada requisito tiene origen documentado |
| Sin ambigüedad | ¿Usa valores concretos (montos, límites, tiempos)? | Sí: p. ej. «hasta 3 extras», «p95 < 200 ms» |
| Completo | ¿Cubre flujos normales y errores? | Sí: los criterios incluyen el caso de error (400/403/409) |
| Consistente | ¿Hay contradicciones? | Se resolvieron 3 conflictos (Elicitación §4) |
| Verificable | ¿Tiene una prueba que pueda pasar o fallar? | 23 de 24 con prueba automatizada; RNF-10 con prueba de usuario pendiente |
| Trazable | ¿Se relaciona con CU, diseño y pruebas? | Sí: hoja *Trazabilidad* del Registro de Calidad |
| Priorizado | ¿Tiene prioridad MoSCoW? | Sí |

## 4. Observaciones y cambios derivados de la validación

| # | Observación | Cambio |
|---|---|---|
| V-01 | El criterio de RF-06 no decía qué pasa al cancelar un pedido listo | Se agregó «responde 409 con mensaje» |
| V-02 | Las contraseñas del personal no tenían forma segura de asignarse y no deben publicarse | Cambios SC-02 (`--cambiar-contrasena`) y SC-05 (semilla sin contraseñas) |
| V-03 | RNF-10 (usabilidad) no puede validarse sin una persona real | Se deja como pendiente y se registra el riesgo R-05 |
| V-04 | Jocelyn Lara Jiménez y José Manuel Carpio Peña no darían los tres datos que pedía RF-08 | SC-07: teléfono opcional; RF-08 actualizado; prueba de integración agregada |
| V-05 | José Manuel Carpio Peña reporta errores al dar el cambio | Fuera del alcance 1.0.0; backlog T-11 |
| V-06 | Ambos prefieren descuento en un producto concreto | Backlog T-12; el descuento por nivel se mantiene |
| V-07 | Las respuestas sobre tiempo de espera fueron ambiguas | Se aclarará la pregunta en la próxima entrevista; RNF-10 sin cambios |

## 5. Acta de validación

> Llenar **solo** si la sesión ocurrió. Si el usuario no está disponible, déjese en blanco y explíquese en
> las conclusiones; no se debe firmar a nombre de otra persona.

<table class="firma">
<tr><th>Rol</th><th>Nombre</th><th>Fecha</th><th>Firma / medio de conformidad</th></tr>
<tr><td>Usuario (barista o comerciante)</td><td>✍</td><td>✍</td><td></td></tr>
<tr><td>Estudiante (analista)</td><td>✍</td><td>✍</td><td></td></tr>
<tr><td>Docente (revisión)</td><td></td><td></td><td></td></tr>
</table>

Requisitos confirmados por las entrevistas del 16/12/2026: RF-03, RF-05, RF-10 y RNF-01 (ver V-04 a V-07).
El acta de arriba se firma cuando se haga la sesión de validación con un usuario que opere el sistema (CP-21).
