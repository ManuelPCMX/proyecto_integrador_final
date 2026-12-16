# Toma las capturas de pantalla del manual y de los prototipos con Playwright.
# Requisitos: pip install playwright; servidor corriendo con datos semilla en el puerto 8090 y contraseñas
# asignadas con --cambiar-contrasena; se pasan en las variables CLAVE_BARISTA y CLAVE_GERENTE (no se guardan aquí):
#   java -jar thebear-cafeteria-1.0.0.jar --config config.properties  (puerto=8090, carpeta.datos=/tmp/demo-datos)
# Uso: python3 herramientas/capturar-pantallas.py carpeta-destino
import os, sys, time
from playwright.sync_api import sync_playwright
BASE='http://127.0.0.1:8090'; OUT=sys.argv[1]
CLAVE_BARISTA=os.environ['CLAVE_BARISTA']; CLAVE_GERENTE=os.environ['CLAVE_GERENTE']
def shot(p, nombre):
    # Espera a que las fotos del menú (carga diferida) terminen de cargar antes de capturar
    p.evaluate("Promise.all([...document.images].map(i => { i.loading = 'eager'; return i.complete ? 0 : new Promise(r => { i.onload = i.onerror = r; }); }))")
    p.wait_for_timeout(300)
    p.screenshot(path=f'{OUT}/{nombre}.png'); print('ok', nombre)
with sync_playwright() as pw:
    b=pw.chromium.launch(executable_path='/usr/bin/google-chrome', args=['--no-proxy-server'])
    ctx=b.new_context(viewport={'width':1366,'height':820}, locale='es-MX')
    p=ctx.new_page(); errores=[]; p.on('console', lambda m: errores.append(m.text) if m.type=='error' else None)
    p.goto(BASE); p.wait_for_selector('#form-acceso'); shot(p,'01-inicio-sesion')
    p.fill('#acceso-usuario','ana.barista'); p.fill('#acceso-contrasena','incorrecta1'); p.click('button[type=submit]')
    p.wait_for_selector('#acceso-error:not([hidden])'); shot(p,'02-error-credenciales')
    p.fill('#acceso-contrasena',CLAVE_BARISTA); p.click('button[type=submit]'); p.wait_for_selector('#menu-bebidas .producto')
    shot(p,'03-caja-menu')
    p.click('#menu-bebidas .producto:nth-child(3)'); p.wait_for_selector('#dialogo-producto[open]')
    p.fill('#dialogo-cantidad','2'); p.check('#dialogo-lista-extras input[value=SHOT_EXTRA]'); p.check('#dialogo-lista-extras input[value=LECHE_AVENA]')
    shot(p,'04-personalizar-bebida'); p.click('#dialogo-agregar')
    p.click('#menu-alimentos .producto:nth-child(1)'); p.click('#dialogo-agregar')
    p.fill('#ticket-cliente','C-0001'); p.click('#boton-verificar'); p.wait_for_selector('#ticket-cliente-info:not([hidden])')
    p.check('#ticket-llevar'); shot(p,'05-pedido-armado')
    p.click('#boton-cobrar'); p.wait_for_selector('#dialogo-ticket[open]'); time.sleep(0.3); shot(p,'06-pedido-registrado')
    p.click('#dialogo-ticket button')
    # dos pedidos más para el tablero
    for prod in ['#menu-bebidas .producto:nth-child(1)','#menu-bebidas .producto:nth-child(7)']:
        p.click(prod); p.click('#dialogo-agregar'); p.click('#boton-cobrar'); p.wait_for_selector('#dialogo-ticket[open]'); p.click('#dialogo-ticket button')
    p.click('.pestana[data-seccion=pedidos]'); p.wait_for_selector('#col-RECIBIDO .pedido'); time.sleep(0.5)
    p.click('#col-RECIBIDO .pedido:last-child .boton.primario'); time.sleep(0.6)
    p.click('#col-EN_PREPARACION .pedido .boton.primario'); time.sleep(0.6)
    p.click('#col-RECIBIDO .pedido:first-child .boton.primario'); time.sleep(0.8)
    shot(p,'07-tablero-pedidos')
    p.click('#col-LISTO .pedido .boton.primario'); time.sleep(0.8); shot(p,'08-pedido-entregado')
    p.click('.pestana[data-seccion=clientes]')
    p.fill('#cli-nombre','Luis Pérez'); p.fill('#cli-correo','luis.perez@correo.mx'); p.fill('#cli-telefono','55 1111 2222'); p.fill('#cli-contrasena','Ficticia' + str(int(time.time())) + 'x')
    p.click('#form-cliente button[type=submit]'); p.wait_for_selector('#perfil:not([hidden])'); shot(p,'09-cliente-registrado')
    p.fill('#buscar-cliente','C-0001'); p.click('#form-buscar button'); time.sleep(0.5); shot(p,'10-perfil-cliente')
    p.fill('#cli-nombre','Ana'); p.fill('#cli-correo','correo-invalido'); p.fill('#cli-telefono','55'); p.fill('#cli-contrasena','abc')
    p.click('#form-cliente button[type=submit]'); time.sleep(0.5); shot(p,'11-validacion-cliente')
    p.click('#boton-salir'); p.wait_for_selector('#form-acceso')
    p.fill('#acceso-usuario','marta.gerente'); p.fill('#acceso-contrasena',CLAVE_GERENTE); p.click('button[type=submit]')
    p.wait_for_selector('#pestana-reportes:not([hidden])'); p.click('#pestana-reportes'); p.wait_for_selector('#reporte:not([hidden])'); time.sleep(0.3)
    shot(p,'12-reporte-ventas')
    print('errores de consola:', errores)
    b.close()
