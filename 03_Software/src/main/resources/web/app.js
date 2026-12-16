// The Bear · Sistema de cafetería — interfaz web.
// Seguridad: todo texto que viene del servidor se inserta con textContent (nunca innerHTML),
// y cada petición que modifica datos envía la cabecera X-TheBear (protección CSRF).
'use strict';

const estado = { sesion: null, menu: null, lineas: [], productoActual: null, temporizador: null };
const $ = (id) => document.getElementById(id);

// ---------------------------------------------------------------- utilidades
async function api(metodo, ruta, cuerpo) {
  const opciones = { method: metodo, credentials: 'same-origin', headers: {} };
  if (metodo !== 'GET') { opciones.headers['X-TheBear'] = '1'; }
  if (cuerpo !== undefined) {
    opciones.headers['Content-Type'] = 'application/json';
    opciones.body = JSON.stringify(cuerpo);
  }
  const respuesta = await fetch(ruta, opciones);
  const datos = respuesta.status === 204 ? null : await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    if (respuesta.status === 401 && ruta !== '/api/sesion') { mostrarAcceso(); }
    throw new Error((datos && datos.error) || 'Error ' + respuesta.status);
  }
  return datos;
}
function crear(etiqueta, clase, texto) {
  const el = document.createElement(etiqueta);
  if (clase) { el.className = clase; }
  if (texto !== undefined && texto !== null) { el.textContent = texto; }
  return el;
}
function mensaje(el, texto, esError) {
  el.textContent = texto;
  el.classList.toggle('error', Boolean(esError));
  el.hidden = !texto;
}
const pesos = (c) => '$' + (c / 100).toFixed(2);

// ---------------------------------------------------------------- sesión
function mostrarAcceso() {
  detenerActualizacion();
  estado.sesion = null;
  $('vista-app').hidden = true;
  $('vista-acceso').hidden = false;
  $('acceso-usuario').focus();
}
function mostrarApp(sesion) {
  estado.sesion = sesion;
  $('vista-acceso').hidden = true;
  $('vista-app').hidden = false;
  $('usuario-nombre').textContent = sesion.nombre + ' · ' + (sesion.rol === 'GERENTE' ? 'Gerente' : 'Barista');
  $('pestana-reportes').hidden = sesion.rol !== 'GERENTE';
  cambiarSeccion('caja');
  cargarMenu();
}
$('form-acceso').addEventListener('submit', async (e) => {
  e.preventDefault();
  mensaje($('acceso-error'), '');
  try {
    const sesion = await api('POST', '/api/sesion', { usuario: $('acceso-usuario').value, contrasena: $('acceso-contrasena').value });
    $('acceso-contrasena').value = '';
    mostrarApp(sesion);
  } catch (error) { mensaje($('acceso-error'), error.message, true); }
});
$('boton-salir').addEventListener('click', async () => {
  try { await api('DELETE', '/api/sesion'); } finally { mostrarAcceso(); }
});

// ---------------------------------------------------------------- navegación
function cambiarSeccion(nombre) {
  document.querySelectorAll('.pestana').forEach((p) => p.classList.toggle('activa', p.dataset.seccion === nombre));
  ['caja', 'pedidos', 'clientes', 'reportes'].forEach((s) => { $('seccion-' + s).hidden = s !== nombre; });
  detenerActualizacion();
  if (nombre === 'pedidos') {
    cargarPedidos();
    estado.temporizador = setInterval(cargarPedidos, 5000);
  }
  if (nombre === 'reportes') { cargarReporte(); }
}
function detenerActualizacion() {
  if (estado.temporizador) { clearInterval(estado.temporizador); estado.temporizador = null; }
}
document.querySelectorAll('.pestana').forEach((p) => p.addEventListener('click', () => cambiarSeccion(p.dataset.seccion)));

