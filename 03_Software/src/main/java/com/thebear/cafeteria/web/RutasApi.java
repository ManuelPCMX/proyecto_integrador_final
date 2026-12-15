package com.thebear.cafeteria.web;

import com.thebear.cafeteria.aplicacion.CafeteriaFachada;
import com.thebear.cafeteria.aplicacion.dto.SolicitudCliente;
import com.thebear.cafeteria.aplicacion.dto.SolicitudLinea;
import com.thebear.cafeteria.aplicacion.dto.SolicitudPedido;
import com.thebear.cafeteria.aplicacion.mapeo.Mapeadores;
import com.thebear.cafeteria.config.Configuracion;
import com.thebear.cafeteria.dominio.DatosInvalidosException;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;
import com.thebear.cafeteria.web.seguridad.NoAutenticadoException;
import com.thebear.cafeteria.web.seguridad.ServicioAutenticacion;
import com.thebear.cafeteria.web.seguridad.Sesiones;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.regex.Pattern;

/**
 * Define las rutas de la API REST y las conecta con la fachada.
 *
 * <p>Los controladores solo traducen HTTP ↔ fachada: leen el JSON de entrada, llaman a un caso
 * de uso y devuelven su DTO.</p>
 */
public final class RutasApi {

    /** Constructor privado: solo métodos estáticos. */
    private RutasApi() {
    }

    /**
     * Crea todas las rutas.
     *
     * @param fachada       fachada de la aplicación
     * @param autenticacion inicio de sesión
     * @param sesiones      sesiones
     * @param cantidadPedidos cuántos pedidos hay (para la salud)
     * @return rutas
     */
    public static List<Ruta> crear(CafeteriaFachada fachada, ServicioAutenticacion autenticacion, Sesiones sesiones,
                                   IntSupplier cantidadPedidos) {
        List<Ruta> rutas = new ArrayList<>();
        // ---- operación (RF-13)
        rutas.add(ruta("GET", "/api/salud", null, (p, c) -> Respuesta.ok(Map.of("estado", "OK",
                "version", Configuracion.VERSION, "pedidosRegistrados", cantidadPedidos.getAsInt()))));
        rutas.add(ruta("GET", "/api/version", null, (p, c) -> Respuesta.ok(Map.of("version", Configuracion.VERSION,
                "java", System.getProperty("java.version")))));
        // ---- menú (RF-02, RF-03)
        rutas.add(ruta("GET", "/api/menu", null, (p, c) -> Respuesta.ok(fachada.consultarMenu())));
        // ---- sesión (RF-01)
        rutas.add(ruta("POST", "/api/sesion", null, (p, c) -> {
            Map<String, Object> datos = p.json();
            Empleado empleado = autenticacion.iniciarSesion(texto(datos, "usuario"), texto(datos, "contrasena"));
            c.token().ifPresent(sesiones::cerrar);
            String token = sesiones.abrir(empleado);
            return Respuesta.ok(Mapeadores.sesion(empleado)).conCabecera("Set-Cookie",
                    ManejadorApi.COOKIE_SESION + "=" + token + "; Path=/; HttpOnly; SameSite=Strict; Max-Age="
                            + sesiones.inactividad().toSeconds());
        }));
        rutas.add(ruta("GET", "/api/sesion", null, (p, c) -> Respuesta.ok(Mapeadores.sesion(
                c.empleado().orElseThrow(() -> new NoAutenticadoException("No hay sesión iniciada"))))));
        rutas.add(ruta("DELETE", "/api/sesion", null, (p, c) -> {
            c.token().ifPresent(sesiones::cerrar);
            return Respuesta.sinContenido().conCabecera("Set-Cookie",
                    ManejadorApi.COOKIE_SESION + "=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");
        }));
        // ---- pedidos (RF-04 a RF-07)
        rutas.add(ruta("GET", "/api/pedidos", Rol.BARISTA, (p, c) -> Respuesta.ok(fachada.pedidosDeHoy())));
        rutas.add(ruta("POST", "/api/pedidos", Rol.BARISTA, (p, c) -> Respuesta.creado(
                fachada.registrarPedido(solicitudPedido(p.json())))));
        rutas.add(ruta("POST", "/api/pedidos/(P-\\d{4})/avanzar", Rol.BARISTA,
                (p, c) -> Respuesta.ok(fachada.avanzarPedido(p.variables().get(0)))));
        rutas.add(ruta("POST", "/api/pedidos/(P-\\d{4})/cancelar", Rol.BARISTA,
                (p, c) -> Respuesta.ok(fachada.cancelarPedido(p.variables().get(0)))));
        rutas.add(ruta("GET", "/api/avisos", Rol.BARISTA, (p, c) -> Respuesta.ok(fachada.avisosBarra())));
        // ---- clientes (RF-08, RF-09)
        rutas.add(ruta("POST", "/api/clientes", Rol.BARISTA, (p, c) -> {
            Map<String, Object> d = p.json();
            return Respuesta.creado(fachada.registrarCliente(new SolicitudCliente(texto(d, "nombre"),
                    texto(d, "correo"), texto(d, "telefono"), texto(d, "contrasena"))));
        }));
        rutas.add(ruta("GET", "/api/clientes", Rol.BARISTA, (p, c) -> {
            String buscar = p.parametros().get("buscar");
            if (buscar == null || buscar.isBlank()) {
                throw new DatosInvalidosException("Indique el id o el correo del cliente en ?buscar=");
            }
            return Respuesta.ok(fachada.consultarCliente(buscar));
        }));
        // ---- reportes (RF-11): la sesión se exige aquí; el rol lo controla el proxy
        rutas.add(ruta("GET", "/api/reportes/ventas-hoy", Rol.BARISTA,
                (p, c) -> Respuesta.ok(fachada.reporteDeHoy(c.empleado().orElseThrow()))));
        return rutas;
    }

