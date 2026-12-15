# Guion del video demostrativo (≤ 3 minutos, MP4 720p)

El video lo graba **el estudiante usando la aplicación**: pantalla real, voz propia, sin diapositivas. Este guion
es solo una guía de tiempos. Guarda el resultado como `06_Video_Demostrativo/Demostracion.mp4`.

> El `.gitignore` excluye los `.mp4` para no inflar el repositorio. Si tu docente lo pide dentro del
> repositorio, quita esa línea o súbelo a la Release; si no, agrega aquí el enlace.

**Enlace al video (si no va en el repositorio):** ✍ ______________________

## Preparación (no se graba)

1. Inicia con datos limpios:

   ```
   cd 03_Software
   ./scripts/compilar.sh
   rm -rf datos
   ./scripts/ejecutar.sh
   ```

2. Abre `http://127.0.0.1:8080` a pantalla completa.
3. Graba a 1280×720 con OBS Studio (Ajustes → Video → Resolución de salida 1280x720, 30 fps; Salida → MP4).
4. Ten abierta en otra pestaña la ejecución verde de GitHub Actions y la Release v1.0.0.

## Escenas

| Tiempo | Escena | Qué mostrar y qué decir |
|---|---|---|
| 0:00–0:15 | Presentación | «Soy ✍, este es The Bear, sistema de cafetería; muestro el flujo de un pedido de punta a punta.» |
| 0:15–0:30 | Seguridad | Intento con contraseña incorrecta → mensaje genérico. Entro como ana.barista. |
| 0:30–1:05 | Caja | Latte con shot y avena ×2 (el precio sube a $90 c/u) + croissant; cliente C-0001 → «ORO 10 %»; para llevar; **Registrar pedido** → ticket con total $202.50. |
| 1:05–1:20 | Validación | Intento un 4.º extra → «Máximo 3 extras por bebida». |
| 1:20–1:50 | Pedidos | Iniciar preparación → Marcar como listo (aviso amarillo) → Entregar. Cancelo otro pedido en «Recibidos». |
| 1:50–2:10 | Clientes | Consulto C-0001: puntos subieron de 1240 a 1260. Registro un cliente con teléfono inválido → mensaje; corrijo → C-0004. |
| 2:10–2:30 | Reporte | Salgo; entro como marta.gerente → Reportes: ventas, más vendidos. (Menciona: la barista recibe 403.) |
| 2:30–2:55 | CI/CD | Pestaña de GitHub Actions: etapas en verde y Release v1.0.0 con artefactos. |
| 2:55–3:00 | Cierre | «Gracias.» |

## Revisión antes de entregar
- [ ] Duración ≤ 3:00 (`ffprobe -v error -show_entries format=duration Demostracion.mp4`)
- [ ] Resolución 1280×720 (`ffprobe -v error -select_streams v:0 -show_entries stream=width,height Demostracion.mp4`)
- [ ] Se ve el uso real de la aplicación y se escucha la voz
- [ ] No aparecen contraseñas reales, tokens ni datos personales
