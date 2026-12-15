package com.thebear.cafeteria.web;

import com.sun.net.httpserver.Headers;

/**
 * Cabeceras de seguridad que se agregan a <b>todas</b> las respuestas (RNF-07).
 */
final class CabecerasSeguridad {

    /** Política de seguridad de contenido: solo recursos del propio servidor. */
    static final String CSP = "default-src 'self'; img-src 'self'; style-src 'self'; script-src 'self'; "
            + "connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'";

    /** Constructor privado: solo métodos estáticos. */
    private CabecerasSeguridad() {
    }

    /**
     * Agrega las cabeceras.
     *
     * @param cabeceras cabeceras de la respuesta
     */
    static void aplicar(Headers cabeceras) {
        cabeceras.set("Content-Security-Policy", CSP);
        cabeceras.set("X-Content-Type-Options", "nosniff");
        cabeceras.set("X-Frame-Options", "DENY");
        cabeceras.set("Referrer-Policy", "no-referrer");
        cabeceras.set("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
    }
}
