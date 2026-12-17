package com.thebear.cafeteria.integracion;

import com.thebear.cafeteria.SistemaCafeteria;
import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.apoyo.ClienteHttp;
import com.thebear.cafeteria.apoyo.RelojAjustable;
import com.thebear.cafeteria.config.Configuracion;
import com.thebear.cafeteria.util.Json;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de <b>integración</b> y <b>funcionales</b>: arrancan el sistema completo (servidor,
 * fachada, dominio y persistencia) en un puerto libre y lo usan por HTTP, como el navegador.
 */
public class ApiIntegracionTest {

    /** Carpeta temporal de datos. */
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    /** Sistema en ejecución. */
    private SistemaCafeteria sistema;

    /** Cliente con sesión de barista. */
    private ClienteHttp barista;

    /** Dirección base. */
    private String base;

    /** Crea la prueba. */
    public ApiIntegracionTest() {
    }

    /** Arranca el sistema con datos nuevos e inicia sesión como barista. */
    @Before
    public void arrancar() {
        Path datos = carpeta.getRoot().toPath().resolve("datos");
        Configuracion config = Configuracion.porDefecto().conDatosYPuerto(datos, 0);
        sistema = new SistemaCafeteria(new Configuracion(config.host(), 0, datos, 30, 5, 5, 1_000),
                new RelojAjustable(Instant.parse("2026-12-15T16:00:00Z"), ZoneId.of("America/Mexico_City")));
        Datos.asignarContrasenas(datos);
        sistema.arrancar();
        base = "http://127.0.0.1:" + sistema.puerto();
        barista = new ClienteHttp(base);
        assertEquals(200, barista.iniciarSesion("ana.barista", Datos.CLAVE_BARISTA).codigo());
    }

    /** Detiene el servidor. */
    @After
    public void detener() {
        sistema.detener();
    }

    /**
     * Registra un pedido y devuelve su id.
     *
     * @param json cuerpo del pedido
     * @return id del pedido
     */
    private String registrar(String json) {
        ClienteHttp.Respuesta r = barista.post("/api/pedidos", json);
        assertEquals(r.cuerpo(), 201, r.codigo());
        return (String) Json.leerObjeto(r.cuerpo()).get("id");
    }

    /** RF-13: la salud y la versión responden sin sesión. */
    @Test
    public void saludYVersion() {
        ClienteHttp anonimo = new ClienteHttp(base);
        ClienteHttp.Respuesta r = anonimo.get("/api/salud");
        assertEquals(200, r.codigo());
        assertEquals("OK", Json.leerObjeto(r.cuerpo()).get("estado"));
        assertEquals(Configuracion.VERSION, Json.leerObjeto(anonimo.get("/api/version").cuerpo()).get("version"));
    }

    /** RF-02: el menú es público y trae precios con formato y extras. */
    @Test
    public void menuPublico() {
        Map<String, Object> menu = Json.leerObjeto(new ClienteHttp(base).get("/api/menu").cuerpo());
        List<?> productos = (List<?>) menu.get("productos");
        assertEquals(12, productos.size());
        assertEquals("$68.00", ((Map<?, ?>) productos.get(2)).get("precio"));
        assertEquals(4, ((List<?>) menu.get("extras")).size());
    }

    /** RF-04 a RF-07 y RF-10: flujo completo de un pedido con cliente Oro, aviso y puntos. */
    @Test
    public void flujoCompletoDePedido() {
        String id = registrar("{\"clienteId\":\"C-0001\",\"paraLlevar\":true,\"lineas\":["
                + "{\"productoId\":\"B-03\",\"cantidad\":2,\"extras\":[\"SHOT_EXTRA\"]},"
                + "{\"productoId\":\"A-01\",\"cantidad\":1,\"extras\":[]}]}");
        assertEquals("P-0001", id);
        assertEquals("EN_PREPARACION", estado(barista.post("/api/pedidos/" + id + "/avanzar", "")));
        assertEquals("LISTO", estado(barista.post("/api/pedidos/" + id + "/avanzar", "")));
        assertTrue(barista.get("/api/avisos").cuerpo().contains("Pedido P-0001 listo para Laura Gómez"));
        ClienteHttp.Respuesta entregado = barista.post("/api/pedidos/" + id + "/avanzar", "");
        assertEquals("ENTREGADO", estado(entregado));
        Map<String, Object> pedido = Json.leerObjeto(entregado.cuerpo());
        assertEquals("$184.50", pedido.get("total"));
        assertEquals(18L, pedido.get("puntosOtorgados"));
        Map<String, Object> perfil = Json.leerObjeto(barista.get("/api/clientes?buscar=C-0001").cuerpo());
        assertEquals(1_258L, perfil.get("puntos"));
        assertEquals(409, barista.post("/api/pedidos/" + id + "/avanzar", "").codigo());
    }

