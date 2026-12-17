{{portada:Manual de usuario|Para baristas y gerentes}}

# Manual de usuario

<div class="toc" markdown="1">
[TOC]
</div>

## 1. ¿Qué es The Bear?
Un sistema para la caja de la cafetería. Con él:
- se registran pedidos con extras;
- se sigue su preparación en un tablero;
- se atiende a los clientes del programa de lealtad;
- la gerente consulta las ventas del día.

Funciona en el navegador del equipo de caja y **no necesita internet**.

| Si usted es… | Puede usar |
|---|---|
| Barista | Caja, Pedidos y Clientes |
| Gerente | Lo mismo, y además Reportes |

## 2. Instalar e iniciar (una sola vez por equipo)
1. Verifique que tiene Java 17 o superior: abra una terminal y escriba `java -version`.
2. Descomprima `thebear-cafeteria-1.0.0.zip` en una carpeta, por ejemplo `C:\TheBear`.
3. Inicie el sistema:
   - Windows: doble clic en **iniciar.bat**.
   - Linux o macOS: `./iniciar.sh`.

   Deje abierta esa ventana mientras trabaja.
4. Abra el navegador en **http://127.0.0.1:8080**.

La primera vez se crea la carpeta **datos** con un menú y clientes de ejemplo (ficticios).
Detalles para el personal técnico: *Plan de Despliegue*.

### Primer uso: asignar las contraseñas del personal
El sistema se entrega **sin contraseñas**, para que nadie pueda entrar con una clave conocida. Hay dos cuentas
de personal: **ana.barista** (Barista) y **marta.gerente** (Gerente). Mientras no tengan contraseña, nadie puede
entrar y la ventana del sistema muestra un aviso.

Antes de abrir la cafetería, con el sistema cerrado, asigne una contraseña a cada cuenta:
- Linux o macOS: `./iniciar.sh --cambiar-contrasena ana.barista`
- Windows: `iniciar.bat --cambiar-contrasena ana.barista`

Repita lo mismo con `marta.gerente`. La contraseña se escribe sin que se vea en pantalla, debe tener de 8 a 64
caracteres con al menos una letra y un número, y se guarda cifrada (nunca en texto). Use el mismo comando si
alguien olvida su contraseña.

## 3. Iniciar sesión
Escriba su usuario y contraseña y pulse **Iniciar sesión**.

![Inicio de sesión](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/01-inicio-sesion.png)

Si se equivoca, verá **«Usuario o contraseña incorrectos»**. Por seguridad, el mensaje no dice cuál de los dos datos falló.

![Error de credenciales](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/02-error-credenciales.png)

- **Bloqueo:** tras 5 intentos fallidos, la cuenta se bloquea 5 minutos.
- **Inactividad:** después de 30 minutos sin uso, el sistema le pedirá iniciar sesión otra vez.
- **Salir:** al terminar su turno pulse **Salir** (arriba a la derecha).

## 4. Registrar un pedido (Caja)

### 4.1 Elegir productos
La vista **Caja** muestra bebidas y alimentos con su foto y su precio, que ya incluye IVA. Los productos agotados aparecen
en gris con la leyenda «No disponible hoy» y no se pueden elegir.

![Caja y menú](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/03-caja-menu.png)

Toque un producto. Se abre un cuadro con estos pasos:
1. Elija la **cantidad**, de 1 a 10.
2. Si es una bebida, marque los **extras**: hasta 3, sin repetir. Cada uno suma su precio.
3. Pulse **Agregar al pedido**.

![Personalizar bebida](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/04-personalizar-bebida.png)

### 4.2 Cliente de lealtad (opcional)
Si el cliente es del programa, escriba su id (por ejemplo **C-0001**) o su correo y pulse **Verificar**. Verá
su nombre, su nivel y el descuento:

| Nivel | Puntos | Descuento |
|---|---|---|
| BRONCE | menos de 300 | 0 % |
| PLATA | 300 a 999 | 5 % |
| ORO | 1000 o más | 10 % |

Marque **Para llevar** si corresponde. Para quitar una línea use la **×**. **Vaciar** borra todo el pedido.

![Pedido armado](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/05-pedido-armado.png)

### 4.3 Registrar
Pulse **Registrar pedido**. Aparece el ticket con el folio (P-0001, P-0002…), el subtotal, el descuento, el total
y el IVA incluido. Pulse **Aceptar** para empezar otro pedido.

![Pedido registrado](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/06-pedido-registrado.png)

Si no hay cliente, el pedido queda a nombre de **«Mostrador»**.