// ---------------------------------------------------------------- caja
async function cargarMenu() {
  estado.menu = await api('GET', '/api/menu');
  const bebidas = $('menu-bebidas');
  const alimentos = $('menu-alimentos');
  bebidas.replaceChildren();
  alimentos.replaceChildren();
  for (const p of estado.menu.productos) {
    const tarjeta = crear('button', 'producto');
    tarjeta.type = 'button';
    tarjeta.append(foto(p, 'foto'), crear('strong', null, p.nombre), crear('span', 'precio', p.precio));
    if (!p.disponible) { tarjeta.disabled = true; tarjeta.append(crear('span', 'etiqueta', 'No disponible hoy')); }
    tarjeta.addEventListener('click', () => abrirProducto(p));
    (p.categoria === 'BEBIDA' ? bebidas : alimentos).append(tarjeta);
  }
}
// Foto del producto (decorativa: el nombre ya está en texto). Si no existe, se quita sin romper la tarjeta.
function foto(producto, clase) {
  const img = document.createElement('img');
  img.className = clase;
  img.src = '/fotos/' + encodeURIComponent(producto.id) + '.jpg';
  img.alt = '';
  img.loading = 'lazy';
  img.addEventListener('error', () => img.remove());
  return img;
}
function abrirProducto(producto) {
  estado.productoActual = producto;
  $('dialogo-foto').replaceChildren(foto(producto, 'foto-grande'));
  $('dialogo-titulo').textContent = producto.nombre;
  $('dialogo-precio').textContent = 'Precio base ' + producto.precio;
  $('dialogo-cantidad').value = 1;
  const lista = $('dialogo-lista-extras');
  lista.replaceChildren();
  $('dialogo-extras').hidden = !producto.admiteExtras;
  for (const extra of estado.menu.extras) {
    const etiqueta = crear('label', 'casilla');
    const casilla = crear('input');
    casilla.type = 'checkbox';
    casilla.value = extra.codigo;
    casilla.addEventListener('change', actualizarTotalDialogo);
    etiqueta.append(casilla, document.createTextNode(' ' + extra.nombre + ' (+' + extra.precio + ')'));
    lista.append(etiqueta);
  }
  actualizarTotalDialogo();
  $('dialogo-producto').showModal();
}
function extrasMarcados() {
  return [...$('dialogo-lista-extras').querySelectorAll('input:checked')].map((c) => c.value);
}
function actualizarTotalDialogo() {
  const marcados = extrasMarcados();
  $('dialogo-lista-extras').querySelectorAll('input').forEach((c) => { c.disabled = !c.checked && marcados.length >= 3; });
  const extras = estado.menu.extras.filter((x) => marcados.includes(x.codigo)).reduce((s, x) => s + x.precioCentavos, 0);
  const cantidad = Math.max(1, Math.min(10, parseInt($('dialogo-cantidad').value, 10) || 1));
  $('dialogo-total').textContent = 'Total: ' + pesos((estado.productoActual.precioCentavos + extras) * cantidad);
}
$('dialogo-cantidad').addEventListener('input', actualizarTotalDialogo);
$('dialogo-producto').addEventListener('close', () => {
  if ($('dialogo-producto').returnValue !== 'agregar') { return; }
  const p = estado.productoActual;
  const extras = p.admiteExtras ? extrasMarcados() : [];
  const cantidad = Math.max(1, Math.min(10, parseInt($('dialogo-cantidad').value, 10) || 1));
  const precio = p.precioCentavos + estado.menu.extras.filter((x) => extras.includes(x.codigo)).reduce((s, x) => s + x.precioCentavos, 0);
  const nombres = estado.menu.extras.filter((x) => extras.includes(x.codigo)).map((x) => x.nombre);
  estado.lineas.push({ productoId: p.id, cantidad, extras, descripcion: [p.nombre, ...nombres].join(' + '), importe: precio * cantidad });
  pintarTicket();
});
function pintarTicket() {
  const lista = $('ticket-lineas');
  lista.replaceChildren();
  estado.lineas.forEach((l, i) => {
    const li = crear('li');
    const quitar = crear('button', 'quitar', '×');
    quitar.type = 'button';
    quitar.setAttribute('aria-label', 'Quitar ' + l.descripcion);
    quitar.addEventListener('click', () => { estado.lineas.splice(i, 1); pintarTicket(); });
    li.append(crear('span', null, l.cantidad + ' × ' + l.descripcion), crear('strong', null, pesos(l.importe)), quitar);
    lista.append(li);
  });
  $('ticket-vacio').hidden = estado.lineas.length > 0;
  $('ticket-subtotal').textContent = pesos(estado.lineas.reduce((s, l) => s + l.importe, 0));
  $('boton-cobrar').disabled = estado.lineas.length === 0;
}
$('boton-vaciar').addEventListener('click', () => {
  estado.lineas = [];
  $('ticket-cliente').value = '';
  $('ticket-llevar').checked = false;
  mensaje($('ticket-cliente-info'), '');
  mensaje($('ticket-error'), '');
  pintarTicket();
});
$('boton-verificar').addEventListener('click', async () => {
  const valor = $('ticket-cliente').value.trim();
  if (!valor) { mensaje($('ticket-cliente-info'), ''); return; }
  try {
    const perfil = await api('GET', '/api/clientes?buscar=' + encodeURIComponent(valor));
    $('ticket-cliente').value = perfil.id;
    mensaje($('ticket-cliente-info'), perfil.nombre + ' · nivel ' + perfil.nivel + ' · descuento ' + perfil.descuento);
  } catch (error) { mensaje($('ticket-cliente-info'), error.message, true); }
});
$('boton-cobrar').addEventListener('click', async () => {
  mensaje($('ticket-error'), '');
  $('boton-cobrar').disabled = true;
  try {
    const pedido = await api('POST', '/api/pedidos', {
      clienteId: $('ticket-cliente').value.trim() || null,
      paraLlevar: $('ticket-llevar').checked,
      lineas: estado.lineas.map((l) => ({ productoId: l.productoId, cantidad: l.cantidad, extras: l.extras }))
    });
    mostrarConfirmacion(pedido);
    $('boton-vaciar').click();
  } catch (error) {
    mensaje($('ticket-error'), error.message, true);
    $('boton-cobrar').disabled = estado.lineas.length === 0;
  }
});
function mostrarConfirmacion(p) {
  const caja = $('ticket-confirmado');
  caja.replaceChildren(crear('p', null, p.id + ' · ' + p.cliente + (p.paraLlevar ? ' · para llevar' : '') + ' · ' + p.hora));
  const ul = crear('ul');
  p.lineas.forEach((l) => ul.append(crear('li', null, l.cantidad + ' × ' + l.descripcion + ' — ' + l.importe)));
  caja.append(ul, crear('p', null, 'Subtotal: ' + p.subtotal));
  if (p.descuento) { caja.append(crear('p', null, 'Descuento de lealtad: ' + p.descuento)); }
  caja.append(crear('p', 'dialogo-total', 'Total: ' + p.total), crear('p', 'sutil pequeno', 'IVA incluido: ' + p.ivaIncluido));
  $('dialogo-ticket').showModal();
}

