# Guion del video demostrativo (≤ 3 minutos, MP4, 720p)

Lo grabas **tú usando la aplicación**: pantalla real y tu voz, como si capacitaras a la gerente de una
cafetería o se la presentaras a un cliente potencial. La tarea no acepta videos de solo diapositivas,
capturas o teoría.

**Dónde va el archivo:**
- Opción A: `06_Video_Demostrativo/Demostracion.mp4` dentro del repositorio. Un video de 3 min a 720p pesa
  20–60 MB y GitHub admite hasta 100 MB por archivo.
- Opción B: súbelo como archivo de la Release `v1.0.0` y pega aquí el enlace.

**Enlace en la Release (si aplica):** ✍ ______________________

## Preparación (no se graba)

```bash
cd 03_Software
./scripts/compilar.sh
rm -rf datos
./scripts/ejecutar.sh --cambiar-contrasena ana.barista     # elige una contraseña que no muestres en el video
./scripts/ejecutar.sh --cambiar-contrasena marta.gerente
./scripts/ejecutar.sh
```

- Abre `http://127.0.0.1:8080` a pantalla completa.
- Ten listas en otras pestañas la ejecución verde de GitHub Actions, la Release v1.0.0 y el Registro de Calidad (hoja *Indicadores*).
- Configura OBS Studio:
  - Ajustes → Video → Resolución de salida **1280x720**, 30 fps.
  - Salida → Formato **MP4**.
  - Graba con micrófono.

## Escenas

| Tiempo | Escena (lo que se ve) | Qué decir |
|---|---|---|
| 0:00–0:20 | Pantalla de inicio de sesión con el logo | Nombre del proyecto. **Problema:** pedidos en papel, extras mal cobrados, sin control de ventas. **Propuesta de valor:** caja, tablero, lealtad y reporte en un solo sistema, sin internet ni licencias. |
| 0:20–0:35 | Error de contraseña y después entrada como barista | Seguridad: mensaje genérico, bloqueo tras 5 intentos, contraseñas cifradas; el sistema se entrega sin contraseñas. |
| 0:35–1:10 | Caja: latte + shot + avena ×2, croissant, cliente C-0001 (ORO 10 %), para llevar, **Registrar pedido** | Cómo atender un pedido real; el precio de los extras y el descuento se calculan solos. |
| 1:10–1:20 | Intento de un 4.º extra | Validación de entradas: «Máximo 3 extras por bebida». |
| 1:20–1:45 | Pedidos: Iniciar preparación → Marcar como listo (aviso) → Entregar; cancelar otro pedido | Flujo de la barra; los puntos se suman al entregar. |
| 1:45–2:00 | Clientes: C-0001 con más puntos; registro con teléfono inválido y corrección | Lealtad y protección de datos (correo enmascarado). |
| 2:00–2:15 | Salir y entrar como gerente → Reportes | Solo la gerente ve las ventas; la barista recibe 403. |
| 2:15–2:40 | GitHub Actions en verde, Release v1.0.0, hoja *Indicadores* | **Arquitectura y tecnologías:** Java 17 en capas, API REST, interfaz web, datos en JSON; patrones Builder, Decorator, State, Observer, Proxy y Facade. **Calidad:** 53 pruebas automatizadas y pipeline que bloquea liberaciones con errores. |
| 2:40–3:00 | De vuelta a la Caja | **Beneficios y resultados:** menos errores de cobro, información del día. **Limitaciones:** una sucursal, correo simulado, sin cobro con tarjeta. Cierre. |

## Revisión antes de entregar
- [ ] Duración ≤ 3:00: `ffprobe -v error -show_entries format=duration Demostracion.mp4`
- [ ] Resolución 1280×720: `ffprobe -v error -select_streams v:0 -show_entries stream=width,height Demostracion.mp4`
- [ ] Se ve el uso real de la aplicación y se escucha tu explicación
- [ ] No aparecen contraseñas, tokens ni datos personales reales