## 5. Preparar y entregar (Pedidos)
La pestaña **Pedidos** muestra los pedidos de hoy en columnas y se actualiza cada 5 segundos. El número rojo de
la pestaña indica cuántos pedidos siguen activos.

| Columna | Botón principal | Qué significa |
|---|---|---|
| Recibidos | **Iniciar preparación** | Empezar a prepararlo |
| En preparación | **Marcar como listo** | Ya se puede recoger: aparece un aviso amarillo arriba |
| Listos | **Entregar** | El cliente lo recogió: se suman sus puntos |
| Entregados y cancelados | — | Historial del día |

![Tablero de pedidos](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/07-tablero-pedidos.png)

- **Cancelar:** solo es posible en *Recibidos* o *En preparación*. El sistema pide confirmación. Un pedido
  listo o entregado ya no se puede cancelar.
- **Puntos:** al **Entregar** un pedido de cliente se suma 1 punto por cada $10 del total.

![Pedido entregado](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/08-pedido-entregado.png)

## 6. Clientes de lealtad (Clientes)

### 6.1 Registrar un cliente
Capture estos datos:
- **nombre completo**, de 2 a 60 letras;
- **correo**, que no debe estar registrado antes;
- **teléfono** (opcional), de 10 a 13 dígitos si se captura;
- **contraseña** para la app de lealtad, que **escribe el propio cliente**: de 8 a 64 caracteres, con letras y números.

Pulse **Registrar**. El cliente recibe un id **C-####** y empieza en BRONCE con 0 puntos.

![Cliente registrado](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/09-cliente-registrado.png)

Si algún dato no es válido, el mensaje dice cuál corregir:

![Validación](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/11-validacion-cliente.png)

### 6.2 Consultar un cliente
Escriba el id o el correo y pulse **Buscar**. Verá su nivel, puntos, descuento y cuántos puntos le faltan para
el siguiente nivel. El correo aparece enmascarado (l\*\*\*@correo.mx) y el teléfono nunca se muestra, para
proteger sus datos.

![Perfil del cliente](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/10-perfil-cliente.png)

## 7. Reporte de ventas del día (solo gerente)
La pestaña **Reportes** solo aparece para la gerente y muestra:
- las ventas del día;
- los pedidos entregados;
- el ticket promedio;
- el IVA incluido;
- los productos más vendidos;
- los pedidos en curso y los cancelados.

Solo cuentan como venta los pedidos **entregados** hoy. Pulse **Actualizar reporte** para recalcular.

![Reporte de ventas](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/12-reporte-ventas.png)

## 8. Respaldo de la información
Al cerrar la cafetería, la gerente o el encargado:
1. Cierra la ventana del sistema.
2. Ejecuta el respaldo:
   - Linux o macOS: `./respaldar.sh datos`
   - Windows: copiar la carpeta **datos** a una carpeta de respaldos con la fecha.

Para restaurar, siga el *Plan de Rollback*.

## 9. Mensajes frecuentes

| Mensaje | Causa | Qué hacer |
|---|---|---|
| Usuario o contraseña incorrectos | Dato mal escrito | Revise mayúsculas y vuelva a intentar |
| Demasiados intentos fallidos. Espere unos minutos… | 5 intentos fallidos | Espere 5 minutos |
| Vuelve a aparecer la pantalla de inicio de sesión | 30 minutos sin uso | Inicie sesión de nuevo |
| Máximo 3 extras por bebida / No se puede repetir un extra… | Cuarto extra o extra repetido | Quite uno |
| No existe el cliente C-#### / No hay un cliente con ese correo | Dato mal escrito | Revise o registre al cliente |
| Ya existe un cliente con ese correo | Correo repetido | Busque al cliente existente |
| Solo la gerencia puede consultar los reportes de ventas | Se intentó ver el reporte sin ser gerente | Pídalo a la gerente |
| La cantidad debe ser de 1 a 10 | Cantidad fuera de rango | Corrija la cantidad |
| El teléfono debe tener de 10 a 13 dígitos (o dejarse vacío) | Teléfono incompleto | Escríbalo completo o déjelo vacío |
| La página no carga | El sistema no está iniciado | Abra iniciar.bat / iniciar.sh |

## 10. Créditos de las fotos
Las fotos de los productos son de licencia libre y solo ilustran. Los autores aparecen en el enlace
**Créditos de las fotos**, al pie de la pantalla.

## 11. Soporte
Reporte fallas como *issue* en el repositorio, con la plantilla **Defecto**. Incluya los pasos y una captura de
pantalla, pero **nunca** contraseñas.
