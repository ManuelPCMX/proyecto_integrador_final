# Solicitudes de cambio

Cada cambio relevante se registra aquí, en un issue de GitHub y en la hoja "Gestión de cambios" de
`05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`. Los campos marcados ✍ los completa el estudiante
con los números reales de issue, PR y commit después de subir el repositorio.

| ID | Cambio | Motivo | Impacto | Rama | Issue / PR | Commit | Estado |
|----|--------|--------|---------|------|------------|--------|--------|
| SC-01 | Refactorizar el ciclo de vida del pedido con el patrón State | Reglas de estado duplicadas en 3 lugares (alto riesgo al agregar estados) | Dominio y mapeador; sin cambio visible para el usuario | `refactor/patron-estado` | ✍ | 776189f (merge 52e7ca5) | Integrado |
| SC-02 | Cambiar contraseñas del personal desde la línea de comandos | Asignar contraseñas sin editar archivos ni publicarlas | Nueva opción `--cambiar-contrasena`; persistencia de empleados | `main` | ✍ | c2b3132 | Integrado |
| SC-03 | Pipeline CI/CD con liberación, despliegue y reversión | Requisito del proyecto; liberar de forma repetible | `.github/workflows/ci-cd.yml` | `main` | ✍ | ✍ | Integrado |
| SC-04 | Corrección del fallo controlado del pipeline (ver Guía de evidencias, paso 4) | Demostrar que el pipeline bloquea una liberación defectuosa | Una prueba / regla de negocio | `demo/fallo-controlado` | ✍ | ✍ | ✍ Pendiente de ejecutar en GitHub |
| SC-05 | Entregar la semilla sin contraseñas del personal | La tarea prohíbe publicar contraseñas; una clave conocida en el manual era un riesgo (R-02) | Semilla, autenticación (aviso al arrancar), pruebas, manual y scripts | `main` | ✍ | 55482b1 | Integrado |
| SC-06 | Fotos de productos en el menú, créditos, banner e infografía | Reconocer productos más rápido en caja (RNF-10) | Interfaz, lista blanca de estáticos, documentos | `main` | ✍ | d53e865 | Integrado |
| SC-07 | Teléfono del cliente opcional | Entrevistas del 16/12/2026: ningún entrevistado daría los tres datos (H-05) | Validación de registro, formulario, esquema SQL, manual, pruebas | `main` | ✍ | 5240b3c | Integrado |
