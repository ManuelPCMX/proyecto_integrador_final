# Guía de entrevista · The Bear (elicitación con usuarios reales)

**Objetivo.** Confirmar o corregir los requisitos de The Bear con personas reales que compran en cafeterías.
**A quién.** 2 o 3 compañeros de la materia (u otras personas) que acepten participar.
**Cómo.** Por WhatsApp (texto o audio), en persona o por llamada. Duración: unos 5 minutos.

## Reglas
1. Pide permiso para usar su nombre en el proyecto. Si no lo da, usa solo sus iniciales.
2. Copia las respuestas **tal como llegaron**. No completes ni mejores lo que no dijeron.
3. Guarda una captura de la conversación en `Evidencias/` (puedes tapar el número de teléfono).
4. Si alguien no responde, no lo cuentes.

## Mensaje para enviar (copiar y pegar)

> Hola 👋, estoy haciendo el proyecto integrador de Ingeniería de Software: un sistema para una cafetería
> (pedidos, extras y puntos de lealtad). ¿Me ayudas con 6 preguntas rápidas? Tus respuestas van en mi
> documento de requisitos. ¿Puedo poner tu nombre o prefieres solo iniciales?
>
> 1. ¿Qué tan seguido compras en una cafetería y qué es lo que más te molesta al pedir?
> 2. ¿Alguna vez te cobraron mal o te dieron mal un pedido? ¿Qué pasó?
> 3. ¿Pides extras en tu bebida (shot, otra leche, jarabe)? ¿Cuántos como máximo?
> 4. ¿Usarías un programa de puntos con niveles? ¿Qué descuento te motivaría a volver?
> 5. ¿Qué datos darías para registrarte: nombre, correo, teléfono?
> 6. ¿Cuánto tiempo te parece aceptable esperar en caja a que registren tu pedido?
>
> ¡Gracias! 🙌

## Prueba de uso (opcional, cuenta como CP-21)
Si un compañero puede sentarse 5 minutos frente al sistema, pídele **sin ayuda**: «registra un latte con leche
de avena, para llevar, a nombre del cliente C-0001». Mide el tiempo y anota qué le confundió.
La meta del RNF-10 es ≤ 3 minutos. Registra el resultado real en `Registro_de_Calidad.xlsx`, hoja *Resultados*,
fila CP-21.

## Después
1. Pasa las respuestas al Anexo A de `fuentes/Elicitacion_y_Analisis.md`.
2. Anota en `fuentes/Validacion_de_Requisitos.md` (§4 y acta) qué requisitos se confirmaron o cambiaron.
3. Regenera los PDF: `python3 herramientas/generar-pdfs.py Requisitos`.
