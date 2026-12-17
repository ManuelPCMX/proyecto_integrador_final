# Registro de cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y versionado semántico.

## [1.0.0] - 2026-12-19

### Agregado
- Inicio de sesión del personal con roles BARISTA y GERENTE (RF-01).
- Menú con disponibilidad, extras para bebidas y registro de pedidos con descuento por lealtad (RF-02 a RF-05).
- Tablero de pedidos con cambio de estado, cancelación y avisos de "pedido listo" (RF-06, RF-07).
- Registro de clientes, perfil y acumulación de puntos al entregar (RF-08 a RF-10).
- Reporte de ventas del día solo para gerencia (RF-11).
- Persistencia en archivos JSON con escritura atómica, respaldo y restauración (RF-12).
- Endpoints de salud y versión (RF-13).
- Opción `--cambiar-contrasena` para asignar las contraseñas del personal; la instalación se entrega sin contraseñas.
- Pipeline CI/CD en GitHub Actions con liberación, despliegue al entorno de pruebas y reversión manual.

- Fotos de los 12 productos en la Caja y en el cuadro de extras, con página de créditos de licencias.

### Cambiado
- El teléfono del cliente es opcional (SC-07), según las entrevistas con usuarios del 16/12/2026.
- El ciclo de vida del pedido usa el patrón State (`FaseDelPedido`) en lugar de `switch` repetidos.

### Seguridad
- Contraseñas con PBKDF2-HMAC-SHA256, bloqueo tras 5 intentos, sesión de 30 minutos, cabeceras de seguridad y protección CSRF.
