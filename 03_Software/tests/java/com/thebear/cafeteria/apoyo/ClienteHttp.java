package com.thebear.cafeteria.apoyo;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

/**
 * Cliente HTTP de prueba que guarda la cookie de sesión, como un navegador.
 */
public final class ClienteHttp {

    /** Respuesta simplificada. */
    public record Respuesta(int codigo, String cuerpo, HttpResponse<String> original) {

        /**
         * Valor de una cabecera.
         *
         * @param nombre nombre
         * @return el valor o cadena vacía
         */
        public String cabecera(String nombre) {
            return original.headers().firstValue(nombre).orElse("");
        }
    }

    /** Cliente del JDK, sin proxy. */
    private final HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
            .connectTimeout(Duration.ofSeconds(5)).build();

    /** Dirección base, por ejemplo "http://127.0.0.1:45123". */
    private final String base;

    /** Cookie de sesión actual. */
    private String cookie;

    /**
     * Crea el cliente.
     *
     * @param base dirección base
     */
    public ClienteHttp(String base) {
        this.base = base;
    }

    /**
     * GET.
     *
     * @param ruta ruta
     * @return respuesta
     */
    public Respuesta get(String ruta) {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta)).GET(), false);
    }

    /**
     * POST con JSON y cabecera CSRF.
     *
     * @param ruta ruta
     * @param json cuerpo
     * @return respuesta
     */
    public Respuesta post(String ruta, String json) {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta)).POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json"), true);
    }

    /**
     * POST sin la cabecera CSRF (para probar la protección).
     *
     * @param ruta ruta
     * @param json cuerpo
     * @return respuesta
     */
    public Respuesta postSinCsrf(String ruta, String json) {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta)).POST(HttpRequest.BodyPublishers.ofString(json)), false);
    }

    /**
     * DELETE con cabecera CSRF.
     *
     * @param ruta ruta
     * @return respuesta
     */
    public Respuesta delete(String ruta) {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta)).DELETE(), true);
    }

    /**
     * Inicia sesión y guarda la cookie.
     *
     * @param usuario    usuario
     * @param contrasena contraseña
     * @return respuesta
     */
    public Respuesta iniciarSesion(String usuario, String contrasena) {
        return post("/api/sesion", "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}");
    }

    /**
     * Envía una petición.
     *
     * @param constructor petición
     * @param csrf        si agrega la cabecera CSRF
     * @return respuesta
     */
    private Respuesta enviar(HttpRequest.Builder constructor, boolean csrf) {
        if (cookie != null) {
            constructor.header("Cookie", cookie);
        }
        if (csrf) {
            constructor.header("X-TheBear", "1");
        }
        try {
            HttpResponse<String> r = http.send(constructor.timeout(Duration.ofSeconds(10)).build(),
                    HttpResponse.BodyHandlers.ofString());
            Optional<String> nueva = r.headers().firstValue("Set-Cookie");
            nueva.ifPresent(c -> cookie = c.substring(0, c.indexOf(';')));
            return new Respuesta(r.statusCode(), r.body(), r);
        } catch (IOException e) {
            throw new IllegalStateException("Fallo de red en la prueba", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Prueba interrumpida", e);
        }
    }
}