    /**
     * Crea una ruta.
     *
     * @param metodo    método
     * @param patron    patrón de la ruta
     * @param rol       rol mínimo o {@code null}
     * @param manejador lógica
     * @return la ruta
     */
    private static Ruta ruta(String metodo, String patron, Rol rol, Ruta.Manejador manejador) {
        return new Ruta(metodo, Pattern.compile(patron), rol, manejador);
    }

    /**
     * Convierte el JSON de un pedido en la solicitud.
     *
     * @param datos JSON
     * @return la solicitud
     */
    private static SolicitudPedido solicitudPedido(Map<String, Object> datos) {
        Object lineasJson = datos.get("lineas");
        if (!(lineasJson instanceof List<?> lista)) {
            throw new DatosInvalidosException("El pedido debe incluir 'lineas'");
        }
        List<SolicitudLinea> lineas = new ArrayList<>();
        for (Object o : lista) {
            if (!(o instanceof Map<?, ?> m)) {
                throw new DatosInvalidosException("Cada línea debe ser un objeto");
            }
            Object cantidad = m.get("cantidad");
            if (!(cantidad instanceof Long n) || n > Integer.MAX_VALUE || n < Integer.MIN_VALUE) {
                throw new DatosInvalidosException("La cantidad debe ser un número entero");
            }
            List<String> extras = new ArrayList<>();
            if (m.get("extras") instanceof List<?> e) {
                for (Object x : e) {
                    extras.add(String.valueOf(x));
                }
            }
            Object producto = m.get("productoId");
            lineas.add(new SolicitudLinea(producto instanceof String s ? s : "", n.intValue(), extras));
        }
        Object llevar = datos.get("paraLlevar");
        return new SolicitudPedido(datos.get("clienteId") instanceof String s ? s : null, Boolean.TRUE.equals(llevar),
                lineas);
    }

    /**
     * Lee un campo de texto del JSON.
     *
     * @param datos JSON
     * @param clave campo
     * @return el texto, o {@code null}
     */
    private static String texto(Map<String, Object> datos, String clave) {
        Object valor = datos.get(clave);
        return valor instanceof String s ? s : null;
    }
}