    /**
     * Estado de un pedido en una respuesta.
     *
     * @param r respuesta
     * @return estado
     */
    private static String estado(ClienteHttp.Respuesta r) {
        return (String) Json.leerObjeto(r.cuerpo()).get("estado");
    }

    /** RF-06: cancelar es posible antes de "listo" y da 409 después. */
    @Test
    public void reglasDeCancelacion() {
        String a = registrar("{\"lineas\":[{\"productoId\":\"B-01\",\"cantidad\":1}]}");
        assertEquals("CANCELADO", estado(barista.post("/api/pedidos/" + a + "/cancelar", "")));
        String b = registrar("{\"lineas\":[{\"productoId\":\"B-01\",\"cantidad\":1}]}");
        barista.post("/api/pedidos/" + b + "/avanzar", "");
        barista.post("/api/pedidos/" + b + "/avanzar", "");
        ClienteHttp.Respuesta r = barista.post("/api/pedidos/" + b + "/cancelar", "");
        assertEquals(409, r.codigo());
        assertTrue(r.cuerpo().contains("ya está listo"));
        assertEquals(2, ((List<?>) Json.leer(barista.get("/api/pedidos").cuerpo())).size());
    }

    /** Entradas inválidas: 400 con mensaje; recursos inexistentes: 404; método incorrecto: 405. */
    @Test
    public void entradasInvalidas() {
        assertEquals(400, barista.post("/api/pedidos", "{\"lineas\":[]}").codigo());
        assertEquals(400, barista.post("/api/pedidos", "{\"lineas\":[{\"productoId\":\"B-01\",\"cantidad\":\"dos\"}]}").codigo());
        assertEquals(400, barista.post("/api/pedidos", "esto no es json").codigo());
        assertEquals(400, barista.post("/api/pedidos", "{\"clienteId\":\"X1\",\"lineas\":[{\"productoId\":\"B-01\",\"cantidad\":1}]}").codigo());
        assertEquals(404, barista.post("/api/pedidos", "{\"clienteId\":\"C-9999\",\"lineas\":[{\"productoId\":\"B-01\",\"cantidad\":1}]}").codigo());
        assertEquals(404, barista.post("/api/pedidos/P-9999/avanzar", "").codigo());
        assertEquals(404, barista.get("/api/no-existe").codigo());
        assertEquals(405, barista.delete("/api/menu").codigo());
        assertEquals(413, barista.post("/api/pedidos", "{\"x\":\"" + "a".repeat(20_000) + "\"}").codigo());
    }

    /** RF-08/RF-09 y RNF-05: registrar cliente; la respuesta no expone datos sensibles. */
    @Test
    public void registroDeClienteSinDatosSensibles() {
        ClienteHttp.Respuesta r = barista.post("/api/clientes", "{\"nombre\":\"Luis Pérez\",\"correo\":\"Luis.Perez@correo.mx\","
                + "\"telefono\":\"55 1111 2222\",\"contrasena\":\"LuisCafe2026\"}");
        assertEquals(r.cuerpo(), 201, r.codigo());
        Map<String, Object> perfil = Json.leerObjeto(r.cuerpo());
        assertEquals("C-0004", perfil.get("id"));
        assertEquals("l***@correo.mx", perfil.get("correo"));
        assertEquals("BRONCE", perfil.get("nivel"));
        for (String prohibido : List.of("hash", "pbkdf2", "telefono", "5511112222", "LuisCafe2026")) {
            assertFalse("Expone " + prohibido, r.cuerpo().contains(prohibido));
        }
        assertEquals(409, barista.post("/api/clientes", "{\"nombre\":\"Otro\",\"correo\":\"luis.perez@correo.mx\","
                + "\"telefono\":\"5511112222\",\"contrasena\":\"OtroCafe2026\"}").codigo());
        assertEquals(400, barista.post("/api/clientes", "{\"nombre\":\"<script>\",\"correo\":\"x@y.mx\","
                + "\"telefono\":\"5511112222\",\"contrasena\":\"Cafe2026\"}").codigo());
        assertEquals(400, barista.post("/api/clientes", "{\"nombre\":\"Ana\",\"correo\":\"no-es-correo\","
                + "\"telefono\":\"5511112222\",\"contrasena\":\"Cafe2026\"}").codigo());
        assertEquals("Luis Pérez", Json.leerObjeto(barista.get("/api/clientes?buscar=luis.perez@correo.mx").cuerpo()).get("nombre"));
        // SC-07: el teléfono es opcional; si se escribe, se valida
        assertEquals(201, barista.post("/api/clientes", "{\"nombre\":\"Sin Telefono\",\"correo\":\"sin.tel@correo.mx\","
                + "\"telefono\":\"\",\"contrasena\":\"SinTel2026\"}").codigo());
        assertEquals(400, barista.post("/api/clientes", "{\"nombre\":\"Tel Corto\",\"correo\":\"tel.corto@correo.mx\","
                + "\"telefono\":\"55123\",\"contrasena\":\"TelCorto2026\"}").codigo());
    }