// ---------------------------------------------------------------- pedidos
async function cargarPedidos() {
  try {
    const [pedidos, avisos] = await Promise.all([api('GET', '/api/pedidos'), api('GET', '/api/avisos')]);
    ['RECIBIDO', 'EN_PREPARACION', 'LISTO', 'CERRADOS'].forEach((c) => $('col-' + c).replaceChildren());
    let activos = 0;
    for (const p of pedidos.slice().reverse()) {
      const cerrado = p.estado === 'ENTREGADO' || p.estado === 'CANCELADO';
      if (!cerrado) { activos++; }
      $('col-' + (cerrado ? 'CERRADOS' : p.estado)).append(tarjetaPedido(p, cerrado));
    }
    $('contador-activos').textContent = activos;
    $('contador-activos').hidden = activos === 0;
    const caja = $('avisos');
    caja.replaceChildren(...avisos.slice(0, 3).map((a) => crear('div', null, '🔔 ' + a)));
  } catch (error) { /* el error 401 ya muestra el inicio de sesión */ }
}
function tarjetaPedido(p, cerrado) {
  const art = crear('article', 'pedido');
  const cab = crear('header');
  cab.append(crear('span', null, p.id + ' · ' + p.hora), crear('span', null, p.total));
  art.append(cab, crear('div', 'sutil pequeno', p.cliente + (p.paraLlevar ? ' · para llevar' : '')));
  const ul = crear('ul');
  p.lineas.forEach((l) => ul.append(crear('li', null, l.cantidad + ' × ' + l.descripcion)));
  art.append(ul);
  if (cerrado) {
    art.append(crear('span', 'estado ' + p.estado, p.estado === 'ENTREGADO' ? 'Entregado' + (p.puntosOtorgados ? ' · +' + p.puntosOtorgados + ' pts' : '') : 'Cancelado'));
    return art;
  }
  const acciones = crear('div', 'acciones');
  if (p.accionSiguiente) {
    const avanzar = crear('button', 'boton primario', p.accionSiguiente);
    avanzar.addEventListener('click', () => accionPedido(p.id, 'avanzar'));
    acciones.append(avanzar);
  }
  if (p.puedeCancelarse) {
    const cancelar = crear('button', 'boton', 'Cancelar');
    cancelar.addEventListener('click', () => { if (confirm('¿Cancelar el pedido ' + p.id + '?')) { accionPedido(p.id, 'cancelar'); } });
    acciones.append(cancelar);
  }
  art.append(acciones);
  return art;
}
async function accionPedido(id, accion) {
  try { await api('POST', '/api/pedidos/' + encodeURIComponent(id) + '/' + accion); } catch (error) { alert(error.message); }
  cargarPedidos();
}

