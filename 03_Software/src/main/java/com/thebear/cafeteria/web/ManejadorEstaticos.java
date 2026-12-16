package com.thebear.cafeteria.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Sirve la interfaz web (HTML, CSS, JS e imágenes) desde los recursos de la aplicación.
 *
 * <p>Solo entrega archivos de una <b>lista blanca</b>, así una ruta como {@code /../datos} no
 * puede leer otros archivos.</p>
 */
public final class ManejadorEstaticos implements HttpHandler {

    /** Archivos permitidos y su tipo de contenido. */
    private static final Map<String, String> ARCHIVOS = Map.of(
            "/index.html", "text/html; charset=utf-8",
            "/app.css", "text/css; charset=utf-8",
            "/app.js", "text/javascript; charset=utf-8",
            "/logo-the-bear.jpg", "image/jpeg",
            "/favicon.png", "image/png",
            "/creditos-fotos.html", "text/html; charset=utf-8");

    /** Fotos del menú: solo {@code /fotos/B-01.jpg} … {@code /fotos/A-99.jpg} (sin rutas relativas). */
    private static final Pattern FOTO = Pattern.compile("^/fotos/[AB]-\\d{2}\\.jpg$");

    /** Crea el manejador. */
    public ManejadorEstaticos() {
    }

    /** {@inheritDoc} */
    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        CabecerasSeguridad.aplicar(intercambio.getResponseHeaders());
        String ruta = intercambio.getRequestURI().getPath();
        if ("/".equals(ruta)) {
            ruta = "/index.html";
        }
        String tipo = FOTO.matcher(ruta).matches() ? "image/jpeg" : ARCHIVOS.get(ruta);
        if (!"GET".equals(intercambio.getRequestMethod()) || tipo == null) {
            byte[] mensaje = "No encontrado".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            intercambio.sendResponseHeaders(404, mensaje.length);
            try (OutputStream salida = intercambio.getResponseBody()) {
                salida.write(mensaje);
            }
            return;
        }
        try (InputStream recurso = ManejadorEstaticos.class.getResourceAsStream("/web" + ruta)) {
            if (recurso == null) {
                intercambio.sendResponseHeaders(404, -1);
                intercambio.close();
                return;
            }
            byte[] bytes = recurso.readAllBytes();
            intercambio.getResponseHeaders().set("Content-Type", tipo);
            intercambio.getResponseHeaders().set("Cache-Control", "no-cache");
            intercambio.sendResponseHeaders(200, bytes.length);
            try (OutputStream salida = intercambio.getResponseBody()) {
                salida.write(bytes);
            }
        }
    }
}