    /** RF-01 y seguridad: sin sesión 401, sin CSRF 403, cerrar sesión invalida la cookie. */
    @Test
    public void controlDeAcceso() {
        ClienteHttp anonimo = new ClienteHttp(base);
        assertEquals(401, anonimo.get("/api/pedidos").codigo());
        assertEquals(401, anonimo.post("/api/clientes", "{}").codigo());
        assertEquals(403, barista.postSinCsrf("/api/pedidos", "{}").codigo());
        ClienteHttp.Respuesta login = new ClienteHttp(base).iniciarSesion("ana.barista", Datos.CLAVE_BARISTA);
        String cookie = login.cabecera("Set-Cookie");
        assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("SameSite=Strict"));
        assertFalse(login.cuerpo().contains("pbkdf2"));
        assertEquals(204, barista.delete("/api/sesion").codigo());
        assertEquals(401, barista.get("/api/pedidos").codigo());
    }

    /** RF-11: el reporte es solo para la gerente (el proxy da 403 al barista). */
    @Test
    public void reportesSoloParaGerencia() {
        String id = registrar("{\"lineas\":[{\"productoId\":\"B-03\",\"cantidad\":3}]}");
        for (int i = 0; i < 3; i++) {
            barista.post("/api/pedidos/" + id + "/avanzar", "");
        }
        assertEquals(403, barista.get("/api/reportes/ventas-hoy").codigo());
        ClienteHttp gerente = new ClienteHttp(base);
        gerente.iniciarSesion("marta.gerente", Datos.CLAVE_GERENTE);
        Map<String, Object> reporte = Json.leerObjeto(gerente.get("/api/reportes/ventas-hoy").cuerpo());
        assertEquals("$204.00", reporte.get("ventas"));
        assertEquals(1L, reporte.get("pedidosEntregados"));
        assertEquals(List.of("Latte de la casa · 3 u."), reporte.get("masVendidos"));
    }

    /** RNF-07: cabeceras de seguridad en API y estáticos; la lista blanca evita leer otros archivos. */
    @Test
    public void cabecerasYArchivosEstaticos() {
        ClienteHttp anonimo = new ClienteHttp(base);
        for (String ruta : List.of("/api/menu", "/", "/app.js", "/api/no-existe")) {
            ClienteHttp.Respuesta r = anonimo.get(ruta);
            assertTrue(ruta, r.cabecera("Content-Security-Policy").contains("default-src 'self'"));
            assertEquals(ruta, "nosniff", r.cabecera("X-Content-Type-Options"));
            assertEquals(ruta, "DENY", r.cabecera("X-Frame-Options"));
        }
        assertTrue(anonimo.get("/").cuerpo().contains("Sistema de cafetería"));
        assertEquals(404, anonimo.get("/../datos/clientes.json").codigo());
        assertEquals(404, anonimo.get("/semilla/empleados.json").codigo());
        assertEquals(200, anonimo.get("/fotos/B-01.jpg").codigo());
        assertEquals("image/jpeg", anonimo.get("/fotos/A-04.jpg").cabecera("Content-Type"));
        assertEquals(404, anonimo.get("/fotos/../semilla/empleados.json").codigo());
        assertEquals(404, anonimo.get("/fotos/C-01.jpg").codigo());
        assertTrue(anonimo.get("/creditos-fotos.html").cuerpo().contains("Bex Walton"));
    }
}