// ---------------------------------------------------------------- clientes
$('form-cliente').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const perfil = await api('POST', '/api/clientes', {
      nombre: $('cli-nombre').value, correo: $('cli-correo').value,
      telefono: $('cli-telefono').value, contrasena: $('cli-contrasena').value
    });
    e.target.reset();
    mensaje($('cli-mensaje'), 'Cliente registrado con el id ' + perfil.id + '.');
    pintarPerfil(perfil);
  } catch (error) { mensaje($('cli-mensaje'), error.message, true); }
});
$('form-buscar').addEventListener('submit', async (e) => {
  e.preventDefault();
  mensaje($('buscar-error'), '');
  try { pintarPerfil(await api('GET', '/api/clientes?buscar=' + encodeURIComponent($('buscar-cliente').value.trim()))); } catch (error) {
    $('perfil').hidden = true;
    mensaje($('buscar-error'), error.message, true);
  }
});
function pintarPerfil(p) {
  $('perfil-nivel').textContent = p.nivel;
  $('perfil-nivel').className = 'perfil-nivel ' + p.nivel;
  $('perfil-nombre').textContent = p.nombre;
  $('perfil-datos').textContent = p.id + ' · ' + p.correo;
  $('perfil-puntos').textContent = p.puntos;
  $('perfil-descuento').textContent = p.descuento;
  $('perfil-faltan').textContent = p.faltanSiguiente === 0 ? '—' : p.faltanSiguiente;
  $('perfil').hidden = false;
}

// ---------------------------------------------------------------- reportes
async function cargarReporte() {
  mensaje($('reporte-error'), '');
  try {
    const r = await api('GET', '/api/reportes/ventas-hoy');
    $('rep-ventas').textContent = r.ventas;
    $('rep-entregados').textContent = r.pedidosEntregados;
    $('rep-promedio').textContent = r.ticketPromedio;
    $('rep-iva').textContent = r.ivaIncluido;
    $('rep-curso').textContent = r.pedidosEnCurso;
    $('rep-cancelados').textContent = r.pedidosCancelados;
    $('rep-dia').textContent = 'Día: ' + r.dia + ' · solo cuentan como venta los pedidos entregados.';
    const top = $('rep-top');
    top.replaceChildren(...(r.masVendidos.length ? r.masVendidos : ['Aún no hay ventas hoy']).map((t) => crear('li', null, t)));
    $('reporte').hidden = false;
  } catch (error) { $('reporte').hidden = true; mensaje($('reporte-error'), error.message, true); }
}
$('boton-reporte').addEventListener('click', cargarReporte);

// ---------------------------------------------------------------- arranque
(async function iniciar() {
  try { mostrarApp(await api('GET', '/api/sesion')); } catch (error) { mostrarAcceso(); }
}());
